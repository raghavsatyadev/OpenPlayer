package io.github.raghavsatyadev.openplayer.data.update

import android.content.Context
import android.content.Intent
import java.io.File

/**
 * Outcome reported by the variant-specific APK installer (`Dev`/`Git` self-update vs `Prod` no-op).
 * Keeps platform package-session installer APIs completely out of `:composeApp` and `ProdRelease` DEX.
 */
sealed interface ApkInstallOutcome {
    data class PendingUserAction(val confirmIntent: Intent) : ApkInstallOutcome
    data object Succeeded : ApkInstallOutcome
    data object Aborted : ApkInstallOutcome
    data object ConflictOrIncompatible : ApkInstallOutcome
    data class Failed(val status: Int, val message: String?) : ApkInstallOutcome
}

interface AppApkInstaller {
    val isSupported: Boolean
    fun canRequestPackageInstalls(): Boolean
    fun openInstallPermissionSettings(context: Context)
    fun startDownloadForegroundService(context: Context)
    suspend fun installApk(apk: File)
}

object NoOpAppApkInstaller : AppApkInstaller {
    override val isSupported: Boolean = false
    override fun canRequestPackageInstalls(): Boolean = false
    override fun openInstallPermissionSettings(context: Context) = Unit
    override fun startDownloadForegroundService(context: Context) = Unit
    override suspend fun installApk(apk: File) {
        throw UnsupportedOperationException("Self-update APK installation is disabled in this build")
    }
}
