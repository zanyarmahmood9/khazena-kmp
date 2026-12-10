package com.khazena.khazena.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

// A row of five stars, [rating] of them filled; read out as one label.
@Composable
fun KhazenaStars(rating: Int, description: String, modifier: Modifier = Modifier, size: Dp = 12.dp) {
    val colors = KhazenaTheme.colors
    Row(modifier.clearAndSetSemantics { contentDescription = description }, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) { index ->
            Icon(
                painterResource(KhazenaIcons.StarSmall),
                null,
                Modifier.size(size),
                tint = if (index < rating) colors.iconStar else colors.borderDefault,
            )
        }
    }
}

// Figma "Review card": initials avatar, name, verified-visit line, stars, the review and what the visit saved.
// Reviews only come from verified (scanned) visits, so the verified line is always shown.
@Composable
fun KhazenaReviewCard(
    initials: String,
    avatarColor: Color,
    name: String,
    verifiedLine: String,
    rating: Int,
    ratingDescription: String,
    text: String,
    savedLabel: String,
    modifier: Modifier = Modifier,
) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(avatarColor, CircleShape), contentAlignment = Alignment.Center) {
                Text(initials, style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(name, style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(KhazenaIcons.CheckLine), null, Modifier.size(11.dp), tint = colors.statusLive)
                    Text(verifiedLine, style = type.bodyS.copy(fontSize = 11.sp), color = colors.textSecondary, maxLines = 1)
                }
            }
            KhazenaStars(rating, ratingDescription)
        }
        if (text.isNotBlank()) Text(text, style = type.bodyS.copy(lineHeight = 19.sp), color = colors.textPrimary)
        Row(Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(1f))
            Text(
                savedLabel,
                style = type.monoTagS.copy(letterSpacing = 0.sp),
                color = colors.textPrimary,
                maxLines = 1,
                modifier = Modifier.clip(KhazenaRadius.pill).background(colors.tagDiscount).padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

// Figma "Graphic · Review locked" (07a), "Visit confirmed" (07b) and "Success art" (07e): a tilted review card with a round badge over its corner.
// Laid out on the 176×112 frame; [scale] grows the whole scene (07e is 1.2×).
@Composable
fun KhazenaReviewArt(
    cardColor: Color,
    starColor: Color,
    barColor: Color,
    badgeColor: Color,
    badgeIcon: DrawableResource,
    badgeIconTint: Color,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    cardAngle: Float = 7f,
    accent: Color = KhazenaTheme.colors.blockSun,
) {
    val colors = KhazenaTheme.colors
    fun d(value: Number) = (value.toFloat() * scale).dp
    Box(modifier.size(d(176), d(112))) {
        Accent(colors.blockEmber, d(18), d(7), d(2), d(6))
        Accent(accent, d(14), d(7), d(150), d(10))
        Accent(colors.blockInk, d(12), d(7), d(6), d(92))
        Box(
            Modifier
                .offset(d(12.8), d(22.9))
                .size(d(118), d(78))
                .rotate(cardAngle)
                .background(cardColor, RoundedCornerShape(d(18))),
        ) {
            repeat(5) { index ->
                Icon(painterResource(KhazenaIcons.StarFill), null, Modifier.offset(d(14 + index * 18), d(14)).size(d(15)), tint = starColor)
            }
            Box(Modifier.offset(d(14), d(40)).size(d(86), d(7)).background(barColor, KhazenaRadius.pill))
            Box(Modifier.offset(d(14), d(54)).size(d(60), d(7)).background(barColor, KhazenaRadius.pill))
        }
        Box(
            Modifier
                .offset(d(108), d(50))
                .size(d(58))
                .background(badgeColor, CircleShape)
                .border(d(4), colors.surfaceBackground, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(badgeIcon), null, Modifier.size(d(28)), tint = badgeIconTint)
        }
    }
}

@Composable
private fun Accent(color: Color, width: Dp, height: Dp, x: Dp, y: Dp) =
    Box(Modifier.offset(x, y).size(width, height).background(color, KhazenaRadius.pill))

@Preview(name = "Review art", widthDp = 390)
@Composable
private fun ReviewArtPreview() = PreviewSurface {
    val colors = KhazenaTheme.colors
    KhazenaReviewArt(colors.blockViolet, colors.surfaceBackground.copy(alpha = 0.6f), colors.surfaceBackground.copy(alpha = 0.35f), colors.blockInk, KhazenaIcons.Lock, colors.blockSun)
    KhazenaReviewArt(colors.blockViolet, colors.blockSun, colors.surfaceCard, colors.blockSun, KhazenaIcons.Check, colors.textPrimary, scale = 1.2f)
}

@Preview(name = "Review card", widthDp = 390)
@Composable
private fun ReviewCardPreview() = PreviewSurface {
    KhazenaReviewCard(
        initials = "RA",
        avatarColor = KhazenaTheme.colors.blockViolet,
        name = "Roam A.",
        verifiedLine = "Verified visit · 2 days ago",
        rating = 5,
        ratingDescription = "5 out of 5",
        text = "Best chicken kebab in Slemani. The 30% was applied the second the cashier scanned my code — no questions asked.",
        savedLabel = "Saved 7,200 IQD",
    )
}

@Preview(name = "Stars", widthDp = 390)
@Composable
private fun StarsPreview() = PreviewSurface { KhazenaStars(4, "4 out of 5", size = 13.dp) }
