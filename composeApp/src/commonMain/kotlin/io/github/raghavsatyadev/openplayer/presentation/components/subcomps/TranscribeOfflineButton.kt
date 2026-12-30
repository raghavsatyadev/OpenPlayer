package io.github.raghavsatyadev.openplayer.presentation.components.subcomps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.resources.*
import org.jetbrains.compose.resources.vectorResource

/** Entry to on-device transcription from the lyrics search dialog. */
@Composable
internal fun TranscribeOfflineButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = CircleShape
    ) {
        Icon(vectorResource(Res.drawable.rounded_lyrics_24), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(Res.string.transcribe_offline), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** The same entry as a row of the lyrics "more" sheet. */
@Composable
internal fun TranscribeOfflineRow(
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    ListItem(
        content = { Text(stringResource(Res.string.transcribe_offline)) },
        leadingContent = {
            Icon(vectorResource(Res.drawable.rounded_graphic_eq_24), contentDescription = null)
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .clickable(onClick = onClick),
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            headlineColor = contentColor,
            leadingIconColor = contentColor
        )
    )
}
