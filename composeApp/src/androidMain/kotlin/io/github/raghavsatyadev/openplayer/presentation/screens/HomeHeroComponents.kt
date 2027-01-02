package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import io.github.raghavsatyadev.appkit.energy.AuroraShape
import io.github.raghavsatyadev.appkit.energy.EnergyBlob
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyChip
import io.github.raghavsatyadev.appkit.energy.EnergyLoadingContainer
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.EnergyVoiceEqualizer
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.aurora
import io.github.raghavsatyadev.appkit.energy.isDarkEnergy
import io.github.raghavsatyadev.appkit.energy.rememberEnergyTime
import io.github.raghavsatyadev.openplayer.resources.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.components.SmartImage
import io.github.raghavsatyadev.openplayer.presentation.navigation.STATS_CONTAINER_KEY
import io.github.raghavsatyadev.openplayer.presentation.navigation.StatsPillCorner
import io.github.raghavsatyadev.openplayer.presentation.navigation.sharedContainer
import io.github.raghavsatyadev.openplayer.presentation.components.subcomps.PlayingEqIcon
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.cd_album_art_for_title
import io.github.raghavsatyadev.openplayer.resources.home_empty_placeholder_refresh
import io.github.raghavsatyadev.openplayer.resources.home_empty_placeholder_subtitle
import io.github.raghavsatyadev.openplayer.resources.home_empty_placeholder_title
import io.github.raghavsatyadev.openplayer.resources.rounded_cloud_filled_24
import io.github.raghavsatyadev.openplayer.resources.rounded_instant_mix_24
import io.github.raghavsatyadev.openplayer.resources.rounded_library_music_24
import io.github.raghavsatyadev.openplayer.resources.rounded_monitoring_24
import io.github.raghavsatyadev.openplayer.resources.rounded_music_note_24
import io.github.raghavsatyadev.openplayer.resources.rounded_play_arrow_24
import io.github.raghavsatyadev.openplayer.resources.rounded_refresh_24
import io.github.raghavsatyadev.openplayer.resources.rounded_shuffle_24
import io.github.raghavsatyadev.openplayer.resources.stringResource
import io.github.raghavsatyadev.openplayer.ui.theme.ShapeCache
import io.github.raghavsatyadev.openplayer.ui.theme.TonalPalette
import io.github.raghavsatyadev.openplayer.ui.theme.tonalWash
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource

/**
 * Focused Hero Card for OpenPlayer's #1 core use case: immediate playback / Continue Listening.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ContinueListeningHeroCard(
    featuredSong: Song,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onPrimaryPlayClick: () -> Unit,
    onShuffleAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val appHue = LocalAppEnergyHue.current
    val dark = isDarkEnergy
    val time = rememberEnergyTime(featuredSong.id, isPlaying)
    val eyebrow = stringResource(
        if (isCurrentSong && isPlaying) Res.string.setcat_now_playing
        else Res.string.home_hero_continue_listening
    )
    val primaryLabel = stringResource(
        when {
            isCurrentSong && isPlaying -> Res.string.home_hero_open_player
            isCurrentSong -> Res.string.detail_hero_resume
            else -> Res.string.detail_hero_play
        }
    )
    val primaryIcon = if (isCurrentSong && isPlaying) {
        Res.drawable.rounded_keyboard_arrow_up_24
    } else {
        Res.drawable.rounded_play_arrow_24
    }

    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(30.dp),
        hue = appHue,
        glow = { if (isCurrentSong && isPlaying) 0.72f else 0.48f },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SmartImage(
                        model = featuredSong.albumArtUriString,
                        contentDescription = stringResource(Res.string.cd_album_art_for_title, featuredSong.title),
                        contentScale = ContentScale.Crop,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.size(84.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = eyebrow,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (dark) appHue.darkInk else appHue.ink,
                            )
                            if (isCurrentSong && isPlaying) {
                                PlayingEqIcon(
                                    modifier = Modifier.size(width = 16.dp, height = 14.dp),
                                    color = if (dark) appHue.darkInk else appHue.ink,
                                    isPlaying = true,
                                )
                            }
                        }
                        Text(
                            text = featuredSong.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = featuredSong.displayArtist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (isCurrentSong && isPlaying) {
                    EnergyVoiceEqualizer(
                        active = true,
                        bars = 21,
                        hue = appHue,
                        modifier = Modifier.fillMaxWidth().height(26.dp),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    EnergyButton(
                        onClick = onPrimaryPlayClick,
                        hue = appHue,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            painter = painterResource(primaryIcon),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = primaryLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    EnergySecondaryButton(
                        onClick = onShuffleAllClick,
                        hue = appHue,
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.rounded_shuffle_24),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(Res.string.detail_hero_shuffle),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean, scannable smoked-glass track row for Home's primary playable list.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HomeTrackRow(
    song: Song,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val appHue = LocalAppEnergyHue.current

    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(18.dp),
        hue = if (isCurrentSong) appHue else null,
        glow = { if (isCurrentSong) 0.58f else 0f },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SmartImage(
                model = song.albumArtUriString,
                contentDescription = stringResource(Res.string.cd_album_art_for_title, song.title),
                contentScale = ContentScale.Crop,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(50.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isCurrentSong) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isCurrentSong) colors.primary else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.displayArtist,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isCurrentSong) {
                PlayingEqIcon(
                    modifier = Modifier.size(width = 18.dp, height = 16.dp),
                    color = colors.primary,
                    isPlaying = isPlaying,
                )
            }
        }
    }
}

/**
 * Compact secondary navigation strip so Daily Mix, Library, Servers, Stats, and Equalizer
 * stay 1 tap away without cluttering the Home screen with stacked mega-carousels.
 */
@Composable
internal fun HomeExploreStrip(
    onOpenDailyMix: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenServers: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenEqualizer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ExplorePill(stringResource(Res.string.presentation_batch_b_daily_mix_title), Res.drawable.rounded_instant_mix_24, onOpenDailyMix)
        ExplorePill(stringResource(Res.string.tab_library), Res.drawable.rounded_library_music_24, onOpenLibrary)
        ExplorePill(stringResource(Res.string.home_explore_servers), Res.drawable.rounded_cloud_filled_24, onOpenServers)
        Box(
            Modifier.sharedContainer(
                key = STATS_CONTAINER_KEY,
                cardCorner = StatsPillCorner,
            )
        ) {
            ExplorePill(stringResource(Res.string.home_explore_stats), Res.drawable.rounded_monitoring_24, onOpenStats)
        }
        ExplorePill(stringResource(Res.string.settings_category_equalizer_title), Res.drawable.rounded_music_note_24, onOpenEqualizer)
    }
}

@Composable
private fun ExplorePill(
    label: String,
    iconRes: DrawableResource,
    onClick: () -> Unit,
) {
    val appHue = LocalAppEnergyHue.current
    val dark = isDarkEnergy
    EnergyChip(
        onClick = onClick,
        selected = false,
        hue = appHue,
        leadingIcon = {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (dark) appHue.darkInk else appHue.ink,
                modifier = Modifier.size(18.dp),
            )
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeHeroLoadingPlaceholder(modifier: Modifier = Modifier) {
    EnergyLoadingContainer(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(210.dp),
        cornerRadius = 30.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(210.dp), contentAlignment = Alignment.Center) {
            EnergyBlob(size = 64.dp)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeEmptyLibraryCard(
    onRefresh: () -> Unit,
    onConnectServer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val appHue = LocalAppEnergyHue.current
    val dark = isDarkEnergy
    val time = rememberEnergyTime(Unit)
    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(30.dp),
        hue = appHue,
        glow = { 0.55f },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GlassPanel(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(22.dp),
                hue = appHue,
                glow = { 0.7f },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.rounded_music_note_24),
                        contentDescription = null,
                        tint = if (dark) appHue.darkInk else appHue.ink,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
            Text(
                text = stringResource(Res.string.home_empty_placeholder_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.home_empty_placeholder_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EnergyButton(onClick = onRefresh, hue = appHue) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.rounded_refresh_24),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.home_empty_placeholder_refresh))
                }
                EnergySecondaryButton(onClick = onConnectServer, hue = appHue) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.rounded_cloud_filled_24),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.home_connect_server))
                }
            }
        }
    }
}

@Preview(name = "Home Hero Card Light", showBackground = true)
@Composable
private fun ContinueListeningHeroLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ContinueListeningHeroCard(
                featuredSong = PreviewFixtures.sampleSongs.first(),
                isCurrentSong = true,
                isPlaying = true,
                onPrimaryPlayClick = {},
                onShuffleAllClick = {},
            )
            HomeTrackRow(
                song = PreviewFixtures.sampleSongs[1],
                isCurrentSong = false,
                isPlaying = false,
                onClick = {},
                onLongClick = {},
            )
        }
    }
}

@Preview(name = "Home Hero Card Dark", showBackground = true)
@Composable
private fun ContinueListeningHeroDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HomeEmptyLibraryCard(onRefresh = {}, onConnectServer = {})
        }
    }
}
