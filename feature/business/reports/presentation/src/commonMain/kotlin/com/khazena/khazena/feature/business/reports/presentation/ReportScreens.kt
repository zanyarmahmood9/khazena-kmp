package com.khazena.khazena.feature.business.reports.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.animateScrollToCenter
import com.khazena.khazena.core.designsystem.bleedHorizontally
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaStateCard
import com.khazena.khazena.core.designsystem.component.KhazenaStars
import com.khazena.khazena.core.designsystem.component.KhazenaTextLink
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.component.StateTone
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.slideByIndex
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatShortDate
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.reports.domain.PriceReport
import com.khazena.khazena.feature.business.reports.domain.ReportReview
import com.khazena.khazena.feature.business.reports.domain.StoreReviews
import khazena.core.presentation.generated.resources.coming_soon
import khazena.feature.business.reports.presentation.generated.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

// B04b, B04c: pushed screens keep the bar clear of the home indicator only; there is no tab bar under them.
private val PushedClearance = 32.dp

@Composable
fun ReportReviewsRoot(onBack: () -> Unit, viewModel: ReportReviewsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.messagesFlow) { toast.show(it) }
    ReportReviewsScreen(state, toast, onBack, viewModel::onFilterSelect, viewModel::onRetry, viewModel::onRefresh)
}

@Composable
fun ReportReviewsScreen(
    state: ReportReviewsState,
    toastState: MessageToastState,
    onBack: () -> Unit,
    onFilterSelect: (Int) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
) {
    StateScreen(
        state = state.content,
        onRefresh = onRefresh,
        onRetry = onRetry,
        toastState = toastState,
        bottomClearance = PushedClearance,
        topBar = { scrolled ->
            KhazenaTopBar(stringResource(Res.string.reports_reviews_title), stringResource(Res.string.reports_back), onBack, scrolled = scrolled, backStyle = IconButtonStyle.White)
        },
        empty = {
            KhazenaStateCard(
                icon = KhazenaIcons.StarBold,
                badge = stringResource(Res.string.reports_no_data_yet),
                title = stringResource(Res.string.reports_reviews_empty_title),
                body = stringResource(Res.string.reports_reviews_empty_body),
                tone = StateTone.Sun,
            )
        },
    ) { reviews -> ReviewsContent(reviews, state.filter, onFilterSelect) }
}

@Composable
private fun ReviewsContent(data: StoreReviews, filter: Int, onFilterSelect: (Int) -> Unit) {
    val colors = KhazenaTheme.colors
    val rating = formatRating(data.rating)
    Row(
        Modifier.fillMaxWidth().revealOnAppear(0).clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(rating, style = ReportType.number.copy(fontSize = 40.sp), color = colors.textPrimary)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PartialStars(data.rating, stringResource(Res.string.reports_stars_description, rating), 16.dp, gap = 2.dp)
            Text(
                stringResource(
                    Res.string.reports_reviews_new,
                    pluralStringResource(Res.plurals.reports_reviews_count, data.total, data.total),
                    data.newThisMonth,
                    stringResource(Res.string.reports_this_month),
                ),
                style = ReportType.body,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    val filters = listOf(
        stringResource(Res.string.reports_filter_all) to data.total,
        stringResource(Res.string.reports_five_stars) to data.breakdown[0],
        stringResource(Res.string.reports_four_stars) to data.breakdown[1],
        stringResource(Res.string.reports_three_stars_or_less) to data.breakdown[2],
    )
    val chips = rememberLazyListState()
    // Centre the picked chip, so tapping one near either edge brings its neighbours into view.
    LaunchedEffect(filter) { chips.animateScrollToCenter(filter) }
    LazyRow(
        Modifier.bleedHorizontally(KhazenaSpacing.screenMargin).revealOnAppear(1).selectableGroup(),
        state = chips,
        contentPadding = PaddingValues(horizontal = KhazenaSpacing.screenMargin),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(filters) { index, (label, count) -> CountChip(label, count, index == filter) { onFilterSelect(index) } }
    }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    AnimatedContent(
        targetState = filter,
        transitionSpec = { slideByIndex(initialState, targetState, rtl) },
        label = "reviews-filter",
    ) { shown ->
        val reviews = data.reviews.filter {
            when (shown) {
                1 -> it.rating == 5
                2 -> it.rating == 4
                3 -> it.rating <= 3
                else -> true
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (reviews.isEmpty()) {
                Text(
                    stringResource(Res.string.reports_no_reviews_here),
                    style = KhazenaTheme.typography.bodyM,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = 24.dp).revealOnAppear(0),
                )
            }
            reviews.forEachIndexed { index, review ->
                androidx.compose.runtime.key(review.id) { ReviewCard(review, index, Modifier.revealOnAppear(index + 2)) }
            }
        }
    }
}

@Composable
private fun CountChip(label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val fill by animateColorAsState(if (selected) colors.blockInk else colors.surfaceCard, tween(KhazenaMotion.SHORT), label = "chip")
    val ink by animateColorAsState(if (selected) colors.textOnDark else colors.textPrimary, tween(KhazenaMotion.SHORT), label = "chip-ink")
    val countInk by animateColorAsState(if (selected) colors.blockSun else colors.textSecondary, tween(KhazenaMotion.SHORT), label = "chip-count")
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .pressScale(interaction)
            .height(34.dp)
            .clip(KhazenaRadius.pill)
            .background(fill)
            .selectable(selected, interaction, null, role = Role.Tab, onClick = rememberHapticClick(haptic = !selected, onClick = onClick))
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = ReportType.label, color = ink, maxLines = 1)
        Text("$count", style = ReportType.kicker, color = countInk, maxLines = 1)
    }
}

@Composable
private fun ReviewCard(review: ReportReview, index: Int, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val (avatar, initials) = when (index % 3) {
        0 -> colors.blockViolet to colors.textOnViolet
        1 -> colors.blockSun to colors.textPrimary
        else -> colors.blockEmber to colors.textOnViolet
    }
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(avatar, CircleShape), contentAlignment = Alignment.Center) {
                Text(review.initials, style = ReportType.strong.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), color = initials, maxLines = 1)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(review.author, style = ReportType.strong, color = colors.textPrimary, maxLines = 1)
                VerifiedLine(stringResource(Res.string.reports_verified_visit, daysAgo(review.daysAgo)))
            }
            KhazenaStars(review.rating, stringResource(Res.string.reports_stars_description, "${review.rating}"), size = 14.dp)
        }
        val text = review.text.localized()
        if (text.isNotBlank()) Text(text, style = ReportType.body.copy(fontSize = 14.sp), color = colors.textPrimary)
    }
}

@Composable
private fun VerifiedLine(text: String) {
    val colors = KhazenaTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(KhazenaIcons.CheckLine), null, Modifier.size(12.dp), tint = colors.statusLive)
        Text(text, style = ReportType.body.copy(fontSize = 12.sp), color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun daysAgo(days: Int): String = when {
    days <= 0 -> stringResource(Res.string.reports_today)
    days < 7 -> pluralStringResource(Res.plurals.reports_days_ago, days, days)
    else -> pluralStringResource(Res.plurals.reports_weeks_ago, days / 7, days / 7)
}

@Composable
fun PriceReportRoot(
    onBack: () -> Unit,
    onEditService: (String) -> Unit,
    onContactSupport: () -> Unit,
    viewModel: PriceReportViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.messagesFlow) { toast.show(it) }
    PriceReportScreen(
        state = state,
        toastState = toast,
        onBack = onBack,
        onUpdatePrice = onEditService,
        // Replying to the member has no design yet.
        onExplain = { toast.show(UiText.Resource(CoreRes.string.coming_soon)) },
        onContactSupport = onContactSupport,
        onRetry = viewModel::onRetry,
        onRefresh = viewModel::onRefresh,
    )
}

@Composable
fun PriceReportScreen(
    state: ContentState<PriceReport>,
    toastState: MessageToastState,
    onBack: () -> Unit,
    onUpdatePrice: (String) -> Unit,
    onExplain: () -> Unit,
    onContactSupport: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
) {
    StateScreen(
        state = state,
        onRefresh = onRefresh,
        onRetry = onRetry,
        toastState = toastState,
        bottomClearance = PushedClearance,
        topBar = { scrolled ->
            KhazenaTopBar(stringResource(Res.string.reports_price_report_title), stringResource(Res.string.reports_back), onBack, scrolled = scrolled, backStyle = IconButtonStyle.White)
        },
        empty = {},
    ) { report -> PriceReportContent(report, onUpdatePrice, onExplain, onContactSupport) }
}

@Composable
private fun PriceReportContent(report: PriceReport, onUpdatePrice: (String) -> Unit, onExplain: () -> Unit, onContactSupport: () -> Unit) {
    val colors = KhazenaTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.revealOnAppear(0)) {
        Row(
            Modifier.clip(KhazenaRadius.pill).background(colors.statusDangerTint).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(6.dp).background(colors.statusDanger, CircleShape))
            Text(stringResource(Res.string.reports_price_open, daysAgo(report.reportedDaysAgo)).uppercase(), style = ReportType.kicker, color = colors.textPrimary, maxLines = 1)
        }
        Text(
            stringResource(Res.string.reports_price_headline),
            style = ReportType.number.copy(fontSize = 26.sp),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
    }
    Row(
        Modifier.fillMaxWidth().revealOnAppear(1).clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).background(colors.surfaceTile, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.UserBold), null, Modifier.size(22.dp), tint = colors.textSecondary)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(Res.string.reports_khazena_member), style = ReportType.strong, color = colors.textPrimary)
            VerifiedLine(stringResource(Res.string.reports_visit_at, formatShortDate(report.visitedOn), report.visitedTime))
        }
    }
    Column(
        Modifier.fillMaxWidth().revealOnAppear(2).clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(Res.string.reports_what_they_said).uppercase(), style = ReportType.kicker, color = colors.textSecondary)
        Text(report.note.localized(), style = ReportType.strong.copy(fontWeight = FontWeight.Medium), color = colors.textPrimary)
    }
    Row(
        Modifier.fillMaxWidth().revealOnAppear(3).clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PriceTile(stringResource(Res.string.reports_in_the_app), report.appPriceIqd, stringResource(Res.string.reports_iqd_service, report.serviceName.localized()), colors.surfaceTile, colors.textPrimary, Modifier.weight(1f))
        PriceTile(stringResource(Res.string.reports_at_the_counter), report.counterPriceIqd, stringResource(Res.string.reports_iqd_receipt, report.receiptCode), colors.blockInk, colors.textOnDark, Modifier.weight(1f))
    }
    Row(
        Modifier.fillMaxWidth().revealOnAppear(4).clip(RoundedCornerShape(18.dp)).background(colors.surfaceTile).padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(KhazenaIcons.ShieldCheck), null, Modifier.size(20.dp), tint = colors.textPrimary)
        Text(stringResource(Res.string.reports_privacy), style = ReportType.body, color = colors.textPrimary)
    }
    Spacer(Modifier.height(4.dp))
    Column(Modifier.revealOnAppear(5), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        KhazenaButton(stringResource(Res.string.reports_update_price), { onUpdatePrice(report.serviceId) }, Modifier.fillMaxWidth())
        KhazenaButton(stringResource(Res.string.reports_explain_price), onExplain, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary)
        Spacer(Modifier.height(4.dp))
        KhazenaTextLink(stringResource(Res.string.reports_contact_support), onContactSupport)
    }
}

@Composable
private fun PriceTile(kicker: String, amount: Long, caption: String, background: Color, ink: Color, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(background).padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(kicker.uppercase(), style = ReportType.tiny, color = ink, maxLines = 1)
        Text(formatGrouped(amount), style = ReportType.number.copy(fontSize = 24.sp), color = ink, maxLines = 1)
        Text(caption, style = ReportType.body.copy(fontSize = 11.sp), color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Start)
    }
}

@Preview(name = "B04b Reviews", widthDp = 390, heightDp = 844)
@Composable
private fun ReviewsPreview() = KhazenaTheme {
    val reviews = listOf(
        ReportReview("1", "Lana K.", "LK", 5, LocalizedText("", "Great kebab and the 30% came off straight away at the counter. Staff were quick.", ""), 2),
        ReportReview("2", "Hiwa M.", "HM", 4, LocalizedText("", "Good food, a bit busy on Friday night so we waited for a table.", ""), 4),
        ReportReview("3", "Sara D.", "SD", 3, LocalizedText("", "Food was fine but the soup was cold when it arrived.", ""), 7),
    )
    ReportReviewsScreen(
        ReportReviewsState(ContentState(LoadState.Data(StoreReviews(4.8, 12, listOf(92, 25, 9), reviews)))),
        rememberMessageToastState(),
        {}, {}, {}, {},
    )
}

@Preview(name = "B04c Price report", widthDp = 390, heightDp = 844)
@Composable
private fun PriceReportPreview() = KhazenaTheme {
    PriceReportScreen(
        ContentState(LoadState.Data(previewReport.openPriceReports.first().copy(note = LocalizedText("", "“The Chicken Kebab Platter was 15,000 at the counter, but the app shows 12,000.”", "")))),
        rememberMessageToastState(),
        {}, {}, {}, {}, {}, {},
    )
}
