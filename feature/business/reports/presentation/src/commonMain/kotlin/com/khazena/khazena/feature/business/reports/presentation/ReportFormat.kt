package com.khazena.khazena.feature.business.reports.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatMonthName
import com.khazena.khazena.core.presentation.formatMonthShort
import com.khazena.khazena.core.presentation.formatMonthYear
import com.khazena.khazena.core.presentation.formatShortDate
import com.khazena.khazena.feature.business.reports.domain.ChartUnit
import com.khazena.khazena.feature.business.reports.domain.DateRange
import com.khazena.khazena.feature.business.reports.domain.ReportPeriod
import com.khazena.khazena.feature.business.reports.domain.ReportQuery
import khazena.feature.business.reports.presentation.generated.resources.Res
import khazena.feature.business.reports.presentation.generated.resources.reports_hour_am
import khazena.feature.business.reports.presentation.generated.resources.reports_hour_pm
import khazena.feature.business.reports.presentation.generated.resources.reports_in_days
import khazena.feature.business.reports.presentation.generated.resources.reports_in_last_week
import khazena.feature.business.reports.presentation.generated.resources.reports_in_named
import khazena.feature.business.reports.presentation.generated.resources.reports_in_yesterday
import khazena.feature.business.reports.presentation.generated.resources.reports_this_custom
import khazena.feature.business.reports.presentation.generated.resources.reports_this_month
import khazena.feature.business.reports.presentation.generated.resources.reports_this_today
import khazena.feature.business.reports.presentation.generated.resources.reports_this_week
import khazena.feature.business.reports.presentation.generated.resources.reports_this_year
import khazena.feature.business.reports.presentation.generated.resources.reports_vs_days
import khazena.feature.business.reports.presentation.generated.resources.reports_vs_last_week
import khazena.feature.business.reports.presentation.generated.resources.reports_vs_named
import khazena.feature.business.reports.presentation.generated.resources.reports_vs_yesterday
import khazena.feature.business.reports.presentation.generated.resources.reports_week_of
import khazena.feature.business.reports.presentation.generated.resources.reports_weekdays
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/** "this month", for "Member visits · this month" and "+14 this month". */
@Composable
internal fun periodPhrase(period: ReportPeriod): String = stringResource(
    when (period) {
        ReportPeriod.Today -> Res.string.reports_this_today
        ReportPeriod.Week -> Res.string.reports_this_week
        ReportPeriod.Month -> Res.string.reports_this_month
        ReportPeriod.Year -> Res.string.reports_this_year
        ReportPeriod.Custom -> Res.string.reports_this_custom
    },
)

/** "vs 1–10 Nov" after a change, and "in 1–10 Nov" after "Up from 4.6". */
@Composable
internal fun comparedTo(query: ReportQuery, vs: Boolean): String {
    val previous = query.previousRange
    return when (query.period) {
        ReportPeriod.Today -> stringResource(if (vs) Res.string.reports_vs_yesterday else Res.string.reports_in_yesterday)
        ReportPeriod.Week -> stringResource(if (vs) Res.string.reports_vs_last_week else Res.string.reports_in_last_week)
        // "vs 1–10 Nov" while the month runs; "vs November" once it is a whole month against a whole month.
        ReportPeriod.Month -> stringResource(
            if (vs) Res.string.reports_vs_named else Res.string.reports_in_named,
            if (previous.end.plus(DatePeriod(days = 1)).day == 1) formatMonthName(previous.start) else rangeLabel(previous),
        )
        ReportPeriod.Year -> stringResource(if (vs) Res.string.reports_vs_named else Res.string.reports_in_named, "${query.range.start.year - 1}")
        ReportPeriod.Custom -> stringResource(if (vs) Res.string.reports_vs_days else Res.string.reports_in_days, query.range.days)
    }
}

/** The kicker's "November 2026", or the range the custom period covers. */
@Composable
internal fun periodTitle(query: ReportQuery): String = when (query.period) {
    ReportPeriod.Today -> formatDate(query.range.end)
    ReportPeriod.Month -> formatMonthYear(query.range.start)
    ReportPeriod.Year -> "${query.range.start.year}"
    ReportPeriod.Week, ReportPeriod.Custom -> rangeLabel(query.range)
}

/** "1–12 Nov", or "28 Sep – 4 Oct" across months. */
@Composable
internal fun rangeLabel(range: DateRange, withYear: Boolean = false): String {
    // Day first everywhere, as in Figma's "1–10 DEC": "10 Dec", "1–10 Dec", "28 Nov – 4 Dec".
    @Composable fun day(date: kotlinx.datetime.LocalDate) = "${date.day} ${formatMonthShort(date)}"
    val label = when {
        range.start == range.end -> day(range.start)
        range.start.month == range.end.month && range.start.year == range.end.year -> "${range.start.day}–${day(range.end)}"
        else -> "${day(range.start)} – ${day(range.end)}"
    }
    return if (withYear) "$label ${range.end.year}" else label
}

@Composable
internal fun weekday(date: LocalDate): String = stringArrayResource(Res.array.reports_weekdays)[date.dayOfWeek.ordinal]

@Composable
internal fun hourLabel(hour: Int): String {
    val twelve = if (hour % 12 == 0) 12 else hour % 12
    return stringResource(if (hour < 12) Res.string.reports_hour_am else Res.string.reports_hour_pm, twelve)
}

/** What bar [index] stands for: a short label under it, and a longer one for the busiest bar's badge. */
internal class BarLabels(val axis: List<String>, val long: List<String>)

@Composable
internal fun barLabels(query: ReportQuery, count: Int): BarLabels {
    val start = query.range.start
    val axis = mutableListOf<String>()
    val long = mutableListOf<String>()
    repeat(count) { index ->
        when (query.unit) {
            ChartUnit.Hour -> {
                val hour = OPENING_HOUR + index
                axis += "${if (hour % 12 == 0) 12 else hour % 12}"
                long += hourLabel(hour)
            }
            ChartUnit.Day -> {
                val day = start.plus(DatePeriod(days = index))
                axis += "${day.day}"
                long += "${weekday(day)} ${day.day}"
            }
            ChartUnit.Week -> {
                val day = start.plus(DatePeriod(days = index * 7))
                axis += "${day.day}"
                long += stringResource(Res.string.reports_week_of, formatShortDate(day))
            }
            ChartUnit.Month -> {
                val month = LocalDate(start.year, start.month.ordinal + 1 + index, 1)
                axis += formatMonthShort(month)
                long += formatMonthName(month)
            }
        }
    }
    return BarLabels(axis, long)
}

// Matches the fake repository's opening time; the API will send each bar's own label.
private const val OPENING_HOUR = 11

/** 9,800,000 → "9.8M", 312,000 → "312K"; under ten thousand stays grouped. */
internal fun formatCompact(value: Long): String = when {
    abs(value) >= 1_000_000 -> {
        val tenths = (value / 100_000.0).roundToLong()
        if (tenths % 10 == 0L) "${tenths / 10}M" else "${tenths / 10}.${abs(tenths % 10)}M"
    }
    abs(value) >= 10_000 -> "${(value / 1_000.0).roundToLong()}K"
    else -> formatGrouped(value)
}

/** "+12%" or "−4%", kept left-to-right in Kurdish and Arabic. */
internal fun formatSignedPercent(percent: Int): String = "⁦${if (percent >= 0) "+" else "−"}${abs(percent)}%⁩"

internal fun formatRating(value: Double): String {
    val tenths = (value * 10).roundToLong()
    return "${tenths / 10}.${tenths % 10}"
}

/** Counts up from where it last stood (0 at first) to [target], so new numbers roll in rather than jump. */
@Composable
internal fun rememberCountUp(target: Long): Long {
    val value = remember { Animatable(0f) }
    LaunchedEffect(target) { value.animateTo(target.toFloat(), tween(COUNT_UP_MILLIS, easing = KhazenaMotion.EmphasizedDecelerate)) }
    return value.value.roundToLong()
}

private const val COUNT_UP_MILLIS = 900
