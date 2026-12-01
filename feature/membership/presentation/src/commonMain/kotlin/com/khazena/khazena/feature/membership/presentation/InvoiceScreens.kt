package com.khazena.khazena.feature.membership.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonSize
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.membership.domain.Invoice
import com.khazena.khazena.feature.membership.domain.PendingInvoice
import khazena.core.presentation.generated.resources.back
import khazena.core.presentation.generated.resources.close
import khazena.feature.membership.presentation.generated.resources.Res
import khazena.feature.membership.presentation.generated.resources.back_to_wallet
import khazena.feature.membership.presentation.generated.resources.call_body
import khazena.feature.membership.presentation.generated.resources.call_button
import khazena.feature.membership.presentation.generated.resources.call_cash
import khazena.feature.membership.presentation.generated.resources.call_closed_now
import khazena.feature.membership.presentation.generated.resources.call_copied
import khazena.feature.membership.presentation.generated.resources.call_copy
import khazena.feature.membership.presentation.generated.resources.call_kicker
import khazena.feature.membership.presentation.generated.resources.call_open_now
import khazena.feature.membership.presentation.generated.resources.call_pending
import khazena.feature.membership.presentation.generated.resources.call_support
import khazena.feature.membership.presentation.generated.resources.call_title
import khazena.feature.membership.presentation.generated.resources.invoice_billed_to
import khazena.feature.membership.presentation.generated.resources.invoice_confirm
import khazena.feature.membership.presentation.generated.resources.invoice_fees
import khazena.feature.membership.presentation.generated.resources.invoice_hours
import khazena.feature.membership.presentation.generated.resources.invoice_issued
import khazena.feature.membership.presentation.generated.resources.invoice_membership
import khazena.feature.membership.presentation.generated.resources.invoice_offer
import khazena.feature.membership.presentation.generated.resources.invoice_pay_within
import khazena.feature.membership.presentation.generated.resources.invoice_pending
import khazena.feature.membership.presentation.generated.resources.invoice_period
import khazena.feature.membership.presentation.generated.resources.invoice_plan_price
import khazena.feature.membership.presentation.generated.resources.invoice_title
import khazena.feature.membership.presentation.generated.resources.invoice_total
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

@Composable
fun InvoiceRoot(onBack: () -> Unit, onSubmitted: () -> Unit, viewModel: InvoiceViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    val colors = KhazenaTheme.colors
    val scroll = rememberScrollState()
    ObserveAsEvents(viewModel.eventFlow) { event ->
        when (event) {
            MembershipEvent.InvoiceSubmitted -> onSubmitted()
            is MembershipEvent.ShowMessage -> toast.show(event.message)
            else -> Unit
        }
    }
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            KhazenaTopBar(stringResource(Res.string.invoice_title), stringResource(CoreRes.string.back), onBack, scrolled = scroll.value > 0)
            Column(Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 8.dp, bottom = 24.dp)) {
                LoadStateContent(state.content, onRetry = viewModel::retry, empty = {}, modifier = Modifier.fillMaxWidth()) { InvoiceCard(it, Modifier.revealOnAppear(0)) }
            }
            if (state.content is LoadState.Data) {
                KhazenaButton(
                    stringResource(Res.string.invoice_confirm),
                    viewModel::submit,
                    Modifier.fillMaxWidth().padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 12.dp, bottom = 12.dp).navigationBarsPadding(),
                    enabled = !isSubmitting,
                )
            }
        }
        MessageToastHost(toast, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 90.dp))
    }
}

@Composable
private fun InvoiceCard(invoice: Invoice, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(modifier.fillMaxWidth().clip(KhazenaRadius.block).background(colors.surfaceCard)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.invoice_title).uppercase(), style = type.monoKicker, color = colors.textSecondary)
                    Text(invoice.number, style = type.headingH4, color = colors.textPrimary)
                }
                StatusPill(stringResource(Res.string.invoice_pending))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Fact(stringResource(Res.string.invoice_issued), formatDate(invoice.issuedOn), Modifier.weight(1f))
                Fact(
                    stringResource(Res.string.invoice_pay_within),
                    pluralStringResource(Res.plurals.invoice_hours, invoice.payWithinHours, invoice.payWithinHours),
                    Modifier.weight(1f),
                )
            }
            Column {
                Text(stringResource(Res.string.invoice_billed_to).uppercase(), style = type.monoKicker, color = colors.textSecondary)
                Text("${invoice.billedTo} · ${invoice.maskedPhone}", style = type.labelMSemiBold, color = colors.textPrimary)
            }
        }
        TicketTear()
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                PlanIcon(Modifier.size(40.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.invoice_membership, invoice.plan.name.localized()), style = type.labelLBold, color = colors.textPrimary)
                    Text(
                        stringResource(Res.string.invoice_period, formatDate(invoice.startsOn), formatDate(invoice.endsOn)),
                        style = type.bodyS,
                        color = colors.textSecondary,
                    )
                }
                Text("×1", style = type.monoTagS, color = colors.textSecondary)
            }
            Line(stringResource(Res.string.invoice_plan_price), formatIqd(invoice.plan.originalPriceIqd))
            if (invoice.discountIqd > 0) {
                Line(stringResource(Res.string.invoice_offer, invoice.plan.savePercent), "−" + formatIqd(invoice.discountIqd), colors.statusSuccess)
            }
            Line(stringResource(Res.string.invoice_fees), formatIqd(invoice.feesIqd))
            HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(stringResource(Res.string.invoice_total), style = type.labelLBold, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Text(formatGrouped(invoice.totalIqd), style = type.headingH2, color = colors.textPrimary)
                Text(" IQD", style = type.monoTagS, color = colors.textSecondary, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
}

@Composable
private fun StatusPill(label: String) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.clip(KhazenaRadius.pill).background(colors.statusPendingTint).padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(colors.statusPending, CircleShape))
        Text(label.uppercase(), style = KhazenaTheme.typography.monoTagS, color = colors.textWarning)
    }
}

@Composable
private fun Fact(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Column(modifier.clip(KhazenaRadius.sm).background(colors.surfaceBackground).padding(12.dp)) {
        Text(label.uppercase(), style = KhazenaTheme.typography.monoKicker, color = colors.textSecondary)
        Text(value, style = KhazenaTheme.typography.labelMSemiBold, color = colors.textPrimary)
    }
}

@Composable
private fun Line(label: String, value: String, color: Color = KhazenaTheme.colors.textPrimary) {
    val type = KhazenaTheme.typography
    Row {
        Text(label, style = type.bodyM, color = if (color == KhazenaTheme.colors.textPrimary) KhazenaTheme.colors.textSecondary else color, modifier = Modifier.weight(1f))
        Text(value, style = type.labelMSemiBold, color = color)
    }
}

// A dashed tear line with half-circle notches, like a paper ticket.
@Composable
private fun TicketTear() {
    val colors = KhazenaTheme.colors
    Box(Modifier.fillMaxWidth().height(20.dp)) {
        Canvas(Modifier.fillMaxWidth().height(20.dp).padding(horizontal = 18.dp)) {
            drawLine(
                colors.borderStrong,
                Offset(0f, size.height / 2),
                Offset(size.width, size.height / 2),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
            )
        }
        Box(Modifier.align(Alignment.CenterStart).offset(x = (-10).dp).size(20.dp).background(colors.surfaceBackground, CircleShape))
        Box(Modifier.align(Alignment.CenterEnd).offset(x = 10.dp).size(20.dp).background(colors.surfaceBackground, CircleShape))
    }
}

@Composable
fun CallToPayRoot(onClose: () -> Unit, viewModel: CallToPayViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    val colors = KhazenaTheme.colors
    @Suppress("DEPRECATION") // LocalClipboard needs a platform ClipEntry; the text manager is the common path for now.
    val clipboard = LocalClipboardManager.current
    val uri = LocalUriHandler.current
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            KhazenaIconButton(
                KhazenaIcons.X,
                stringResource(CoreRes.string.close),
                onClose,
                Modifier.padding(horizontal = KhazenaSpacing.screenMargin, vertical = 8.dp),
                style = IconButtonStyle.White,
            )
            LoadStateContent(state.content, onRetry = viewModel::retry, empty = {}, modifier = Modifier.weight(1f)) { pending ->
                CallToPayContent(
                    pending,
                    onCopy = {
                        clipboard.setText(AnnotatedString(pending.support.phone))
                        toast.show(UiText.Resource(Res.string.call_copied))
                    },
                    onCall = { runCatching { uri.openUri("tel:" + pending.support.phone.filter { it.isDigit() || it == '+' }) } },
                    onBackToWallet = onClose,
                )
            }
        }
        MessageToastHost(toast, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 150.dp))
    }
}

@Composable
private fun CallToPayContent(pending: PendingInvoice, onCopy: () -> Unit, onCall: () -> Unit, onBackToWallet: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val invoice = pending.invoice
    val support = pending.support
    Column(Modifier.fillMaxSize().padding(horizontal = KhazenaSpacing.screenMargin)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CallArt(invoice, Modifier.revealOnAppear(0))
            Column(Modifier.revealOnAppear(1), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(Res.string.call_kicker).uppercase(), style = type.monoKicker, color = colors.textSecondary)
                Text(stringResource(Res.string.call_title), style = type.headingH1, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                Text(stringResource(Res.string.call_body, formatIqd(invoice.totalIqd)), style = type.bodyM, color = colors.textSecondary)
            }
            Row(
                Modifier.fillMaxWidth().revealOnAppear(2).clip(KhazenaRadius.card).background(colors.surfaceCard).padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlanIcon(Modifier.size(40.dp))
                Column(Modifier.weight(1f)) {
                    Text(invoice.plan.name.localized(), style = type.labelLBold, color = colors.textPrimary)
                    Text("${invoice.number} · ${formatIqd(invoice.totalIqd)}", style = type.bodyS, color = colors.textSecondary)
                }
                StatusPill(stringResource(Res.string.call_pending))
            }
            Column(
                Modifier.fillMaxWidth().revealOnAppear(3).clip(KhazenaRadius.card).background(colors.surfaceCard).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(Res.string.call_support).uppercase(), style = type.monoKicker, color = colors.textSecondary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(support.phone, style = type.headingH3, color = colors.textPrimary, modifier = Modifier.weight(1f))
                    KhazenaButton(
                        stringResource(Res.string.call_copy),
                        onCopy,
                        variant = ButtonVariant.Paper,
                        size = ButtonSize.S,
                        icon = KhazenaIcons.Copy,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    val tint = if (support.isOpenNow) colors.statusSuccess else colors.textSecondary
                    Icon(painterResource(KhazenaIcons.ClockLine), null, Modifier.size(14.dp), tint = tint)
                    Text(
                        stringResource(if (support.isOpenNow) Res.string.call_open_now else Res.string.call_closed_now, support.hours.localized()),
                        style = type.labelSMedium,
                        color = tint,
                    )
                }
            }
        }
        Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KhazenaButton(stringResource(Res.string.call_button), onCall, Modifier.fillMaxWidth(), icon = KhazenaIcons.Phone)
            KhazenaButton(stringResource(Res.string.back_to_wallet), onBackToWallet, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary)
        }
    }
}

// Figma 06d: a violet panel with the invoice slip, a sun phone badge ringing, and a "Cash collection" tag.
@Composable
private fun CallArt(invoice: Invoice, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Box(modifier.fillMaxWidth().height(190.dp).clip(KhazenaRadius.hero).background(colors.blockViolet)) {
        Box(Modifier.align(Alignment.TopStart).offset(22.dp, 22.dp).size(20.dp, 8.dp).background(colors.blockSun, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.TopEnd).offset((-26).dp, 22.dp).size(16.dp, 8.dp).background(colors.blockEmber, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.BottomStart).offset(22.dp, (-30).dp).size(12.dp, 7.dp).background(colors.surfaceCard, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.CenterEnd).offset((-24).dp, 30.dp).size(18.dp, 7.dp).background(colors.blockInk, KhazenaRadius.pill))
        Column(
            Modifier
                .align(Alignment.Center)
                .offset(x = (-40).dp, y = 6.dp)
                .rotate(-8f)
                .size(width = 128.dp, height = 150.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surfaceCard)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(invoice.number, style = type.monoTagS.copy(fontSize = 9.sp), color = colors.textSecondary, maxLines = 1)
            repeat(3) { Box(Modifier.fillMaxWidth(if (it == 2) 0.6f else 1f).height(6.dp).background(colors.borderDefault, KhazenaRadius.pill)) }
            Spacer(Modifier.weight(1f))
            Text(formatGrouped(invoice.totalIqd), style = type.headingH4, color = colors.textPrimary)
        }
        Box(
            Modifier.align(Alignment.Center).offset(x = 52.dp, y = (-4).dp).size(84.dp).background(colors.blockSun, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.PhoneBold), null, Modifier.size(36.dp), tint = colors.textPrimary)
        }
        Text(
            stringResource(Res.string.call_cash).uppercase(),
            style = type.monoTagS,
            color = colors.textOnDark,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-20).dp, y = (-18).dp)
                .clip(KhazenaRadius.pill)
                .background(colors.blockEmber)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}
