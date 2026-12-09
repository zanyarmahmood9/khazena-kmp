package com.khazena.khazena.feature.business.services.presentation

import com.khazena.khazena.core.designsystem.animateScrollToCenter
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaLoadingSlot
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.bleedHorizontally
import com.khazena.khazena.core.designsystem.component.ButtonSize
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSearchField
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaToggle
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.slideByIndex
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.services.domain.CategoryColour
import com.khazena.khazena.feature.business.services.domain.Service
import com.khazena.khazena.feature.business.services.domain.ServiceCategory
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import khazena.feature.business.services.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ServicesRoot(
    onAddService: () -> Unit,
    onEditService: (String) -> Unit,
    onManageCategories: () -> Unit,
    viewModel: ServicesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is ServicesEvent.ShowMessage -> toast.show(event.message)
        }
    }
    ServicesScreen(
        state = state,
        toastState = toast,
        onAction = { action ->
            when (action) {
                ServicesAction.OnAddServiceClick -> onAddService()
                is ServicesAction.OnServiceClick -> onEditService(action.serviceId)
                ServicesAction.OnManageCategoriesClick -> onManageCategories()
                else -> Unit
            }
            viewModel.onAction(action)
        },
    )
}

@Composable
fun ServicesScreen(state: ServicesState, toastState: MessageToastState, onAction: (ServicesAction) -> Unit) {
    StateScreen(
        state = state.content,
        onRefresh = { onAction(ServicesAction.OnRefresh) },
        onRetry = { onAction(ServicesAction.OnRetry) },
        toastState = toastState,
        header = { ServicesHeader(state.menu, state.content.content is LoadState.Empty, onAction) },
        empty = { EmptyMenu(onAction) },
    ) { menu -> MenuContent(menu, state, onAction) }
}

@Composable
private fun ServicesHeader(menu: ServiceMenu?, empty: Boolean, onAction: (ServicesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // The kicker waits for the store name, then cross-fades in where its placeholder sat.
            KhazenaLoadingSlot(
                value = menu,
                placeholder = { KhazenaSkeleton(Modifier.size(width = 170.dp, height = 14.dp), KhazenaRadius.pill) },
            ) {
                val count = it.services.size
                Text(
                    "${it.storeName.localized()} · ${pluralStringResource(Res.plurals.services_count, count, count)}".uppercase(),
                    style = type.monoKicker.copy(lineHeight = TextUnit.Unspecified),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                stringResource(Res.string.services_title),
                style = type.headingH1.copy(fontSize = 30.sp, lineHeight = 30.sp, letterSpacing = (-0.03).em),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
        // B03a offers "Add service" up top; the empty B03c moves that into its card and keeps a Categories shortcut here.
        AnimatedContent(
            targetState = when {
                empty -> HeaderAction.Categories
                menu != null -> HeaderAction.Add
                else -> HeaderAction.None
            },
            transitionSpec = { (fadeIn(tween(KhazenaMotion.MEDIUM)) + scaleIn(initialScale = 0.9f)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) },
            contentAlignment = Alignment.CenterEnd,
            label = "services-header-action",
        ) { action ->
            when (action) {
                HeaderAction.Add -> KhazenaButton(
                    stringResource(Res.string.services_add),
                    { onAction(ServicesAction.OnAddServiceClick) },
                    size = ButtonSize.Compact,
                    icon = KhazenaIcons.PlusLine,
                    iconLeading = true,
                )
                HeaderAction.Categories -> RoundIconButton(KhazenaIcons.SquaresFour, stringResource(Res.string.services_categories)) {
                    onAction(ServicesAction.OnManageCategoriesClick)
                }
                HeaderAction.None -> Spacer(Modifier.size(44.dp))
            }
        }
    }
}

private enum class HeaderAction { Add, Categories, None }

@Composable
private fun RoundIconButton(icon: org.jetbrains.compose.resources.DrawableResource, label: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(interaction)
            .size(44.dp)
            .clip(CircleShape)
            .background(KhazenaTheme.colors.surfaceCard)
            .clickable(interaction, null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), label, Modifier.size(20.dp), tint = KhazenaTheme.colors.textPrimary)
    }
}

@Composable
private fun MenuContent(menu: ServiceMenu, state: ServicesState, onAction: (ServicesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    // A deleted category can't stay selected.
    val filter = state.filter.takeIf { it !is MenuFilter.Category || menu.categories.any { c -> c.id == it.id } } ?: MenuFilter.All
    val filters = remember(menu.categories) { listOf(MenuFilter.All, MenuFilter.Popular) + menu.categories.map { MenuFilter.Category(it.id) } }
    Column(Modifier.fillMaxWidth()) {
        KhazenaSearchField(
            value = state.query,
            onValueChange = { onAction(ServicesAction.OnQueryChange(it)) },
            placeholder = stringResource(Res.string.services_search_hint),
            clearContentDescription = stringResource(Res.string.services_search_clear),
            modifier = Modifier.revealOnAppear(0),
        )
        Spacer(Modifier.height(12.dp))
        val chips = rememberLazyListState()
        // Centre the picked chip, so tapping one near either edge brings its neighbours into view.
        LaunchedEffect(filter, filters) { chips.animateScrollToCenter(filters.indexOf(filter).coerceAtLeast(0)) }
        LazyRow(
            Modifier.bleedHorizontally(KhazenaSpacing.screenMargin).revealOnAppear(1).selectableGroup(),
            state = chips,
            contentPadding = PaddingValues(horizontal = KhazenaSpacing.screenMargin),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filters, key = { it.toString() }) { chip ->
                val onClick = { onAction(ServicesAction.OnFilterSelect(chip)) }
                when (chip) {
                    MenuFilter.All -> FilterChip(stringResource(Res.string.services_filter_all), filter == chip, count = menu.services.size, onClick = onClick)
                    MenuFilter.Popular -> FilterChip(stringResource(Res.string.services_filter_popular), filter == chip, fire = true, onClick = onClick)
                    is MenuFilter.Category -> FilterChip(
                        menu.categories.first { it.id == chip.id }.name.localized(),
                        filter == chip,
                        count = menu.countIn(chip.id),
                        onClick = onClick,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        ManageCategoriesRow(menu.categories.size, Modifier.revealOnAppear(2)) { onAction(ServicesAction.OnManageCategoriesClick) }
        Spacer(Modifier.height(16.dp))
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        // Switching filter slides the list in from the side of the chip that was tapped.
        AnimatedContent(
            targetState = filter,
            transitionSpec = { slideByIndex(filters.indexOf(initialState), filters.indexOf(targetState), rtl) },
            label = "services-filter",
        ) { shown ->
            val sections = menu.sections(state.query, shown)
            Column(Modifier.fillMaxWidth().animateContentSize(tween(KhazenaMotion.MEDIUM)), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (sections.isEmpty()) {
                    Text(
                        stringResource(Res.string.services_no_match, state.query.trim()),
                        style = KhazenaTheme.typography.bodyM,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(vertical = 24.dp).revealOnAppear(0),
                    )
                }
                var index = 0
                sections.forEach { (category, services) ->
                    SectionTitle(category, menu.countIn(category.id), Modifier.revealOnAppear(index++))
                    services.forEach { service ->
                        androidx.compose.runtime.key(service.id) {
                            ServiceRow(service, menu, Modifier.revealOnAppear(index++), onAction)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, count: Int? = null, fire: Boolean = false, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val background by animateColorAsState(if (selected) colors.blockInk else colors.surfaceCard, tween(KhazenaMotion.SHORT), label = "chip")
    val content by animateColorAsState(if (selected) colors.surfaceCard else colors.textPrimary, tween(KhazenaMotion.SHORT), label = "chip-text")
    val border by animateColorAsState(if (selected) colors.blockInk else colors.borderDefault, tween(KhazenaMotion.SHORT), label = "chip-border")
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .pressScale(interaction)
            .height(36.dp)
            .clip(KhazenaRadius.pill)
            .background(background)
            .border(1.dp, border, KhazenaRadius.pill)
            .selectable(selected, interaction, null, role = Role.Tab, onClick = onClick)
            .padding(start = 14.dp, end = if (count != null) 10.dp else 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (fire) Image(painterResource(KhazenaIcons.Fire), null, Modifier.size(14.dp))
        Text(label, style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified), color = content, maxLines = 1)
        if (count != null) {
            Box(
                Modifier
                    .clip(KhazenaRadius.pill)
                    .background(if (selected) Color.White.copy(alpha = 0.2f) else colors.surfaceTile)
                    .padding(horizontal = 6.dp, vertical = 1.dp),
            ) {
                Text(
                    count.toString(),
                    style = KhazenaTheme.typography.labelXSMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified),
                    color = if (selected) colors.surfaceCard else colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun ManageCategoriesRow(count: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier
            .pressScale(interaction, 0.98f)
            .fillMaxWidth()
            .clip(KhazenaRadius.card)
            .background(colors.surfaceCard)
            .clickable(interaction, null, role = Role.Button, onClick = onClick)
            .padding(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).background(colors.blockSun, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.SquaresFour), null, Modifier.size(18.dp), tint = colors.textPrimary)
        }
        Text(
            stringResource(Res.string.services_manage_categories),
            style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified),
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            pluralStringResource(Res.plurals.categories_count, count, count).uppercase(),
            style = KhazenaTheme.typography.monoKicker.copy(lineHeight = TextUnit.Unspecified),
            color = colors.textSecondary,
            maxLines = 1,
        )
        Icon(painterResource(KhazenaIcons.CaretRightLine), null, Modifier.size(16.dp), tint = colors.textSecondary)
    }
}

@Composable
private fun SectionTitle(category: ServiceCategory, count: Int, modifier: Modifier = Modifier) {
    val type = KhazenaTheme.typography
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
        Text(
            category.name.localized(),
            style = type.headingH3.copy(fontSize = 20.sp, lineHeight = 20.sp, letterSpacing = (-0.03).em),
            color = KhazenaTheme.colors.textPrimary,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        Text(
            pluralStringResource(Res.plurals.services_count, count, count).uppercase(),
            style = type.monoKicker.copy(lineHeight = TextUnit.Unspecified),
            color = KhazenaTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun ServiceRow(service: Service, menu: ServiceMenu, modifier: Modifier, onAction: (ServicesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    // Hiding a service dims its photo and greys its name and price (B03a, Kunafa).
    val photoAlpha by animateFloatAsState(if (service.isVisible) 1f else 0.45f, tween(KhazenaMotion.MEDIUM), label = "photo")
    val ink by animateColorAsState(if (service.isVisible) colors.textPrimary else colors.textSecondary, tween(KhazenaMotion.MEDIUM), label = "ink")
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier
            .pressScale(interaction, 0.98f)
            .fillMaxWidth()
            .clip(KhazenaRadius.card)
            .background(colors.surfaceCard)
            .clickable(interaction, null, role = Role.Button) { onAction(ServicesAction.OnServiceClick(service.id)) }
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ServiceThumb(service, 64.dp, KhazenaRadius.sm, Modifier.graphicsLayer { alpha = photoAlpha })
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(service.name.localized(), style = type.labelPrice.copy(lineHeight = TextUnit.Unspecified), color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val description = service.description.localized()
            if (description.isNotBlank()) {
                Text(description, style = type.bodyS.copy(fontSize = 12.sp, lineHeight = 1.4.em), color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(formatIqd(service.priceIqd), style = type.labelMSemiBold.copy(fontWeight = FontWeight.Bold, lineHeight = TextUnit.Unspecified), color = ink, maxLines = 1)
                AnimatedContent(
                    targetState = service.isVisible,
                    transitionSpec = { (fadeIn(tween(KhazenaMotion.MEDIUM)) + scaleIn(initialScale = 0.85f)) togetherWith (fadeOut(tween(KhazenaMotion.SHORT)) + scaleOut(targetScale = 0.85f)) },
                    label = "member-tag",
                ) { visible ->
                    Pill(
                        if (visible) stringResource(Res.string.services_members_price, formatGrouped(menu.memberPrice(service.priceIqd))) else stringResource(Res.string.services_hidden),
                        if (visible) colors.blockSun else colors.surfaceTile,
                        if (visible) colors.textPrimary else colors.textSecondary,
                    )
                }
            }
        }
        val shown = stringResource(Res.string.services_shown_to_members)
        KhazenaToggle(
            checked = service.isVisible,
            onCheckedChange = { onAction(ServicesAction.OnVisibleChange(service.id, it)) },
            modifier = Modifier.semantics { contentDescription = shown },
            compact = true,
        )
    }
}

@Composable
internal fun Pill(text: String, background: Color, content: Color, modifier: Modifier = Modifier) = Text(
    text.uppercase(),
    style = KhazenaTheme.typography.monoKicker.copy(lineHeight = TextUnit.Unspecified),
    color = content,
    maxLines = 1,
    modifier = modifier.clip(KhazenaRadius.pill).background(background).padding(horizontal = 8.dp, vertical = 3.dp),
)

@Composable
private fun EmptyMenu(onAction: (ServicesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.fillMaxWidth().revealOnAppear(0).clip(KhazenaRadius.block).background(colors.surfaceCard).padding(10.dp)) {
            EmptyMenuArt()
            Column(Modifier.padding(start = 8.dp, end = 8.dp, top = 18.dp)) {
                Text(stringResource(Res.string.services_empty_title), style = type.headingH3, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                Spacer(Modifier.height(8.dp))
                Text(stringResource(Res.string.services_empty_body), style = type.bodyM.copy(lineHeight = 20.sp), color = colors.textSecondary)
                Spacer(Modifier.height(22.dp))
                KhazenaButton(
                    stringResource(Res.string.services_add),
                    { onAction(ServicesAction.OnAddServiceClick) },
                    Modifier.fillMaxWidth(),
                    icon = KhazenaIcons.PlusLine,
                    iconLeading = true,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().revealOnAppear(1).clip(RoundedCornerShape(18.dp)).background(colors.surfaceTile).padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(KhazenaIcons.Info), null, Modifier.size(20.dp), tint = colors.textPrimary)
            Text(stringResource(Res.string.services_empty_tip), style = type.bodyS.copy(lineHeight = 18.sp), color = colors.textPrimary)
        }
    }
}

/** B03c's violet "Graphic": a tilted menu card waiting for its first item, with a plus badge and confetti. */
@Composable
private fun EmptyMenuArt() {
    val colors = KhazenaTheme.colors
    val float = rememberInfiniteTransition(label = "empty-art")
    val drift by float.animateFloat(-1f, 1f, infiniteRepeatable(tween(2400, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse), label = "drift")
    val pulse by float.animateFloat(1f, 1.07f, infiniteRepeatable(tween(1200, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val line = colors.borderDefault
    Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(20.dp)).background(colors.blockViolet)) {
        Confetti(28, 30, colors.blockSun, 30f, drift)
        Confetti(292, 38, colors.blockEmber, -28f, -drift)
        Confetti(278, 172, colors.surfaceCard, 22f, drift)
        Confetti(54, 92, colors.surfaceCard, -24f, -drift)
        Box(
            Modifier
                .offset(x = 94.dp, y = 30.dp)
                .graphicsLayer { translationY = drift * 3.dp.toPx() }
                .rotate(6f)
                .size(width = 168.dp, height = 150.dp)
                .background(colors.surfaceBackground, RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(width = 62.dp, height = 10.dp).background(colors.blockInk, KhazenaRadius.pill))
                listOf(colors.blockSun, colors.blockEmber).forEach { square ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(22.dp).background(square, RoundedCornerShape(6.dp)))
                        Box(Modifier.size(width = 80.dp, height = 5.dp).background(line, KhazenaRadius.pill))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { Box(Modifier.size(width = 14.dp, height = 5.dp).background(line, KhazenaRadius.pill)) }
                }
            }
        }
        Box(
            Modifier
                .offset(x = 226.dp, y = 104.dp)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
                .size(56.dp)
                .background(colors.blockSun, CircleShape)
                .border(4.dp, colors.blockViolet, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.PlusLine), null, Modifier.size(26.dp), tint = colors.textPrimary)
        }
        Text(
            stringResource(Res.string.services_empty_tag).uppercase(),
            style = KhazenaTheme.typography.monoKicker.copy(lineHeight = TextUnit.Unspecified),
            color = colors.surfaceCard,
            maxLines = 1,
            modifier = Modifier
                .offset(x = 24.dp, y = 144.dp)
                .rotate(-8f)
                .background(colors.blockInk, KhazenaRadius.pill)
                .padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun Confetti(x: Int, y: Int, color: Color, angle: Float, drift: Float) = Box(
    Modifier
        .offset(x = x.dp, y = y.dp)
        .wrapContentSize(unbounded = true)
        .graphicsLayer { rotationZ = angle + drift * 6f }
        .requiredSize(width = 20.dp, height = 8.dp)
        .background(color, KhazenaRadius.pill),
)

@Preview(name = "Data", widthDp = 390, heightDp = 844)
@Composable
private fun ServicesDataPreview() = KhazenaTheme {
    val menu = ServiceMenu(
        LocalizedText("ئازمەر گرێڵ", "Azmar Grill", "أزمر جريل"),
        30,
        listOf(ServiceCategory("grills", LocalizedText("گرێڵ", "Grills", "مشاوي"), CategoryColour.Sun)),
        listOf(
            Service("1", LocalizedText("کەباب", "Chicken Kebab Platter", "كباب"), LocalizedText("", "Two chicken skewers, rice, grilled veg and fresh bread", ""), "grills", 12_000),
            Service("2", LocalizedText("کونافە", "Kunafa with Pistachio", "كنافة"), LocalizedText("", "Warm kunafa, sweet cheese", ""), "grills", 8_000, isVisible = false),
        ),
    )
    ServicesScreen(ServicesState(ContentState(LoadState.Data(menu)), menu = menu), rememberMessageToastState()) {}
}

@Preview(name = "Empty", widthDp = 390, heightDp = 844)
@Composable
private fun ServicesEmptyPreview() = KhazenaTheme {
    ServicesScreen(ServicesState(ContentState(LoadState.Empty)), rememberMessageToastState()) {}
}
