package com.khazena.khazena.feature.business.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.clearFocusOnTap
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.feature.business.profile.domain.DayHours
import com.khazena.khazena.feature.business.profile.domain.OfferKind
import com.khazena.khazena.feature.business.profile.domain.StoreCategory
import com.khazena.khazena.feature.business.profile.domain.StoreOffer
import khazena.feature.business.profile.presentation.generated.resources.Res
import khazena.feature.business.profile.presentation.generated.resources.*
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.back

internal val FieldShape = RoundedCornerShape(16.dp)

/** Back button, title, a scrolling body and a pinned footer button (B05b to B05i). */
@Composable
internal fun StoreSubScreen(
    title: String,
    onBack: () -> Unit,
    toastState: MessageToastState,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KhazenaTheme.colors
    val scroll = rememberScrollState()
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground).clearFocusOnTap()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
            KhazenaTopBar(
                title = title,
                backLabel = stringResource(CoreRes.string.back),
                onBack = onBack,
                scrolled = scroll.value > 0,
                backStyle = IconButtonStyle.White,
            )
            Column(
                Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 18.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content,
            )
            if (footer != null) {
                HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 12.dp, bottom = 12.dp).navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = footer,
                )
            }
        }
        MessageToastHost(toastState, Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp))
    }
}

@Composable
internal fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = KhazenaTheme.typography.headingH4.copy(fontSize = 20.sp, lineHeight = 22.sp), color = KhazenaTheme.colors.textPrimary, modifier = modifier.padding(top = 6.dp))
}

/** Grey line under a form with a small leading icon (B05b note, B05e note, B05f note). */
@Composable
internal fun InfoNote(text: String, modifier: Modifier = Modifier, icon: DrawableResource = KhazenaIcons.InfoBold) {
    Row(modifier.fillMaxWidth().padding(horizontal = 2.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(painterResource(icon), null, Modifier.padding(top = 1.dp).size(16.dp), tint = KhazenaTheme.colors.textSecondary)
        Text(text, style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp), color = KhazenaTheme.colors.textSecondary)
    }
}

/** White field with its mono label inside (B05b). [onClick] turns it into a picker with a chevron. */
@Composable
internal fun StoreField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    multiLine: Boolean = false,
    counter: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
) {
    val colors = KhazenaTheme.colors
    val valueStyle = KhazenaTheme.typography.bodyM.copy(fontWeight = FontWeight.SemiBold, color = colors.textPrimary, lineHeight = if (multiLine) 20.sp else 18.sp)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(FieldShape)
            .background(colors.surfaceCard)
            .then(if (onClick != null) Modifier.clickable(role = Role.DropdownList, onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label.uppercase(), style = KhazenaTheme.typography.monoKicker.copy(fontSize = 10.sp), color = colors.textSecondary, maxLines = 1)
            if (onClick != null) {
                Text(value, style = valueStyle, maxLines = 1)
            } else {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = !multiLine,
                    textStyle = valueStyle,
                    cursorBrush = SolidColor(colors.textPrimary),
                    keyboardOptions = keyboardOptions,
                )
            }
            if (counter != null) Text(counter, style = KhazenaTheme.typography.monoKicker.copy(fontSize = 10.sp), color = colors.textSecondary)
        }
        if (onClick != null) Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.size(14.dp), tint = colors.textPrimary)
    }
}

@Composable
internal fun StoreCategory.label(): String = stringResource(
    when (this) {
        StoreCategory.GrillKebab -> Res.string.cat_grill
        StoreCategory.Restaurant -> Res.string.cat_restaurant
        StoreCategory.Cafe -> Res.string.cat_cafe
        StoreCategory.Bakery -> Res.string.cat_bakery
        StoreCategory.FastFood -> Res.string.cat_fast_food
        StoreCategory.Pizza -> Res.string.cat_pizza
        StoreCategory.BeautySalon -> Res.string.cat_beauty
        StoreCategory.GymFitness -> Res.string.cat_gym
    },
)

internal val StoreCategory.icon: DrawableResource
    get() = when (this) {
        StoreCategory.GrillKebab -> KhazenaIcons.Fire
        StoreCategory.Restaurant -> KhazenaIcons.ForkKnifeBold
        StoreCategory.Cafe -> KhazenaIcons.CoffeeBold
        StoreCategory.Bakery -> KhazenaIcons.CakeBold
        StoreCategory.FastFood -> KhazenaIcons.HamburgerBold
        StoreCategory.Pizza -> KhazenaIcons.PizzaBold
        StoreCategory.BeautySalon -> KhazenaIcons.ScissorsBold
        StoreCategory.GymFitness -> KhazenaIcons.BarbellBold
    }

@Composable
internal fun DayOfWeek.label(): String = stringResource(
    when (this) {
        DayOfWeek.SATURDAY -> Res.string.day_sat
        DayOfWeek.SUNDAY -> Res.string.day_sun
        DayOfWeek.MONDAY -> Res.string.day_mon
        DayOfWeek.TUESDAY -> Res.string.day_tue
        DayOfWeek.WEDNESDAY -> Res.string.day_wed
        DayOfWeek.THURSDAY -> Res.string.day_thu
        else -> Res.string.day_fri
    },
)

@Composable
internal fun formatTime(time: LocalTime, withMinutes: Boolean = true): String {
    val hour = (time.hour % 12).let { if (it == 0) 12 else it }
    val clock = if (withMinutes) "$hour:${time.minute.toString().padStart(2, '0')}" else "$hour"
    return stringResource(if (time.hour < 12) Res.string.time_am else Res.string.time_pm, clock)
}

@Composable
internal fun DayHours.label(): String {
    val opens = opens ?: return stringResource(Res.string.hours_closed)
    val end = closes ?: opens
    return "${formatTime(opens, opens.minute != 0)} – ${formatTime(end, end.minute != 0)}"
}

/** "Oct 2026" from the date formatter, so the month name follows the app language. */
@Composable
internal fun formatMonthYear(date: LocalDate): String = formatDate(date).substringAfter(' ')

@Composable
internal fun StoreOffer.amountLabel(): String = when (kind) {
    OfferKind.Percent -> stringResource(Res.string.offer_percent, value)
    OfferKind.Fixed -> stringResource(Res.string.offer_iqd, formatGrouped(value.toLong()))
}

/** "30% off everything", "5,000 IQD off every bill", "30% off 6 services". */
@Composable
internal fun StoreOffer.headline(): String {
    val amount = amountLabel()
    val ids = serviceIds
    return when {
        ids != null -> pluralStringResource(Res.plurals.offer_off_services, ids.size, amount, ids.size)
        kind == OfferKind.Fixed -> stringResource(Res.string.offer_off_bill, amount)
        else -> stringResource(Res.string.offer_off_everything, amount)
    }
}
