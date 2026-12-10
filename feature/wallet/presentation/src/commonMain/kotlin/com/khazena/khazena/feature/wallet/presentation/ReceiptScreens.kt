package com.khazena.khazena.feature.wallet.presentation

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaLogo
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.placeholderPhoto
import com.khazena.khazena.core.presentation.share.ShareSheet
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.wallet.domain.PaymentReceipt
import com.khazena.khazena.feature.wallet.domain.Visit
import khazena.feature.wallet.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.coming_soon
import khazena.core.presentation.generated.resources.link_copied

// shortcut: placeholder domain, like the store links; receipts get real URLs with the backend.
private fun receiptLink(id: String) = "https://khazena.app/receipt/$id"

@Composable
fun VisitReceiptRoot(
    onBack: () -> Unit,
    onRateVisit: (storeId: String) -> Unit,
    viewModel: VisitReceiptViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val visit = state.value
    var sharing by rememberSaveable { mutableStateOf(false) }
    val toast = rememberMessageToastState()
    ReceiptScaffold(
        title = stringResource(Res.string.receipt_visit_title),
        state = state,
        onBack = onBack,
        onShare = { sharing = true },
        onRetry = viewModel::retry,
        toast = toast,
        actions = { data ->
            KhazenaButton(stringResource(Res.string.receipt_rate), { onRateVisit(data.storeId) }, Modifier.fillMaxWidth(), icon = KhazenaIcons.StarLine)
            KhazenaButton(
                stringResource(Res.string.receipt_report),
                { toast.show(UiText.Resource(CoreRes.string.coming_soon)) },
                Modifier.fillMaxWidth(),
                variant = ButtonVariant.Secondary,
            )
        },
    ) { data -> VisitReceiptBody(data) }
    if (sharing && visit != null) {
        val name = visit.storeName.localized()
        ShareSheet(
            subject = name,
            text = stringResource(Res.string.receipt_share_visit, name, formatIqd(visit.paidIqd), formatIqd(visit.savedIqd)) + "\n" + receiptLink(visit.id),
            link = receiptLink(visit.id),
            onLinkCopied = { toast.show(UiText.Resource(CoreRes.string.link_copied)) },
            onDismiss = { sharing = false },
        )
    }
}

@Composable
fun PaymentReceiptRoot(onBack: () -> Unit, viewModel: PaymentReceiptViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val payment = state.value
    var sharing by rememberSaveable { mutableStateOf(false) }
    val toast = rememberMessageToastState()
    ReceiptScaffold(
        title = stringResource(Res.string.receipt_payment_title),
        state = state,
        onBack = onBack,
        onShare = { sharing = true },
        onRetry = viewModel::retry,
        toast = toast,
        actions = {
            // shortcut: PDF invoices come from the backend once payments are real.
            KhazenaButton(
                stringResource(Res.string.receipt_download),
                { toast.show(UiText.Resource(CoreRes.string.coming_soon)) },
                Modifier.fillMaxWidth(),
            )
            KhazenaButton(stringResource(Res.string.receipt_share_receipt), { sharing = true }, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary)
        },
    ) { data -> PaymentReceiptBody(data) }
    if (sharing && payment != null) {
        val title = payment.title.localized()
        ShareSheet(
            subject = title,
            text = stringResource(Res.string.receipt_share_payment, title, payment.paidAtLabel.localized(), formatIqd(payment.chargedIqd)) +
                "\n" + receiptLink(payment.id),
            link = receiptLink(payment.id),
            onLinkCopied = { toast.show(UiText.Resource(CoreRes.string.link_copied)) },
            onDismiss = { sharing = false },
        )
    }
}

private val <T> ContentState<T>.value: T?
    get() = (content as? com.khazena.khazena.core.presentation.state.LoadState.Data<T>)?.value

@Composable
private fun <T> ReceiptScaffold(
    title: String,
    state: ContentState<T>,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onRetry: () -> Unit,
    toast: com.khazena.khazena.core.presentation.state.MessageToastState,
    actions: @Composable ColumnScope.(T) -> Unit,
    body: @Composable ColumnScope.(T) -> Unit,
) {
    StateScreen(
        state = state,
        onRefresh = onRetry,
        onRetry = onRetry,
        toastState = toast,
        empty = {},
        bottomClearance = 32.dp,
        topBar = { scrolled ->
            KhazenaTopBar(
                title = title,
                backLabel = stringResource(Res.string.receipt_back),
                onBack = onBack,
                scrolled = scrolled,
                action = {
                    if (state.value != null) KhazenaIconButton(KhazenaIcons.Export, stringResource(Res.string.receipt_share), onShare, style = IconButtonStyle.Outlined)
                },
            )
        },
    ) { data ->
        Column(
            Modifier.fillMaxWidth().revealOnAppear(0).clip(KhazenaRadius.block).background(KhazenaTheme.colors.surfaceCard).padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) { body(data) }
        Column(Modifier.padding(top = 20.dp).revealOnAppear(1), verticalArrangement = Arrangement.spacedBy(10.dp)) { actions(data) }
    }
}

@Composable
private fun ColumnScope.VisitReceiptBody(visit: Visit) {
    // Figma 04b shows the store's logo; stores without one fall back to their photo.
    val photo = demoPhoto("logo_${visit.storeId}") ?: demoPhoto(visit.photoKey)
    Image(
        if (photo != null) painterResource(photo) else placeholderPhoto(0),
        null,
        Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)),
        contentScale = ContentScale.Crop,
    )
    ReceiptHeader(visit.storeName.localized(), "${visit.whenLabel.localized()} · ${visit.address.localized()}")
    ReceiptBadge(stringResource(Res.string.receipt_verified))
    TearLine()
    Section {
        visit.items.forEach { ReceiptRow(it.label.localized(), formatGrouped(it.amountIqd)) }
    }
    TearLine()
    Section {
        ReceiptRow(stringResource(Res.string.receipt_subtotal), formatIqd(visit.subtotalIqd))
        ReceiptRow(
            stringResource(Res.string.receipt_member_discount, visit.discountPercent),
            "⁦−" + formatIqd(visit.savedIqd) + "⁩",
            valueColor = KhazenaTheme.colors.statusSuccess,
        )
        ReceiptRow(stringResource(Res.string.receipt_total_paid), formatIqd(visit.paidIqd), total = true)
    }
    TearLine()
    Section(gap = 8.dp) {
        MetaRow(stringResource(Res.string.receipt_paid_with), visit.paymentMethod.localized())
        MetaRow(stringResource(Res.string.receipt_number), visit.receiptNumber, mono = true)
        MetaRow(stringResource(Res.string.receipt_cashier), visit.cashier)
    }
}

@Composable
private fun ColumnScope.PaymentReceiptBody(payment: PaymentReceipt) {
    val colors = KhazenaTheme.colors
    // Figma 04c: the plan's app tile — violet, a sun corner, and a cream member card with the K mark.
    Box(Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(colors.blockViolet)) {
        Box(Modifier.align(Alignment.TopEnd).offset(x = 14.dp, y = (-14).dp).size(40.dp).background(colors.blockSun, CircleShape))
        Column(
            Modifier.align(Alignment.Center).offset(y = 4.dp).size(width = 38.dp, height = 26.dp).clip(RoundedCornerShape(6.dp))
                .background(colors.surfaceBackground).padding(5.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Image(painterResource(KhazenaLogo.MarkOnPaper), null, Modifier.size(width = 9.dp, height = 10.dp))
            Box(Modifier.size(width = 16.dp, height = 3.dp).background(colors.blockEmber, KhazenaRadius.pill))
        }
    }
    ReceiptHeader(payment.title.localized(), payment.paidAtLabel.localized())
    ReceiptBadge(stringResource(Res.string.receipt_paid))
    TearLine()
    Section {
        ReceiptRow(stringResource(Res.string.receipt_plan), payment.plan.localized())
        ReceiptRow(stringResource(Res.string.receipt_valid), payment.validLabel.localized())
        ReceiptRow(stringResource(Res.string.receipt_auto_renewal), stringResource(if (payment.autoRenewal) Res.string.receipt_on else Res.string.receipt_off))
    }
    TearLine()
    Section {
        ReceiptRow(stringResource(Res.string.receipt_price), formatIqd(payment.priceIqd))
        payment.offer?.let { offer ->
            ReceiptRow(
                offer.localized(),
                "⁦−" + formatIqd(payment.priceIqd - payment.chargedIqd) + "⁩",
                valueColor = colors.statusSuccess,
            )
        }
        ReceiptRow(stringResource(Res.string.receipt_total_charged), formatIqd(payment.chargedIqd), total = true)
    }
    TearLine()
    Section(gap = 8.dp) {
        MetaRow(stringResource(Res.string.receipt_method), payment.method.localized())
        MetaRow(stringResource(Res.string.receipt_transaction), payment.transactionId, mono = true)
        MetaRow(stringResource(Res.string.receipt_invoice), payment.invoiceNumber, mono = true)
    }
}

@Composable
private fun ReceiptHeader(title: String, meta: String) {
    val colors = KhazenaTheme.colors
    Column(Modifier.padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = KhazenaTheme.typography.headingH4, color = colors.textPrimary, textAlign = TextAlign.Center)
        Text(meta, style = KhazenaTheme.typography.labelXSMedium, color = colors.textSecondary, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ReceiptBadge(label: String) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.height(24.dp).clip(KhazenaRadius.pill).background(colors.surfaceBackground).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(KhazenaIcons.Check), null, Modifier.size(12.dp), tint = colors.statusVerified)
        Text(label.uppercase(), style = KhazenaTheme.typography.monoTagS, color = colors.textPrimary, maxLines = 1)
    }
}

// Figma 04b/04c: a plain hairline between the receipt's sections.
@Composable
private fun TearLine() {
    HorizontalDivider(Modifier.padding(horizontal = 20.dp), thickness = 1.dp, color = KhazenaTheme.colors.borderDefault)
}

@Composable
private fun Section(gap: androidx.compose.ui.unit.Dp = 10.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(gap), content = content)
}

@Composable
private fun ReceiptRow(label: String, value: String, total: Boolean = false, valueColor: androidx.compose.ui.graphics.Color? = null) {
    val colors = KhazenaTheme.colors
    val style: TextStyle = if (total) KhazenaTheme.typography.labelLBold else KhazenaTheme.typography.labelMSemiBold
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = if (total) style else KhazenaTheme.typography.labelSMedium,
            // Figma: line labels are secondary, the discount line takes its value's green, the total stays ink.
            color = if (total) colors.textPrimary else valueColor ?: colors.textSecondary,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(value, style = style, color = valueColor ?: colors.textPrimary, maxLines = 1)
    }
}

@Composable
private fun MetaRow(label: String, value: String, mono: Boolean = false) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = type.labelXSMedium, color = colors.textSecondary, modifier = Modifier.weight(1f), maxLines = 1)
        Text(if (mono) "⁦$value⁩" else value, style = if (mono) type.monoTagS else type.labelXSMedium, color = colors.textPrimary, maxLines = 1)
    }
}
