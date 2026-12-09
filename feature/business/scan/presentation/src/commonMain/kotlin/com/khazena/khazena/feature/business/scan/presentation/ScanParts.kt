package com.khazena.khazena.feature.business.scan.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.feature.business.scan.domain.ScannedMember
import khazena.feature.business.scan.presentation.generated.resources.Res
import khazena.feature.business.scan.presentation.generated.resources.bill_discount
import khazena.feature.business.scan.presentation.generated.resources.bill_verified
import khazena.feature.business.scan.presentation.generated.resources.time_am
import khazena.feature.business.scan.presentation.generated.resources.time_pm
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun formatClock(instant: Instant): String {
    val time = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val hour = (time.hour % 12).takeIf { it != 0 } ?: 12
    return "$hour:${time.minute.toString().padStart(2, '0')} " + stringResource(if (time.hour < 12) Res.string.time_am else Res.string.time_pm)
}

@Composable
internal fun MemberAvatar(initials: String, size: Dp, background: Color, content: Color, fontSize: TextUnit) = Box(
    Modifier.size(size).clip(CircleShape).background(background),
    contentAlignment = Alignment.Center,
) {
    Text(initials, style = KhazenaTheme.typography.labelAvatarM.copy(fontSize = fontSize, lineHeight = fontSize), color = content)
}

/** B02c/d: the violet card saying who the bill is for and what they get off. */
@Composable
internal fun VerifiedMemberCard(member: ScannedMember, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(colors.blockViolet).padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MemberAvatar(member.initials, 52.dp, colors.surfaceBackground, colors.blockViolet, 18.sp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(Res.string.bill_verified, formatClock(member.verifiedAt)).uppercase(),
                style = type.monoTagS.copy(fontSize = 11.sp),
                color = colors.textOnViolet.copy(alpha = 0.85f),
                maxLines = 1,
            )
            Text(member.name, style = type.labelLBold.copy(fontSize = 18.sp), color = colors.textOnViolet, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(member.plan.localized(), style = type.bodyS.copy(fontSize = 13.sp), color = colors.textOnViolet.copy(alpha = 0.85f), maxLines = 1)
        }
        Text(
            stringResource(Res.string.bill_discount, member.discountPercent).uppercase(),
            style = type.monoTag.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
            color = colors.textPrimary,
            modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockSun).padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}
