package com.khazena.khazena.feature.business.reports.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSheetHeader
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.designsystem.slideByIndex
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.formatMonthYear
import com.khazena.khazena.feature.business.reports.domain.DateRange
import khazena.feature.business.reports.presentation.generated.resources.Res
import khazena.feature.business.reports.presentation.generated.resources.reports_close
import khazena.feature.business.reports.presentation.generated.resources.reports_custom_kicker
import khazena.feature.business.reports.presentation.generated.resources.reports_custom_title
import khazena.feature.business.reports.presentation.generated.resources.reports_from
import khazena.feature.business.reports.presentation.generated.resources.reports_last_30_days
import khazena.feature.business.reports.presentation.generated.resources.reports_last_3_months
import khazena.feature.business.reports.presentation.generated.resources.reports_last_7_days
import khazena.feature.business.reports.presentation.generated.resources.reports_next_month
import khazena.feature.business.reports.presentation.generated.resources.reports_previous_month
import khazena.feature.business.reports.presentation.generated.resources.reports_show_report
import khazena.feature.business.reports.presentation.generated.resources.reports_to
import khazena.feature.business.reports.presentation.generated.resources.reports_week_header
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

internal enum class RangeEnd { Start, End }

/** The dates picked so far on B04e, and which end the next tap sets. */
internal data class RangePick(val start: LocalDate, val end: LocalDate, val editing: RangeEnd) {
    // Setting the start moves on to the end; a day before the start (or after the end) flips them so the range stays in order.
    fun tap(day: LocalDate): RangePick = when (editing) {
        RangeEnd.Start -> if (day > end) RangePick(day, day, RangeEnd.End) else RangePick(day, end, RangeEnd.End)
        RangeEnd.End -> if (day < start) RangePick(day, start, RangeEnd.End) else RangePick(start, day, RangeEnd.Start)
    }
}

internal enum class Preset { Week, Month, Quarter }

internal fun Preset.range(today: LocalDate): DateRange = DateRange(
    when (this) {
        Preset.Week -> today.minus(DatePeriod(days = 6))
        Preset.Month -> today.minus(DatePeriod(days = 29))
        Preset.Quarter -> today.minus(DatePeriod(months = 3)).plus(DatePeriod(days = 1))
    },
    today,
)

/** Days before the 1st in a Saturday-first week, then the month's days. */
internal fun monthCells(month: LocalDate): List<LocalDate?> {
    val first = LocalDate(month.year, month.month, 1)
    val lead = (first.dayOfWeek.ordinal + 2) % 7
    val days = (first.plus(DatePeriod(months = 1)).toEpochDays() - first.toEpochDays()).toInt()
    return List(lead) { null } + List(days) { first.plus(DatePeriod(days = it)) }
}

@Composable
internal fun CustomPeriodSheet(today: LocalDate, initial: DateRange, onApply: (DateRange) -> Unit, onDismiss: () -> Unit) {
    var startDay by rememberSaveable { mutableStateOf(initial.start.toEpochDays()) }
    var endDay by rememberSaveable { mutableStateOf(initial.end.toEpochDays()) }
    var editingStart by rememberSaveable { mutableStateOf(true) }
    var monthOffset by rememberSaveable { mutableStateOf(0) }
    val pick = RangePick(LocalDate.fromEpochDays(startDay), LocalDate.fromEpochDays(endDay), if (editingStart) RangeEnd.Start else RangeEnd.End)
    val anchor = LocalDate(initial.end.year, initial.end.month, 1)
    val shownMonth = anchor.plus(DatePeriod(months = monthOffset))
    fun set(next: RangePick) {
        startDay = next.start.toEpochDays()
        endDay = next.end.toEpochDays()
        editingStart = next.editing == RangeEnd.Start
    }
    val colors = KhazenaTheme.colors
    KhazenaBottomSheet(onDismiss = onDismiss) {
        val sheet = this
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding()) {
            KhazenaSheetHeader(
                kicker = stringResource(Res.string.reports_custom_kicker),
                title = stringResource(Res.string.reports_custom_title),
                closeLabel = stringResource(Res.string.reports_close),
                onClose = { sheet.hide(onDismiss) },
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Preset.Week to Res.string.reports_last_7_days,
                    Preset.Month to Res.string.reports_last_30_days,
                    Preset.Quarter to Res.string.reports_last_3_months,
                ).forEach { (preset, label) ->
                    val range = preset.range(today)
                    PresetChip(stringResource(label), selected = range.start == pick.start && range.end == pick.end) {
                        set(RangePick(range.start, range.end, RangeEnd.Start))
                        monthOffset = 0
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DateField(stringResource(Res.string.reports_from), formatDate(pick.start), editingStart) { editingStart = true }
                Icon(
                    painterResource(KhazenaIcons.ArrowRight),
                    null,
                    Modifier.size(16.dp).rotate(if (LocalLayoutDirection.current == LayoutDirection.Rtl) 180f else 0f),
                    tint = colors.textSecondary,
                )
                DateField(stringResource(Res.string.reports_to), formatDate(pick.end), !editingStart) { editingStart = false }
            }
            Spacer(Modifier.height(28.dp))
            Calendar(
                month = shownMonth,
                pick = pick,
                today = today,
                canGoNext = shownMonth < LocalDate(today.year, today.month, 1),
                onMonthChange = { monthOffset += it },
                onDayClick = { set(pick.tap(it)) },
            )
            Spacer(Modifier.height(28.dp))
            val days = DateRange(pick.start, pick.end).days
            KhazenaButton(
                pluralStringResource(Res.plurals.reports_show_report, days, days),
                { sheet.hide { onApply(DateRange(pick.start, pick.end)) } },
                Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val fill by animateColorAsState(if (selected) colors.blockInk else colors.surfaceCard, tween(KhazenaMotion.SHORT), label = "preset")
    val ink by animateColorAsState(if (selected) colors.textOnDark else colors.textPrimary, tween(KhazenaMotion.SHORT), label = "preset-ink")
    val interaction = remember { MutableInteractionSource() }
    Text(
        label,
        style = ReportType.label,
        color = ink,
        maxLines = 1,
        modifier = Modifier
            .pressScale(interaction)
            .clip(KhazenaRadius.pill)
            .background(fill)
            .selectable(selected, interaction, null, role = Role.Button, onClick = rememberHapticClick(haptic = !selected, onClick = onClick))
            .padding(horizontal = 14.dp, vertical = 9.dp),
    )
}

@Composable
private fun RowScope.DateField(label: String, value: String, active: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val border by animateColorAsState(if (active) colors.borderSelected else Color.Transparent, tween(KhazenaMotion.SHORT), label = "date-field")
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceCard)
            .border(2.dp, border, RoundedCornerShape(18.dp))
            .selectable(active, role = Role.Button, onClick = rememberHapticClick(haptic = !active, onClick = onClick))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label.uppercase(), style = ReportType.tiny, color = colors.textSecondary)
        AnimatedContent(
            targetState = value,
            transitionSpec = { androidx.compose.animation.fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith androidx.compose.animation.fadeOut(tween(KhazenaMotion.SHORT)) },
            label = "date-value",
        ) { Text(it, style = ReportType.strong.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary, maxLines = 1) }
    }
}

@Composable
private fun Calendar(
    month: LocalDate,
    pick: RangePick,
    today: LocalDate,
    canGoNext: Boolean,
    onMonthChange: (Int) -> Unit,
    onDayClick: (LocalDate) -> Unit,
) {
    val colors = KhazenaTheme.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(horizontal = 12.dp, vertical = 16.dp)) {
        Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AnimatedContent(
                targetState = month,
                transitionSpec = { androidx.compose.animation.fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith androidx.compose.animation.fadeOut(tween(KhazenaMotion.SHORT)) },
                modifier = Modifier.weight(1f),
                label = "calendar-title",
            ) { Text(formatMonthYear(it), style = ReportType.strong, color = colors.textPrimary) }
            MonthButton(stringResource(Res.string.reports_previous_month), flipped = !rtl, enabled = true) { onMonthChange(-1) }
            Spacer(Modifier.size(8.dp))
            MonthButton(stringResource(Res.string.reports_next_month), flipped = rtl, enabled = canGoNext) { onMonthChange(1) }
        }
        Spacer(Modifier.height(14.dp))
        Row {
            stringArrayResource(Res.array.reports_week_header).forEach {
                Text(it.uppercase(), style = ReportType.tiny, color = colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(8.dp))
        // A new month slides in from the side of the arrow that was tapped.
        AnimatedContent(
            targetState = month,
            transitionSpec = { slideByIndex(initialState.monthIndex(), targetState.monthIndex(), rtl) },
            label = "calendar-month",
        ) { shown ->
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                monthCells(shown).chunked(7).forEach { week ->
                    Row {
                        week.forEachIndexed { column, day -> DayCell(day, column, week.size, pick, today, onDayClick) }
                        repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

private fun LocalDate.monthIndex() = year * 12 + month.ordinal

@Composable
private fun RowScope.DayCell(day: LocalDate?, column: Int, rowSize: Int, pick: RangePick, today: LocalDate, onClick: (LocalDate) -> Unit) {
    val colors = KhazenaTheme.colors
    if (day == null) {
        Spacer(Modifier.weight(1f).height(36.dp))
        return
    }
    val inRange = day >= pick.start && day <= pick.end
    val isEnd = day == pick.start || day == pick.end
    val future = day > today
    val single = pick.start == pick.end
    // The band runs between the two circles and rounds off at the ends of each week row.
    val band = when {
        !inRange || single -> RoundedCornerShape(0.dp)
        else -> RoundedCornerShape(
            topStart = if (column == 0 || day == pick.start) 18.dp else 0.dp,
            bottomStart = if (column == 0 || day == pick.start) 18.dp else 0.dp,
            topEnd = if (column == rowSize - 1 || day == pick.end) 18.dp else 0.dp,
            bottomEnd = if (column == rowSize - 1 || day == pick.end) 18.dp else 0.dp,
        )
    }
    val bandColor by animateColorAsState(if (inRange && !single) colors.statusDangerTint else Color.Transparent, tween(KhazenaMotion.SHORT), label = "band")
    val circle by animateColorAsState(if (isEnd) colors.blockEmber else Color.Transparent, tween(KhazenaMotion.SHORT), label = "circle")
    val date = formatDate(day)
    Box(
        Modifier
            .weight(1f)
            .height(36.dp)
            .background(bandColor, band)
            .selectable(isEnd, enabled = !future, role = Role.Button, onClick = rememberHapticClick { onClick(day) })
            .semantics { contentDescription = date },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(36.dp).background(circle, CircleShape))
        Text(
            "${day.day}",
            style = KhazenaTheme.typography.labelMSemiBold.copy(fontWeight = if (isEnd) FontWeight.Bold else FontWeight.Medium, lineHeight = TextUnit.Unspecified),
            color = colors.textPrimary,
            modifier = Modifier.alpha(if (future) 0.3f else 1f),
        )
    }
}

@Composable
private fun MonthButton(label: String, flipped: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(interaction)
            .size(32.dp)
            .clip(CircleShape)
            .background(colors.surfaceTile)
            .clickable(interaction, null, enabled = enabled, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.4f),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(KhazenaIcons.CaretRightBold), label, Modifier.size(14.dp).rotate(if (flipped) 180f else 0f), tint = colors.textPrimary)
    }
}
