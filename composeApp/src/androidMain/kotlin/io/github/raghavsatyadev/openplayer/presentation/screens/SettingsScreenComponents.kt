package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.EnergySectionHeader
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.isDarkEnergy
import io.github.raghavsatyadev.appkit.energy.isDarkEnergy
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerBottomSpacer
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import io.github.raghavsatyadev.openplayer.presentation.model.SettingsCategory
import io.github.raghavsatyadev.openplayer.presentation.settings.search.SearchResultSection
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.auth_cd_back
import io.github.raghavsatyadev.openplayer.resources.cd_clear_search_query
import io.github.raghavsatyadev.openplayer.resources.rounded_arrow_back_24
import io.github.raghavsatyadev.openplayer.resources.rounded_close_24
import io.github.raghavsatyadev.openplayer.resources.settings_search_hint
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun SettingsSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    EnergySectionHeader(
        title = title,
        modifier = modifier.padding(start = 12.dp, top = 8.dp, bottom = 6.dp),
    )
}

@Composable
internal fun SettingsSearchOverlay(
    visible: Boolean,
    searchFieldValue: TextFieldValue,
    onSearchFieldValueChange: (TextFieldValue) -> Unit,
    searchFocusRequester: FocusRequester,
    searchResults: List<SearchResultSection>,
    onClose: () -> Unit,
    searchResultsContent: @Composable (
        query: String,
        results: List<SearchResultSection>,
        contentPadding: PaddingValues,
        modifier: Modifier,
    ) -> Unit,
) {
    val searchQuery = searchFieldValue.text
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(250)) + slideInVertically(initialOffsetY = { -it / 4 }),
        exit = fadeOut(tween(200)) + slideOutVertically(targetOffsetY = { -it / 4 }),
        modifier = Modifier
            .fillMaxSize()
            .zIndex(100f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                val appHue = LocalAppEnergyHue.current
                val dark = isDarkEnergy
                GlassPanel(
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    hue = appHue,
                    glow = { 0.45f },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .statusBarsPadding()
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(horizontal = 12.dp),
                    ) {
                        EnergyIconButton(onClick = onClose, hue = appHue) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.rounded_arrow_back_24),
                                contentDescription = stringResource(Res.string.auth_cd_back),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        val searchHint = stringResource(Res.string.settings_search_hint)
                        BasicTextField(
                            value = searchFieldValue,
                            onValueChange = onSearchFieldValueChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(if (dark) appHue.darkInk else appHue.ink),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = searchHint,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(searchFocusRequester)
                                .semantics {
                                    contentDescription = searchHint
                                },
                        )

                        if (searchQuery.isNotEmpty()) {
                            EnergyIconButton(onClick = { onSearchFieldValueChange(TextFieldValue("")) }, hue = appHue) {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.rounded_close_24),
                                    contentDescription = stringResource(Res.string.cd_clear_search_query),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                searchResultsContent(
                    searchQuery,
                    searchResults,
                    PaddingValues(
                        top = 16.dp,
                        bottom = MiniPlayerHeight + MiniPlayerBottomSpacer +
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                    ),
                    Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun ExpressiveNavigationItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    colors: Pair<Color, Color>,
    onClick: () -> Unit,
    shape: Shape = RoundedCornerShape(24.dp),
) {
    val cornerShape = shape as? androidx.compose.foundation.shape.CornerBasedShape ?: RoundedCornerShape(24.dp)
    GlassPanel(
        onClick = onClick,
        shape = cornerShape,
        modifier = Modifier.fillMaxWidth().height(84.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp).fillMaxSize(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.first),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.second,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
fun ExpressiveCategoryItem(
    category: SettingsCategory,
    onClick: () -> Unit,
    shape: Shape = RoundedCornerShape(24.dp),
    customColors: Pair<Color, Color>? = null,
) {
    val cornerShape = shape as? androidx.compose.foundation.shape.CornerBasedShape ?: RoundedCornerShape(24.dp)
    GlassPanel(
        onClick = onClick,
        shape = cornerShape,
        modifier = Modifier.fillMaxWidth().height(84.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp).fillMaxSize(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(customColors?.first ?: MaterialTheme.colorScheme.primaryContainer),
            ) {
                Icon(
                    painter = painterResource(category.iconRes),
                    contentDescription = null,
                    tint = customColors?.second ?: MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(category.titleRes),
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(category.subtitleRes),
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    maxLines = 2,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}

@Composable
fun ExpressiveSettingsGroup(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Transparent),
    ) {
        content()
    }
}
