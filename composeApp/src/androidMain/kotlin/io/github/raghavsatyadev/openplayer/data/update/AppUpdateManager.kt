package io.github.raghavsatyadev.openplayer.data.update

import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.content.pm.SigningInfo
import android.os.Build
import co.touchlab.kermit.Logger
import io.github.raghavsatyadev.openplayer.AppBuildInfo
import io.github.raghavsatyadev.openplayer.data.preferences.UserPreferencesRepository
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Checks the selected channel for a newer build and delegates APK session commits to
 * [AppApkInstaller] (`Dev`/`Git` only; `NoOp` in `ProdRelease` so Google Play builds carry zero
 * `PackageInstaller` bytecode).
 */
class AppUpdateManager(
    private val context: Context,
    private val releaseSource: AppReleaseSource,
    private val preferences: UserPreferencesRepository,
    baseClient: OkHttpClient,
    private val scope: CoroutineScope,
    private val apkInstaller: AppApkInstaller,
) {
    val installedVersionName: String = AppBuildInfo.versionName
    val installedChannel: UpdateChannel = UpdateChannel.ofVersionName(installedVersionName)

    val selectedChannel: Flow<UpdateChannel> =
        preferences.updateChannelFlow.map { it ?: installedChannel }

    /** Background checks are on unless the user turns them off. */
    val autoCheckEnabled: Flow<Boolean> =
        preferences.updateAutoCheckFlow.map { it ?: true }

    private val _status = MutableStateFlow<UpdateStatus>(UpdateStatus.Idle)
    val status: StateFlow<UpdateStatus> = _status.asStateFlow()

    private val downloadClient = baseClient.newBuilder()
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private var job: Job? = null

    /** The in-flight APK download; cancelled directly because OkHttp reads ignore coroutine cancellation. */
    @Volatile
    private var activeDownload: Call? = null

    private var downloadJob: Job? = null

    @Volatile
    private var apkCleanup: Job = scope.launch { updatesDir().deleteRecursively() }

    private fun scheduleApkCleanup() {
        val previous = apkCleanup
        apkCleanup = scope.launch(Dispatchers.IO) {
            previous.join()
            updatesDir().deleteRecursively()
        }
    }

    fun setChannel(channel: UpdateChannel) {
        if (!AppBuildInfo.selfUpdateEnabled || !apkInstaller.isSupported) return
        job?.cancel()
        job = scope.launch {
            preferences.setUpdateChannel(channel)
            runCheck()
        }
    }

    fun setAutoCheck(enabled: Boolean) {
        scope.launch { preferences.setUpdateAutoCheck(enabled) }
    }

    fun checkNow() {
        if (!AppBuildInfo.selfUpdateEnabled || !apkInstaller.isSupported) return
        job?.cancel()
        job = scope.launch { runCheck() }
    }

    private suspend fun runCheck() {
        _status.value = UpdateStatus.Checking
        _status.value = try {
            findUpdate()
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Logger.w(error) { "Update check failed" }
            UpdateStatus.Failed(UpdateError.CHECK_FAILED, release = null)
        }
    }

    /** One lookup of the selected channel, without touching [status]; used by the background worker. */
    suspend fun findUpdate(): UpdateStatus {
        if (!AppBuildInfo.selfUpdateEnabled || !apkInstaller.isSupported) {
            return UpdateStatus.UpToDate(installedChannel)
        }
        val channel = selectedChannel.first()
        val release = releaseSource.latest(channel)
            ?: return UpdateStatus.Failed(UpdateError.NOTHING_PUBLISHED, release = null)
        return when {
            release.isNewerThan(installedVersionName, installedVersionCode()) -> UpdateStatus.Available(
                release,
                requiresReinstall = context.packageName != AppReleaseSource.PUBLISHED_PACKAGE,
            )
            else -> UpdateStatus.UpToDate(channel)
        }
    }

    fun downloadAndInstall() {
        if (!AppBuildInfo.selfUpdateEnabled || !apkInstaller.isSupported) return
        val available = _status.value as? UpdateStatus.Available ?: return
        if (available.requiresReinstall) return
        val release = available.release
        val previousDownload = downloadJob
        job?.cancel()
        _status.value = UpdateStatus.Downloading(release, progress = null)
        apkInstaller.startDownloadForegroundService(context)
        job = scope.launch {
            previousDownload?.join()
            val apk = try {
                download(release)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                ensureActive()
                Logger.w(error) { "Update download failed" }
                _status.value = UpdateStatus.Failed(UpdateError.DOWNLOAD_FAILED, release)
                return@launch
            }
            val check = verify(apk)
            ensureActive()
            when (check) {
                ApkCheck.OK -> install(release, apk)
                ApkCheck.SIGNER_MISMATCH -> {
                    apk.delete()
                    _status.value = UpdateStatus.Available(release, requiresReinstall = true)
                }
                ApkCheck.NOT_NEWER -> {
                    apk.delete()
                    _status.value = UpdateStatus.Failed(UpdateError.NOT_NEWER, release)
                }
                ApkCheck.INVALID -> {
                    apk.delete()
                    _status.value = UpdateStatus.Failed(UpdateError.INVALID_APK, release)
                }
            }
        }
        downloadJob = job
    }

    fun cancel() {
        val current = _status.value
        if (current !is UpdateStatus.Downloading && current !is UpdateStatus.AwaitingInstallPermission) return
        job?.cancel()
        activeDownload?.cancel()
        _status.value = UpdateStatus.Idle
        scheduleApkCleanup()
    }

    fun resumeInstall() {
        val waiting = _status.value as? UpdateStatus.AwaitingInstallPermission ?: return
        val apk = downloadedApk(waiting.release)
        if (!apk.isFile) {
            _status.value = UpdateStatus.Available(waiting.release, requiresReinstall = false)
            return
        }
        job = scope.launch { install(waiting.release, apk) }
    }

    fun canRequestPackageInstalls(): Boolean = apkInstaller.canRequestPackageInstalls()

    fun openInstallPermissionSettings(activityContext: Context) {
        apkInstaller.openInstallPermissionSettings(activityContext)
    }

    fun onInstallOutcome(outcome: ApkInstallOutcome) {
        val release = when (val current = _status.value) {
            is UpdateStatus.Installing -> current.release
            is UpdateStatus.AwaitingConfirmation -> current.release
            else -> null
        }
        _status.value = when (outcome) {
            is ApkInstallOutcome.PendingUserAction -> {
                if (release == null) return
                UpdateStatus.AwaitingConfirmation(release, outcome.confirmIntent)
            }
            ApkInstallOutcome.Succeeded -> UpdateStatus.Idle
            ApkInstallOutcome.Aborted ->
                release?.let { UpdateStatus.Available(it, requiresReinstall = false) } ?: UpdateStatus.Idle
            ApkInstallOutcome.ConflictOrIncompatible ->
                release?.let { UpdateStatus.Available(it, requiresReinstall = true) }
                    ?: UpdateStatus.Failed(UpdateError.INSTALL_FAILED, null)
            is ApkInstallOutcome.Failed -> {
                Logger.w { "Update install failed: status=${outcome.status} message=${outcome.message}" }
                UpdateStatus.Failed(UpdateError.INSTALL_FAILED, release)
            }
        }
    }

    fun dismiss() {
        if (_status.value is UpdateStatus.Failed) _status.value = UpdateStatus.Idle
    }

    private suspend fun download(release: AppRelease): File = withContext(Dispatchers.IO) {
        apkCleanup.join()
        val dir = updatesDir()
        dir.deleteRecursively()
        if (!dir.mkdirs()) throw IOException("Could not create $dir")
        val target = downloadedApk(release)
        val partial = File(dir, target.name + ".part")

        val request = Request.Builder().url(release.apkUrl).get().build()
        val call = downloadClient.newCall(request).also { activeDownload = it }
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                val body = response.body
                val total = body.contentLength().takeIf { it > 0 } ?: release.apkSizeBytes
                body.byteStream().use { input ->
                    partial.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE * 8)
                        var written = 0L
                        var lastReported = -1
                        while (true) {
                            ensureActive()
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            written += count
                            if (total != null) {
                                val percent = (written * 100 / total).toInt()
                                if (percent != lastReported && isActive) {
                                    lastReported = percent
                                    _status.value = UpdateStatus.Downloading(
                                        release,
                                        (written.toFloat() / total).coerceIn(0f, 1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } finally {
            activeDownload = null
        }
        if (!partial.renameTo(target)) throw IOException("Could not finalize $target")
        target
    }

    private enum class ApkCheck { OK, SIGNER_MISMATCH, NOT_NEWER, INVALID }

    private fun verify(apk: File): ApkCheck {
        val packageManager = context.packageManager
        val archive = archiveInfo(packageManager, apk) ?: return ApkCheck.INVALID
        if (archive.packageName != context.packageName) return ApkCheck.INVALID
        val installed = packageManager.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        if (archive.longVersionCode <= installed.longVersionCode) return ApkCheck.NOT_NEWER
        val installedSigners = installed.signingInfo?.signers().orEmpty()
        val archiveSigners = archive.signingInfo?.signers().orEmpty()
        if (installedSigners.isEmpty() || archiveSigners.isEmpty()) return ApkCheck.OK
        return if (archiveSigners.any { it in installedSigners }) ApkCheck.OK else ApkCheck.SIGNER_MISMATCH
    }

    private fun archiveInfo(packageManager: PackageManager, apk: File) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageArchiveInfo(
                apk.path,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageArchiveInfo(apk.path, PackageManager.GET_SIGNING_CERTIFICATES)
        }

    private fun SigningInfo.signers(): List<Signature> =
        if (hasMultipleSigners()) apkContentsSigners.toList() else signingCertificateHistory.toList()

    private suspend fun install(release: AppRelease, apk: File) {
        if (!canRequestPackageInstalls()) {
            _status.value = UpdateStatus.AwaitingInstallPermission(release)
            return
        }
        _status.value = UpdateStatus.Installing(release)
        try {
            apkInstaller.installApk(apk)
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            Logger.w(error) { "Could not start the update install session" }
            _status.value = UpdateStatus.Failed(UpdateError.INSTALL_FAILED, release)
        }
    }

    private fun installedVersionCode(): Long =
        context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode

    private fun updatesDir() = File(context.cacheDir, UPDATES_DIR)

    private fun downloadedApk(release: AppRelease) =
        File(updatesDir(), "OpenPlayer-${release.versionName}.apk")

    private companion object {
        const val UPDATES_DIR = "updates"
    }
}
