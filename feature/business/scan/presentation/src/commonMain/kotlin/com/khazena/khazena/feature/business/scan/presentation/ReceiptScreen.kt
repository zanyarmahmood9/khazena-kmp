package com.khazena.khazena.feature.business.scan.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.system.rememberShareLauncher
import com.khazena.khazena.feature.business.scan.domain.BillLine
import com.khazena.khazena.feature.business.scan.domain.Receipt
import com.khazena.khazena.feature.business.scan.domain.ScannedMember
import khazena.core.presentation.generated.resources.close
import khazena.feature.business.scan.presentation.generated.resources.*
import kotlin.time.Clock
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

@Composable
fun ReceiptRoot(
    onClose: () -> Unit,
    onScanNext: () -> Unit,
    onBackHome: () -> Unit,
    viewModel: ReceiptViewModel = koinViewModel(),
) {
    val receipt = viewModel.receipt
    if (receipt == null) {
        // Receipts live in memory for the demo; after process death there is nothing to show.
        LaunchedEffect(Unit) { onClose() }
        return
    }
    val share = rememberShareLauncher()
    val shareText = stringResource(
        Res.string.receipt_share_text,
        receipt.number,
        receipt.member.name,
        formatIqd(receipt.subtotalIqd),
        formatIqd(receipt.discountIqd),
        formatIqd(receipt.totalIqd),
    )
    ReceiptScreen(receipt, onClose = onClose, onShare = { share.more(shareText) }, onScanNext = onScanNext, onBackHome = onBackHome)
}

// B02e
@Composable
fun ReceiptScreen(receipt: Receipt, onClose: () -> Unit, onShare: () -> Unit, onScanNext: () -> Unit, onBackHome: () -> Unit) {
    val colors = KhazenaTheme.colors
    Column(Modifier.fillMaxSize().background(colors.surfaceBackground).statusBarsPadding().navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 18.dp).height(44.dp)) {
            KhazenaIconButton(KhazenaIcons.X, stringResource(CoreRes.string.close), onClose, Modifier.align(Alignment.CenterStart), style = IconButtonStyle.White)
            Text(
                stringResource(Res.string.receipt_title),
                style = KhazenaTheme.typography.headingH4.copy(fontSize = 20.sp),
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.Center).semantics { heading() },
            )
            KhazenaIconButton(KhazenaIcons.Export, stringResource(Res.string.receipt_share), onShare, Modifier.align(Alignment.CenterEnd), style = IconButtonStyle.White)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = KhazenaSpacing.screenMargin).padding(bottom = 24.dp)) {
            ReceiptCard(receipt)
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = KhazenaSpacing.screenMargin).padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KhazenaButton(stringResource(Res.string.scan_next), onScanNext, Modifier.fillMaxWidth().revealOnAppear(8))
            KhazenaButton(stringResource(Res.string.back_home), onBackHome, Modifier.fillMaxWidth().revealOnAppear(9), variant = ButtonVariant.Secondary)
        }
    }
}

@Composable
private fun ReceiptCard(receipt: Receipt) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val member = receipt.member
    val avatar = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) { avatar.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)) }
    Column(
        Modifier.fillMaxWidth().revealOnAppear(0).clip(RoundedCornerShape(24.dp)).background(colors.surfaceCard).padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.graphicsLayer { scaleX = avatar.value; scaleY = avatar.value }) {
            MemberAvatar(member.initials, 64.dp, colors.blockViolet, colors.textOnViolet, 22.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(member.name, style = type.labelLBold.copy(fontSize = 20.sp), color = colors.textPrimary)
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(Res.string.receipt_meta, member.plan.localized(), formatClock(receipt.createdAt)),
            style = type.bodyS.copy(fontSize = 12.sp),
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.revealOnAppear(1).clip(KhazenaRadius.pill).background(colors.surfaceBackground).padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(painterResource(KhazenaIcons.CheckLine), null, Modifier.size(12.dp), tint = colors.blockViolet)
            Text(stringResource(Res.string.receipt_badge).uppercase(), style = type.monoTagS.copy(fontSize = 10.sp), color = colors.textPrimary)
        }
        Spacer(Modifier.height(16.dp))
        TearLine()
        if (receipt.lines.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                receipt.lines.forEachIndexed { index, line ->
                    ReceiptRow(
                        "${line.quantity}× ${line.name.localized()}",
                        formatGrouped(line.totalIqd),
                        Modifier.revealOnAppear(index + 2),
                        labelStyle = type.bodyM.copy(fontSize = 14.sp),
                        labelColor = colors.textSecondary,
                    )
                }
            }
            TearLine()
        }
        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ReceiptRow(stringResource(Res.string.receipt_subtotal), formatIqd(receipt.subtotalIqd), labelStyle = type.bodyM.copy(fontSize = 14.sp), labelColor = colors.textSecondary)
            ReceiptRow(
                stringResource(Res.string.receipt_discount, member.discountPercent),
                "−" + formatIqd(receipt.discountIqd),
                labelStyle = type.bodyM.copy(fontSize = 14.sp),
                labelColor = colors.statusSuccess,
                valueColor = colors.statusSuccess,
            )
            TallyRow(stringResource(Res.string.bill_member_pays), receipt.totalIqd)
        }
        TearLine()
        Column(Modifier.fillMaxWidth().padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val small = type.bodyS.copy(fontSize = 12.sp)
            ReceiptRow(stringResource(Res.string.receipt_sent), stringResource(Res.string.receipt_wallet), labelStyle = small, labelColor = colors.textSecondary, valueStyle = small.copy(fontWeight = FontWeight.SemiBold))
            ReceiptRow(stringResource(Res.string.receipt_number), receipt.number, labelStyle = small, labelColor = colors.textSecondary, valueStyle = type.monoTagS.copy(fontSize = 11.sp))
            ReceiptRow(stringResource(Res.string.receipt_cashier), receipt.cashier, labelStyle = small, labelColor = colors.textSecondary, valueStyle = small.copy(fontWeight = FontWeight.SemiBold))
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    labelStyle: TextStyle,
    labelColor: Color,
    valueStyle: TextStyle = KhazenaTheme.typography.labelMSemiBold.copy(fontSize = 14.sp),
    valueColor: Color = KhazenaTheme.colors.textPrimary,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = labelStyle, color = labelColor, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = valueStyle, color = valueColor, maxLines = 1)
    }
}

/** "Member pays" counts up to the total as the receipt lands. */
@Composable
private fun TallyRow(label: String, total: Long) {
    val type = KhazenaTheme.typography
    val shown = remember { Animatable(0f) }
    LaunchedEffect(total) { shown.animateTo(total.toFloat(), tween(KhazenaMotion.LONG + 350, delayMillis = KhazenaMotion.MEDIUM, easing = FastOutSlowInEasing)) }
    val bold = type.labelLBold.copy(fontSize = 17.sp)
    ReceiptRow(label, formatIqd(shown.value.toLong()), labelStyle = bold, labelColor = KhazenaTheme.colors.textPrimary, valueStyle = bold)
}

@Composable
private fun TearLine() {
    val color = KhazenaTheme.colors.borderStrong
    Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(color, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())))
    }
}

@Preview(name = "Receipt", widthDp = 390, heightDp = 844)
@Composable
private fun ReceiptPreview() = KhazenaTheme {
    val member = ScannedMember("m1", "Bandy Kamal", "BK", LocalizedText("", "1-Year Premium", ""), 30, Clock.System.now())
    val lines = listOf(BillLine(LocalizedText("", "Chicken Kebab Platter", ""), 1, 12_000), BillLine(LocalizedText("", "Fresh Ayran", ""), 2, 1_500))
    ReceiptScreen(Receipt("r", "KZ-R-20261101-0417", member, lines, 15_000, "Hemn A.", Clock.System.now()), {}, {}, {}, {})
}
