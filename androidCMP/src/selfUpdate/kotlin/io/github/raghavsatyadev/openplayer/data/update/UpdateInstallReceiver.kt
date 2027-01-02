package io.github.raghavsatyadev.openplayer.data.update

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.util.Log
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager
import io.github.raghavsatyadev.appkit.diagnostics.LogLevel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

/** Receives [PackageInstaller] session results for `DevDebug` and `GitRelease` self-updates. */
class UpdateInstallReceiver : BroadcastReceiver(), KoinComponent {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_INSTALL_STATUS) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        val confirmIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }

        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION && confirmIntent != null) {
            val processInfo = ActivityManager.RunningAppProcessInfo()
            ActivityManager.getMyMemoryState(processInfo)
            val inForeground =
                processInfo.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
            val opened = inForeground && runCatching {
                context.startActivity(Intent(confirmIntent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure { err ->
                Log.w("UpdateInstallReceiver", "Could not open the install confirmation", err)
                DiagnosticsManager.log(LogLevel.WARN, "UpdateInstallReceiver", "Could not open install confirmation", err)
            }.isSuccess
            if (!opened) UpdateNotifications.showInstallConfirmation(context, confirmIntent)
        } else {
            UpdateNotifications.dismissInstallConfirmation(context)
        }

        val outcome = when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                if (confirmIntent == null) return
                ApkInstallOutcome.PendingUserAction(confirmIntent)
            }
            PackageInstaller.STATUS_SUCCESS -> ApkInstallOutcome.Succeeded
            PackageInstaller.STATUS_FAILURE_ABORTED -> ApkInstallOutcome.Aborted
            PackageInstaller.STATUS_FAILURE_CONFLICT,
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> ApkInstallOutcome.ConflictOrIncompatible
            else -> ApkInstallOutcome.Failed(status, message)
        }

        get<AppUpdateManager>().onInstallOutcome(outcome)
    }

    companion object {
        const val ACTION_INSTALL_STATUS = "io.github.raghavsatyadev.openplayer.action.UPDATE_INSTALL_STATUS"
    }
}
