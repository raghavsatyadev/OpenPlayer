package io.github.raghavsatyadev.openplayer.data.voice

import android.app.SearchManager
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import co.touchlab.kermit.Logger
import io.github.raghavsatyadev.openplayer.R
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/**
 * Handles `MEDIA_PLAY_FROM_SEARCH`, which Google Assistant sends for "play X on OpenPlayer".
 * It has no UI: it resolves the query against the library, starts playback through the
 * session while it is in the foreground (so the playback service may start), and finishes.
 */
class PlayFromSearchActivity : ComponentActivity() {

    private val libraryQueryService: LibraryQueryService by inject()
    private val playback: VoicePlaybackController by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action != MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH) {
            finish()
            return
        }
        val rawQuery = intent.getStringExtra(SearchManager.QUERY)
        val query = LibraryQueryService.queryFromAssistant(rawQuery, intent.extras)
        lifecycleScope.launch {
            try {
                val match = libraryQueryService.resolver().resolve(query)
                if (match == null) {
                    Toast.makeText(
                        this@PlayFromSearchActivity,
                        getString(R.string.voice_no_match, rawQuery.orEmpty()),
                        Toast.LENGTH_SHORT,
                    ).show()
                } else {
                    playback.play(match)
                }
            } catch (e: Exception) {
                Logger.withTag(TAG).e(e) { "Play-from-search failed for \"$rawQuery\"" }
            } finally {
                finish()
            }
        }
    }

    private companion object {
        const val TAG = "PlayFromSearch"
    }
}
