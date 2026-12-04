package com.khazena.khazena.feature.membership.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaMembershipCard
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.feature.membership.domain.ActiveMembership
import khazena.feature.membership.presentation.generated.resources.Res
import khazena.feature.membership.presentation.generated.resources.card_active
import khazena.feature.membership.presentation.generated.resources.card_badge
import khazena.feature.membership.presentation.generated.resources.card_days_left
import khazena.feature.membership.presentation.generated.resources.card_member
import khazena.feature.membership.presentation.generated.resources.card_plan
import khazena.feature.membership.presentation.generated.resources.card_valid_until
import khazena.feature.membership.presentation.generated.resources.invite_code
import khazena.feature.membership.presentation.generated.resources.joined_body
import khazena.feature.membership.presentation.generated.resources.joined_title
import khazena.feature.membership.presentation.generated.resources.paid_on
import khazena.feature.membership.presentation.generated.resources.receipt
import khazena.feature.membership.presentation.generated.resources.receipt_saved
import khazena.feature.membership.presentation.generated.resources.seats
import khazena.feature.membership.presentation.generated.resources.seats_used
import khazena.feature.membership.presentation.generated.resources.shared_by
import khazena.feature.membership.presentation.generated.resources.show_qr
import khazena.feature.membership.presentation.generated.resources.start_exploring
import khazena.feature.membership.presentation.generated.resources.transaction_id
import khazena.feature.membership.presentation.generated.resources.welcome_body
import khazena.feature.membership.presentation.generated.resources.welcome_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ActivatedRoot(onShowQr: () -> Unit, onStartExploring: () -> Unit, viewModel: ActivatedViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(KhazenaTheme.colors.surfaceBackground)) {
        LoadStateContent(state.content, onRetry = viewModel::retry, empty = {}, modifier = Modifier.fillMaxSize().statusBarsPadding()) { membership ->
            if (membership != null) ActivatedScreen(membership, onShowQr, onStartExploring)
        }
    }
}

/** Welcome to Premium after paying (Figma 06e), or You joined after an invite code (06g). */
@Composable
fun ActivatedScreen(membership: ActiveMembership, onShowQr: () -> Unit, onStartExploring: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val shared = membership.shared
    Column(Modifier.fillMaxSize().padding(horizontal = KhazenaSpacing.screenMargin).navigationBarsPadding()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SuccessArt(Modifier.revealOnAppear(0))
            Text(
                if (shared != null) {
                    stringResource(Res.string.joined_title, shared.ownerName.firstName())
                } else {
                    stringResource(Res.string.welcome_title, membership.memberName.firstName())
                },
                style = type.headingH2Tight,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.revealOnAppear(1).semantics { heading() },
            )
            Text(
                if (shared != null) {
                    stringResource(Res.string.joined_body, formatDate(membership.validUntil))
                } else {
                    stringResource(Res.string.welcome_body, formatIqd(membership.paidIqd ?: 0))
                },
                style = type.bodyM,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.revealOnAppear(2).padding(horizontal = 12.dp),
            )
            KhazenaMembershipCard(
                active = true,
                planBadge = stringResource(Res.string.card_badge),
                statusLabel = stringResource(Res.string.card_active),
                memberLabel = stringResource(Res.string.card_member),
                memberName = membership.memberName,
                planLabel = stringResource(Res.string.card_plan),
                planName = membership.plan.localized(),
                dateLabel = stringResource(Res.string.card_valid_until),
                date = formatDate(membership.validUntil),
                progress = 0f,
                progressLabel = pluralStringResource(Res.plurals.card_days_left, membership.daysLeft, membership.daysLeft),
                modifier = Modifier.revealOnAppear(3),
            )
            val rows = if (shared != null) {
                listOf(
                    stringResource(Res.string.shared_by) to shared.ownerName,
                    stringResource(Res.string.invite_code) to shared.code,
                    stringResource(Res.string.seats) to stringResource(Res.string.seats_used, shared.seatsUsed, shared.seats),
                )
            } else {
                listOfNotNull(
                    membership.transactionId?.let { stringResource(Res.string.transaction_id) to it },
                    membership.paidAt?.let {
                        stringResource(Res.string.paid_on) to "${formatDate(it.date)} · ${it.hour}:${it.minute.toString().padStart(2, '0')}"
                    },
                    stringResource(Res.string.receipt) to stringResource(Res.string.receipt_saved),
                )
            }
            Column(Modifier.fillMaxWidth().revealOnAppear(4).clip(KhazenaRadius.card).background(colors.surfaceCard).padding(horizontal = 16.dp)) {
                rows.forEachIndexed { index, (label, value) ->
                    if (index > 0) HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        Text(label, style = type.bodyS, color = colors.textSecondary, modifier = Modifier.weight(1f))
                        // The last row is the good-news line: receipt saved, or seats filled.
                        Text(value, style = type.labelSMedium, color = if (index == rows.lastIndex) colors.statusSuccess else colors.textPrimary)
                    }
                }
            }
        }
        Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KhazenaButton(stringResource(Res.string.show_qr), onShowQr, Modifier.fillMaxWidth(), icon = KhazenaIcons.QrCodeLine)
            KhazenaButton(stringResource(Res.string.start_exploring), onStartExploring, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary)
        }
    }
}

// Figma 06e: a violet member card with a sun check badge, under a burst of confetti.
@Composable
private fun SuccessArt(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.fillMaxWidth().height(180.dp)) {
        Confetto(colors.blockSun, 18.dp, Alignment.TopStart, 28.dp, 20.dp, 30f)
        Confetto(colors.blockEmber, 14.dp, Alignment.TopStart, 60.dp, 110.dp, -20f)
        Confetto(colors.blockInk, 12.dp, Alignment.TopStart, 20.dp, 140.dp, 60f)
        Confetto(colors.blockViolet, 16.dp, Alignment.TopEnd, (-40).dp, 18.dp, -30f)
        Confetto(colors.blockEmber, 12.dp, Alignment.TopEnd, (-20).dp, 70.dp, 15f)
        Confetto(colors.blockInk, 16.dp, Alignment.TopEnd, (-60).dp, 120.dp, 70f)
        Confetto(colors.blockSun, 14.dp, Alignment.TopCenter, (-30).dp, 4.dp, -10f)
        Box(Modifier.align(Alignment.Center)) {
            Column(
                Modifier
                    .rotate(-10f)
                    .size(width = 140.dp, height = 92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.blockViolet)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(width = 40.dp, height = 10.dp).background(colors.blockSun, KhazenaRadius.pill))
                Spacer(Modifier.weight(1f))
                Box(Modifier.fillMaxWidth(0.8f).height(7.dp).background(colors.surfaceCard, KhazenaRadius.pill))
                Box(Modifier.fillMaxWidth(0.5f).height(7.dp).background(colors.surfaceCard.copy(alpha = 0.6f), KhazenaRadius.pill))
            }
            Box(
                Modifier.align(Alignment.BottomEnd).offset(x = 34.dp, y = 22.dp).size(68.dp).background(colors.blockSun, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.Check), null, Modifier.size(30.dp), tint = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun BoxScope.Confetto(color: Color, length: Dp, align: Alignment, x: Dp, y: Dp, angle: Float) = Box(
    Modifier.align(align).offset(x, y).rotate(angle).size(length, 6.dp).background(color, RoundedCornerShape(2.dp)),
)
