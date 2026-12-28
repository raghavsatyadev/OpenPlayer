package io.github.raghavsatyadev.openplayer.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import io.github.raghavsatyadev.appkit.components.EcosystemApps
import io.github.raghavsatyadev.appkit.components.RelatedAppItem

private const val OpenEqDownloadUrl = "https://github.com/raghavsatyadev/OpenEQ/releases/latest"

/**
 * Launches sibling apps, falling back to their web page when they are not installed. Every package
 * looked up here needs a `<queries>` entry in the manifest (Android 11+ package visibility).
 */
object OpenEqLauncher {
    fun isInstalled(context: Context): Boolean =
        launchIntent(context, EcosystemApps.OpenEQ.androidPackage) != null

    /** Opens OpenEQ, or its download page when it is not installed. */
    fun open(context: Context) {
        if (!launchApp(context, EcosystemApps.OpenEQ.androidPackage)) {
            openPage(context, OpenEqDownloadUrl)
        }
    }

    /** Opens the installed [app], or its project page. */
    fun openRelatedApp(context: Context, app: RelatedAppItem) {
        if (!launchApp(context, app.androidPackage)) openPage(context, app.url)
    }

    private fun launchIntent(context: Context, packageName: String?): Intent? {
        if (packageName == null) return null
        val packageManager = context.packageManager
        return packageManager.getLaunchIntentForPackage(packageName)
            ?: packageManager.getLaunchIntentForPackage("$packageName.debug")
    }

    private fun launchApp(context: Context, packageName: String?): Boolean =
        launchIntent(context, packageName)?.let { start(context, it) } ?: false

    private fun openPage(context: Context, url: String) {
        start(context, Intent(Intent.ACTION_VIEW, url.toUri()))
    }

    private fun start(context: Context, intent: Intent): Boolean =
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
}
