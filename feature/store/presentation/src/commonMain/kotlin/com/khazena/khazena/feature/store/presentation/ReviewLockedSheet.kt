package com.khazena.khazena.feature.store.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaReviewArt
import com.khazena.khazena.core.designsystem.revealOnAppear
import khazena.feature.store.presentation.generated.resources.Res
import khazena.feature.store.presentation.generated.resources.store_review_locked_body
import khazena.feature.store.presentation.generated.resources.store_review_locked_got_it
import khazena.feature.store.presentation.generated.resources.store_review_locked_show_qr
import khazena.feature.store.presentation.generated.resources.store_review_locked_step_confirm
import khazena.feature.store.presentation.generated.resources.store_review_locked_step_invite
import khazena.feature.store.presentation.generated.resources.store_review_locked_step_qr
import khazena.feature.store.presentation.generated.resources.store_review_locked_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Figma 07a: Write a review before a confirmed visit explains how to earn one.
@Composable
internal fun ReviewLockedSheet(storeName: String, onShowQr: () -> Unit, onDismiss: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    KhazenaBottomSheet(onDismiss = onDismiss, containerColor = colors.surfaceCard) {
        val showQr = { hide(onShowQr) }
        val close = { hide(onDismiss) }
        KhazenaReviewArt(
            cardColor = colors.blockViolet,
            starColor = colors.surfaceBackground.copy(alpha = 0.7f),
            barColor = colors.surfaceBackground.copy(alpha = 0.35f),
            badgeColor = colors.blockInk,
            badgeIcon = KhazenaIcons.Lock,
            badgeIconTint = colors.blockSun,
            modifier = Modifier.align(Alignment.CenterHorizontally).revealOnAppear(0),
        )
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                stringResource(Res.string.store_review_locked_title),
                style = type.headingH3,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().semantics { heading() },
            )
            Text(
                stringResource(Res.string.store_review_locked_body, storeName),
                style = type.bodyM.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Column(
            Modifier.fillMaxWidth().background(colors.surfaceBackground, RoundedCornerShape(22.dp)).padding(16.dp).revealOnAppear(1),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Step(KhazenaIcons.QrCodeLine, colors.surfaceCard, stringResource(Res.string.store_review_locked_step_qr))
            Step(KhazenaIcons.Check, colors.surfaceCard, stringResource(Res.string.store_review_locked_step_confirm))
            Step(KhazenaIcons.StarFill, colors.blockSun, stringResource(Res.string.store_review_locked_step_invite))
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KhazenaButton(
                stringResource(Res.string.store_review_locked_show_qr),
                showQr,
                Modifier.fillMaxWidth(),
                icon = KhazenaIcons.QrCodeLine,
            )
            KhazenaButton(
                stringResource(Res.string.store_review_locked_got_it),
                close,
                Modifier.fillMaxWidth(),
                variant = ButtonVariant.Secondary,
            )
        }
    }
}

@Composable
private fun Step(icon: DrawableResource, tile: Color, label: String) {
    val colors = KhazenaTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp).background(tile, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(16.dp), tint = colors.textPrimary)
        }
        Text(label, style = KhazenaTheme.typography.labelMSemiBold.copy(fontWeight = FontWeight.Medium), color = colors.textPrimary)
    }
}
