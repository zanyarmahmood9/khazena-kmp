package com.khazena.khazena.core.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.rememberThrottledClick
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.compose.resources.painterResource

enum class AccountMode { Personal, Business }

@Composable
fun KhazenaAccountSwitch(
    mode: AccountMode,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhazenaTheme.colors
    val business = mode == AccountMode.Business
    Box(
        modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (business) colors.blockInk else colors.surfaceCard)
            .border(2.dp, colors.blockInk, CircleShape)
            .clickable(role = Role.Switch, onClickLabel = contentDescription, onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.fillMaxSize().background(if (business) colors.actionPrimary else colors.blockViolet, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(if (business) KhazenaIcons.Storefront else KhazenaIcons.User),
                contentDescription,
                Modifier.size(20.dp),
                tint = if (business) colors.actionOnPrimary else colors.textOnViolet,
            )
        }
    }
}

// Figma's account ring: the active side's arc is ink with cream lettering, the other is white with grey.
// Letters sit on the arc band's centre line, 13.5° apart, upright towards the centre.
// Personal shows the member's initials on violet; Business shows the storefront on ember.
// A tap sends the ink arc round the ring clockwise like a snake (head leads, tail catches up),
// letters turn cream as it passes, and the app switches once it has settled.
@Composable
fun KhazenaAccountRing(
    mode: AccountMode,
    initials: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhazenaTheme.colors
    var from by remember(mode) { mutableStateOf(mode) }
    var to by remember(mode) { mutableStateOf(mode) }
    val progress = remember(mode) { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val latestOnClick by rememberUpdatedState(onClick)
    suspend fun slideTo(side: AccountMode) {
        from = to
        to = side
        progress.snapTo(0f)
        progress.animateTo(1f, tween(RingSlideMillis, easing = LinearEasing))
    }
    val flip = rememberThrottledClick(onClick = {
        if (to == mode && !progress.isRunning) {
            scope.launch {
                slideTo(if (mode == AccountMode.Personal) AccountMode.Business else AccountMode.Personal)
                latestOnClick()
                // Still here (the switch was refused, e.g. a sign-in sheet): slide back.
                delay(RingSettleDelay)
                slideTo(mode)
            }
        }
    })
    val textMeasurer = rememberTextMeasurer()
    val letterStyle = KhazenaTheme.typography.monoTagS.copy(fontSize = 8.sp, letterSpacing = 0.sp, lineHeight = 8.sp)
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .pressScale(interaction, pressedScale = 0.92f)
            .size(72.dp)
            .clip(CircleShape)
            .clickable(interaction, LocalIndication.current, role = Role.Switch, onClickLabel = contentDescription, onClick = flip)
            .semantics { this.contentDescription = contentDescription },
    ) {
        Canvas(Modifier.matchParentSize()) {
            val p = progress.value
            val start = arcStart(from)
            val moving = from != to
            val tail = start + if (moving) 180f * SnakeTail.transform(p) else 0f
            val head = start + RingArcSweep + if (moving) 180f * SnakeHead.transform(p) else 0f
            val band = Stroke(RingBand.toPx())
            val arcRadius = RingBandCentre.toPx()
            val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            val arcSize = Size(arcRadius * 2, arcRadius * 2)
            drawArc(colors.surfaceCard, arcStart(AccountMode.Personal), RingArcSweep, false, arcTopLeft, arcSize, style = band)
            drawArc(colors.surfaceCard, arcStart(AccountMode.Business), RingArcSweep, false, arcTopLeft, arcSize, style = band)
            drawArc(colors.blockInk, tail, head - tail, false, arcTopLeft, arcSize, style = band)

            val radius = 29.dp.toPx()
            fun word(text: String, top: Boolean) = text.forEachIndexed { index, char ->
                val degrees = if (top) -47.25f + 13.5f * index else 47.25f - 13.5f * index
                val radians = degrees * PI.toFloat() / 180f
                val anchor = if (top) {
                    Offset(center.x + radius * sin(radians), center.y - radius * cos(radians))
                } else {
                    Offset(center.x - radius * sin(radians), center.y + radius * cos(radians))
                }
                // Same angle convention as drawArc: 0° at 3 o'clock, clockwise.
                val angle = if (top) 270f + degrees else 90f + degrees
                val onInk = ((angle - tail) % 360f + 360f) % 360f <= head - tail
                val glyph = textMeasurer.measure(char.toString(), letterStyle)
                rotate(degrees, pivot = anchor) {
                    drawText(glyph, if (onInk) colors.textOnDark else colors.textSecondary, topLeft = anchor - Offset(glyph.size.width / 2f, glyph.size.height / 2f))
                }
            }
            word(RING_PERSONAL, top = true)
            word(RING_BUSINESS, top = false)
        }
        // The centre swaps at the snake's midpoint, dipping slightly as it does.
        val p = progress.value
        val centreSide = if (from == to || p >= 0.5f) to else from
        val personal = centreSide == AccountMode.Personal
        val dip = if (from == to) 1f else 1f - 0.12f * sin(PI.toFloat() * p)
        Box(
            Modifier
                .align(Alignment.Center)
                .size(38.dp)
                .graphicsLayer { scaleX = dip; scaleY = dip }
                .background(lerp(if (from == AccountMode.Personal) colors.blockViolet else colors.actionPrimary, if (to == AccountMode.Personal) colors.blockViolet else colors.actionPrimary, p), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (personal && initials.isBlank()) {
                Icon(painterResource(KhazenaIcons.User), null, Modifier.size(20.dp), tint = colors.textOnViolet)
            } else if (personal) {
                Text(initials, style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textOnViolet, maxLines = 1)
            } else {
                Icon(painterResource(KhazenaIcons.Storefront), null, Modifier.size(20.dp), tint = colors.actionOnPrimary)
            }
        }
    }
}

// Ring geometry from Figma's arc vectors: a 14dp band centred 28.9dp out, each half 172.2° with a 3.9° seam either side.
private val RingBand = 14.dp
private val RingBandCentre = 28.91.dp
private const val RingSeam = 3.9f
private const val RingArcSweep = 180f - 2 * RingSeam
private fun arcStart(side: AccountMode) = if (side == AccountMode.Personal) 180f + RingSeam else RingSeam

private const val RingSlideMillis = 620
private val SnakeHead = CubicBezierEasing(0.3f, 0f, 0.2f, 1f)
private val SnakeTail = CubicBezierEasing(0.6f, 0f, 0.3f, 1f)
private val RingSettleDelay = 900.milliseconds

// Brand lettering around the ring, the same in every language (the switch itself is announced by contentDescription).
private const val RING_PERSONAL = "PERSONAL"
private const val RING_BUSINESS = "BUSINESS"

@Composable
fun KhazenaHomeHeader(
    mode: AccountMode,
    greeting: String,
    switchLabel: String,
    notificationsLabel: String,
    onSwitchAccount: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            Modifier.fillMaxWidth().height(56.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(painterResource(KhazenaLogo.MarkOnPaper), null, Modifier.size(width = 22.8.dp, height = 25.84.dp))
            KhazenaWordmark(KhazenaTheme.typography.headingH2Tight, KhazenaTheme.colors.textPrimary)
            Spacer(Modifier.weight(1f))
            KhazenaAccountSwitch(mode, switchLabel, onSwitchAccount)
            KhazenaIconButton(KhazenaIcons.Bell, notificationsLabel, onNotificationsClick, style = IconButtonStyle.White)
        }
        Text(
            greeting,
            style = KhazenaTheme.typography.headingH2,
            color = KhazenaTheme.colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
fun KhazenaPlaceholder(title: String, message: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .background(KhazenaTheme.colors.surfaceBackground)
            .statusBarsPadding()
            .padding(horizontal = KhazenaSpacing.screenMargin),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            title,
            style = KhazenaTheme.typography.headingH2,
            color = KhazenaTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(message, style = KhazenaTheme.typography.bodyM, color = KhazenaTheme.colors.textSecondary, textAlign = TextAlign.Center)
    }
}

@Preview(name = "Account ring", widthDp = 200)
@Composable
private fun AccountRingPreview() = PreviewSurface {
    KhazenaAccountRing(AccountMode.Personal, "BK", "Switch to business", {})
    KhazenaAccountRing(AccountMode.Business, "BK", "Switch to personal", {})
}

@Preview(name = "Home header", widthDp = 390)
@Composable
private fun HomeHeaderPreview() = PreviewSurface {
    KhazenaHomeHeader(AccountMode.Personal, "Where to save today?", "Switch to business", "Notifications", {}, {})
    KhazenaHomeHeader(AccountMode.Business, "Ready to scan?", "Switch to personal", "Notifications", {}, {})
}

@Preview(name = "Home header · RTL", widthDp = 390)
@Composable
private fun HomeHeaderRtlPreview() = RtlPreviewSurface {
    KhazenaHomeHeader(AccountMode.Personal, "ئەمڕۆ لە کوێ پارە پاشەکەوت دەکەیت؟", "بگۆڕە بۆ بازرگانی", "ئاگادارکردنەوەکان", {}, {})
}

@Preview(name = "Placeholder", widthDp = 390, heightDp = 400)
@Composable
private fun PlaceholderPreview() = KhazenaTheme { KhazenaPlaceholder("Wallet", "Coming soon.") }
