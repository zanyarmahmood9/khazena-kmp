package com.khazena.khazena.feature.business.reports.presentation

import kotlin.math.roundToInt
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.loading
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaLoadingSlot
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSegmentedControl
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.reports.domain.ChartUnit
import com.khazena.khazena.feature.business.reports.domain.DateRange
import com.khazena.khazena.feature.business.reports.domain.PriceReport
import com.khazena.khazena.feature.business.reports.domain.ReportPeriod
import com.khazena.khazena.feature.business.reports.domain.ReportQuery
import com.khazena.khazena.feature.business.reports.domain.ServiceSales
import com.khazena.khazena.feature.business.reports.domain.StoreReport
import khazena.feature.business.reports.presentation.generated.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReportsRoot(
    onOpenReviews: () -> Unit,
    onOpenPriceReport: (String) -> Unit,
    onScanMember: () -> Unit,
    onEditService: (String) -> Unit,
    viewModel: ReportsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is ReportsEvent.ShowMessage -> toast.show(event.message)
        }
    }
    ReportsScreen(
        state = state,
        toastState = toast,
        onAction = { action ->
            when (action) {
                ReportsAction.OnSeeAllReviewsClick -> onOpenReviews()
                is ReportsAction.OnPriceReportClick -> onOpenPriceReport(action.id)
                ReportsAction.OnScanMemberClick -> onScanMember()
                is ReportsAction.OnEditServiceClick -> onEditService(action.id)
                else -> Unit
            }
            viewModel.onAction(action)
        },
    )
}

private val periods = listOf(ReportPeriod.Today, ReportPeriod.Week, ReportPeriod.Month, ReportPeriod.Year)

@Composable
fun ReportsScreen(state: ReportsState, toastState: MessageToastState, onAction: (ReportsAction) -> Unit) {
    val empty = state.content.content is LoadState.Empty
    StateScreen(
        state = state.content,
        onRefresh = { onAction(ReportsAction.OnRefresh) },
        onRetry = { onAction(ReportsAction.OnRetry) },
        toastState = toastState,
        header = { ReportsHeader(state, empty, onAction) },
        loading = { ReportsSkeleton() },
        empty = { EmptyReports(onAction) },
    ) { report ->
        // The screen stays put on a period change: figures shimmer while loading, then count and grow to the new values.
        KhazenaShimmer(stringResource(CoreRes.string.loading), active = state.isSwitching) {
            CompositionLocalProvider(LocalReportLoading provides state.isSwitching) { Overview(report, state.today, onAction) }
        }
    }
    val shownReport = (state.content.content as? LoadState.Data)?.value
    if (state.openKpi != null && shownReport != null) {
        KpiDetailSheet(
            kpi = state.openKpi,
            report = shownReport,
            onSeeReviews = { onAction(ReportsAction.OnKpiDismiss); onAction(ReportsAction.OnSeeAllReviewsClick) },
            onDismiss = { onAction(ReportsAction.OnKpiDismiss) },
        )
    }
    if (state.openServiceId != null && shownReport != null) {
        ServiceDetailSheet(
            serviceId = state.openServiceId,
            report = shownReport,
            onEditService = { onAction(ReportsAction.OnEditServiceClick(it)) },
            onDismiss = { onAction(ReportsAction.OnServiceDismiss) },
        )
    }
    if (state.isPickingDates) {
        CustomPeriodSheet(
            today = state.today,
            initial = state.customRange ?: ReportQuery.of(ReportPeriod.Custom, state.today).range,
            onApply = { onAction(ReportsAction.OnCustomApply(it)) },
            onDismiss = { onAction(ReportsAction.OnCustomDismiss) },
        )
    }
}

@Composable
private fun ReportsHeader(state: ReportsState, empty: Boolean, onAction: (ReportsAction) -> Unit) {
    val colors = KhazenaTheme.colors
    Column {
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                KhazenaLoadingSlot(
                    value = state.storeName,
                    placeholder = { KhazenaSkeleton(Modifier.size(width = 190.dp, height = 14.dp), KhazenaRadius.pill) },
                ) { name ->
                    // The period half rolls over when the period changes.
                    AnimatedContent(
                        targetState = if (empty) null else state.query,
                        transitionSpec = { fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) },
                        label = "reports-kicker",
                    ) { query ->
                        val period = if (query == null) stringResource(Res.string.reports_no_data_yet) else periodTitle(query)
                        Text(
                            stringResource(Res.string.reports_kicker, name.localized(), period).uppercase(),
                            style = ReportType.kicker,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    stringResource(Res.string.reports_title),
                    style = ReportType.number.copy(fontSize = 30.sp),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
            }
            WhitePill(
                stringResource(Res.string.reports_export),
                { onAction(ReportsAction.OnExportClick) },
                leadingIcon = KhazenaIcons.DownloadSimpleBold,
                textStyle = KhazenaTheme.typography.labelPrice.copy(lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified),
                enabled = state.content.content is LoadState.Data,
            )
        }
        // B04d has no periods to pick until the first visit.
        AnimatedVisibility(
            visible = !empty,
            enter = fadeIn(tween(KhazenaMotion.MEDIUM)) + expandVertically(tween(KhazenaMotion.MEDIUM)),
            exit = fadeOut(tween(KhazenaMotion.SHORT)) + shrinkVertically(tween(KhazenaMotion.MEDIUM)),
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 22.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                KhazenaSegmentedControl(
                    options = listOf(Res.string.reports_period_today, Res.string.reports_period_week, Res.string.reports_period_month, Res.string.reports_period_year)
                        .map { stringResource(it) },
                    selectedIndex = periods.indexOf(state.period),
                    onSelect = { onAction(ReportsAction.OnPeriodSelect(periods[it])) },
                    modifier = Modifier.weight(1f).height(46.dp),
                )
                WhitePill(
                    stringResource(Res.string.reports_custom),
                    { onAction(ReportsAction.OnCustomClick) },
                    leadingIcon = KhazenaIcons.CalendarBold,
                    height = 46.dp,
                    start = 14.dp,
                    end = 14.dp,
                    selected = state.period == ReportPeriod.Custom,
                )
            }
        }
    }
}

@Composable
private fun Overview(report: StoreReport, today: LocalDate, onAction: (ReportsAction) -> Unit) {
    val query = report.query
    val phrase = periodPhrase(query.period)
    Column(Modifier.fillMaxWidth()) {
        VisitsHero(
            kicker = stringResource(Res.string.reports_member_visits, phrase),
            visits = report.totalVisits,
            changePercent = report.visitsChangePercent,
            compared = comparedTo(query, vs = true),
            split = stringResource(Res.string.reports_visits_split, formatGrouped(report.firstTimeMembers.toLong()), formatGrouped(report.returningMembers.toLong())),
            // Today's half-filled bar would drag the line down at the end.
            trend = if (query.range.end == today && report.visits.size > 2) report.visits.dropLast(1) else report.visits,
            modifier = Modifier.revealOnAppear(0),
        )
        Spacer(Modifier.height(14.dp))
        Column(Modifier.revealOnAppear(1), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(formatCompact(rememberCountUp(report.billsIqd)), stringResource(Res.string.reports_bills), formatSignedPercent(report.billsChangePercent), change = report.billsChangePercent) {
                    onAction(ReportsAction.OnKpiClick(ReportKpi.Bills))
                }
                KpiTile(formatCompact(rememberCountUp(report.discountsIqd)), stringResource(Res.string.reports_discounts), formatSignedPercent(report.discountsChangePercent), change = report.discountsChangePercent, changeTone = discountShareTone(report)) {
                    onAction(ReportsAction.OnKpiClick(ReportKpi.Discounts))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val reviews = pluralStringResource(Res.plurals.reports_reviews_count, report.reviewCount, report.reviewCount)
                val ratingTenths = ((report.rating - report.previousRating) * 10).roundToInt()
                val ratingStep = "${kotlin.math.abs(ratingTenths) / 10}.${kotlin.math.abs(ratingTenths) % 10}"
                KpiTile(
                    formatRating(report.rating),
                    stringResource(Res.string.reports_average_rating),
                    "⁦${if (ratingTenths >= 0) "+" else "−"}$ratingStep⁩ · $reviews",
                    change = ratingTenths,
                    changeText = if (ratingTenths == 0) reviews else "$ratingStep · $reviews",
                ) {
                    onAction(ReportsAction.OnKpiClick(ReportKpi.Rating))
                }
                KpiTile(formatGrouped(rememberCountUp(report.savedBy.toLong())), stringResource(Res.string.reports_saved_you), stringResource(Res.string.reports_saves_new, report.newSaves, phrase),
                    // New saves only ever add up, so this reads as a gain: the arrow stands in for the plus.
                    change = report.newSaves,
                    changeText = "${report.newSaves} $phrase",
                ) {
                    onAction(ReportsAction.OnKpiClick(ReportKpi.Saves))
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        ChartSection(report, today, Modifier.revealOnAppear(2))

        if (report.topServices.isNotEmpty()) {
            Spacer(Modifier.height(32.dp))
            ReportSection(stringResource(Res.string.reports_top_services), Modifier.revealOnAppear(3), caption = phrase)
            Spacer(Modifier.height(16.dp))
            TopServicesCard(
                report.topServices,
                { stringResource(Res.string.reports_sold, it) },
                { onAction(ReportsAction.OnServiceClick(it.id)) },
                Modifier.revealOnAppear(4),
            )
        }

        Spacer(Modifier.height(32.dp))
        ReportSection(stringResource(Res.string.reports_reviews_glance), Modifier.revealOnAppear(5)) {
            WhitePill(
                stringResource(Res.string.reports_see_all, report.reviewCount),
                { onAction(ReportsAction.OnSeeAllReviewsClick) },
                trailingIcon = KhazenaIcons.CaretRightBold,
                height = 32.dp,
                start = 14.dp,
                end = 10.dp,
            )
        }
        Spacer(Modifier.height(16.dp))
        ReviewsGlance(report, onAction, Modifier.revealOnAppear(6))

        Spacer(Modifier.height(32.dp))
        ReportSection(stringResource(Res.string.reports_new_vs_returning), Modifier.revealOnAppear(7), caption = phrase)
        Spacer(Modifier.height(16.dp))
        NewVsReturning(report, Modifier.revealOnAppear(8))
    }
}

@Composable
private fun ChartSection(report: StoreReport, today: LocalDate, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val query = report.query
    val unit = query.unit
    val labels = barLabels(query, report.visits.size)
    val peak = report.visits.indexOf(report.visits.maxOrNull() ?: 0)
    // The last bar is still filling when the period runs up to today.
    val live = query.range.end == today
    val title = when (unit) {
        ChartUnit.Hour -> Res.string.reports_visits_by_hour
        ChartUnit.Day -> Res.string.reports_visits_by_day
        ChartUnit.Week -> Res.string.reports_visits_by_week
        ChartUnit.Month -> Res.string.reports_visits_by_month
    }
    val (busiest, soFar) = when (unit) {
        ChartUnit.Hour -> Res.string.reports_busiest_hour to Res.string.reports_so_far_hour
        ChartUnit.Day -> Res.string.reports_busiest_day to Res.string.reports_so_far_day
        ChartUnit.Week -> Res.string.reports_busiest_week to Res.string.reports_so_far_week
        ChartUnit.Month -> Res.string.reports_busiest_month to Res.string.reports_so_far_month
    }
    val legend = buildList {
        add(colors.blockInk to stringResource(Res.string.reports_legend_visits))
        add(colors.blockEmber to stringResource(busiest))
        if (live) add(colors.blockSun to stringResource(soFar))
    }
    Column(modifier) {
        ReportSection(stringResource(title), caption = if (query.period == ReportPeriod.Year) "${query.range.start.year}" else rangeLabel(query.range))
        Spacer(Modifier.height(16.dp))
        VisitsChart(
            values = report.visits,
            axisLabels = labels.axis,
            barLabels = labels.long,
            liveLast = live,
            legend = legend,
            description = stringResource(
                Res.string.reports_chart_description,
                formatGrouped(report.totalVisits.toLong()),
                labels.long.getOrElse(peak) { "" },
                formatGrouped((report.visits.maxOrNull() ?: 0).toLong()),
            ),
        )
    }
}

@Composable
private fun ReviewsGlance(report: StoreReport, onAction: (ReportsAction) -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val query = report.query
    val reviews = pluralStringResource(Res.plurals.reports_reviews_count, report.reviewCount, report.reviewCount)
    val rating = formatRating(report.rating)
    val previous = formatRating(report.previousRating)
    val change = when {
        report.rating > report.previousRating -> stringResource(Res.string.reports_rating_up, previous, comparedTo(query, vs = false))
        report.rating < report.previousRating -> stringResource(Res.string.reports_rating_down, previous, comparedTo(query, vs = false))
        else -> stringResource(Res.string.reports_rating_same, comparedTo(query, vs = false))
    }
    ReportCard(modifier) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(rating, style = ReportType.number.copy(fontSize = 44.sp), color = colors.textPrimary)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PartialStars(report.rating, stringResource(Res.string.reports_stars_description, rating), 18.dp)
                    Text(
                        stringResource(Res.string.reports_reviews_new, reviews, report.newReviews, periodPhrase(query.period)),
                        style = ReportType.body,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            ChangePill(report.rating - report.previousRating, change, change)
            Spacer(Modifier.height(15.dp))
            Divider()
            Spacer(Modifier.height(15.dp))
            RatingBreakdown(report)
            report.openPriceReports.firstOrNull()?.let { priceReport ->
                Spacer(Modifier.height(16.dp))
                Divider()
                Spacer(Modifier.height(16.dp))
                PriceReportRow(report.openPriceReports.size) { onAction(ReportsAction.OnPriceReportClick(priceReport.id)) }
            }
        }
    }
}

@Composable
private fun PriceReportRow(count: Int, onReview: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(colors.statusDangerTint), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.WarningBold), null, Modifier.size(20.dp), tint = colors.statusDanger)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(pluralStringResource(Res.plurals.reports_price_reports, count, count), style = ReportType.strong, color = colors.textPrimary)
            Text(stringResource(Res.string.reports_price_report_body), style = ReportType.body.copy(fontSize = 12.sp), color = colors.textSecondary)
        }
        KhazenaButton(
            stringResource(Res.string.reports_review),
            onReview,
            variant = com.khazena.khazena.core.designsystem.component.ButtonVariant.Dark,
            size = com.khazena.khazena.core.designsystem.component.ButtonSize.S,
            paddingX = 14.dp,
        )
    }
}

@Composable
private fun NewVsReturning(report: StoreReport, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val total = report.totalVisits.coerceAtLeast(1)
    val returningShare by animateFloatAsState(
        report.returningMembers.toFloat() / total,
        tween(KhazenaMotion.LONG + 150, easing = KhazenaMotion.EmphasizedDecelerate),
        label = "returning-share",
    )
    val returningPercent = (report.returningMembers * 100 / total).let { if (report.totalVisits == 0) 0 else it }
    val compared = comparedTo(report.query, vs = false)
    ReportCard(modifier) {
        Column {
            Row {
                CountWithKey(report.returningMembers, colors.blockViolet, stringResource(Res.string.reports_returning_members), Modifier.weight(1f))
                CountWithKey(report.firstTimeMembers, colors.blockSun, stringResource(Res.string.reports_first_time_members), Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ShareBar(1f, colors.blockViolet, 20.dp, modifier = Modifier.weight(returningShare.coerceAtLeast(0.01f)))
                ShareBar(1f, colors.blockSun, 20.dp, index = 1, modifier = Modifier.weight((1f - returningShare).coerceAtLeast(0.01f)))
            }
            Spacer(Modifier.height(6.dp))
            Row {
                LoadingSlot(Modifier.weight(1f)) { Text("$returningPercent%", style = ReportType.tiny, color = colors.textSecondary) }
                LoadingSlot { Text("${100 - returningPercent}%", style = ReportType.tiny, color = colors.textSecondary) }
            }
            Spacer(Modifier.height(16.dp))
            Divider()
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                CameBackRing(report.cameBackPercent)
                LoadingSlot { Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(Res.string.reports_came_back, report.cameBackPercent), style = ReportType.strong, color = colors.textPrimary)
                    val cameBackChange = stringResource(
                        if (report.cameBackPercent >= report.previousCameBackPercent) Res.string.reports_came_back_up else Res.string.reports_came_back_down,
                        report.previousCameBackPercent,
                        compared,
                    )
                    ChangePill(report.cameBackPercent - report.previousCameBackPercent, cameBackChange, cameBackChange)
                } }
            }
        }
    }
}

@Composable
private fun CountWithKey(count: Int, dot: Color, label: String, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LoadingSlot { Text(formatGrouped(rememberCountUp(count.toLong())), style = ReportType.number.copy(fontSize = 34.sp), color = colors.textPrimary) }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).background(dot, CircleShape))
            Text(label, style = ReportType.body, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Same blocks as B04a, so nothing jumps when the numbers land. */
@Composable
private fun ReportsSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        KhazenaSkeleton(Modifier.fillMaxWidth().height(176.dp), RoundedCornerShape(24.dp))
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(2) { KhazenaSkeleton(Modifier.weight(1f).height(107.dp), RoundedCornerShape(20.dp)) }
            }
        }
        Spacer(Modifier.height(18.dp))
        KhazenaSkeleton(Modifier.size(width = 150.dp, height = 22.dp), KhazenaRadius.pill)
        KhazenaSkeleton(Modifier.fillMaxWidth().height(232.dp), RoundedCornerShape(20.dp))
    }
}

/** B04d: a store with no visits yet sees what its reports will hold, and a way to the first scan. */
@Composable
private fun EmptyReports(onAction: (ReportsAction) -> Unit) {
    val colors = KhazenaTheme.colors
    Column {
        Column(Modifier.fillMaxWidth().revealOnAppear(0).clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 18.dp)) {
            EmptyReportsArt()
            Column(Modifier.padding(start = 8.dp, end = 8.dp, top = 18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(Res.string.reports_empty_title), style = ReportType.section, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                Text(stringResource(Res.string.reports_empty_body), style = ReportType.body.copy(fontSize = 14.sp), color = colors.textSecondary)
                Spacer(Modifier.height(10.dp))
                KhazenaButton(
                    stringResource(Res.string.reports_scan_member),
                    { onAction(ReportsAction.OnScanMemberClick) },
                    Modifier.fillMaxWidth(),
                    icon = KhazenaIcons.Scan,
                    iconLeading = true,
                )
            }
        }
        Spacer(Modifier.height(32.dp))
        ReportSection(stringResource(Res.string.reports_what_youll_see), Modifier.revealOnAppear(1))
        Spacer(Modifier.height(16.dp))
        val previews = listOf(
            KhazenaIcons.MoneyBold to Res.string.reports_preview_revenue,
            KhazenaIcons.ChartBar to Res.string.reports_preview_visits,
            KhazenaIcons.Notebook to Res.string.reports_preview_services,
            KhazenaIcons.StarBold to Res.string.reports_preview_reviews,
            KhazenaIcons.UsersThree to Res.string.reports_preview_returning,
        )
        Column(Modifier.fillMaxWidth().revealOnAppear(2).clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(horizontal = 16.dp, vertical = 6.dp)) {
            previews.forEachIndexed { index, (icon, label) ->
                if (index > 0) Divider()
                PreviewRow(icon, label, Modifier.revealOnAppear(3 + index))
            }
        }
    }
}

@Composable
private fun PreviewRow(icon: DrawableResource, label: StringResource, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Row(modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(colors.surfaceTile), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(18.dp), tint = colors.textSecondary)
        }
        Text(stringResource(label), style = ReportType.strong, color = colors.textSecondary, modifier = Modifier.weight(1f))
        Text(stringResource(Res.string.reports_after_first_visit).uppercase(), style = ReportType.tiny, color = colors.textSecondary, maxLines = 1)
    }
}

/** B04d "Graphic": a chart card waiting for data on sun, with the ember zero badge and a "No data yet" tag. */
@Composable
private fun EmptyReportsArt() {
    val colors = KhazenaTheme.colors
    val float = rememberInfiniteTransition(label = "empty-reports")
    val drift by float.animateFloat(-1f, 1f, infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "drift")
    val pulse by float.animateFloat(1f, 1.07f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)).background(colors.blockSun)) {
        Accent(24, 26, 22, colors.blockEmber, 30f, drift)
        Accent(296, 28, 18, colors.blockViolet, -24f, -drift)
        Accent(292, 160, 20, colors.surfaceBackground, 22f, drift)
        Accent(36, 82, 14, colors.blockInk, -18f, -drift)
        Box(
            Modifier
                .offset(x = 75.dp, y = 24.dp)
                .graphicsLayer { translationY = drift * 3.dp.toPx() }
                .rotate(-4f)
                .size(180.dp, 132.dp)
                .background(colors.surfaceCard, RoundedCornerShape(22.dp)),
        ) {
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                listOf(34, 58, 46, 80, 64).forEach { height ->
                    Box(
                        Modifier
                            .size(20.dp, height.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.surfaceTile)
                            .border(1.5.dp, colors.borderStrong, RoundedCornerShape(6.dp)),
                    )
                }
            }
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 19.dp).size(150.dp, 3.dp).background(colors.blockInk, KhazenaRadius.pill))
        }
        Box(
            Modifier
                .offset(x = 232.dp, y = 92.dp)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
                .size(56.dp)
                .background(colors.blockEmber, CircleShape)
                .border(4.dp, colors.blockSun, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("0", style = ReportType.number.copy(fontSize = 28.sp), color = colors.textPrimary)
        }
        Text(
            stringResource(Res.string.reports_no_data_yet).uppercase(),
            style = ReportType.kicker,
            color = colors.textOnDark,
            maxLines = 1,
            modifier = Modifier
                .offset(x = 30.dp, y = 130.dp)
                .rotate(-8f)
                .background(colors.blockInk, KhazenaRadius.pill)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun Accent(x: Int, y: Int, width: Int, color: Color, angle: Float, drift: Float) = Box(
    Modifier
        .offset(x = x.dp, y = y.dp)
        .wrapContentSize(unbounded = true)
        .graphicsLayer { rotationZ = angle + drift * 6f }
        .requiredSize(width = width.dp, height = 8.dp)
        .background(color, RoundedCornerShape(4.dp)),
)

private val previewQuery = ReportQuery(ReportPeriod.Month, DateRange(LocalDate(2026, 11, 1), LocalDate(2026, 11, 12)))

internal val previewReport = StoreReport(
    query = previewQuery,
    visits = listOf(24, 31, 28, 35, 40, 52, 47, 33, 37, 29, 38, 18),
    visitsChangePercent = 18,
    firstTimeMembers = 96,
    billsIqd = 9_800_000,
    billsChangePercent = 12,
    discountsIqd = 2_900_000,
    discountsChangePercent = 12,
    savedBy = 86,
    newSaves = 14,
    topServices = listOf(
        ServiceSales("1", LocalizedText("", "Chicken Kebab Platter", ""), "dish_kebab_platter", 46),
        ServiceSales("2", LocalizedText("", "Mixed Grill for Two", ""), "dish_mixed_grill", 31),
        ServiceSales("3", LocalizedText("", "Fresh Ayran", ""), null, 24),
    ),
    rating = 4.8,
    previousRating = 4.6,
    reviewCount = 126,
    newReviews = 12,
    ratingBreakdown = listOf(92, 25, 9),
    openPriceReports = listOf(
        PriceReport("pr-1", "1", LocalizedText("", "Chicken Kebab Platter", ""), 12_000, 15_000, "KZ-R-0417", LocalDate(2026, 11, 9), "7:42 PM", 2, LocalizedText("", "", "")),
    ),
    cameBackPercent = 62,
    previousCameBackPercent = 55,
)

@Preview(name = "B04a Overview", widthDp = 390, heightDp = 2116)
@Composable
private fun ReportsDataPreview() = KhazenaTheme {
    ReportsScreen(
        ReportsState(LocalDate(2026, 11, 12), storeName = LocalizedText("", "Azmar Grill", ""), content = ContentState(LoadState.Data(previewReport))),
        rememberMessageToastState(),
    ) {}
}

@Preview(name = "B04d Empty", widthDp = 390, heightDp = 1038)
@Composable
private fun ReportsEmptyPreview() = KhazenaTheme {
    ReportsScreen(
        ReportsState(LocalDate(2026, 11, 12), storeName = LocalizedText("", "Azmar Grill", ""), content = ContentState(LoadState.Empty)),
        rememberMessageToastState(),
    ) {}
}
