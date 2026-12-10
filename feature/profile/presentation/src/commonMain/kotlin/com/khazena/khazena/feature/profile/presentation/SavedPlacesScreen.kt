package com.khazena.khazena.feature.profile.presentation

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.khazena.khazena.core.designsystem.animateScrollToCenter
import com.khazena.khazena.core.designsystem.bleedHorizontally
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.designsystem.slideByIndex
import com.khazena.khazena.core.designsystem.softReveal
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaChip
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaToast
import com.khazena.khazena.core.designsystem.component.KhazenaToggle
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatDistance
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.placeholderPhoto
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.feature.profile.domain.SavedPlace
import khazena.feature.profile.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SavedPlacesRoot(
    onBack: () -> Unit,
    onOpenStore: (String) -> Unit,
    onExplore: () -> Unit,
    viewModel: SavedPlacesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uri = LocalUriHandler.current
    SavedPlacesScreen(state) { action ->
        when (action) {
            SavedPlacesAction.OnBack -> onBack()
            is SavedPlacesAction.OnPlaceClick -> onOpenStore(action.id)
            SavedPlacesAction.OnExploreClick -> onExplore()
            is SavedPlacesAction.OnDirectionsClick -> runCatching {
                uri.openUri("https://www.google.com/maps/dir/?api=1&destination=${action.place.latitude},${action.place.longitude}")
            }
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun SavedPlacesScreen(state: SavedPlacesState, onAction: (SavedPlacesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val hasPlaces = state.total > 0
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            KhazenaTopBar(
                title = stringResource(Res.string.saved_title),
                backLabel = stringResource(Res.string.back),
                onBack = { onAction(SavedPlacesAction.OnBack) },
                action = if (hasPlaces) {
                    { ViewToggle(state.view) { onAction(SavedPlacesAction.OnViewSelect(it)) } }
                } else {
                    null
                },
            )
            LoadStateContent(
                state.places,
                onRetry = { onAction(SavedPlacesAction.OnRetry) },
                empty = { EmptySaved { onAction(SavedPlacesAction.OnExploreClick) } },
                modifier = Modifier.weight(1f),
            ) {
                AnimatedContent(
                    targetState = state.view,
                    transitionSpec = { fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) },
                    label = "saved-view",
                ) { view ->
                    when (view) {
                        SavedView.Grid -> SavedGrid(state, onAction)
                        SavedView.Map -> SavedMap(state, onAction)
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = state.removed != null,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp),
            enter = fadeIn(tween(KhazenaMotion.MEDIUM)) + slideInVertically(tween(KhazenaMotion.LONG, easing = KhazenaMotion.EmphasizedDecelerate)) { it },
            exit = fadeOut(tween(KhazenaMotion.SHORT)) + slideOutVertically(tween(KhazenaMotion.MEDIUM)) { it },
        ) {
            state.removed?.let { place ->
                KhazenaToast(
                    title = stringResource(Res.string.saved_removed),
                    detail = place.name.localized(),
                    actionLabel = stringResource(Res.string.saved_undo),
                    onAction = { onAction(SavedPlacesAction.OnUndoClick) },
                    modifier = Modifier.padding(horizontal = KhazenaSpacing.screenMargin),
                )
            }
        }
    }
}

@Composable
private fun ViewToggle(view: SavedView, onSelect: (SavedView) -> Unit) {
    val colors = KhazenaTheme.colors
    Row(Modifier.clip(KhazenaRadius.pill).background(colors.surfaceTile).padding(3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        listOf(
            Triple(SavedView.Grid, KhazenaIcons.SquaresFourBold, stringResource(Res.string.saved_view_grid)),
            Triple(SavedView.Map, KhazenaIcons.MapTrifoldBold, stringResource(Res.string.saved_view_map)),
        ).forEach { (option, icon, label) ->
            val selected = option == view
            val background by animateColorAsState(if (selected) colors.surfaceCard else Color.Transparent, tween(KhazenaMotion.SHORT), label = "view-toggle")
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(background)
                    .clickable(role = Role.Tab, onClick = rememberHapticClick(haptic = !selected) { onSelect(option) })
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), null, Modifier.size(16.dp), tint = if (selected) colors.textPrimary else colors.textSecondary)
            }
        }
    }
}

@Composable
private fun SavedGrid(state: SavedPlacesState, onAction: (SavedPlacesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = KhazenaSpacing.screenMargin, end = KhazenaSpacing.screenMargin, top = 8.dp, bottom = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "alerts") {
            DealAlerts(state.dealAlerts, Modifier.revealOnAppear(0)) { onAction(SavedPlacesAction.OnDealAlertsChange(it)) }
        }
        item(span = { GridItemSpan(maxLineSpan) }, key = "chips") {
            CategoryChips(state, Modifier.revealOnAppear(1), onAction)
        }
        item(span = { GridItemSpan(maxLineSpan) }, key = "summary") {
            Row(Modifier.fillMaxWidth().revealOnAppear(2), verticalAlignment = Alignment.CenterVertically) {
                Text(pluralStringResource(Res.plurals.saved_count, state.shown.size, state.shown.size), style = type.bodyS, color = colors.textSecondary, modifier = Modifier.weight(1f))
                Row(
                    Modifier.textClickable { onAction(SavedPlacesAction.OnSortClick) }.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(KhazenaIcons.FunnelSimpleBold), null, Modifier.size(14.dp), tint = colors.textPrimary)
                    Text(
                        stringResource(if (state.sort == SavedSort.Discount) Res.string.saved_sort_discount else Res.string.saved_sort_distance),
                        style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }, key = "places") {
            PlaceGrid(state, onAction)
        }
    }
}

@Composable
private fun DealAlerts(enabled: Boolean, modifier: Modifier = Modifier, onChange: (Boolean) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val background by animateColorAsState(if (enabled) colors.blockSun else colors.surfaceCard, tween(KhazenaMotion.MEDIUM), label = "alerts")
    Row(
        modifier.fillMaxWidth().clip(KhazenaRadius.card).background(background).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(colors.surfaceBackground), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.BellBold), null, Modifier.size(18.dp), tint = colors.textPrimary)
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(if (enabled) Res.string.saved_alerts_on else Res.string.saved_alerts_off), style = type.labelLBold, color = colors.textPrimary)
            Text(stringResource(Res.string.saved_alerts_body), style = type.bodyS.copy(fontSize = 12.sp), color = colors.textPrimary.copy(alpha = 0.8f))
        }
        KhazenaToggle(enabled, onChange)
    }
}

@Composable
private fun CategoryChips(state: SavedPlacesState, modifier: Modifier = Modifier, onAction: (SavedPlacesAction) -> Unit) {
    val row = rememberLazyListState()
    // "All" is index 0, then each category in order.
    val selectedIndex = state.categories.indexOfFirst { it.first.id == state.categoryId } + 1
    // Centre the picked chip, so tapping one near either edge brings its neighbours into view.
    LaunchedEffect(selectedIndex) { row.animateScrollToCenter(selectedIndex) }
    LazyRow(
        modifier.fillMaxWidth().bleedHorizontally(KhazenaSpacing.screenMargin).selectableGroup(),
        state = row,
        contentPadding = PaddingValues(horizontal = KhazenaSpacing.screenMargin),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            KhazenaChip(stringResource(Res.string.saved_all), state.categoryId == null, { onAction(SavedPlacesAction.OnCategoryClick(null)) }, count = state.total)
        }
        items(state.categories, key = { it.first.id }) { (category, count) ->
            KhazenaChip(category.name.localized(), state.categoryId == category.id, { onAction(SavedPlacesAction.OnCategoryClick(category.id)) }, count = count)
        }
    }
}

// Switching category slides the cards in from that chip's side; any other change (sort, un-hearting) cross-fades.
@Composable
private fun PlaceGrid(state: SavedPlacesState, onAction: (SavedPlacesAction) -> Unit) {
    val order = listOf<String?>(null) + state.categories.map { it.first.id }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    AnimatedContent(
        targetState = state.categoryId to state.shown,
        transitionSpec = {
            if (initialState.first == targetState.first) {
                softReveal()
            } else {
                slideByIndex(order.indexOf(initialState.first), order.indexOf(targetState.first), rtl)
            }
        },
        label = "saved-places",
    ) { (_, places) ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            places.chunked(2).forEachIndexed { rowIndex, pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEachIndexed { i, place ->
                        PlaceCard(
                            place,
                            onClick = { onAction(SavedPlacesAction.OnPlaceClick(place.id)) },
                            onUnsave = { onAction(SavedPlacesAction.OnUnsaveClick(place.id)) },
                            modifier = Modifier.weight(1f).revealOnAppear(rowIndex * 2 + i),
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SavedPlace.photo() = demoPhoto(photoKey)?.let { painterResource(it) } ?: placeholderPhoto(id.length)

@Composable
private fun PlaceCard(place: SavedPlace, onClick: () -> Unit, onUnsave: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(modifier.clip(KhazenaRadius.card).background(colors.surfaceCard).clickable(role = Role.Button, onClick = onClick)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.4f)) {
            Image(place.photo(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            OffTag(place.discountPercent, Modifier.align(Alignment.TopStart).padding(8.dp))
            HeartButton(place, onUnsave, Modifier.align(Alignment.TopEnd).padding(6.dp))
            place.opensAt?.takeIf { !place.isOpenNow }?.let {
                Text(
                    it.localized(),
                    style = type.labelXSMedium,
                    color = colors.textOnDark,
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp).clip(KhazenaRadius.pill).background(colors.blockInk.copy(alpha = 0.75f)).padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(place.name.localized(), style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1)
            Text(stringResource(Res.string.saved_meta, place.kind.localized(), formatDistance(place.distanceKm)), style = type.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary, maxLines = 1)
            RatingLine(place)
        }
    }
}

@Composable
private fun RatingLine(place: SavedPlace) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(KhazenaIcons.StarFill), null, Modifier.size(12.dp), tint = colors.iconStar)
        Text(place.rating.toString(), style = type.labelXSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        Text("·", style = type.labelXSMedium, color = colors.textSecondary)
        Text(
            stringResource(if (place.isOpenNow) Res.string.saved_open_now else Res.string.saved_closed),
            style = type.labelXSMedium,
            color = if (place.isOpenNow) colors.statusSuccess else colors.textSecondary,
        )
    }
}

@Composable
private fun OffTag(percent: Int, modifier: Modifier = Modifier) = Text(
    stringResource(Res.string.saved_off, percent),
    style = KhazenaTheme.typography.monoTagS,
    color = KhazenaTheme.colors.textPrimary,
    modifier = modifier.clip(KhazenaRadius.pill).background(KhazenaTheme.colors.blockSun).padding(horizontal = 8.dp, vertical = 3.dp),
)

@Composable
private fun HeartButton(place: SavedPlace, onUnsave: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(Res.string.saved_remove, place.name.localized())
    Box(
        modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = rememberHapticClick(HapticFeedbackType.ToggleOff, onClick = onUnsave))
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(30.dp).background(KhazenaTheme.colors.surfaceCard, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.HeartFill), null, Modifier.size(16.dp), tint = KhazenaTheme.colors.iconHeart)
        }
    }
}

// shortcut: a drawn street grid with pins placed by each place's mapX/mapY stands in for a live map until a maps SDK is added.
@Composable
private fun SavedMap(state: SavedPlacesState, onAction: (SavedPlacesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val places = state.shown
    val pager = rememberPagerState { places.size }
    val selectedIndex = places.indexOfFirst { it.id == state.selected?.id }.coerceAtLeast(0)
    LaunchedEffect(selectedIndex) { if (pager.currentPage != selectedIndex) pager.animateScrollToPage(selectedIndex) }
    LaunchedEffect(pager, places) {
        snapshotFlow { pager.settledPage }.collect { page -> places.getOrNull(page)?.let { onAction(SavedPlacesAction.OnPinClick(it.id)) } }
    }
    val mapLabel = stringResource(Res.string.saved_map_description)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        StreetMap(Modifier.fillMaxSize().semantics { contentDescription = mapLabel })
        val width = maxWidth
        val height = maxHeight - 150.dp
        Box(
            Modifier.offset(width * 0.5f - 22.dp, height * 0.55f - 22.dp).size(44.dp).background(colors.blockViolet.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(14.dp).background(colors.surfaceCard, CircleShape).padding(3.dp).background(colors.blockInk, CircleShape))
        }
        places.forEach { place ->
            val selected = place.id == state.selected?.id
            val name = place.name.localized()
            val background by animateColorAsState(if (selected) colors.blockInk else colors.surfaceCard, tween(KhazenaMotion.SHORT), label = "pin")
            Row(
                Modifier
                    .offset(width * place.mapX - 30.dp, height * place.mapY)
                    .clip(KhazenaRadius.pill)
                    .background(background)
                    .clickable(role = Role.Button) { onAction(SavedPlacesAction.OnPinClick(place.id)) }
                    .semantics { contentDescription = name }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(KhazenaIcons.HeartFill), null, Modifier.size(12.dp), tint = colors.iconHeart)
                Text("${place.discountPercent}%", style = KhazenaTheme.typography.labelXSMedium.copy(fontWeight = FontWeight.Bold), color = if (selected) colors.textOnDark else colors.textPrimary)
            }
        }
        Column(Modifier.align(Alignment.BottomEnd).padding(end = KhazenaSpacing.screenMargin, bottom = 190.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(KhazenaIcons.Navigation, KhazenaIcons.CompassBold).forEach { icon ->
                Box(Modifier.size(42.dp).background(colors.surfaceCard, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(painterResource(icon), null, Modifier.size(18.dp), tint = colors.textPrimary)
                }
            }
        }
        Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                places.indices.forEach { index ->
                    val active = index == pager.currentPage
                    Box(Modifier.size(width = if (active) 16.dp else 6.dp, height = 6.dp).clip(KhazenaRadius.pill).background(if (active) colors.blockInk else colors.borderStrong))
                }
            }
            HorizontalPager(pager, contentPadding = PaddingValues(horizontal = KhazenaSpacing.screenMargin), pageSpacing = 10.dp) { page ->
                MapCard(places[page], onAction)
            }
        }
    }
}

@Composable
private fun MapCard(place: SavedPlace, onAction: (SavedPlacesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).clickable(role = Role.Button) { onAction(SavedPlacesAction.OnPlaceClick(place.id)) }.padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(place.photo(), null, Modifier.size(84.dp).clip(KhazenaRadius.sm), contentScale = ContentScale.Crop)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(place.name.localized(), style = type.labelLBold, color = colors.textPrimary, maxLines = 1)
            Text(
                listOf(place.kind.localized(), place.street.localized(), formatDistance(place.distanceKm)).joinToString(" · "),
                style = type.bodyS.copy(fontSize = 12.sp),
                color = colors.textSecondary,
                maxLines = 1,
            )
            RatingLine(place)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OffTag(place.discountPercent)
                Row(
                    Modifier.clip(KhazenaRadius.pill).background(colors.blockInk).clickable(role = Role.Button) { onAction(SavedPlacesAction.OnDirectionsClick(place)) }.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(KhazenaIcons.Navigation), null, Modifier.size(12.dp), tint = colors.textOnDark)
                    Text(stringResource(Res.string.saved_directions), style = type.labelXSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textOnDark)
                }
            }
        }
    }
}

@Composable
private fun StreetMap(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val paper = Color(0xFFEFE6D6)
    val block = Color(0xFFE5D9C3)
    val park = Color(0xFFCFE8C9)
    val river = colors.blockViolet.copy(alpha = 0.35f)
    Canvas(modifier.background(paper)) {
        val cell = 46.dp.toPx()
        val gap = 10.dp.toPx()
        var y = 0f
        while (y < size.height) {
            var x = 0f
            while (x < size.width) {
                drawRoundRect(block, Offset(x + gap / 2, y + gap / 2), Size(cell - gap, cell - gap), CornerRadius(6.dp.toPx()))
                x += cell
            }
            y += cell
        }
        drawRoundRect(park, Offset(size.width * 0.38f, size.height * 0.3f), Size(cell * 2.2f, cell * 3f), CornerRadius(18.dp.toPx()))
        val roads = Color.White
        drawLine(roads, Offset(0f, size.height * 0.27f), Offset(size.width, size.height * 0.2f), strokeWidth = 14.dp.toPx())
        drawLine(roads, Offset(0f, size.height * 0.62f), Offset(size.width, size.height * 0.68f), strokeWidth = 12.dp.toPx())
        drawLine(roads, Offset(size.width * 0.3f, 0f), Offset(size.width * 0.34f, size.height), strokeWidth = 12.dp.toPx())
        drawLine(roads, Offset(size.width * 0.74f, 0f), Offset(size.width * 0.7f, size.height), strokeWidth = 10.dp.toPx())
        val riverPath = Path().apply {
            moveTo(0f, size.height * 0.82f)
            cubicTo(size.width * 0.3f, size.height * 0.74f, size.width * 0.6f, size.height * 0.92f, size.width, size.height * 0.78f)
        }
        drawPath(riverPath, river, style = Stroke(width = 22.dp.toPx()))
    }
}

@Composable
private fun EmptySaved(onExplore: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        Modifier.fillMaxSize().padding(horizontal = 32.dp).padding(bottom = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        EmptyArt(Modifier.revealOnAppear(0))
        Spacer(Modifier.height(24.dp))
        Text(stringResource(Res.string.saved_empty_title), style = type.headingH3, color = colors.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.revealOnAppear(1))
        Spacer(Modifier.height(8.dp))
        Text(stringResource(Res.string.saved_empty_body), style = type.bodyM, color = colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.revealOnAppear(2))
        Spacer(Modifier.height(24.dp))
        KhazenaButton(stringResource(Res.string.saved_explore), onExplore, Modifier.revealOnAppear(3), icon = KhazenaIcons.MagnifyingGlassRegular)
    }
}

// Figma 05i: a place card fanned over violet and sun cards, with a heart badge on top.
@Composable
private fun EmptyArt(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.size(width = 200.dp, height = 160.dp)) {
        Box(Modifier.align(Alignment.Center).offset(x = (-18).dp).size(110.dp, 140.dp).rotate(-10f).background(colors.blockViolet, RoundedCornerShape(18.dp)))
        Box(Modifier.align(Alignment.Center).offset(x = 18.dp).size(110.dp, 140.dp).rotate(8f).background(colors.blockSun, RoundedCornerShape(18.dp)))
        Column(
            Modifier.align(Alignment.Center).size(110.dp, 140.dp).clip(RoundedCornerShape(18.dp)).background(colors.surfaceCard).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(10.dp)).background(colors.surfaceTile))
            Box(Modifier.width(70.dp).height(8.dp).background(colors.blockInk, KhazenaRadius.pill))
            Box(Modifier.width(50.dp).height(6.dp).background(colors.borderDefault, KhazenaRadius.pill))
            Box(Modifier.width(36.dp).height(10.dp).background(colors.blockSun, KhazenaRadius.pill))
        }
        Box(
            Modifier.align(Alignment.TopEnd).offset(x = (-14).dp, y = (-6).dp).size(48.dp).background(colors.blockInk, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.HeartFill), null, Modifier.size(22.dp), tint = colors.iconHeart)
        }
    }
}
