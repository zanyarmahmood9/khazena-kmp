package com.khazena.khazena.core.presentation.language

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaRadio
import com.khazena.khazena.core.designsystem.component.KhazenaSheetTitle
import com.khazena.khazena.core.domain.language.AppLanguage
import khazena.core.presentation.generated.resources.Res
import khazena.core.presentation.generated.resources.app_language
import khazena.core.presentation.generated.resources.apply
import khazena.core.presentation.generated.resources.close
import khazena.core.presentation.generated.resources.language_ar_description
import khazena.core.presentation.generated.resources.language_ckb_description
import khazena.core.presentation.generated.resources.language_direction_note
import khazena.core.presentation.generated.resources.language_en_description
import khazena.core.presentation.generated.resources.language_sheet_subtitle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** App language (Figma 05c). Picking only marks a row; Apply commits it. */
@Composable
fun LanguageSheet(picked: AppLanguage?, onPick: (AppLanguage) -> Unit, onApply: () -> Unit, onDismiss: () -> Unit) {
    KhazenaBottomSheet(onDismiss = onDismiss) {
        LanguageSheetContent(picked, onPick, onApply = { hide(onApply) }, onClose = { hide(onDismiss) })
    }
}

@Composable
private fun ColumnScope.LanguageSheetContent(picked: AppLanguage?, onPick: (AppLanguage) -> Unit, onApply: () -> Unit, onClose: () -> Unit) {
    KhazenaSheetTitle(
        title = stringResource(Res.string.app_language),
        closeLabel = stringResource(Res.string.close),
        onClose = onClose,
        subtitle = stringResource(Res.string.language_sheet_subtitle),
    )
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppLanguage.entries.forEach { language ->
            LanguageOption(language, selected = language == picked) { onPick(language) }
        }
    }
    // Figma 05c: a quiet beige note with an inline info glyph, not the sun-tile banner.
    Row(
        Modifier.fillMaxWidth().clip(KhazenaRadius.sm).background(KhazenaTheme.colors.surfaceTile).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(KhazenaIcons.InfoBold), null, Modifier.padding(top = 2.dp).size(14.dp), tint = KhazenaTheme.colors.textSecondary)
        Text(
            stringResource(Res.string.language_direction_note),
            style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp),
            color = KhazenaTheme.colors.textSecondary,
        )
    }
    KhazenaButton(
        text = stringResource(Res.string.apply),
        onClick = onApply,
        modifier = Modifier.fillMaxWidth(),
        enabled = picked != null,
    )
}

@Composable
private fun LanguageOption(language: AppLanguage, selected: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    // Figma's #F1EEFF: the brand violet at a whisper over the cream sheet.
    val violetTint = colors.blockViolet.copy(alpha = 0.09f)
    val haptics = LocalHapticFeedback.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(KhazenaRadius.tile)
            .background(if (selected) violetTint else Color.Transparent)
            .border(1.5.dp, if (selected) colors.borderSelected else Color.Transparent, KhazenaRadius.tile)
            .selectable(selected = selected, interactionSource = null, indication = ripple(color = colors.blockViolet), role = Role.RadioButton) {
                if (!selected) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .background(if (selected) colors.blockViolet.copy(alpha = 0.22f) else colors.surfaceTile, KhazenaRadius.sm),
            contentAlignment = Alignment.Center,
        ) {
            Text(language.badge, style = KhazenaTheme.typography.labelMSemiBold, color = colors.textPrimary)
        }
        Column(Modifier.weight(1f)) {
            Text(language.nativeName, style = KhazenaTheme.typography.labelXLBold, color = colors.textPrimary)
            Text(language.description(), style = KhazenaTheme.typography.bodyS, color = colors.textSecondary)
        }
        Row(
            Modifier.background(colors.surfaceTile, KhazenaRadius.pill).padding(horizontal = 9.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(if (language.isRtl) KhazenaIcons.TextAlignRightBold else KhazenaIcons.TextAlignLeftBold),
                null,
                Modifier.size(11.dp),
                tint = colors.textSecondary,
            )
            Text(if (language.isRtl) "RTL" else "LTR", style = KhazenaTheme.typography.monoTagS, color = colors.textSecondary)
        }
        KhazenaRadio(selected = selected, onClick = onClick)
    }
}

val AppLanguage.nativeName: String
    get() = when (this) {
        AppLanguage.CKB -> "کوردی"
        AppLanguage.AR -> "العربية"
        AppLanguage.EN -> "English"
    }

val AppLanguage.badge: String
    get() = when (this) {
        AppLanguage.CKB -> "KU"
        AppLanguage.AR -> "AR"
        AppLanguage.EN -> "EN"
    }

@Composable
private fun AppLanguage.description(): String = stringResource(
    when (this) {
        AppLanguage.CKB -> Res.string.language_ckb_description
        AppLanguage.AR -> Res.string.language_ar_description
        AppLanguage.EN -> Res.string.language_en_description
    },
)

@Preview(widthDp = 390)
@Composable
private fun LanguageSheetPreview() = KhazenaTheme {
    Column(
        Modifier.background(KhazenaTheme.colors.surfaceBackground).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LanguageSheetContent(AppLanguage.EN, {}, {}, {})
    }
}
