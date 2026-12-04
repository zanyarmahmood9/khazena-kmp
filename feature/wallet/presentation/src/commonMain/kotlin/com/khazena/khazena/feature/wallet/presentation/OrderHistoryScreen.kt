package com.khazena.khazena.feature.wallet.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.animateScrollToCenter
import com.khazena.khazena.core.designsystem.bleedHorizontally
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaChip
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaStateCard
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.component.StateTone
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.slideByIndex
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.formatMonthYear
import com.khazena.khazena.core.presentation.formatShortDate
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.placeholderPhoto
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.wallet.domain.OrderHistory
import com.khazena.khazena.feature.wallet.domain.Visit
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.loading
import khazena.feature.wallet.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OrderHistoryRoot(onBack: () -> Unit, onOpenVisit: (String) -> Unit, viewModel: OrderHistoryViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    OrderHistoryScreen(state) { action ->
        when (action) {
            OrderHistoryAction.OnBack -> onBack()
            is OrderHistoryAction.OnVisitClick -> onOpenVisit(action.id)
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun OrderHistoryScreen(state: OrderHistoryState, onAction: (OrderHistoryAction) -> Unit) {
    StateScreen(
        state = state.content,
        onRefresh = { onAction(OrderHistoryAction.OnRefresh) },
        onRetry = { onAction(OrderHistoryAction.OnRetry) },
        toastState = rememberMessageToastState(),
        bottomClearance = 32.dp,
        topBar = { scrolled ->
            KhazenaTopBar(
                title = stringResource(Res.string.order_title),
                backLabel = stringResource(Res.string.receipt_back),
                onBack = { onAction(OrderHistoryAction.OnBack) },
                scrolled = scrolled,
            )
        },
        loading = { OrderHistorySkeleton() },
        empty = {
            KhazenaStateCard(
                icon = KhazenaIcons.ReceiptBold,
                badge = stringResource(Res.string.order_empty_badge),
                title = stringResource(Res.string.order_empty_title),
                body = stringResource(Res.string.order_empty_body),
                tone = StateTone.Sun,
            )
        },
    ) { history ->
        Summary(history, Modifier.revealOnAppear(0))
        // "All" first, then each category; the index drives chip scrolling and the slide direction.
        val order = remember(history) { listOf<String?>(null) + history.categories.map { it.id } }
        val selectedId = state.categoryId?.takeIf { it in order }
        CategoryChips(history, selectedId, order.indexOf(selectedId), Modifier.revealOnAppear(1)) { onAction(OrderHistoryAction.OnCategoryClick(it)) }
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        AnimatedContent(
            targetState = selectedId,
            transitionSpec = { slideByIndex(order.indexOf(initialState), order.indexOf(targetState), rtl) },
            label = "order-history-category",
        ) { categoryId ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                history.months(categoryId).forEachIndexed { index, month ->
                    Row(Modifier.padding(top = 8.dp).revealOnAppear(index), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            formatMonthYear(month.firstDay),
                            style = KhazenaTheme.typography.headingH4,
                            color = KhazenaTheme.colors.textPrimary,
                            modifier = Modifier.weight(1f).semantics { heading() },
                        )
                        Text(
                            stringResource(Res.string.order_month_saved, formatIqd(month.savedIqd)),
                            style = KhazenaTheme.typography.labelXSMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = KhazenaTheme.colors.statusSuccess,
                        )
                    }
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .revealOnAppear(index)
                            .clip(KhazenaRadius.card)
                            .background(KhazenaTheme.colors.surfaceCard)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        month.visits.forEachIndexed { i, visit ->
                            if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 6.dp), thickness = 1.dp, color = KhazenaTheme.colors.borderDefault)
                            HistoryRow(visit, i) { onAction(OrderHistoryAction.OnVisitClick(visit.id)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Summary(history: OrderHistory, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Row(
        modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.blockInk).padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        SummaryStat(formatGrouped(history.visitCount.toLong()), stringResource(Res.string.order_visits), colors.textOnDark, Modifier.weight(1f))
        SummaryStat(formatGrouped(history.savedIqd), stringResource(Res.string.order_saved), colors.blockSun, Modifier.weight(1f))
        SummaryStat(formatGrouped(history.spentIqd), stringResource(Res.string.order_spent), colors.textOnDark, Modifier.weight(1f))
    }
}

@Composable
private fun SummaryStat(value: String, label: String, valueColor: Color, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, style = KhazenaTheme.typography.labelXLBold.copy(lineHeight = 22.sp), color = valueColor, maxLines = 1)
        Text(
            label,
            style = KhazenaTheme.typography.labelXSMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
            color = Color.White.copy(alpha = 0.6f),
            maxLines = 1,
        )
    }
}

@Composable
private fun CategoryChips(history: OrderHistory, selected: String?, selectedIndex: Int, modifier: Modifier = Modifier, onSelect: (String?) -> Unit) {
    val chips = rememberLazyListState()
    // Centre the picked chip, so tapping one near either edge brings its neighbours into view.
    LaunchedEffect(selectedIndex) { chips.animateScrollToCenter(selectedIndex.coerceAtLeast(0)) }
    // Bleeds to the screen edges so the chips scroll under the margin.
    LazyRow(
        modifier.fillMaxWidth().bleedHorizontally(KhazenaSpacing.screenMargin).selectableGroup(),
        state = chips,
        contentPadding = PaddingValues(horizontal = KhazenaSpacing.screenMargin),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            KhazenaChip(stringResource(Res.string.order_all), selected = selected == null, onClick = { onSelect(null) })
        }
        items(history.categories, key = { it.id }) { category ->
            KhazenaChip(category.name.localized(), selected = selected == category.id, onClick = { onSelect(category.id) })
        }
    }
}

@Composable
private fun HistoryRow(visit: Visit, index: Int, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        Modifier.fillMaxWidth().clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val photo = demoPhoto(visit.photoKey)
        Image(
            if (photo != null) painterResource(photo) else placeholderPhoto(index),
            null,
            Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(visit.storeName.localized(), style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${formatShortDate(visit.date)} · ${visit.summary.localized()}",
                style = type.bodyS.copy(fontSize = 12.sp),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(formatGrouped(visit.paidIqd), style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1)
            Text(
                "⁦−" + formatGrouped(visit.savedIqd) + "⁩",
                style = type.labelXSMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.statusSuccess,
                maxLines = 1,
            )
        }
    }
}

// Same frame as the loaded page (summary, chips, a month of rows) so content fades in without moving.
@Composable
private fun OrderHistorySkeleton() {
    KhazenaShimmer(stringResource(CoreRes.string.loading)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            KhazenaSkeleton(Modifier.fillMaxWidth().height(74.dp), KhazenaRadius.card)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(52, 110, 76, 96).forEach { KhazenaSkeleton(Modifier.size(width = it.dp, height = 36.dp), KhazenaRadius.pill) }
            }
            KhazenaSkeleton(Modifier.padding(top = 8.dp).size(width = 150.dp, height = 22.dp))
            Column(
                Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(KhazenaTheme.colors.surfaceCard).padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                repeat(4) {
                    Row(Modifier.fillMaxWidth().height(62.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        KhazenaSkeleton(Modifier.size(46.dp), RoundedCornerShape(14.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            KhazenaSkeleton(Modifier.size(width = 110.dp, height = 13.dp))
                            KhazenaSkeleton(Modifier.size(width = 90.dp, height = 11.dp))
                        }
                    }
                }
            }
        }
    }
}
