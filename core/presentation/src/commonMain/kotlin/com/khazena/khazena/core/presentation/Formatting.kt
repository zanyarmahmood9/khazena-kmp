package com.khazena.khazena.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.language.LocalAppLocale
import khazena.core.presentation.generated.resources.Res
import khazena.core.presentation.generated.resources.discount_label
import khazena.core.presentation.generated.resources.distance_km
import khazena.core.presentation.generated.resources.price_iqd
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun LocalizedText.localized(): String = when (LocalAppLocale.current) {
    "ckb" -> ckb
    "ar" -> ar
    else -> en
}

fun formatGrouped(value: Long): String {
    val digits = value.toString().removePrefix("-")
    return (if (value < 0) "-" else "") + digits.reversed().chunked(3).joinToString(",").reversed()
}

@Composable
fun formatIqd(amount: Long): String = stringResource(Res.string.price_iqd, formatGrouped(amount))

@Composable
fun formatDistance(km: Double): String {
    val tenths = (km * 10).toInt()
    return stringResource(Res.string.distance_km, "${tenths / 10}.${tenths % 10}")
}

// Isolated as left-to-right, otherwise in Arabic/Kurdish text the bidi algorithm moves the minus to the end ("50%-").
@Composable
fun formatDiscount(percent: Int): String = "\u2066" + stringResource(Res.string.discount_label, percent) + "\u2069"

@Composable
fun placeholderPhoto(index: Int): Painter {
    val colors = KhazenaTheme.colors
    val palette = listOf(colors.blockSun, colors.blockViolet, colors.blockEmber, colors.borderStrong)
    return ColorPainter(palette[index % palette.size])
}

private val MonthNames = listOf(
    LocalizedText("کانوونی دووەم", "Jan", "كانون الثاني"),
    LocalizedText("شوبات", "Feb", "شباط"),
    LocalizedText("ئازار", "Mar", "آذار"),
    LocalizedText("نیسان", "Apr", "نيسان"),
    LocalizedText("ئایار", "May", "أيار"),
    LocalizedText("حوزەیران", "Jun", "حزيران"),
    LocalizedText("تەممووز", "Jul", "تموز"),
    LocalizedText("ئاب", "Aug", "آب"),
    LocalizedText("ئەیلوول", "Sep", "أيلول"),
    LocalizedText("تشرینی یەکەم", "Oct", "تشرين الأول"),
    LocalizedText("تشرینی دووەم", "Nov", "تشرين الثاني"),
    LocalizedText("کانوونی یەکەم", "Dec", "كانون الأول"),
)

/** "12 Oct 2027", with the month named in the app language. */
@Composable
fun formatDate(date: LocalDate): String = "${date.day} ${MonthNames[date.month.ordinal].localized()} ${date.year}"

private val FullMonthNames = listOf(
    LocalizedText("کانوونی دووەم", "January", "كانون الثاني"),
    LocalizedText("شوبات", "February", "شباط"),
    LocalizedText("ئازار", "March", "آذار"),
    LocalizedText("نیسان", "April", "نيسان"),
    LocalizedText("ئایار", "May", "أيار"),
    LocalizedText("حوزەیران", "June", "حزيران"),
    LocalizedText("تەممووز", "July", "تموز"),
    LocalizedText("ئاب", "August", "آب"),
    LocalizedText("ئەیلوول", "September", "أيلول"),
    LocalizedText("تشرینی یەکەم", "October", "تشرين الأول"),
    LocalizedText("تشرینی دووەم", "November", "تشرين الثاني"),
    LocalizedText("کانوونی یەکەم", "December", "كانون الأول"),
)

/** "November 2026", for month headings. */
@Composable
fun formatMonthYear(date: LocalDate): String = "${FullMonthNames[date.month.ordinal].localized()} ${date.year}"

/** "Nov 1" in English, "1 تشرینی دووەم" in Kurdish and Arabic. */
@Composable
fun formatShortDate(date: LocalDate): String {
    val month = MonthNames[date.month.ordinal].localized()
    return when (LocalAppLocale.current) {
        "ckb", "ar" -> "${date.day} $month"
        else -> "$month ${date.day}"
    }
}

/** "November", for "vs November". */
@Composable
fun formatMonthName(date: LocalDate): String = FullMonthNames[date.month.ordinal].localized()

/** "Nov", under chart bars. */
@Composable
fun formatMonthShort(date: LocalDate): String = MonthNames[date.month.ordinal].localized()
