package com.khazena.khazena.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.khazena.khazena.core.designsystem.KhazenaMotion
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import org.jetbrains.compose.resources.painterResource

// Last count the bell reacted to, shared by both Home headers so showing Home again doesn't re-ring.
private var lastSeenUnread = 0

/** The 56dp bell on both Home headers, with the unread count badge. */
@Composable
fun KhazenaNotificationsButton(unread: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val hasUnread = unread > 0
    val ring = remember { Animatable(0f) }
    val badgeIn = remember { Animatable(if (lastSeenUnread > 0) 1f else 0f) }
    // Rings after the splash and again whenever the count goes up (a new notification arrived).
    LaunchedEffect(unread) {
        val previous = lastSeenUnread
        lastSeenUnread = unread
        // Checked on badgeIn too: a new count can cancel the fade-in midway, and previous is already > 0 by then.
        if (unread > 0 && badgeIn.value < 1f) {
            if (previous == 0) {
                badgeIn.snapTo(0f)
                delay(BellDelay)
            }
            badgeIn.animateTo(1f, tween(KhazenaMotion.MEDIUM, easing = KhazenaMotion.EmphasizedDecelerate))
        }
        if (unread <= previous) return@LaunchedEffect
        // A ring cut short by another arrival carries on from where it is instead of snapping back to rest.
        if (ring.value >= 1f) ring.snapTo(0f)
        ring.animateTo(1f, tween(1300, easing = LinearEasing))
    }
    Box(
        modifier
            .size(56.dp)
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                onClick { onClick(); true }
            },
    ) {
        Box(
            Modifier.matchParentSize().clip(CircleShape).background(colors.surfaceCard).clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(KhazenaIcons.Bell),
                null,
                Modifier
                    .size(28.6.dp)
                    .graphicsLayer {
                        transformOrigin = BellHangPoint
                        rotationZ = bellSwing(ring.value)
                    },
                tint = colors.textPrimary,
            )
        }
        if (hasUnread) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    // Figma: 22dp disc at (38, -4) with a 2.5dp paper ring drawn outside it.
                    .offset(x = 6.5.dp, y = (-6.5).dp)
                    .graphicsLayer {
                        alpha = badgeIn.value
                        scaleX = 0.4f + 0.6f * badgeIn.value
                        scaleY = scaleX
                        // A small nudge in time with the bell, so the count feels attached to it.
                        rotationZ = bellSwing(ring.value) * 0.35f
                    }
                    .background(colors.surfaceBackground, CircleShape)
                    .padding(2.5.dp)
                    .height(22.dp)
                    .widthIn(min = 22.dp)
                    .background(colors.actionPrimary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (unread > 9) "9+" else unread.toString(),
                    modifier = Modifier.padding(horizontal = 5.dp),
                    style = KhazenaTheme.typography.monoTagS.copy(fontSize = 12.sp, letterSpacing = 0.sp, lineHeight = TextUnit.Unspecified),
                    color = colors.textPrimary,
                )
            }
        }
    }
}

private val BellDelay = 450.milliseconds
private val BellHangPoint = TransformOrigin(0.5f, 0.08f)

// Three swings that start softly and die away, in degrees; at rest at both ends so a restart never jumps.
private fun bellSwing(p: Float): Float = (16 * sin(6 * PI * p) * sin(PI * p) * (1 - p)).toFloat()

/** The tappable search field under both Home greetings; it opens the search screen. */
@Composable
fun KhazenaSearchField(hint: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(colors.surfaceCard)
            .border(1.dp, colors.borderDefault, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 17.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(KhazenaIcons.MagnifyingGlass), null, Modifier.size(20.dp), tint = colors.textPrimary)
        Text(
            hint,
            style = KhazenaTheme.typography.bodyM.copy(lineHeight = 19.sp),
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The city kicker with its ember caret under both Home headers; [label] is the spoken "change city" action. */
@Composable
fun KhazenaCityToken(city: String, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Row(
        modifier
            .clip(KhazenaRadius.pill)
            .background(colors.surfaceBackground)
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = label }
            .padding(end = 3.dp, top = 3.dp, bottom = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(city.uppercase(), style = KhazenaTheme.typography.monoKicker.copy(lineHeight = TextUnit.Unspecified), color = colors.textPrimary, maxLines = 1)
        Box(Modifier.size(15.dp).background(colors.actionPrimary, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Image(painterResource(KhazenaIcons.CaretDownSmall), null, Modifier.size(9.dp))
        }
    }
}
