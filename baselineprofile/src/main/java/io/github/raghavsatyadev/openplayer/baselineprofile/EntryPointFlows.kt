package io.github.raghavsatyadev.openplayer.baselineprofile

import android.content.Intent
import android.util.Log
import androidx.benchmark.macro.MacrobenchmarkScope

private const val TAG = "EntryPointFlows"

// Intent actions from composeApp's AndroidManifest.xml and the places that fire them.
private const val ACTION_OPEN_PLAYER = "io.github.raghavsatyadev.openplayer.action.OPEN_PLAYER" // media notification
private const val ACTION_SHUFFLE_ALL = "io.github.raghavsatyadev.openplayer.ACTION_SHUFFLE_ALL" // QS tile, app shortcut
private const val ACTION_MUSIC_PLAYER = "android.intent.action.MUSIC_PLAYER" // "music player" app category
private const val ACTION_PLAY_FROM_SEARCH = "android.media.action.MEDIA_PLAY_FROM_SEARCH" // Assistant, no UI
private const val EXTRA_SHOW_PLAYER = "ACTION_SHOW_PLAYER"
private const val ENTRY_SETTLE_MS = 1_500L

/**
 * Cold-starts the app through each non-launcher entry point, so their code paths land in the
 * startup profile (and so the DEX layout puts them near the front): the media notification's
 * content intent, the Quick Settings tile and app shortcut, the music-player category, and the
 * Assistant's play-from-search. Widgets open the launcher intent, which the plain startup covers.
 */
internal fun MacrobenchmarkScope.launchEntryPoints(packageName: String) {
    // Assistant first: it has no UI of its own and leaves playback (and so the notification) behind.
    runCatching {
        device.executeShellCommand(
            "am start -a $ACTION_PLAY_FROM_SEARCH -c android.intent.category.DEFAULT " +
                "--es query love -p $packageName"
        )
        Thread.sleep(ENTRY_SETTLE_MS)
    }.onFailure { Log.w(TAG, "play-from-search entry failed", it) }

    coldStartWith(packageName) { action = ACTION_OPEN_PLAYER; putExtra(EXTRA_SHOW_PLAYER, true) }
    coldStartWith(packageName) { action = ACTION_SHUFFLE_ALL }
    coldStartWith(packageName) { action = ACTION_MUSIC_PLAYER }
}

private fun MacrobenchmarkScope.coldStartWith(packageName: String, configure: Intent.() -> Unit) {
    pressHome()
    killProcess()
    startActivityAndWait { intent ->
        intent.putExtra(BENCHMARK_EXTRA, true)
        intent.configure()
    }
    waitForTargetPackageVisible(packageName)
    waitForAppForeground("After entry-point launch", packageName)
    Thread.sleep(ENTRY_SETTLE_MS)
}
