package com.khazena.khazena.feature.business.reports.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaSheetHeader
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.feature.business.reports.domain.ReportQuery
import com.khazena.khazena.feature.business.reports.domain.StoreReport
import khazena.feature.business.reports.presentation.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class ReportKpi { Bills, Discounts, Rating, Saves }

/** A KPI tile opened up: this period against the one before, and the figures behind it. */
@Composable
internal fun KpiDetailSheet(kpi: ReportKpi, report: StoreReport, onSeeReviews: () -> Unit, onDismiss: () -> Unit) {
    val colors = KhazenaTheme.colors
    val query = report.query
    val vs = comparedTo(query, vs = true)
    val visits = report.totalVisits.coerceAtLeast(1)
    KhazenaBottomSheet(onDismiss = onDismiss) {
        val sheet = this
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding()) {
            KhazenaSheetHeader(
                kicker = periodTitle(query),
                title = stringResource(kpi.title),
                closeLabel = stringResource(Res.string.reports_close),
                onClose = { sheet.hide(onDismiss) },
            )
            Spacer(Modifier.height(18.dp))
            when (kpi) {
                ReportKpi.Bills -> {
                    val before = previousOf(report.billsIqd, report.billsChangePercent)
                    Compare(formatGrouped(rememberCountUp(report.billsIqd)), formatGrouped(before), stringResource(Res.string.reports_bills), report.billsChangePercent, "${kotlin.math.abs(report.billsChangePercent)}% $vs", "${formatSignedPercent(report.billsChangePercent)} $vs", query)
                    Facts(
                        Res.string.reports_kpi_average_bill to stringResource(Res.string.reports_kpi_iqd, formatGrouped(report.billsIqd / visits)),
                        Res.string.reports_kpi_visits to formatGrouped(report.totalVisits.toLong()),
                    )
                }
                ReportKpi.Discounts -> {
                    val before = previousOf(report.discountsIqd, report.discountsChangePercent)
                    Compare(formatGrouped(rememberCountUp(report.discountsIqd)), formatGrouped(before), stringResource(Res.string.reports_discounts), report.discountsChangePercent, "${kotlin.math.abs(report.discountsChangePercent)}% $vs", "${formatSignedPercent(report.discountsChangePercent)} $vs", query, tone = discountShareTone(report))
                    Facts(
                        Res.string.reports_kpi_average_discount to stringResource(Res.string.reports_kpi_iqd, formatGrouped(report.discountsIqd / visits)),
                        Res.string.reports_kpi_discount_share to stringResource(
                            Res.string.reports_kpi_share_was,
                            discountShare(report).now.roundToInt(),
                            discountShare(report).before.roundToInt(),
                        ),
                    )
                }
                ReportKpi.Rating -> {
                    val tenths = ((report.rating - report.previousRating) * 10).roundToInt()
                    val amount = "${kotlin.math.abs(tenths) / 10}.${kotlin.math.abs(tenths) % 10}"
                    Compare(
                        formatRating(report.rating),
                        formatRating(report.previousRating),
                        pluralStringResource(Res.plurals.reports_reviews_count, report.reviewCount, report.reviewCount),
                        tenths,
                        "$amount $vs",
                        "⁦${if (tenths >= 0) "+" else "−"}$amount⁩ $vs",
                        query,
                    )
                    Breakdown(report)
                    Spacer(Modifier.height(20.dp))
                    KhazenaButton(stringResource(Res.string.reports_kpi_see_reviews), { sheet.hide(onSeeReviews) }, Modifier.fillMaxWidth())
                }
                ReportKpi.Saves -> {
                    val before = (report.savedBy - report.newSaves).coerceAtLeast(0)
                    val percent = if (before == 0) 0 else ((report.savedBy - before) * 100.0 / before).roundToInt()
                    Compare(formatGrouped(rememberCountUp(report.savedBy.toLong())), formatGrouped(before.toLong()), stringResource(Res.string.reports_saved_you), percent, "${kotlin.math.abs(percent)}% $vs", "${formatSignedPercent(percent)} $vs", query)
                    Facts(Res.string.reports_kpi_new_saves to "+${report.newSaves}")
                }
            }
        }
    }
}

/** A top service opened up: sold now against before, its price and takings, and a way to its editor. */
@Composable
internal fun ServiceDetailSheet(serviceId: String, report: StoreReport, onEditService: (String) -> Unit, onDismiss: () -> Unit) {
    val services = report.topServices
    val rank = services.indexOfFirst { it.id == serviceId }
    // The period changed under the sheet and the service dropped out of the top list: nothing left to show.
    if (rank < 0) return
    val service = services[rank]
    val query = report.query
    val vs = comparedTo(query, vs = true)
    val change = if (service.previousSold == 0) 0 else ((service.sold - service.previousSold) * 100.0 / service.previousSold).roundToInt()
    KhazenaBottomSheet(onDismiss = onDismiss) {
        val sheet = this
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding()) {
            KhazenaSheetHeader(
                kicker = periodTitle(query),
                title = service.name.localized(),
                closeLabel = stringResource(Res.string.reports_close),
                onClose = { sheet.hide(onDismiss) },
                art = { ServicePhoto(service, 56.dp) },
            )
            Spacer(Modifier.height(18.dp))
            Compare(
                formatGrouped(rememberCountUp(service.sold.toLong())),
                formatGrouped(service.previousSold.toLong()),
                stringResource(Res.string.reports_service_sold),
                change,
                "${kotlin.math.abs(change)}% $vs",
                "${formatSignedPercent(change)} $vs",
                query,
            )
            Facts(
                Res.string.reports_service_price to stringResource(Res.string.reports_kpi_iqd, formatGrouped(service.priceIqd)),
                Res.string.reports_service_sales to stringResource(Res.string.reports_kpi_iqd, formatGrouped(service.sold * service.priceIqd)),
                Res.string.reports_service_rank to stringResource(Res.string.reports_service_rank_value, rank + 1, services.size),
                Res.string.reports_service_order_rate to stringResource(
                    Res.string.reports_service_order_rate_value,
                    (service.sold * 100.0 / report.totalVisits.coerceAtLeast(1)).roundToInt(),
                ),
            )
            Spacer(Modifier.height(20.dp))
            KhazenaButton(stringResource(Res.string.reports_service_edit), { sheet.hide { onEditService(service.id) } }, Modifier.fillMaxWidth())
        }
    }
}

private val ReportKpi.title: StringResource
    get() = when (this) {
        ReportKpi.Bills -> Res.string.reports_kpi_bills_title
        ReportKpi.Discounts -> Res.string.reports_kpi_discounts_title
        ReportKpi.Rating -> Res.string.reports_kpi_rating_title
        ReportKpi.Saves -> Res.string.reports_kpi_saves_title
    }

// shortcut: the report only carries the change percent, so the earlier total is worked back from it; add the real
// previous totals to StoreReport when reports come from Supabase.
internal fun previousOf(now: Long, changePercent: Int): Long =
    if (changePercent <= -100) 0 else (now * 100.0 / (100 + changePercent)).roundToLong()

internal class Share(val now: Double, val before: Double)

/** The share of member bills that went to discounts, now and in the period compared with. */
internal fun discountShare(report: StoreReport): Share {
    fun percent(part: Long, whole: Long) = if (whole == 0L) 0.0 else part * 100.0 / whole
    return Share(
        percent(report.discountsIqd, report.billsIqd),
        percent(previousOf(report.discountsIqd, report.discountsChangePercent), previousOf(report.billsIqd, report.billsChangePercent)),
    )
}

/**
 * Discounts are a cost, so they are judged by their share of bills rather than their size: green when a smaller share
 * went to discounts than before, red when a bigger one did, plain when within half a point.
 */
internal fun discountShareTone(report: StoreReport): Int {
    val share = discountShare(report)
    return when {
        share.now < share.before - 0.5 -> 1
        share.now > share.before + 0.5 -> -1
        else -> 0
    }
}

// This period in ink beside the one before on a tile, as on the price report, with the change underneath.
@Composable
private fun Compare(now: String, before: String, label: String, change: Int, changeText: String, spoken: String, query: ReportQuery, tone: Int? = null) {
    val colors = KhazenaTheme.colors
    ReportCard(Modifier.revealOnAppear(0), padding = 12.dp) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Year to date against last year would read "1 Jan – 10 Dec" twice; the year tells them apart.
                val withYear = query.range.end.year != query.previousRange.end.year
                CompareTile(rangeLabel(query.range, withYear), now, colors.blockInk, colors.textOnDark, Modifier.weight(1f))
                CompareTile(rangeLabel(query.previousRange, withYear), before, colors.surfaceTile, colors.textPrimary, Modifier.weight(1f))
            }
            Row(Modifier.padding(start = 6.dp, end = 6.dp, top = 14.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = ReportType.body, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                ChangePill(change, changeText, spoken, tone = tone)
            }
        }
    }
}

@Composable
private fun CompareTile(range: String, value: String, fill: Color, ink: Color, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(fill).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(range.uppercase(), style = ReportType.kicker, color = ink.copy(alpha = 0.7f), maxLines = 1)
        // A year's IQD runs to nine digits plus separators; step the size down rather than cut the number off.
        Text(value, style = ReportType.number.copy(fontSize = if (value.length > 9) 20.sp else 26.sp), color = ink, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun Facts(vararg rows: Pair<StringResource, String>) {
    val colors = KhazenaTheme.colors
    Spacer(Modifier.height(12.dp))
    ReportCard(Modifier.revealOnAppear(1), padding = 0.dp) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
            rows.forEachIndexed { index, (label, value) ->
                if (index > 0) Divider()
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(label), style = ReportType.body, color = colors.textSecondary, modifier = Modifier.weight(1f))
                    Text(value, style = ReportType.strong, color = colors.textPrimary, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun Breakdown(report: StoreReport) {
    Spacer(Modifier.height(12.dp))
    ReportCard(Modifier.revealOnAppear(1)) { Column { RatingBreakdown(report) } }
}

/** "Rating breakdown": 5 stars, 4 stars and 3 or less, each bar that row's share of all reviews. */
@Composable
internal fun RatingBreakdown(report: StoreReport) {
    val colors = KhazenaTheme.colors
    val labels = listOf(Res.string.reports_five_stars, Res.string.reports_four_stars, Res.string.reports_three_or_less)
    Text(stringResource(Res.string.reports_rating_breakdown).uppercase(), style = ReportType.kicker, color = colors.textSecondary)
    report.ratingBreakdown.forEachIndexed { index, count ->
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(labels[index]), style = ReportType.label, color = colors.textPrimary, maxLines = 1, modifier = Modifier.width(70.dp))
            // Figma: 92 of 126 fills 140 of 192.
            ShareBar(count.toFloat() / report.reviewCount.coerceAtLeast(1), if (index == 2) colors.blockEmber else colors.blockInk, 8.dp, index, Modifier.weight(1f))
            Text("$count", style = ReportType.kicker, color = colors.textSecondary, textAlign = TextAlign.End, modifier = Modifier.width(24.dp))
        }
    }
}
