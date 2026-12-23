package io.github.raghavsatyadev.openplayer.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.translate
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.lerp
import io.github.raghavsatyadev.openplayer.data.preferences.CarouselStyle

/**
 * Album-art pager with the Material 3 parallax carousel effect: pages crossing the edge of the
 * carousel are clipped to a rounded mask and their content slides at a slower rate.
 *
 * [carouselStyle] picks the page width: [CarouselStyle.NO_PEEK] fills the carousel,
 * [CarouselStyle.ONE_PEEK] leaves the next page peeking at the end, and [CarouselStyle.TWO_PEEK]
 * centres a smaller page between both neighbours. Each page is as tall as it is wide when the
 * caller sizes the carousel height to match. In RTL the pages run right to left and the mask follows.
 */
@Composable
fun ParallaxAlbumPager(
    state: PagerState,
    carouselStyle: String,
    carouselWidth: Dp,
    modifier: Modifier = Modifier,
    itemSpacing: Dp = 0.dp,
    itemCornerRadius: Dp = 16.dp,
    itemKey: ((page: Int) -> Any)? = null,
    content: @Composable (page: Int) -> Unit,
) {
    val layout = parallaxPageLayout(carouselStyle, carouselWidth)
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val shape = remember(itemCornerRadius) { RoundedCornerShape(itemCornerRadius) }

    HorizontalPager(
        state = state,
        modifier = modifier.semantics { role = Role.Carousel },
        contentPadding = PaddingValues(horizontal = layout.sidePadding),
        pageSize = layout.pageWidth?.let { PageSize.Fixed(it) } ?: PageSize.Fill,
        pageSpacing = itemSpacing,
        beyondViewportPageCount = 1,
        flingBehavior = PagerDefaults.flingBehavior(
            state = state,
            pagerSnapDistance = PagerSnapDistance.atMost(1)
        ),
        key = itemKey,
    ) { page ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pagerParallax(page = page, state = state, isRtl = isRtl, shape = shape)
        ) {
            content(page)
        }
    }
}

/** Page width and the padding on each side; a null [pageWidth] means pages fill the carousel. */
internal data class ParallaxPageLayout(val pageWidth: Dp?, val sidePadding: Dp)

/**
 * [CarouselStyle.NO_PEEK] pages fill the carousel, [CarouselStyle.ONE_PEEK] pages take 80% and
 * leave the next one peeking at the end, and [CarouselStyle.TWO_PEEK] centres a 60% page between
 * both neighbours.
 */
internal fun parallaxPageLayout(carouselStyle: String, carouselWidth: Dp): ParallaxPageLayout =
    when (carouselStyle) {
        CarouselStyle.NO_PEEK -> ParallaxPageLayout(pageWidth = null, sidePadding = 0.dp)
        CarouselStyle.TWO_PEEK -> ParallaxPageLayout(
            pageWidth = carouselWidth * 0.6f,
            sidePadding = carouselWidth * 0.2f
        )
        else -> ParallaxPageLayout(pageWidth = carouselWidth * 0.8f, sidePadding = 0.dp)
    }

/**
 * Clips the page to its visible part and slides its content slower than the page. Material's own
 * effect can't be used: it computes the mask itself, and that mask runs past the visible edge (see
 * [parallaxItemInfo]). The scroll position is only read in the layer blocks, so scrolling does not
 * recompose the page.
 */
private fun Modifier.pagerParallax(page: Int, state: PagerState, isRtl: Boolean, shape: Shape): Modifier =
    graphicsLayer {
        val info = state.parallaxItemInfo(page, isRtl)
        clip = true
        this.shape = if (info.maskEnd > info.maskStart) {
            MaskedShape(shape, info.maskStart, info.maskEnd)
        } else {
            shape
        }
    }.graphicsLayer { translationX = state.parallaxItemInfo(page, isRtl).parallax }

private fun PagerState.parallaxItemInfo(index: Int, isRtl: Boolean): ParallaxItemInfo {
    val info = layoutInfo
    val page = info.visiblePagesInfo.fastFirstOrNull { it.index == index } ?: return UnmaskedItemInfo
    return parallaxItemInfo(
        pageOffset = page.offset.toFloat(),
        pageSize = info.pageSize.toFloat(),
        crossAxisSize = info.viewportSize.height.toFloat(),
        viewportStart = info.viewportStartOffset.toFloat(),
        viewportEnd = info.viewportEndOffset.toFloat(),
        isRtl = isRtl,
    )
}

/** [base] drawn only between [start] and [end], in pixels from the left edge. */
private data class MaskedShape(val base: Shape, val start: Float, val end: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val mask = Rect(start, 0f, end, size.height)
        return when (val outline = base.createOutline(mask.size, layoutDirection, density)) {
            is Outline.Rectangle -> Outline.Rectangle(outline.rect.translate(mask.topLeft))
            is Outline.Rounded -> Outline.Rounded(outline.roundRect.translate(mask.topLeft))
            is Outline.Generic -> Outline.Generic(Path().apply { addPath(outline.path, mask.topLeft) })
        }
    }
}

/** The visible part of a page in pixels from its left edge, and how far its content shifts. */
internal data class ParallaxItemInfo(val maskStart: Float, val maskEnd: Float, val parallax: Float)

/**
 * Mask and parallax for a page at [pageOffset] from the start edge, the way lazy layouts measure
 * it. The parallax distance follows Material's lazy-list state. The mask differs: Material leaves
 * its rounded edge just past the viewport, which suits an edge-to-edge row, but the player's
 * carousel is inset, so the mask edge tracks the visible edge and pages keep their rounded corners
 * as they slide out.
 *
 * Offsets count from the start edge, but the mask and parallax are drawn left to right, so in RTL
 * the result is mirrored onto the page's physical sides.
 */
internal fun parallaxItemInfo(
    pageOffset: Float,
    pageSize: Float,
    crossAxisSize: Float,
    viewportStart: Float,
    viewportEnd: Float,
    isRtl: Boolean,
): ParallaxItemInfo {
    if (pageSize == 0f) return UnmaskedItemInfo
    val parallaxDistance = pageSize * maskIntensity(pageSize, crossAxisSize)

    // Start-relative: how much of the page is past the start or end edge.
    val hiddenAtStart = (viewportStart - pageOffset).coerceIn(0f, pageSize)
    val hiddenAtEnd = (pageOffset + pageSize - viewportEnd).coerceIn(0f, pageSize)
    val maskStart: Float
    val maskEnd: Float
    val parallax: Float
    when {
        hiddenAtStart > 0f -> {
            val progress = hiddenAtStart / pageSize
            maskStart = hiddenAtStart
            maskEnd = pageSize
            parallax = lerp(0f, parallaxDistance, progress)
        }
        hiddenAtEnd > 0f -> {
            val progress = hiddenAtEnd / pageSize
            maskStart = 0f
            maskEnd = pageSize - hiddenAtEnd
            parallax = -lerp(0f, parallaxDistance, progress)
        }
        else -> {
            maskStart = 0f
            maskEnd = pageSize
            parallax = 0f
        }
    }

    return if (isRtl) {
        ParallaxItemInfo(
            maskStart = pageSize - maskEnd,
            maskEnd = pageSize - maskStart,
            parallax = -parallax,
        )
    } else {
        ParallaxItemInfo(
            maskStart = maskStart,
            maskEnd = maskEnd,
            parallax = parallax,
        )
    }
}

/** Used when a page has no layout info yet: an empty mask tells the effect to leave the page unclipped. */
internal val UnmaskedItemInfo = ParallaxItemInfo(
    maskStart = 0f,
    maskEnd = 0f,
    parallax = 0f,
)

/** Wider pages are masked and shifted further: from 1/4 of the page when tall to 1/2 when 16:9. */
private fun maskIntensity(mainAxisSize: Float, crossAxisSize: Float): Float {
    if (crossAxisSize == 0f) return 1 / 4f
    val aspectRatio = mainAxisSize / crossAxisSize
    return when {
        aspectRatio >= 16 / 9f -> 1 / 2f
        aspectRatio > 1f -> lerp(1 / 3f, 1 / 2f, (aspectRatio - 1f) / (16 / 9f - 1f))
        aspectRatio > 9 / 16f -> lerp(1 / 4f, 1 / 3f, (aspectRatio - 9 / 16f) / (1f - 9 / 16f))
        else -> 1 / 4f
    }
}
