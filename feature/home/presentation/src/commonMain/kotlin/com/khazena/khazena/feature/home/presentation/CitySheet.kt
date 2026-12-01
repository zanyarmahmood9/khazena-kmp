package com.khazena.khazena.feature.home.presentation

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.home.domain.CityChoice
import khazena.core.presentation.generated.resources.close
import khazena.feature.home.presentation.generated.resources.Res
import khazena.feature.home.presentation.generated.resources.city_body
import khazena.feature.home.presentation.generated.resources.city_kicker
import khazena.feature.home.presentation.generated.resources.city_places
import khazena.feature.home.presentation.generated.resources.city_title
import khazena.feature.home.presentation.generated.resources.city_use_location
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import khazena.core.presentation.generated.resources.Res as CoreRes

/** Where are you saving? (Figma 07 · Choose city). */
@Composable
internal fun CitySheet(cities: LoadState<List<CityChoice>>, onAction: (HomeAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    KhazenaBottomSheet(onDismiss = { onAction(HomeAction.OnCitySheetDismiss) }) {
        val sheet = this
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(Res.string.city_kicker).uppercase(), style = type.monoKicker, color = colors.textSecondary)
                Text(stringResource(Res.string.city_title), style = type.headingH2Tight, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                Text(stringResource(Res.string.city_body), style = type.bodyM, color = colors.textSecondary)
            }
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceCard)
                    .clickable(role = Role.Button) { sheet.hide { onAction(HomeAction.OnCitySheetDismiss) } },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.X), stringResource(CoreRes.string.close), Modifier.size(16.dp), tint = colors.textPrimary)
            }
        }
        val list = (cities as? LoadState.Data)?.value
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            (list?.map { it } ?: List(6) { null }).chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { city ->
                        if (city == null) {
                            KhazenaSkeleton(Modifier.weight(1f).height(64.dp), KhazenaRadius.card)
                        } else {
                            CityTile(city, Modifier.weight(1f)) { sheet.hide { onAction(HomeAction.OnCityPick(city.id)) } }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        KhazenaButton(
            stringResource(Res.string.city_use_location),
            { sheet.hide { onAction(HomeAction.OnUseLocationClick) } },
            Modifier.fillMaxWidth(),
            variant = ButtonVariant.Dark,
            icon = KhazenaIcons.Crosshair,
        )
    }
}

@Composable
private fun CityTile(city: CityChoice, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val background by animateColorAsState(if (city.isSelected) colors.blockEmber else colors.surfaceCard, tween(KhazenaMotion.SHORT), label = "city")
    val content = if (city.isSelected) colors.textOnDark else colors.textPrimary
    Box(
        modifier
            .height(64.dp)
            .clip(KhazenaRadius.card)
            .background(background)
            .selectable(selected = city.isSelected, role = Role.RadioButton, onClick = onClick),
    ) {
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-14).dp, y = 14.dp)
                .size(40.dp)
                .background(if (city.isSelected) colors.blockSun else colors.surfaceTile, CircleShape),
        )
        Icon(
            painterResource(KhazenaIcons.MapPin),
            null,
            Modifier.align(Alignment.BottomStart).padding(start = 4.dp, bottom = 4.dp).size(14.dp),
            tint = if (city.isSelected) colors.textPrimary else colors.textSecondary,
        )
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(city.name.localized(), style = type.labelLBold, color = content, maxLines = 1)
            Text(pluralStringResource(Res.plurals.city_places, city.placeCount, city.placeCount).uppercase(), style = type.monoTagS, color = content.copy(alpha = 0.8f))
        }
        if (city.isSelected) {
            Box(
                Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).size(24.dp).background(colors.blockInk, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.Check), null, Modifier.size(12.dp), tint = colors.textOnDark)
            }
        }
    }
}
