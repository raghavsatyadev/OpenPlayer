package io.github.raghavsatyadev.openplayer.data.update

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.util.Log
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager
import io.github.raghavsatyadev.appkit.diagnostics.LogLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Keeps the process and its network access alive while an update downloads in `DevDebug` / `GitRelease`.
 */
class UpdateDownloadService : Service(), KoinComponent {

    private val manager: AppUpdateManager by inject()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val downloading = manager.status.value as? UpdateStatus.Downloading
        ServiceCompat.startForeground(
            this,
            UpdateNotifications.DOWNLOAD_ID,
            UpdateNotifications.downloadProgress(this, downloading?.release?.versionName.orEmpty(), downloading?.progress),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
        if (downloading == null) {
            stop()
            return START_NOT_STICKY
        }
        scope.launch {
            manager.status
                .takeWhile { it is UpdateStatus.Downloading }
                .collect { status ->
                    status as UpdateStatus.Downloading
                    UpdateNotifications.updateDownloadProgress(
                        this@UpdateDownloadService,
                        status.release.versionName,
                        status.progress
                    )
                }
            stop()
        }
        return START_NOT_STICKY
    }

    private fun stop() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        fun start(context: Context) {
            runCatching {
                ContextCompat.startForegroundService(context, Intent(context, UpdateDownloadService::class.java))
            }.onFailure { err ->
                Log.w("UpdateDownloadService", "Could not keep update download in foreground", err)
                DiagnosticsManager.log(LogLevel.WARN, "UpdateDownloadService", "Could not start foreground download service", err)
            }
        }
    }
}
