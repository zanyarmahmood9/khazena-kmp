package com.khazena.khazena.feature.business.reports.presentation

import com.khazena.khazena.core.designsystem.rememberHapticClick
import khazena.feature.business.reports.presentation.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.pluralStringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.key
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Shape
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import kotlin.math.ceil
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.rememberThrottledClick
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.feature.business.reports.domain.ServiceSales
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

// B04 type, from Figma: Bricolage numbers and section titles tracked -3%, DM Mono kickers at 6%.
internal object ReportType {
    val number: TextStyle @Composable get() = KhazenaTheme.typography.headingH1.copy(lineHeight = 1.em, letterSpacing = (-0.03).em)
    val section: TextStyle @Composable get() = number.copy(fontSize = 22.sp)
    val kicker: TextStyle @Composable get() = KhazenaTheme.typography.monoKicker.copy(lineHeight = TextUnit.Unspecified)
    val tiny: TextStyle @Composable get() = kicker.copy(fontSize = 10.sp)
    val body: TextStyle @Composable get() = KhazenaTheme.typography.bodyS.copy(lineHeight = 1.4.em)
    val strong: TextStyle @Composable get() = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified)
    val label: TextStyle @Composable get() = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified)
}

@Composable
internal fun ReportCard(modifier: Modifier = Modifier, padding: Dp = 20.dp, content: @Composable () -> Unit) =
    Box(modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(KhazenaTheme.colors.surfaceCard).padding(padding)) { content() }

/** "Visits by day." with its mono caption, and an optional trailing pill instead (B04a "See all 126"). */
@Composable
internal fun ReportSection(title: String, modifier: Modifier = Modifier, caption: String? = null, trailing: @Composable (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = ReportType.section, color = KhazenaTheme.colors.textPrimary, modifier = Modifier.weight(1f).semantics { heading() })
        if (caption != null) Text(caption.uppercase(), style = ReportType.kicker, color = KhazenaTheme.colors.textSecondary, maxLines = 1)
        trailing?.invoke()
    }
}

/** The white pills of B04a: Export, Custom and See all. */
@Composable
internal fun WhitePill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: DrawableResource? = null,
    trailingIcon: DrawableResource? = null,
    height: Dp = 42.dp,
    start: Dp = 16.dp,
    end: Dp = 16.dp,
    textStyle: TextStyle = ReportType.label,
    selected: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = KhazenaTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val fill by androidx.compose.animation.animateColorAsState(if (selected) colors.blockInk else colors.surfaceCard, tween(KhazenaMotion.MEDIUM), label = "pill")
    val ink by androidx.compose.animation.animateColorAsState(if (selected) colors.textOnDark else colors.textPrimary, tween(KhazenaMotion.MEDIUM), label = "pill-ink")
    val alpha by animateFloatAsState(if (enabled) 1f else 0.45f, tween(KhazenaMotion.MEDIUM), label = "pill-alpha")
    Row(
        modifier
            .pressScale(interaction)
            .height(height)
            .clip(KhazenaRadius.pill)
            .background(fill.copy(alpha = fill.alpha * alpha))
            .clickable(interaction, null, enabled = enabled, role = Role.Button, onClick = rememberThrottledClick(onClick))
            .padding(start = start, end = end),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) Icon(painterResource(leadingIcon), null, Modifier.size(if (height > 42.dp) 16.dp else 18.dp), tint = ink.copy(alpha = alpha))
        Text(text, style = textStyle, color = ink.copy(alpha = alpha), maxLines = 1)
        if (trailingIcon != null) Icon(painterResource(trailingIcon), null, Modifier.size(14.dp), tint = ink.copy(alpha = alpha))
    }
}

/** Mono tag on beige: "+12%", "126 REVIEWS", "UP FROM 4.6 IN OCTOBER". */
@Composable
internal fun MonoPill(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = KhazenaTheme.colors.surfaceTile,
    size: Int = 10,
    color: Color = KhazenaTheme.colors.textPrimary,
) = Text(
    text.uppercase(),
    style = ReportType.kicker.copy(fontSize = size.sp),
    color = color,
    maxLines = 1,
    modifier = modifier.clip(KhazenaRadius.pill).background(background).padding(horizontal = 8.dp, vertical = 3.dp),
)

/**
 * A change with its direction: green with an arrow up when it rose, red with an arrow down when it fell, plain when flat.
 * On the hero's sun pill (Figma) only the arrow takes the colour. [tone] sets the colour apart from the arrow when
 * "better" isn't simply "up" (discounts follow their share of bills). Flips and fades when the period changes.
 */
@Composable
internal fun ChangePill(change: Number, text: String, spoken: String, modifier: Modifier = Modifier, onSun: Boolean = false, tone: Int? = null) {
    val colors = KhazenaTheme.colors
    val sign = change.toDouble().let { if (it > 0) 1 else if (it < 0) -1 else 0 }
    val mood = tone ?: sign
    val ink = when (mood) {
        1 -> colors.statusSuccess
        -1 -> colors.statusDanger
        else -> colors.textPrimary
    }
    val fill by animateColorAsState(
        when {
            onSun -> colors.blockSun
            mood > 0 -> colors.statusSuccessTint
            mood < 0 -> colors.statusDangerTint
            else -> colors.surfaceTile
        },
        tween(KhazenaMotion.MEDIUM),
        label = "change-fill",
    )
    val arrow by animateColorAsState(ink, tween(KhazenaMotion.MEDIUM), label = "change-arrow")
    val textInk by animateColorAsState(if (onSun) colors.textPrimary else ink, tween(KhazenaMotion.MEDIUM), label = "change-text")
    val turn by animateFloatAsState(if (sign >= 0) 180f else 0f, tween(KhazenaMotion.LONG, easing = KhazenaMotion.EmphasizedDecelerate), label = "change-turn")
    Row(
        modifier
            .clip(KhazenaRadius.pill)
            .background(fill)
            .padding(horizontal = if (onSun) 10.dp else 8.dp, vertical = if (onSun) 5.dp else 3.dp)
            .clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (sign != 0) Icon(painterResource(KhazenaIcons.CaretDownBold), null, Modifier.size(if (onSun) 12.dp else 10.dp).rotate(turn), tint = arrow)
        Text(text.uppercase(), style = ReportType.kicker.copy(fontSize = if (onSun) ReportType.kicker.fontSize else 10.sp), color = textInk, maxLines = 1)
    }
}

/** B04a "Hero · visits": the period's visit count on violet, its change, and a rising trend line. */
@Composable
internal fun VisitsHero(
    kicker: String,
    visits: Int,
    changePercent: Int,
    compared: String,
    split: String,
    trend: List<Int>,
    modifier: Modifier = Modifier,
) {
    val colors = KhazenaTheme.colors
    val shown = rememberCountUp(visits.toLong())
    Box(modifier.fillMaxWidth().height(176.dp).clip(RoundedCornerShape(24.dp)).background(colors.blockViolet)) {
        // Figma places these absolutely: kicker at 20, number at 40, change at 108, split at 144.
        Text(kicker.uppercase(), style = ReportType.kicker, color = colors.textOnDark, maxLines = 1, modifier = Modifier.offset(20.dp, 20.dp))
        LoadingSlot(Modifier.offset(20.dp, 40.dp), strength = HERO_SHIMMER) {
            Text(
                com.khazena.khazena.core.presentation.formatGrouped(shown),
                style = ReportType.number.copy(fontSize = 56.sp),
                color = colors.textOnDark,
                maxLines = 1,
            )
        }
        LoadingSlot(Modifier.offset(20.dp, 108.dp), KhazenaRadius.pill, strength = HERO_SHIMMER) {
            ChangePill(changePercent, "${kotlin.math.abs(changePercent)}% $compared", "${formatSignedPercent(changePercent)} $compared", onSun = true)
        }
        LoadingSlot(Modifier.offset(20.dp, 144.dp).padding(end = 40.dp), strength = HERO_SHIMMER) {
            Text(split, style = ReportType.body, color = colors.textOnDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        TrendLine(trend, Modifier.align(Alignment.TopEnd).padding(top = 48.dp, end = 14.dp).size(140.dp, 70.dp))
    }
}

// Up to eight points from the bars, drawn on from the left; the sun dot lands on the latest one.
@Composable
private fun TrendLine(values: List<Int>, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val target = remember(values) { values.trendShape() }
    // Draws on from the left the first time; after that the old shape bends into the new one, the line never vanishes.
    val drawOn = remember { Animatable(0f) }
    LaunchedEffect(Unit) { drawOn.animateTo(1f, tween(KhazenaMotion.LONG * 2, easing = KhazenaMotion.EmphasizedDecelerate)) }
    val morph = remember { Animatable(1f) }
    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    LaunchedEffect(target) {
        if (target == to) return@LaunchedEffect
        from = lerpShape(from, to, morph.value)
        to = target
        morph.snapTo(0f)
        morph.animateTo(1f, tween(KhazenaMotion.LONG + 250, easing = KhazenaMotion.EmphasizedDecelerate))
    }
    val dim by animateFloatAsState(if (LocalReportLoading.current) 0.4f else 1f, tween(KhazenaMotion.MEDIUM), label = "trend-loading")
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.clearAndSetSemantics { }.graphicsLayer { alpha = dim }) {
        val points = lerpShape(from, to, morph.value)
        if (points.size < 2) return@Canvas
        val dot = 6.dp.toPx()
        val width = size.width - dot * 2
        val height = size.height - dot * 2 - 10.dp.toPx()
        fun at(index: Int): Offset {
            val x = dot + width * index / (points.size - 1)
            val y = dot + 10.dp.toPx() + height * (1f - points[index])
            return Offset(if (rtl) size.width - x else x, y)
        }
        val path = Path().apply {
            moveTo(at(0).x, at(0).y)
            for (i in 1 until points.size) lineTo(at(i).x, at(i).y)
        }
        val drawn = if (drawOn.value >= 1f) path else Path().also {
            val measure = PathMeasure().apply { setPath(path, false) }
            measure.getSegment(0f, measure.length * drawOn.value, it, true)
        }
        drawPath(drawn, colors.textOnDark, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (drawOn.value > 0.98f) {
            val end = at(points.lastIndex)
            drawCircle(colors.blockViolet, dot, end)
            drawCircle(colors.blockSun, dot - 3.dp.toPx(), end)
        }
    }
}

private const val TREND_POINTS = 8

// Always eight points scaled 0..1, so any period's shape can bend into any other's.
internal fun List<Int>.trendShape(): List<Float> {
    if (isEmpty()) return List(TREND_POINTS) { 0.5f }
    val sampled = List(TREND_POINTS) { i ->
        val position = i * (size - 1).toFloat() / (TREND_POINTS - 1)
        val low = position.toInt()
        val high = (low + 1).coerceAtMost(lastIndex)
        this[low] + (this[high] - this[low]) * (position - low)
    }
    val (min, max) = sampled.min() to sampled.max()
    return sampled.map { if (max == min) 0.5f else (it - min) / (max - min) }
}

private fun lerpShape(from: List<Float>, to: List<Float>, t: Float) = to.mapIndexed { i, v -> from.getOrElse(i) { v } + (v - from.getOrElse(i) { v }) * t }

/** B04a "KPI": a big number, what it counts, and a small mono tag. */
@Composable
internal fun RowScope.KpiTile(value: String, label: String, tag: String, modifier: Modifier = Modifier, change: Int? = null, changeText: String? = null, changeTone: Int? = null, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier
            .weight(1f)
            .pressScale(interaction)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceCard)
            .clickable(interaction, indication = null, role = Role.Button, onClickLabel = stringResource(Res.string.reports_kpi_details), onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LoadingSlot { Text(value, style = ReportType.number.copy(fontSize = 30.sp), color = colors.textPrimary, maxLines = 1) }
        Text(label, style = ReportType.body, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        LoadingSlot(shape = KhazenaRadius.pill) {
            if (change == null) MonoPill(tag) else ChangePill(change, changeText ?: "${kotlin.math.abs(change)}%", tag, tone = changeTone)
        }
    }
}

/**
 * B04a "Chart · visits by day": ink bars on faint gridlines, the busiest bar in ember with its count above, and the bar
 * still filling (today, this week…) in sun. Bars grow in one after another whenever the numbers change.
 */
@Composable
internal fun VisitsChart(
    values: List<Int>,
    axisLabels: List<String>,
    barLabels: List<String>,
    liveLast: Boolean,
    legend: List<Pair<Color, String>>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val colors = KhazenaTheme.colors
    val max = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    val peak = values.indexOf(values.maxOrNull() ?: 0)
    val labelStep = when {
        values.size <= 7 -> 1
        values.size <= 12 -> 2
        else -> (values.size + 5) / 6
    }
    // Slots widen or narrow with the bar count, so bars slide to their new places and extra ones shrink off the end.
    val count by animateFloatAsState(
        values.size.coerceAtLeast(1).toFloat(),
        tween(KhazenaMotion.LONG + 150, easing = KhazenaMotion.EmphasizedDecelerate),
        label = "bar-count",
    )
    val shimmer by animateFloatAsState(if (LocalReportLoading.current) 1f else 0f, tween(KhazenaMotion.MEDIUM), label = "chart-loading")
    val drawn = maxOf(values.size, ceil(count).toInt())
    // Tapping a bar shows its count and date in the badge; tapping it again (or new data) goes back to the busiest.
    var selected by remember(values) { mutableStateOf<Int?>(null) }
    val badgeAt = selected ?: peak
    // The card reads the summary first; each bar is then its own selectable node, so screen readers can step through them.
    ReportCard(modifier.semantics { contentDescription = description; isTraversalGroup = true }, padding = 0.dp) {
        BoxWithConstraints(Modifier.padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 18.dp)) {
            val slot = maxWidth / count
            val barWidth = minOf(18.dp, slot * 0.7f)
            Column {
                Box(Modifier.fillMaxWidth().height(156.dp).clipToBounds()) {
                    val plot = 150.dp
                    // Gridlines every 50: the baseline a shade darker, as in Figma.
                    repeat(4) { line ->
                        HorizontalDivider(
                            Modifier.offset(y = 156.dp - plot * line / 3).fillMaxWidth(),
                            thickness = 1.dp,
                            color = if (line == 0) colors.borderDefault else colors.surfaceTile,
                        )
                    }
                    for (index in 0 until drawn) key(index) {
                        val value = values.getOrElse(index) { 0 }
                        val leaving = index >= values.size
                        val grow = remember { Animatable(0f) }
                        LaunchedEffect(value, max) {
                            delay((index * 30L).coerceAtMost(KhazenaMotion.MAX_STAGGER.toLong()).milliseconds)
                            grow.animateTo(value.toFloat() / max, tween(KhazenaMotion.LONG + 150, easing = KhazenaMotion.EmphasizedDecelerate))
                        }
                        val fill by animateColorAsState(
                            when {
                                index == peak -> colors.blockEmber
                                liveLast && index == values.lastIndex -> colors.blockSun
                                else -> colors.blockInk
                            },
                            tween(KhazenaMotion.MEDIUM),
                            label = "bar-fill",
                        )
                        val barHeight = (130.dp * grow.value).coerceAtLeast(if (leaving) 0.dp else 3.dp)
                        val focus by animateFloatAsState(if (selected == null || selected == index) 1f else 0.35f, tween(KhazenaMotion.MEDIUM), label = "bar-focus")
                        Box(
                            Modifier
                                .offset(x = slot * index + (slot - barWidth) / 2, y = 156.dp - barHeight)
                                .size(barWidth, barHeight)
                                .graphicsLayer { alpha = focus }
                                .clip(BarShape)
                                .background(fill),
                        ) {
                            if (shimmer > 0f) KhazenaSkeleton(Modifier.matchParentSize().graphicsLayer { alpha = shimmer }, BarShape)
                        }
                        val badge by animateFloatAsState(if (index == badgeAt && !leaving) 1f else 0f, tween(KhazenaMotion.MEDIUM), label = "bar-badge")
                        if (badge > 0f) {
                            val busiest = index == peak
                            MonoPill(
                                "$value · ${barLabels.getOrElse(index) { "" }}",
                                Modifier
                                    .offset(y = 156.dp - barHeight - 26.dp)
                                    .centredAt(slot * index + slot / 2)
                                    .clearAndSetSemantics { }
                                    .graphicsLayer {
                                        val grown = if (grow.targetValue > 0f) grow.value / grow.targetValue else 1f
                                        alpha = ((grown - 0.6f) / 0.4f).coerceIn(0f, 1f) * (1f - shimmer) * badge
                                        translationY = (1f - badge) * 6.dp.toPx()
                                    },
                                background = if (busiest) colors.blockEmber else colors.blockInk,
                                color = if (busiest) colors.textPrimary else colors.textOnDark,
                            )
                        }
                        if (!leaving) {
                            val spoken = pluralStringResource(Res.plurals.reports_bar_visits, value, barLabels.getOrElse(index) { "" }, value)
                            val showLabel = stringResource(Res.string.reports_bar_show)
                            Box(
                                Modifier
                                    .offset(x = slot * index)
                                    .size(slot, 156.dp)
                                    .clickable(interactionSource = null, indication = null, onClickLabel = showLabel, onClick = rememberHapticClick {
                                        selected = if (selected == index) null else index
                                    })
                                    .clearAndSetSemantics {
                                        contentDescription = spoken
                                        this.selected = selected == index
                                        onClick(showLabel) { selected = if (selected == index) null else index; true }
                                    },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().graphicsLayer { alpha = 1f - shimmer * 0.6f }.clearAndSetSemantics { }) {
                    values.indices.forEach { index ->
                        if (index % labelStep == 0 || index == values.lastIndex) key(index) {
                            Text(
                                axisLabels.getOrElse(index) { "" },
                                style = ReportType.tiny,
                                color = colors.textSecondary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.centredAt(slot * index + slot / 2),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    legend.forEach { (dot, label) ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).background(dot, CircleShape))
                            Text(label, style = ReportType.body.copy(fontSize = 11.sp), color = colors.textSecondary, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

// Cream blocks glare on violet; a faint wash reads as loading without the flash.
private const val HERO_SHIMMER = 0.22f

private val BarShape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp)

/** While a new period loads, the figures switch to shimmering blocks of the same size and fade back with the new data. */
internal val LocalReportLoading = compositionLocalOf { false }

@Composable
internal fun LoadingSlot(
    modifier: Modifier = Modifier,
    shape: Shape = KhazenaRadius.xs,
    strength: Float = 1f,
    content: @Composable () -> Unit,
) {
    val shimmer by animateFloatAsState(if (LocalReportLoading.current) 1f else 0f, tween(KhazenaMotion.MEDIUM), label = "slot-loading")
    Box(modifier) {
        Box(Modifier.graphicsLayer { alpha = 1f - shimmer }) { content() }
        if (shimmer > 0f) KhazenaSkeleton(Modifier.matchParentSize().padding(vertical = 2.dp).graphicsLayer { alpha = shimmer * strength }, shape)
    }
}

// Centres the badge over x = [center], kept inside the card at either end.
private fun Modifier.centredAt(center: Dp) = layout { measurable, constraints ->
    val badge = measurable.measure(constraints.copy(minWidth = 0))
    val x = (center.roundToPx() - badge.width / 2).coerceIn(0, (constraints.maxWidth - badge.width).coerceAtLeast(0))
    layout(constraints.maxWidth, badge.height) { badge.placeRelative(x, 0) }
}

/** B04a "Top services": rank, photo, name, sold count and a bar against the best seller (ember for #1). */
@Composable
internal fun TopServicesCard(
    services: List<ServiceSales>,
    soldLabel: @Composable (Int) -> String,
    onServiceClick: (ServiceSales) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhazenaTheme.colors
    val best = (services.maxOfOrNull { it.sold } ?: 0).coerceAtLeast(1)
    ReportCard(modifier, padding = 0.dp) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            services.forEachIndexed { index, service ->
                val first = index == 0
                val interaction = remember { MutableInteractionSource() }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .pressScale(interaction, pressedScale = 0.98f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(interaction, indication = null, role = Role.Button, onClickLabel = stringResource(Res.string.reports_kpi_details)) { onServiceClick(service) }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${index + 1}",
                        style = ReportType.number.copy(fontSize = 18.sp),
                        color = if (first) colors.blockEmber else colors.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(12.dp),
                    )
                    ServicePhoto(service, 40.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                service.name.localized(),
                                style = KhazenaTheme.typography.labelMSemiBold.copy(lineHeight = TextUnit.Unspecified),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(soldLabel(service.sold).uppercase(), style = ReportType.kicker, color = colors.textSecondary, maxLines = 1)
                        }
                        ShareBar(service.sold.toFloat() / best, if (first) colors.blockEmber else colors.blockInk, 6.dp, index)
                    }
                }
            }
        }
    }
}

/** The service's photo, or a fork and knife on a tile when it has none. */
@Composable
internal fun ServicePhoto(service: ServiceSales, size: Dp, modifier: Modifier = Modifier) {
    val photo = service.photoKey?.let(::demoPhoto)
    Box(modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(KhazenaTheme.colors.surfaceTile), contentAlignment = Alignment.Center) {
        if (photo != null) {
            Image(painterResource(photo), null, Modifier.size(size), contentScale = ContentScale.Crop)
        } else {
            Icon(painterResource(KhazenaIcons.ForkKnifeBold), null, Modifier.size(size * 0.45f), tint = KhazenaTheme.colors.textSecondary)
        }
    }
}

/** A rounded track with a fill that grows to [fraction] whenever it changes. */
@Composable
internal fun ShareBar(fraction: Float, fill: Color, height: Dp, index: Int = 0, modifier: Modifier = Modifier) {
    val grow = remember { Animatable(0f) }
    LaunchedEffect(fraction) {
        delay((index * KhazenaMotion.STAGGER).milliseconds)
        grow.animateTo(fraction.coerceIn(0f, 1f), tween(KhazenaMotion.LONG + 150, easing = KhazenaMotion.EmphasizedDecelerate))
    }
    Box(modifier.fillMaxWidth().height(height).clip(KhazenaRadius.pill).background(KhazenaTheme.colors.surfaceTile)) {
        Box(Modifier.fillMaxWidth(grow.value).height(height).clip(KhazenaRadius.pill).background(fill))
    }
}

/** Five stars filled to [rating], the last one partly (B04a "Star · 0.8"). */
@Composable
internal fun PartialStars(rating: Double, description: String, size: Dp, modifier: Modifier = Modifier, gap: Dp = 3.dp) {
    val colors = KhazenaTheme.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(modifier.clearAndSetSemantics { contentDescription = description }, horizontalArrangement = Arrangement.spacedBy(gap)) {
        repeat(5) { index ->
            val filled = (rating - index).coerceIn(0.0, 1.0).toFloat()
            Box(Modifier.size(size)) {
                Icon(painterResource(KhazenaIcons.StarFill), null, Modifier.size(size), tint = colors.borderDefault)
                Icon(
                    painterResource(KhazenaIcons.StarFill),
                    null,
                    Modifier.size(size).drawWithContent {
                        val w = this.size.width * filled
                        clipRect(left = if (rtl) this.size.width - w else 0f, right = if (rtl) this.size.width else w) { this@drawWithContent.drawContent() }
                    },
                    tint = colors.iconStar,
                )
            }
        }
    }
}

/** B04a "Came back · 62%": an ember arc on a beige ring that sweeps round when it appears. */
@Composable
internal fun CameBackRing(percent: Int, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(percent) { sweep.animateTo(percent / 100f, tween(KhazenaMotion.LONG * 2, easing = KhazenaMotion.EmphasizedDecelerate)) }
    Canvas(modifier.size(52.dp)) {
        val stroke = 9.dp.toPx()
        val inset = stroke / 2
        val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
        drawArc(colors.surfaceTile, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
        drawArc(colors.blockEmber, -90f, 360f * sweep.value, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
    }
}

@Composable
internal fun Divider(modifier: Modifier = Modifier) = HorizontalDivider(modifier, thickness = 1.dp, color = KhazenaTheme.colors.surfaceTile)
