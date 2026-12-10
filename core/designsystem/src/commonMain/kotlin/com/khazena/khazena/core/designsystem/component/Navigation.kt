package com.khazena.khazena.core.designsystem.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.designsystem.textClickable
import org.jetbrains.compose.resources.DrawableResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import org.jetbrains.compose.resources.painterResource

@Composable
fun KhazenaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    linkLabel: String? = null,
    onLinkClick: () -> Unit = {},
) {
    val colors = KhazenaTheme.colors
    Row(
        modifier.fillMaxWidth().height(30.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = KhazenaTheme.typography.headingH3, color = colors.textPrimary, maxLines = 1)
        if (linkLabel != null) {
            Text(
                linkLabel,
                style = KhazenaTheme.typography.labelMSemiBold.copy(textDecoration = TextDecoration.Underline),
                color = colors.textPrimary,
                modifier = Modifier.textClickable(onClick = onLinkClick),
            )
        }
    }
}

// iOS-style navigation bar: back button, centred title, optional trailing action. It stays pinned while the
// page scrolls; the hairline (and, when asked, the title) fades in once content has moved underneath.
@Composable
fun KhazenaTopBar(
    title: String,
    backLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    scrolled: Boolean = false,
    titleVisible: Boolean = true,
    backStyle: IconButtonStyle = IconButtonStyle.Outlined,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = KhazenaTheme.colors
    val dividerAlpha by animateFloatAsState(if (scrolled) 1f else 0f, tween(KhazenaMotion.SHORT), label = "top-bar-divider")
    val titleAlpha by animateFloatAsState(if (titleVisible) 1f else 0f, tween(KhazenaMotion.MEDIUM), label = "top-bar-title")
    Box(
        modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(colors.borderDefault.copy(alpha = dividerAlpha), Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        KhazenaIconButton(KhazenaIcons.ArrowLeftRegular, backLabel, onBack, Modifier.align(Alignment.CenterStart), style = backStyle)
        Text(
            title,
            style = KhazenaTheme.typography.headingH4.copy(fontSize = 20.sp),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(horizontal = 56.dp)
                .graphicsLayer { alpha = titleAlpha }
                .semantics { heading() },
        )
        if (action != null) Box(Modifier.align(Alignment.CenterEnd)) { action() }
    }
}

@Immutable
data class TabBarItem(val label: String, val icon: DrawableResource, val selectedIcon: DrawableResource)

@Composable
fun KhazenaTabBar(
    items: List<TabBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    actionIcon: DrawableResource,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionEnabled: Boolean = true,
    iconsEnter: Boolean = false,
) {
    val colors = KhazenaTheme.colors
    val actionBackground by animateColorAsState(if (actionEnabled) colors.actionPrimary else colors.borderDefault, label = "tab-action")
    val paper = colors.surfaceBackground
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val indicatorStart = remember { Animatable(selectedIndex.toFloat()) }
    val indicatorEnd = remember { Animatable(selectedIndex + 1f) }
    LaunchedEffect(selectedIndex) {
        val target = selectedIndex.toFloat()
        val forward = target > indicatorStart.value
        // iOS-style glide: the leading edge springs ahead and the trailing edge catches up, so the pill stretches in flight.
        launch { indicatorStart.animateTo(target, spring(0.8f, if (forward) IndicatorTrail else IndicatorLead)) }
        launch { indicatorEnd.animateTo(target + 1f, spring(0.8f, if (forward) IndicatorLead else IndicatorTrail)) }
    }
    Row(
        modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to paper.copy(alpha = 0f),
                    0.7f to paper.copy(alpha = 0.85f),
                    1f to paper.copy(alpha = 0.95f),
                ),
            )
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .height(62.dp)
                .dropShadow(KhazenaRadius.pill, Shadow(radius = 30.dp, offset = DpOffset(0.dp, 10.dp), color = TabBarShadow))
                .clip(KhazenaRadius.pill)
                .background(colors.surfaceCard)
                .innerShadow(KhazenaRadius.pill, Shadow(radius = 2.dp, offset = DpOffset(0.dp, (-1).dp), color = TabBarBevel))
                .innerShadow(KhazenaRadius.pill, Shadow(radius = 1.dp, offset = DpOffset(0.dp, 1.5.dp), color = Color.White.copy(alpha = 0.9f)))
                .border(1.dp, Color.White.copy(alpha = 0.85f), KhazenaRadius.pill)
                .padding(horizontal = 6.dp, vertical = 7.dp)
                .drawBehind {
                    val slot = size.width / items.size
                    val from = if (rtl) items.size - indicatorEnd.value else indicatorStart.value
                    val to = if (rtl) items.size - indicatorStart.value else indicatorEnd.value
                    drawRoundRect(
                        colors.blockSun,
                        topLeft = Offset(from * slot, 0f),
                        size = Size((to - from) * slot, size.height),
                        cornerRadius = CornerRadius(size.height / 2),
                    )
                }
                .selectableGroup(),
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(KhazenaRadius.pill)
                        .selectable(selected = selected, interactionSource = null, indication = null, role = Role.Tab, onClick = rememberHapticClick(haptic = !selected) { onSelect(index) }),
                    contentAlignment = Alignment.Center,
                ) {
                    // Switching sides: the new set of icons rises softly into place, one after another.
                    val enter = remember { Animatable(if (iconsEnter && !selected) 0f else 1f) }
                    LaunchedEffect(Unit) {
                        if (enter.value < 1f) {
                            delay((IconsEnterDelay + index * KhazenaMotion.STAGGER).milliseconds)
                            enter.animateTo(1f, tween(KhazenaMotion.LONG, easing = KhazenaMotion.EmphasizedDecelerate))
                        }
                    }
                    val progress = remember { Animatable(0f) }
                    var wasSelected by remember { mutableStateOf(selected) }
                    LaunchedEffect(selected) {
                        // Plays only when this tab becomes selected, not on re-tap or when the bar first shows.
                        val justSelected = selected && !wasSelected
                        wasSelected = selected
                        if (justSelected) {
                            progress.snapTo(0f)
                            progress.animateTo(1f, tabMotionSpec(item.selectedIcon))
                        }
                    }
                    Crossfade(selected, animationSpec = tween(KhazenaMotion.SHORT), label = "tab-icon") { on ->
                        Icon(
                            if (on) rememberAnimatedTabPainter(item.selectedIcon) { progress.value } ?: painterResource(item.selectedIcon)
                            else painterResource(item.icon),
                            item.label,
                            Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    alpha = enter.value
                                    scaleX = 0.7f + 0.3f * enter.value
                                    scaleY = scaleX
                                    translationY = (1f - enter.value) * 8.dp.toPx()
                                },
                            tint = Color.Unspecified,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .size(62.dp)
                .clip(KhazenaRadius.pill)
                .background(actionBackground)
                .clickable(enabled = actionEnabled, role = Role.Button, onClick = onAction),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(actionIcon),
                actionLabel,
                Modifier.size(24.dp),
                tint = if (actionEnabled) Color.Unspecified else colors.textSecondary,
            )
        }
    }
}

private const val IconsEnterDelay = 120
private const val IndicatorLead = 700f
private const val IndicatorTrail = 280f
private val TabBarShadow = Color(0x240D0D1A)
private val TabBarBevel = Color(0x0F0D0D1A)

@Preview(name = "Section header", widthDp = 390)
@Composable
private fun SectionHeaderPreview() = PreviewSurface {
    KhazenaSectionHeader("Highest discounts.", linkLabel = "See all")
    KhazenaSectionHeader("Near you.")
}

@Preview(name = "Tab bar", widthDp = 390)
@Composable
private fun TabBarPreview() = PreviewSurface {
    Box(Modifier.fillMaxWidth().height(120.dp)) {
        KhazenaTabBar(
            items = listOf(
                TabBarItem("Home", KhazenaIcons.TabHome, KhazenaIcons.TabHomeOn),
                TabBarItem("Search", KhazenaIcons.TabSearch, KhazenaIcons.TabSearchOn),
                TabBarItem("Wallet", KhazenaIcons.TabWallet, KhazenaIcons.TabWalletOn),
                TabBarItem("Profile", KhazenaIcons.TabProfile, KhazenaIcons.TabProfileOn),
            ),
            selectedIndex = 0,
            onSelect = {},
            actionIcon = KhazenaIcons.TabScan,
            actionLabel = "Scan",
            onAction = {},
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
@Preview(name = "Navigation · RTL", widthDp = 390)
@Composable
private fun NavigationRtlPreview() = RtlPreviewSurface {
    KhazenaSectionHeader("زۆرترین داشکان.", linkLabel = "هەمووی ببینە")
    Box(Modifier.fillMaxWidth().height(120.dp)) {
        KhazenaTabBar(
            items = listOf(
                TabBarItem("سەرەکی", KhazenaIcons.TabHome, KhazenaIcons.TabHomeOn),
                TabBarItem("گەڕان", KhazenaIcons.TabSearch, KhazenaIcons.TabSearchOn),
                TabBarItem("جزدان", KhazenaIcons.TabWallet, KhazenaIcons.TabWalletOn),
                TabBarItem("پرۆفایل", KhazenaIcons.TabProfile, KhazenaIcons.TabProfileOn),
            ),
            selectedIndex = 0,
            onSelect = {},
            actionIcon = KhazenaIcons.TabScan,
            actionLabel = "سکان",
            onAction = {},
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
