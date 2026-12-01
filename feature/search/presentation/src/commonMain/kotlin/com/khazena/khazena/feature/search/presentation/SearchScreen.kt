package com.khazena.khazena.feature.search.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import com.khazena.khazena.core.designsystem.KhazenaMotion
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.animation.core.tween
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.clearFocusOnTap
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaCategoryTile
import com.khazena.khazena.core.designsystem.component.KhazenaChip
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaPlaceRow
import com.khazena.khazena.core.designsystem.component.KhazenaSearchField
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaTag
import com.khazena.khazena.core.designsystem.component.TagSize
import com.khazena.khazena.core.designsystem.component.TagType
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.softReveal
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatDistance
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.placeholderPhoto
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.feature.search.domain.SearchCategory
import com.khazena.khazena.feature.search.domain.SearchResult
import com.khazena.khazena.feature.search.domain.SearchResults
import com.khazena.khazena.feature.search.domain.SearchStart
import com.khazena.khazena.feature.search.domain.TrendingSearch
import khazena.core.presentation.generated.resources.loading
import khazena.feature.search.presentation.generated.resources.Res
import khazena.feature.search.presentation.generated.resources.search_cancel
import khazena.feature.search.presentation.generated.resources.search_categories
import khazena.feature.search.presentation.generated.resources.search_clear
import khazena.feature.search.presentation.generated.resources.search_clear_all
import khazena.feature.search.presentation.generated.resources.search_empty_badge
import khazena.feature.search.presentation.generated.resources.search_empty_body
import khazena.feature.search.presentation.generated.resources.search_empty_title
import khazena.feature.search.presentation.generated.resources.search_exact_match
import khazena.feature.search.presentation.generated.resources.search_filter_distance
import khazena.feature.search.presentation.generated.resources.search_filter_open
import khazena.feature.search.presentation.generated.resources.search_filter_rating
import khazena.feature.search.presentation.generated.resources.search_more_by_discount
import khazena.feature.search.presentation.generated.resources.search_more_by_distance
import khazena.feature.search.presentation.generated.resources.search_more_results
import khazena.feature.search.presentation.generated.resources.search_placeholder
import khazena.feature.search.presentation.generated.resources.search_recent
import khazena.feature.search.presentation.generated.resources.search_recent_note
import khazena.feature.search.presentation.generated.resources.search_remove_recent
import khazena.feature.search.presentation.generated.resources.search_result_count
import khazena.feature.search.presentation.generated.resources.search_save
import khazena.feature.search.presentation.generated.resources.search_see_all
import khazena.feature.search.presentation.generated.resources.search_sort_discount
import khazena.feature.search.presentation.generated.resources.search_sort_nearest
import khazena.feature.search.presentation.generated.resources.search_title
import khazena.feature.search.presentation.generated.resources.search_top_match
import khazena.feature.search.presentation.generated.resources.search_trend_meta
import khazena.feature.search.presentation.generated.resources.search_trending
import khazena.feature.search.presentation.generated.resources.search_try
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

// Leaves the last row clear of the floating tab bar.
private val TabBarClearance = 120.dp

@Composable
fun SearchRoot(
    onOpenStore: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenCategories: () -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchScreen(state) { action ->
        when (action) {
            is SearchAction.OnResultClick -> onOpenStore(action.storeId)
            is SearchAction.OnCategoryClick -> onOpenCategory(action.id)
            SearchAction.OnSeeAllCategories -> onOpenCategories()
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun SearchScreen(state: SearchState, onAction: (SearchAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val focus = LocalFocusManager.current
    val start = (state.start.content as? LoadState.Data)?.value
    Column(Modifier.fillMaxSize().background(colors.surfaceBackground).clearFocusOnTap().statusBarsPadding()) {
        Column(Modifier.padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 8.dp)) {
            AnimatedVisibility(!state.isSearching) {
                Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(Res.string.search_title),
                        style = KhazenaTheme.typography.headingH2.copy(fontSize = 30.sp),
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    if (start != null) CityToken(start.city.localized())
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                KhazenaSearchField(
                    value = state.query,
                    onValueChange = { onAction(SearchAction.OnQueryChange(it)) },
                    placeholder = stringResource(Res.string.search_placeholder),
                    clearContentDescription = stringResource(Res.string.search_clear),
                    onSearch = {
                        focus.clearFocus()
                        onAction(SearchAction.OnSearchTerm(state.query))
                    },
                    modifier = Modifier.weight(1f),
                )
                AnimatedVisibility(state.isSearching, enter = fadeIn() + expandHorizontally(), exit = fadeOut() + shrinkHorizontally()) {
                    Text(
                        stringResource(Res.string.search_cancel),
                        style = KhazenaTheme.typography.labelLBold.copy(fontSize = 17.sp),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(start = 12.dp).textClickable {
                            focus.clearFocus()
                            onAction(SearchAction.OnCancel)
                        },
                    )
                }
            }
        }
        AnimatedContent(
            targetState = state.isSearching,
            transitionSpec = { softReveal() },
            contentAlignment = Alignment.TopCenter,
            label = "search-mode",
        ) { searching ->
            if (searching) ResultsContent(state, start, onAction) else StartContent(state, onAction)
        }
    }
}

@Composable
private fun CityToken(city: String) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.clip(KhazenaRadius.pill).background(colors.surfaceCard).padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(city.uppercase(), style = KhazenaTheme.typography.monoTagS.copy(letterSpacing = 0.66.sp), color = colors.textPrimary, maxLines = 1)
        Box(Modifier.size(16.dp).background(colors.blockEmber, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.MapPinLine), null, Modifier.size(10.dp), tint = colors.surfaceCard)
        }
    }
}

// ---------- Start (Figma 03a) ----------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartContent(state: SearchState, onAction: (SearchAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = KhazenaSpacing.screenMargin)
            .padding(top = 22.dp, bottom = TabBarClearance),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Keeps the last terms on screen while the section folds away, so the page below glides up instead of jumping.
        var shownRecent by remember { mutableStateOf(state.recent) }
        if (state.recent.isNotEmpty()) shownRecent = state.recent
        AnimatedVisibility(
            visible = state.recent.isNotEmpty(),
            enter = fadeIn(tween(KhazenaMotion.MEDIUM)) + expandVertically(tween(KhazenaMotion.LONG, easing = KhazenaMotion.EmphasizedDecelerate), expandFrom = Alignment.Top),
            exit = fadeOut(tween(KhazenaMotion.MEDIUM)) + shrinkVertically(tween(KhazenaMotion.LONG, easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top),
        ) {
            Column(Modifier.padding(bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SectionHeader(stringResource(Res.string.search_recent), stringResource(Res.string.search_clear_all)) { onAction(SearchAction.OnClearRecent) }
                FlowRow(
                    Modifier.animateContentSize(tween(KhazenaMotion.MEDIUM, easing = FastOutSlowInEasing)),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    shownRecent.forEach { term ->
                        key(term) {
                            RecentChip(term, onSearch = { onAction(SearchAction.OnSearchTerm(term)) }, onRemove = { onAction(SearchAction.OnRemoveRecent(term)) })
                        }
                    }
                }
                Text(stringResource(Res.string.search_recent_note), style = type.bodyS.copy(fontSize = 11.sp), color = colors.textPlaceholder)
            }
        }
        LoadStateContent(
            state = state.start.content,
            onRetry = { onAction(SearchAction.OnRetry) },
            empty = {},
            loading = { StartSkeleton() },
        ) { start ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (start.trending.isNotEmpty()) {
                    SectionHeader(stringResource(Res.string.search_trending, start.city.localized()))
                    Trending(start.trending) { onAction(SearchAction.OnSearchTerm(it)) }
                    Spacer(Modifier.height(4.dp))
                }
                SectionHeader(stringResource(Res.string.search_categories), stringResource(Res.string.search_see_all)) { onAction(SearchAction.OnSeeAllCategories) }
                CategoryGrid(start.categories) { onAction(SearchAction.OnCategoryClick(it)) }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, link: String? = null, onLink: () -> Unit = {}) = Row(
    Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(title, style = KhazenaTheme.typography.headingH4, color = KhazenaTheme.colors.textPrimary, modifier = Modifier.weight(1f).semantics { heading() })
    if (link != null) {
        Text(
            link,
            style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline),
            color = KhazenaTheme.colors.textPrimary,
            modifier = Modifier.textClickable(onClick = onLink),
        )
    }
}

@Composable
private fun RecentChip(term: String, onSearch: () -> Unit, onRemove: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.height(38.dp).clip(KhazenaRadius.pill).background(colors.surfaceCard).border(1.dp, colors.borderDefault, KhazenaRadius.pill)
            .clickable(role = Role.Button, onClick = onSearch).padding(start = 12.dp, end = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(KhazenaIcons.ClockLine), null, Modifier.size(15.dp), tint = colors.iconMuted)
        Text(term, style = KhazenaTheme.typography.labelSMedium, color = colors.textPrimary, maxLines = 1)
        Box(
            Modifier.size(20.dp).clip(CircleShape).background(colors.surfaceTile).clickable(role = Role.Button, onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.X), stringResource(Res.string.search_remove_recent, term), Modifier.size(10.dp), tint = colors.textSecondary)
        }
    }
}

@Composable
private fun Trending(trends: List<TrendingSearch>, onSearch: (String) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(6.dp)) {
        trends.forEachIndexed { index, trend ->
            if (index > 0) HorizontalDivider(color = colors.borderDefault, thickness = 1.dp)
            val term = trend.term.localized()
            Row(
                Modifier.fillMaxWidth().clip(KhazenaRadius.sm).clickable(role = Role.Button) { onSearch(term) }.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(32.dp).background(if (index == 0) colors.blockSun else colors.surfaceBackground, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${index + 1}", style = type.labelMSemiBold.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(term, style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1)
                    Text(stringResource(Res.string.search_trend_meta, trend.maxDiscountPercent, trend.placeCount), style = type.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary, maxLines = 1)
                }
                Icon(painterResource(KhazenaIcons.CaretRightLine), null, Modifier.size(16.dp), tint = colors.iconMuted)
            }
        }
    }
}

@Composable
private fun CategoryGrid(categories: List<SearchCategory>, onCategory: (String) -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    categories.chunked(4).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            row.forEach { category ->
                val art = demoPhoto(category.imageKey)
                KhazenaCategoryTile(
                    art = if (art != null) painterResource(art) else placeholderPhoto(0),
                    label = category.name.localized(),
                    onClick = { onCategory(category.id) },
                )
            }
        }
    }
}

@Composable
private fun StartSkeleton() = KhazenaShimmer(stringResource(CoreRes.string.loading)) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        KhazenaSkeleton(Modifier.size(220.dp, 22.dp))
        KhazenaSkeleton(Modifier.fillMaxWidth().height(226.dp), KhazenaRadius.card)
        KhazenaSkeleton(Modifier.size(180.dp, 22.dp))
        KhazenaSkeleton(Modifier.fillMaxWidth().height(170.dp), KhazenaRadius.card)
    }
}

// ---------- Results (Figma 03b) and no results (03c) ----------

@Composable
private fun ResultsContent(state: SearchState, start: SearchStart?, onAction: (SearchAction) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        // Figma 03c drops the filters when nothing matches the word itself; they stay while one is on, so it can be turned off.
        val filtersOn = with(state.filters) { openNow || nearestFirst || ratedFourPlus }
        AnimatedVisibility(state.results !is LoadState.Empty || filtersOn, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            Filters(state, onAction)
        }
        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = KhazenaSpacing.screenMargin).padding(bottom = TabBarClearance)) {
            LoadStateContent(
                state = state.results,
                onRetry = { onAction(SearchAction.OnRetry) },
                empty = { NoResults(state.query.trim(), start, onAction) },
                loading = { ResultsSkeleton() },
            ) { results -> Results(state, results, onAction) }
        }
    }
}

@Composable
private fun Filters(state: SearchState, onAction: (SearchAction) -> Unit) {
    val options = listOf(
        Triple(Res.string.search_filter_open, state.filters.openNow, SearchAction.OnToggleOpenNow),
        Triple(Res.string.search_filter_distance, state.filters.nearestFirst, SearchAction.OnToggleNearest),
        Triple(Res.string.search_filter_rating, state.filters.ratedFourPlus, SearchAction.OnToggleRated),
    )
    LazyRow(
        Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp),
        contentPadding = PaddingValues(horizontal = KhazenaSpacing.screenMargin),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(options) { (label, selected, action) -> KhazenaChip(stringResource(label), selected, { onAction(action) }) }
    }
}

@Composable
private fun Results(state: SearchState, results: SearchResults, onAction: (SearchAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val query = state.query.trim()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                pluralStringResource(Res.plurals.search_result_count, results.count, results.count, query),
                style = type.labelXSMedium,
                color = colors.textSecondary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stringResource(if (state.filters.nearestFirst) Res.string.search_sort_nearest else Res.string.search_sort_discount),
                style = type.labelXSMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
            )
        }
        results.topMatch?.let { top ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.search_top_match), style = type.headingH4, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                KhazenaTag(stringResource(Res.string.search_exact_match), type = TagType.Verified)
            }
            TopMatch(top, Modifier.revealOnAppear(0)) { onAction(SearchAction.OnResultClick(top.storeId)) }
            Spacer(Modifier.height(4.dp))
        }
        if (results.others.isNotEmpty()) {
            if (results.topMatch != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.search_more_results), style = type.headingH4, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                    Text(
                        stringResource(if (state.filters.nearestFirst) Res.string.search_more_by_distance else Res.string.search_more_by_discount),
                        style = type.bodyS.copy(fontSize = 12.sp),
                        color = colors.textSecondary,
                    )
                }
            }
            results.others.forEachIndexed { index, result ->
                ResultRow(result, Modifier.revealOnAppear(index + 1)) { onAction(SearchAction.OnResultClick(result.storeId)) }
            }
        }
    }
}

@Composable
private fun SearchResult.meta(): String = listOfNotNull(category.localized(), matchedItem?.localized(), formatDistance(distanceKm)).joinToString(" · ")

@Composable
private fun SearchResult.photo() = demoPhoto(photoKey)?.let { painterResource(it) } ?: placeholderPhoto(0)

@Composable
private fun ResultRow(result: SearchResult, modifier: Modifier = Modifier, onClick: () -> Unit) = KhazenaPlaceRow(
    photo = result.photo(),
    title = result.name.localized(),
    meta = result.meta(),
    modifier = modifier,
    discountLabel = stringResource(Res.string.search_save, result.discountPercent),
    rating = "${result.rating} (${result.reviewCount})",
    onClick = onClick,
)

// The "Top match" card: the place's photo across the top, then the same facts as a result row.
@Composable
private fun TopMatch(result: SearchResult, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).clickable(role = Role.Button, onClick = onClick).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box {
            Image(result.photo(), null, Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
            KhazenaTag(stringResource(Res.string.search_save, result.discountPercent), Modifier.padding(10.dp), size = TagSize.M)
        }
        Row(Modifier.padding(horizontal = 4.dp).padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(result.name.localized(), style = type.labelXLBold, color = colors.textPrimary, maxLines = 1)
                Text(result.meta(), style = type.labelSMedium, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(KhazenaIcons.StarSmall), null, Modifier.size(12.dp))
                Text("${result.rating} (${result.reviewCount})", style = type.labelXSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoResults(query: String, start: SearchStart?, onAction: (SearchAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp).clip(KhazenaRadius.block).background(colors.surfaceCard).padding(10.dp).revealOnAppear(0),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NoMatchArt()
        Column(Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(Res.string.search_empty_title, query), style = type.headingH3, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            Text(
                stringResource(Res.string.search_empty_body, start?.city?.localized().orEmpty()),
                style = type.bodyM.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = colors.textSecondary,
            )
            val suggestions = start?.suggestions.orEmpty()
            if (suggestions.isNotEmpty()) {
                Text(stringResource(Res.string.search_try).uppercase(), style = type.monoKicker, color = colors.textSecondary, modifier = Modifier.padding(top = 6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { suggestion ->
                        val term = suggestion.localized()
                        Text(
                            term,
                            style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                            modifier = Modifier.clip(KhazenaRadius.pill).background(colors.surfaceTile)
                                .clickable(role = Role.Button) { onAction(SearchAction.OnSearchTerm(term)) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        )
                    }
                }
            }
            KhazenaButton(stringResource(Res.string.search_categories), { onAction(SearchAction.OnSeeAllCategories) }, Modifier.fillMaxWidth().padding(top = 8.dp))
        }
    }
}

// Figma 03c "No match" art: two place cards behind a magnifier showing 0, on violet.
@Composable
private fun NoMatchArt() {
    val colors = KhazenaTheme.colors
    Box(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)).background(colors.blockViolet), contentAlignment = Alignment.Center) {
        Box(Modifier.size(330.dp, 160.dp)) {
            listOf(Triple(30, 42, -8f), Triple(196, 58, 6f)).forEach { (x, y, angle) ->
                Row(
                    Modifier.padding(start = x.dp, top = y.dp).size(110.dp, 64.dp).rotate(angle)
                        .background(colors.surfaceCard.copy(alpha = 0.22f), RoundedCornerShape(14.dp)).padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.size(28.dp).background(colors.surfaceCard.copy(alpha = 0.35f), RoundedCornerShape(8.dp)))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(46.dp, 7.dp).background(colors.blockInk.copy(alpha = 0.45f), KhazenaRadius.pill))
                        Box(Modifier.size(32.dp, 6.dp).background(colors.surfaceCard.copy(alpha = 0.45f), KhazenaRadius.pill))
                    }
                }
            }
            Box(
                Modifier.padding(start = 128.dp, top = 30.dp).size(76.dp).border(10.dp, colors.surfaceBackground, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("0", style = KhazenaTheme.typography.headingH2, color = colors.blockSun)
            }
            Box(Modifier.padding(start = 196.dp, top = 98.dp).size(14.dp, 44.dp).rotate(-45f).background(colors.blockSun, KhazenaRadius.pill))
            Box(Modifier.padding(start = 26.dp, top = 30.dp).size(20.dp, 7.dp).rotate(30f).background(colors.blockSun, KhazenaRadius.pill))
            Box(Modifier.padding(start = 290.dp, top = 30.dp).size(16.dp, 7.dp).rotate(-30f).background(colors.blockEmber, KhazenaRadius.pill))
            Box(Modifier.padding(start = 284.dp, top = 132.dp).size(22.dp, 8.dp).rotate(20f).background(colors.surfaceBackground, KhazenaRadius.pill))
            Text(
                stringResource(Res.string.search_empty_badge).uppercase(),
                style = KhazenaTheme.typography.monoKicker,
                color = colors.textPrimary,
                maxLines = 1,
                modifier = Modifier.padding(start = 20.dp, top = 112.dp).rotate(-8f).clip(KhazenaRadius.pill).background(colors.blockEmber)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun ResultsSkeleton() = KhazenaShimmer(stringResource(CoreRes.string.loading)) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        KhazenaSkeleton(Modifier.size(180.dp, 16.dp))
        KhazenaSkeleton(Modifier.fillMaxWidth().height(219.dp), KhazenaRadius.card)
        repeat(3) { KhazenaSkeleton(Modifier.fillMaxWidth().height(86.dp), KhazenaRadius.card) }
    }
}
