package com.khazena.khazena.core.presentation.city

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.city.CityChoice
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadState
import khazena.core.presentation.generated.resources.Res
import khazena.core.presentation.generated.resources.city_body
import khazena.core.presentation.generated.resources.city_kicker
import khazena.core.presentation.generated.resources.city_places
import khazena.core.presentation.generated.resources.city_title
import khazena.core.presentation.generated.resources.city_use_location
import khazena.core.presentation.generated.resources.close
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

// Figma 07 · Overlay · Sheet · Choose city: Sun pin square on the picked tile, beige on the rest.
private val PinOnPicked = Color(0xFFE3A70C)
private val PinOnIdle = Color(0xFFDDD3C2)

/** Where are you saving? (Figma 07 · Choose city). */
@Composable
fun CitySheet(
    cities: LoadState<List<CityChoice>>,
    onPick: (id: String) -> Unit,
    onUseLocation: () -> Unit,
    onDismiss: () -> Unit,
) {
    KhazenaBottomSheet(onDismiss = onDismiss) {
        val sheet = this
        // One child, so the sheet's own 16dp rhythm doesn't override Figma's spacing.
        Column(Modifier.offset(y = (-3).dp)) {
            CitySheetContent(
                cities = cities,
                onPick = { id -> sheet.hide { onPick(id) } },
                onUseLocation = { sheet.hide(onUseLocation) },
                onClose = { sheet.hide(onDismiss) },
            )
        }
    }
}

@Composable
private fun CitySheetContent(
    cities: LoadState<List<CityChoice>>,
    onPick: (id: String) -> Unit,
    onUseLocation: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f).padding(top = 10.dp, end = 12.dp)) {
            Text(
                stringResource(Res.string.city_kicker).uppercase(),
                style = type.monoKicker.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(Res.string.city_title),
                style = type.headingH2Tight.copy(lineHeight = 31.sp),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(7.dp))
            Text(
                stringResource(Res.string.city_body),
                style = type.bodyM.copy(fontSize = 14.sp, lineHeight = 17.sp),
                color = colors.textSecondary,
                modifier = Modifier.padding(end = 14.dp),
            )
        }
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.surfaceCard)
                .clickable(role = Role.Button, onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.XLine), stringResource(Res.string.close), Modifier.size(18.dp), tint = colors.textPrimary)
        }
    }
    Spacer(Modifier.height(18.dp))
    val list = (cities as? LoadState.Data)?.value
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        (list ?: List(6) { null }).chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { city ->
                    if (city == null) {
                        KhazenaSkeleton(Modifier.weight(1f).height(72.dp), KhazenaRadius.card)
                    } else {
                        CityTile(city, Modifier.weight(1f)) { onPick(city.id) }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    UseLocationButton(onUseLocation)
}

@Composable
private fun CityTile(city: CityChoice, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val background by animateColorAsState(if (city.isSelected) colors.blockEmber else colors.surfaceCard, tween(KhazenaMotion.SHORT), label = "city")
    val square by animateColorAsState(if (city.isSelected) colors.blockSun else colors.surfaceTile, tween(KhazenaMotion.SHORT), label = "city-square")
    val pin by animateColorAsState(if (city.isSelected) PinOnPicked else PinOnIdle, tween(KhazenaMotion.SHORT), label = "city-pin")
    val check by animateFloatAsState(if (city.isSelected) 1f else 0f, tween(KhazenaMotion.SHORT), label = "city-check")
    val tilt = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -14f else 14f
    Box(
        modifier
            .height(72.dp)
            .clip(KhazenaRadius.card)
            .background(background)
            .selectable(selected = city.isSelected, role = Role.RadioButton, onClick = rememberHapticClick(haptic = !city.isSelected, onClick = onClick)),
    ) {
        // A 76dp square turned 14°, centred at (7.66, 56.05) like Figma; mostly clipped away by the tile.
        Box(
            Modifier
                .offset(x = (-30.34).dp, y = 18.05.dp)
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .requiredSize(76.dp)
                .rotate(tilt)
                .background(square, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.MapPinMarker), null, Modifier.size(40.dp), tint = pin)
        }
        Column(Modifier.padding(start = 16.dp, top = 17.dp, end = 48.dp)) {
            Text(
                city.name.localized(),
                style = type.labelLBold.copy(lineHeight = 20.sp),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                pluralStringResource(Res.plurals.city_places, city.placeCount, city.placeCount).uppercase(),
                style = type.monoKicker.copy(fontSize = 10.sp, lineHeight = 13.sp),
                color = if (city.isSelected) colors.textPrimary else colors.textSecondary,
                maxLines = 1,
            )
        }
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .size(28.dp)
                .graphicsLayer {
                    alpha = check
                    scaleX = 0.6f + 0.4f * check
                    scaleY = scaleX
                }
                .background(colors.blockInk, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.CheckLine), null, Modifier.size(14.dp), tint = colors.textOnDark)
        }
    }
}

@Composable
private fun UseLocationButton(onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(KhazenaRadius.pill)
            .background(colors.blockInk)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(KhazenaIcons.Crosshair), null, Modifier.size(18.dp), tint = colors.blockSun)
        Text(
            stringResource(Res.string.city_use_location),
            style = KhazenaTheme.typography.labelMSemiBold.copy(fontSize = 15.sp, lineHeight = 18.sp),
            color = colors.textOnDark,
            maxLines = 1,
        )
    }
}

@Preview(widthDp = 390)
@Composable
private fun CitySheetPreview() = KhazenaTheme {
    Column(Modifier.background(KhazenaTheme.colors.surfaceBackground).padding(20.dp)) {
        CitySheetContent(
            cities = LoadState.Data(
                listOf(
                    CityChoice("sulaymaniyah", LocalizedText("سلێمانی", "Sulaymaniyah", "السليمانية"), 420, true),
                    CityChoice("erbil", LocalizedText("هەولێر", "Erbil", "أربيل"), 380, false),
                    CityChoice("duhok", LocalizedText("دهۆک", "Duhok", "دهوك"), 150, false),
                ),
            ),
            onPick = {},
            onUseLocation = {},
            onClose = {},
        )
    }
}
