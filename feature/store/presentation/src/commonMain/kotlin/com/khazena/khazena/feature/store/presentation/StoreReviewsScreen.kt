package com.khazena.khazena.feature.store.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.animateScrollToCenter
import com.khazena.khazena.core.designsystem.component.ButtonSize
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.feature.store.domain.ReviewSort
import khazena.core.presentation.generated.resources.back
import khazena.core.presentation.generated.resources.loading
import khazena.core.presentation.generated.resources.try_again
import khazena.feature.store.presentation.generated.resources.Res
import khazena.feature.store.presentation.generated.resources.store_load_more_failed
import khazena.feature.store.presentation.generated.resources.store_no_reviews
import khazena.feature.store.presentation.generated.resources.store_reviews_title
import khazena.feature.store.presentation.generated.resources.store_tab_reviews
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

private const val LOAD_AHEAD = 4

@Composable
fun StoreReviewsRoot(onBack: () -> Unit, viewModel: StoreReviewsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StoreReviewsScreen(state) { action ->
        if (action == StoreReviewsAction.OnBackClick) onBack()
        viewModel.onAction(action)
    }
}

@Composable
fun StoreReviewsScreen(state: StoreReviewsState, onAction: (StoreReviewsAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val list = rememberLazyListState()
    val scrolled by remember { derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 0 } }
    val reviews = (state.reviews as? LoadState.Data)?.value
    val store = (state.store.content as? LoadState.Data)?.value

    // Asks for the next page a few cards before the end, so scrolling rarely meets the loading row.
    LaunchedEffect(list) {
        snapshotFlow {
            val info = list.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - LOAD_AHEAD
        }
            .distinctUntilChanged()
            .filter { it }
            .collect { onAction(StoreReviewsAction.OnLoadMore) }
    }
    // A new sort starts from its first review, with the chips still in view.
    LaunchedEffect(state.sort) { if (list.firstVisibleItemIndex > 1) list.scrollToItem(1) }

    Column(Modifier.fillMaxSize().background(colors.surfaceBackground)) {
        KhazenaTopBar(
            title = store?.let { stringResource(Res.string.store_tab_reviews, it.reviewCount) } ?: stringResource(Res.string.store_reviews_title),
            backLabel = stringResource(CoreRes.string.back),
            onBack = { onAction(StoreReviewsAction.OnBackClick) },
            modifier = Modifier.statusBarsPadding(),
            scrolled = scrolled,
            backStyle = IconButtonStyle.Paper,
        )
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = KhazenaSpacing.screenMargin,
                end = KhazenaSpacing.screenMargin,
                top = 8.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "summary") {
                if (store != null) {
                    RatingSummary(store)
                } else {
                    KhazenaShimmer(stringResource(CoreRes.string.loading)) {
                        KhazenaSkeleton(Modifier.fillMaxWidth().height(132.dp), KhazenaRadius.card)
                    }
                }
            }
            item(key = "sort") { SortRow(state.sort) { onAction(StoreReviewsAction.OnSortClick(it)) } }
            if (reviews == null) {
                item(key = "state") {
                    LoadStateContent(
                        state = state.reviews,
                        onRetry = { onAction(StoreReviewsAction.OnRetry) },
                        empty = { NoReviews() },
                        loading = { ReviewSkeletons(3) },
                    ) {}
                }
            } else {
                items(reviews, key = { it.id }) { review -> StoreReviewCard(review, Modifier.animateItem()) }
                when {
                    state.isLoadingMore -> item(key = "more") { ReviewSkeletons(1) }
                    state.loadMoreFailed -> item(key = "more-failed") { LoadMoreFailed { onAction(StoreReviewsAction.OnLoadMore) } }
                }
            }
        }
    }
}

@Composable
private fun SortRow(sort: ReviewSort, onSort: (ReviewSort) -> Unit) {
    val row = rememberLazyListState()
    LaunchedEffect(sort) { row.animateScrollToCenter(sort.ordinal) }
    LazyRow(
        Modifier.fillMaxWidth().selectableGroup(),
        state = row,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(ReviewSort.entries) { option -> SortChip(stringResource(option.label), option == sort) { onSort(option) } }
    }
}

@Composable
private fun ReviewSkeletons(count: Int) = KhazenaShimmer(stringResource(CoreRes.string.loading)) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(count) { KhazenaSkeleton(Modifier.fillMaxWidth().height(150.dp), KhazenaRadius.card) }
    }
}

@Composable
private fun NoReviews() = Text(
    stringResource(Res.string.store_no_reviews),
    style = KhazenaTheme.typography.bodyM,
    color = KhazenaTheme.colors.textSecondary,
    textAlign = TextAlign.Center,
    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
)

@Composable
private fun LoadMoreFailed(onRetry: () -> Unit) = Column(
    Modifier.fillMaxWidth().padding(vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
) {
    Text(stringResource(Res.string.store_load_more_failed), style = KhazenaTheme.typography.bodyS, color = KhazenaTheme.colors.textSecondary)
    Box { KhazenaButton(stringResource(CoreRes.string.try_again), onRetry, variant = ButtonVariant.Secondary, size = ButtonSize.S) }
}
