package io.github.raghavsatyadev.openplayer.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.pluralStringResource
import io.github.raghavsatyadev.openplayer.resources.stringResource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

/**
 * Asks before deleting the playlists picked in a multi-selection, which can't be undone.
 * A single playlist reuses the wording of the playlist screen's own delete dialog.
 */
@Composable
fun DeletePlaylistsConfirmationDialog(
    count: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val title = if (count == 1) {
        stringResource(Res.string.presentation_batch_b_delete_playlist_confirm_title)
    } else {
        pluralStringResource(Res.plurals.delete_playlists_confirmation_title, count, count)
    }
    val body = if (count == 1) {
        stringResource(Res.string.presentation_batch_b_delete_playlist_confirm_body)
    } else {
        pluralStringResource(Res.plurals.delete_playlists_confirmation_body, count, count)
    }

    AlertDialog(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).widthIn(max = 520.dp),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(Res.string.delete_action),
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.cancel),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    )
}
