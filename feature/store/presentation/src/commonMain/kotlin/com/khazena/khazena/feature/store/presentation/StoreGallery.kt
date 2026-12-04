package com.khazena.khazena.feature.store.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.animateScrollToCenter
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import khazena.core.presentation.generated.resources.close
import khazena.feature.store.presentation.generated.resources.Res
import khazena.feature.store.presentation.generated.resources.store_photos
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import khazena.core.presentation.generated.resources.Res as CoreRes

// "3/8 PHOTOS": only the current number rolls, up going forward and down going back. The label is laid out whole
// (so Arabic and Sorani keep their right-to-left order) with the number transparent, and the rolling digits sit on top.
@Composable
internal fun PhotoCounter(page: Int, count: Int, modifier: Modifier = Modifier) {
    val style = KhazenaTheme.typography.monoTagS
    val template = stringResource(Res.string.store_photos, NumberSlot, count).uppercase()
    val start = template.indexOf(NumberSlot)
    val number = "${page + 1}"
    val label = buildAnnotatedString {
        append(template.substring(0, start))
        withStyle(SpanStyle(color = Color.Transparent)) { append(number) }
        append(template.substring(start + NumberSlot.length))
    }
    // Where the number sits in the laid-out label; kept between layouts so the rolling digits never leave composition.
    var slot by remember { mutableStateOf<IntOffset?>(null) }
    Box(
        modifier
            .clip(KhazenaRadius.pill)
            .background(KhazenaTheme.colors.blockInk.copy(alpha = 0.85f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(label, style = style, color = Color.White, maxLines = 1, onTextLayout = { result ->
            val boxes = (start until start + number.length).map(result::getBoundingBox)
            slot = IntOffset(boxes.minOf { it.left }.roundToInt(), boxes.minOf { it.top }.roundToInt())
        })
        slot?.let { at ->
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    val up = if (targetState > initialState) 1 else -1
                    val move = tween<IntOffset>(KhazenaMotion.MEDIUM, easing = KhazenaMotion.EmphasizedDecelerate)
                    (slideInVertically(move) { it * up } + fadeIn(tween(KhazenaMotion.MEDIUM))) togetherWith
                        (slideOutVertically(move) { -it * up } + fadeOut(tween(KhazenaMotion.SHORT))) using SizeTransform(clip = false)
                },
                contentAlignment = Alignment.TopStart,
                label = "photo-counter",
                // Text layout positions are measured from the left edge in every language, so place the digits absolutely.
                modifier = Modifier
                    .align(AbsoluteAlignment.TopLeft)
                    .absoluteOffset { at }
                    .clipToBounds()
                    .clearAndSetSemantics {},
            ) { current ->
                Text("${current + 1}", style = style, color = Color.White, maxLines = 1)
            }
        }
    }
}

// Stands in for the number while formatting, so the label's own word order decides where the number goes.
private const val NumberSlot = "\uE000"

// The store cover: swipe either way through the photos; the photo drifts at a slower pace than the page for depth.
@Composable
internal fun CoverPager(photoKeys: List<String>, state: PagerState, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    HorizontalPager(state, modifier, key = { photoKeys[it] }) { page ->
        Image(
            painterResource(storeImage(photoKeys[page])),
            null,
            Modifier
                .fillMaxSize()
                .clipToBounds()
                .graphicsLayer { translationX = -state.getOffsetDistanceInPages(page) * size.width * CoverParallax * sign }
                .clickable(interactionSource = null, indication = null, role = Role.Image, onClick = onOpen),
            contentScale = ContentScale.Crop,
        )
    }
}

private const val CoverParallax = 0.35f

@Composable
internal fun PhotoGallery(photoKeys: List<String>, startPage: Int, onPage: (Int) -> Unit, onClose: () -> Unit) {
    val pager = rememberPagerState(initialPage = startPage) { photoKeys.size }
    val thumbs = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var chrome by remember { mutableStateOf(true) }
    val chromeAlpha by animateFloatAsState(if (chrome) 1f else 0f, tween(KhazenaMotion.MEDIUM), label = "gallery-chrome")
    LaunchedEffect(pager.currentPage) {
        onPage(pager.currentPage)
        thumbs.animateScrollToCenter(pager.currentPage)
    }
    Box(Modifier.fillMaxSize().background(KhazenaTheme.colors.blockInk)) {
        HorizontalPager(pager, Modifier.fillMaxSize(), key = { photoKeys[it] }, beyondViewportPageCount = 1) { page ->
            // Neighbours sit slightly smaller and dimmer, so a swipe feels like cards sliding past.
            val distance = min(1f, abs(pager.getOffsetDistanceInPages(page)))
            Image(
                painterResource(storeImage(photoKeys[page])),
                null,
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - 0.08f * distance
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - 0.4f * distance
                    }
                    .clickable(interactionSource = null, indication = null) { chrome = !chrome },
                contentScale = ContentScale.Fit,
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = chromeAlpha }
                .statusBarsPadding()
                .padding(horizontal = KhazenaSpacing.screenMargin, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PhotoCounter(pager.currentPage, photoKeys.size)
            KhazenaIconButton(KhazenaIcons.X, stringResource(CoreRes.string.close), onClose, style = IconButtonStyle.White)
        }
        AnimatedVisibility(
            chrome,
            Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(KhazenaMotion.MEDIUM)) + slideInVertically(tween(KhazenaMotion.MEDIUM)) { it / 2 },
            exit = fadeOut(tween(KhazenaMotion.MEDIUM)) + slideOutVertically(tween(KhazenaMotion.MEDIUM)) { it / 2 },
        ) {
            LazyRow(
                Modifier.navigationBarsPadding().padding(bottom = 12.dp),
                state = thumbs,
                contentPadding = PaddingValues(horizontal = KhazenaSpacing.screenMargin),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(photoKeys, key = { _, key -> key }) { index, key ->
                    val selected = index == pager.currentPage
                    val alpha by animateFloatAsState(if (selected) 1f else 0.5f, tween(KhazenaMotion.MEDIUM), label = "thumb-alpha")
                    val scale by animateFloatAsState(if (selected) 1f else 0.9f, tween(KhazenaMotion.MEDIUM), label = "thumb-scale")
                    Image(
                        painterResource(storeImage(key)),
                        null,
                        Modifier
                            .size(56.dp)
                            .graphicsLayer {
                                this.alpha = alpha
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(KhazenaRadius.sm)
                            .border(2.dp, if (selected) Color.White else Color.Transparent, KhazenaRadius.sm)
                            .clickable(remember { MutableInteractionSource() }, null, role = Role.Button) {
                                scope.launch { pager.animateScrollToPage(index) }
                            },
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }
    }
}
