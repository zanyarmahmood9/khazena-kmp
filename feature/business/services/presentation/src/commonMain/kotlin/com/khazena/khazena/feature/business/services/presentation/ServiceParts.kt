package com.khazena.khazena.feature.business.services.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.feature.business.services.domain.CategoryColour
import com.khazena.khazena.feature.business.services.domain.Service
import com.khazena.khazena.feature.business.services.domain.ServiceCategory
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.close
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

sealed interface MenuFilter {
    data object All : MenuFilter
    data object Popular : MenuFilter
    data class Category(val id: String) : MenuFilter
}

/** The B03a list: categories in the merchant's order, each with its matching services; empty sections are dropped. */
fun ServiceMenu.sections(query: String, filter: MenuFilter): List<Pair<ServiceCategory, List<Service>>> {
    val q = query.trim()
    return categories
        .filter { filter !is MenuFilter.Category || it.id == filter.id }
        .map { category ->
            category to services.filter { service ->
                service.categoryId == category.id &&
                    (filter != MenuFilter.Popular || service.isPopular) &&
                    (q.isEmpty() || service.name.contains(q) || service.description.contains(q))
            }
        }
        .filter { it.second.isNotEmpty() }
}

private fun LocalizedText.contains(q: String) = listOf(ckb, en, ar).any { it.contains(q, ignoreCase = true) }

/** Names the merchant types are kept as typed, in every app language. */
fun typedText(value: String) = value.trim().let { LocalizedText(it, it, it) }

@Composable
internal fun CategoryColour.fill(): Color = with(KhazenaTheme.colors) {
    when (this@fill) {
        CategoryColour.Sun -> blockSun
        CategoryColour.Ember -> blockEmber
        CategoryColour.Violet -> blockViolet
        CategoryColour.Ink -> blockInk
    }
}

@Composable
internal fun CategoryColour.onFill(): Color = with(KhazenaTheme.colors) {
    when (this@onFill) {
        CategoryColour.Sun, CategoryColour.Ember -> textPrimary
        CategoryColour.Violet -> textOnViolet
        CategoryColour.Ink -> textOnDark
    }
}

/** The 40dp lettered square of B03g/B03i; its colour eases when the merchant picks another swatch. */
@Composable
internal fun CategoryTile(name: String, colour: CategoryColour, modifier: Modifier = Modifier) {
    val fill by animateColorAsState(colour.fill(), tween(KhazenaMotion.MEDIUM), label = "tile")
    val on by animateColorAsState(colour.onFill(), tween(KhazenaMotion.MEDIUM), label = "tile-on")
    Box(modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(fill), contentAlignment = Alignment.Center) {
        Text(
            name.trim().firstOrNull()?.uppercase() ?: "",
            style = KhazenaTheme.typography.headingH4.copy(fontSize = 17.sp, lineHeight = TextUnit.Unspecified, letterSpacing = 0.sp),
            color = on,
        )
    }
}

/** Kicker, title and optional line above a sheet, with the round close button (B03e, B03f, B03h, B03i). */
@Composable
internal fun SheetHeader(kicker: String, title: String, onClose: (() -> Unit)?, body: String? = null) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f).padding(top = 10.dp, end = 12.dp)) {
            Text(kicker.uppercase(), style = type.monoKicker.copy(fontSize = 12.sp, lineHeight = 16.sp), color = colors.textSecondary)
            Spacer(Modifier.height(6.dp))
            Text(
                title,
                style = type.headingH2Tight.copy(lineHeight = 26.sp),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            if (body != null) {
                Spacer(Modifier.height(8.dp))
                Text(body, style = type.bodyM.copy(fontSize = 14.sp, lineHeight = 20.sp), color = colors.textSecondary)
            }
        }
        if (onClose != null) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(colors.surfaceCard).clickable(role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.XLine), stringResource(CoreRes.string.close), Modifier.size(18.dp), tint = colors.textPrimary)
            }
        }
    }
}

/** The service's cover photo, or a camera on beige until the merchant adds one. */
@Composable
internal fun ServiceThumb(service: Service, size: Dp, shape: Shape, modifier: Modifier = Modifier) {
    val photo = service.photoKeys.firstOrNull()?.let(::demoPhoto)
    Box(modifier.size(size).clip(shape).background(KhazenaTheme.colors.surfaceTile), contentAlignment = Alignment.Center) {
        if (photo != null) {
            Image(painterResource(photo), null, Modifier.size(size), contentScale = ContentScale.Crop)
        } else {
            Icon(painterResource(KhazenaIcons.Camera), null, Modifier.size(size * 0.34f), tint = KhazenaTheme.colors.textSecondary)
        }
    }
}

internal fun nextColour(menu: ServiceMenu) = CategoryColour.entries[menu.categories.size % CategoryColour.entries.size]
