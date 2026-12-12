package io.github.raghavsatyadev.openplayer.desktop.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.rounded_movie_24
import io.github.raghavsatyadev.openplayer.resources.rounded_music_note_24
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import java.io.File
import java.util.Collections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jaudiotagger.audio.AudioFileIO
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.skia.Image as SkiaImage
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface

/** Embedded cover art, read once per file and scaled down to thumbnail size. */
private object ArtworkCache {
  private const val MAX_ENTRIES = 300
  private const val THUMB_PX = 160

  private val cache =
    Collections.synchronizedMap(
      object : LinkedHashMap<String, ImageBitmap?>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap?>) =
          size > MAX_ENTRIES
      }
    )

  fun peek(path: String): ImageBitmap? = cache[path]

  suspend fun load(path: String): ImageBitmap? {
    if (cache.containsKey(path)) return cache[path]
    val result =
      withContext(Dispatchers.IO) {
        runCatching {
          val bytes = AudioFileIO.read(File(path)).tag?.firstArtwork?.binaryData ?: return@runCatching null
          val source = SkiaImage.makeFromEncoded(bytes)
          val surface = Surface.makeRasterN32Premul(THUMB_PX, THUMB_PX)
          try {
            surface.canvas.drawImageRect(source, Rect.makeWH(THUMB_PX.toFloat(), THUMB_PX.toFloat()))
            surface.makeImageSnapshot().toComposeImageBitmap()
          } finally {
            surface.close()
            source.close()
          }
        }
      }
    // Cache only real outcomes: a failed read stays uncached so a later request retries it.
    result.onSuccess { cache[path] = it }
    return result.getOrNull()
  }
}

/** A square cover for [path], with a note (or film) icon while loading or when there is none. */
@Composable
internal fun Artwork(path: String?, size: Dp, isVideo: Boolean = false, modifier: Modifier = Modifier) {
  var image by remember(path) { mutableStateOf(path?.let(ArtworkCache::peek)) }
  if (path != null && !isVideo) {
    LaunchedEffect(path) { image = ArtworkCache.load(path) }
  }
  ArtworkContent(image = image, size = size, isVideo = isVideo, modifier = modifier)
}

@Composable
internal fun ArtworkContent(image: ImageBitmap?, size: Dp, isVideo: Boolean, modifier: Modifier = Modifier) {
  val shape = RoundedCornerShape(size * 0.22f)
  Box(
    modifier = modifier.size(size).clip(shape).background(MaterialTheme.colorScheme.secondaryContainer),
    contentAlignment = Alignment.Center,
  ) {
    val bitmap = image
    if (bitmap != null) {
      Image(bitmap, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(size))
    } else {
      Icon(
        vectorResource(if (isVideo) Res.drawable.rounded_movie_24 else Res.drawable.rounded_music_note_24),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.size(size * 0.5f),
      )
    }
  }
}

@Preview
@Composable
private fun ArtworkPlaceholderPreview() {
  OpenPlayerTheme(darkTheme = false) { ArtworkContent(image = null, size = 56.dp, isVideo = false) }
}

@Preview
@Composable
private fun ArtworkVideoDarkPreview() {
  OpenPlayerTheme(darkTheme = true) { ArtworkContent(image = null, size = 56.dp, isVideo = true) }
}
