package com.khazena.khazena.feature.scanme.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaReviewArt
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.feature.scanme.domain.ConfirmedVisit
import khazena.feature.scanme.presentation.generated.resources.Res
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_body
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_discount
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_footnote
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_later
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_paid
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_percent
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_saved
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_star
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_tap_to_rate
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_title
import khazena.feature.scanme.presentation.generated.resources.scanme_visit_write_review
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Figma 07b: once the merchant enters the bill, invite a review. A star opens the review with that rating picked.
@Composable
internal fun VisitConfirmedSheet(visit: ConfirmedVisit, onReview: (rating: Int) -> Unit, onDismiss: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    KhazenaBottomSheet(onDismiss = onDismiss, containerColor = colors.surfaceCard) {
        val review = { rating: Int -> hide { onReview(rating) } }
        val later = { hide(onDismiss) }
        KhazenaReviewArt(
            cardColor = colors.blockSun,
            starColor = colors.blockEmber,
            barColor = colors.blockInk.copy(alpha = 0.18f),
            badgeColor = colors.blockInk,
            badgeIcon = KhazenaIcons.Check,
            badgeIconTint = colors.blockSun,
            cardAngle = -6f,
            accent = colors.statusLive,
            modifier = Modifier.align(Alignment.CenterHorizontally).revealOnAppear(0),
        )
        Text(
            stringResource(Res.string.scanme_visit_title),
            style = type.headingH3,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().semantics { heading() },
        )
        Text(
            stringResource(Res.string.scanme_visit_body, visit.storeName.localized()),
            style = type.bodyM.copy(fontSize = 14.sp, lineHeight = 20.sp),
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            Modifier.fillMaxWidth().background(colors.surfaceBackground, RoundedCornerShape(22.dp)).padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Stat(formatGrouped(visit.paidIqd), stringResource(Res.string.scanme_visit_paid), colors.textPrimary)
            Stat(formatGrouped(visit.savedIqd), stringResource(Res.string.scanme_visit_saved), colors.statusLive)
            Stat(stringResource(Res.string.scanme_visit_percent, visit.discountPercent), stringResource(Res.string.scanme_visit_discount), colors.textPrimary)
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.scanme_visit_tap_to_rate), style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textSecondary)
            Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { stars ->
                    Icon(
                        painterResource(KhazenaIcons.StarLine),
                        stringResource(Res.string.scanme_visit_star, stars),
                        Modifier.size(38.dp).selectable(selected = false, role = Role.RadioButton, onClick = rememberHapticClick { review(stars) }),
                        tint = colors.borderStrong,
                    )
                }
            }
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            KhazenaButton(stringResource(Res.string.scanme_visit_write_review), { review(0) }, Modifier.fillMaxWidth(), icon = KhazenaIcons.Pencil)
            Text(
                stringResource(Res.string.scanme_visit_later),
                style = type.labelMSemiBold,
                color = colors.textSecondary,
                modifier = Modifier.textClickable(onClick = later),
            )
        }
        Text(
            stringResource(Res.string.scanme_visit_footnote),
            style = type.bodyS.copy(fontSize = 11.sp, lineHeight = 16.sp),
            color = colors.textPlaceholder,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Stat(value: String, label: String, valueColor: Color) = Column(
    Modifier.weight(1f),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
) {
    Text(value, style = KhazenaTheme.typography.labelXLBold, color = valueColor, maxLines = 1)
    Text(label, style = KhazenaTheme.typography.labelXSMedium.copy(fontSize = 11.sp), color = KhazenaTheme.colors.textSecondary, maxLines = 1)
}
