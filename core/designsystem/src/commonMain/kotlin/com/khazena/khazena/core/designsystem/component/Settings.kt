package com.khazena.khazena.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.rememberHapticToggle
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

// Profile settings rows (Figma 05a and B05a): titles Instrument Medium 15, values Medium 13, badges DM Mono 11.
object KhazenaSettingsDefaults {
    val SunTile = Color(0xFFFFF0C2)
    val DangerTile = Color(0xFFFDE8E8)
    val VioletTile = Color(0xFFEDE8FF)
    internal val Chevron = Color(0xFFB5AEA3)
    val TileShape = RoundedCornerShape(12.dp)
}

private val RowTitle @Composable get() = KhazenaTheme.typography.bodyM.copy(fontWeight = FontWeight.Medium, lineHeight = 18.sp)

@Composable
fun KhazenaSettingsGroup(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title.uppercase(),
            style = KhazenaTheme.typography.monoKicker,
            color = KhazenaTheme.colors.textSecondary,
            modifier = Modifier.padding(start = 2.dp).semantics { heading() },
        )
        KhazenaSettingsCard(content = content)
    }
}

@Composable
fun KhazenaSettingsCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(KhazenaRadius.card).background(KhazenaTheme.colors.surfaceCard).padding(6.dp), content = content)
}

@Composable
fun KhazenaSettingsDivider() = HorizontalDivider(thickness = 1.dp, color = KhazenaTheme.colors.borderDefault)

@Composable
fun KhazenaSettingsRow(
    icon: DrawableResource,
    title: String,
    value: String? = null,
    tile: Color? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(KhazenaRadius.sm)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 10.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KhazenaRowIcon(icon, tile ?: KhazenaTheme.colors.surfaceTile, KhazenaTheme.colors.textPrimary)
        Text(title, style = RowTitle, color = KhazenaTheme.colors.textPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (value != null) Text(value, style = KhazenaTheme.typography.labelSMedium, color = KhazenaTheme.colors.textSecondary, maxLines = 1)
        trailing?.invoke()
        Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.size(14.dp), tint = KhazenaSettingsDefaults.Chevron)
    }
}

@Composable
fun KhazenaSessionRow(icon: DrawableResource, title: String, danger: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val tint = if (danger) colors.textDanger else colors.textPrimary
    Row(
        Modifier.fillMaxWidth().height(60.dp).clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KhazenaRowIcon(icon, if (danger) KhazenaSettingsDefaults.DangerTile else colors.surfaceTile, tint)
        Text(title, style = RowTitle.copy(fontWeight = FontWeight.SemiBold), color = tint, modifier = Modifier.weight(1f))
    }
}

@Composable
fun KhazenaSettingsToggleRow(icon: DrawableResource, title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(KhazenaRadius.sm)
            .toggleable(value = checked, role = Role.Switch, onValueChange = rememberHapticToggle(onCheckedChange))
            .padding(start = 10.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KhazenaRowIcon(icon, KhazenaTheme.colors.surfaceTile, KhazenaTheme.colors.textPrimary)
        Text(title, style = RowTitle, color = KhazenaTheme.colors.textPrimary, modifier = Modifier.weight(1f))
        KhazenaToggle(checked, onCheckedChange, Modifier.clearAndSetSemantics {})
    }
}

@Composable
fun KhazenaRowIcon(icon: DrawableResource, container: Color, tint: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(36.dp).clip(KhazenaSettingsDefaults.TileShape).background(container), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), null, Modifier.size(18.dp), tint = tint)
    }
}

/** A small mono pill beside a row's chevron: "Free" on sun, "30% off" on ember, "Verified" on green. */
@Composable
fun KhazenaRowBadge(label: String, container: Color, content: Color = KhazenaTheme.colors.textPrimary) {
    Text(
        label,
        style = KhazenaTheme.typography.monoTag.copy(fontSize = 11.sp, lineHeight = 14.sp),
        color = content,
        maxLines = 1,
        modifier = Modifier.clip(KhazenaRadius.pill).background(container).padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
fun KhazenaOnlineBadge(label: String) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.height(24.dp).clip(KhazenaRadius.pill).background(colors.surfaceTile).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(colors.statusLive, CircleShape))
        Text(label.uppercase(), style = KhazenaTheme.typography.monoKicker, color = colors.textPrimary, maxLines = 1)
    }
}

/** A tinted-icon choice row inside a sheet's settings card, e.g. "Take a photo". */
@Composable
fun KhazenaSheetOption(
    icon: DrawableResource,
    tile: Color,
    tint: Color,
    title: String,
    body: String,
    titleColor: Color = KhazenaTheme.colors.textPrimary,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(68.dp).clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(tile), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(20.dp), tint = tint)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = titleColor)
            Text(body, style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp), color = KhazenaTheme.colors.textSecondary)
        }
    }
}
