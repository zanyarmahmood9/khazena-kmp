package com.khazena.khazena.feature.wallet.presentation

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import com.khazena.khazena.core.designsystem.pressScale
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonSize
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaMembershipCard
import com.khazena.khazena.core.designsystem.component.KhazenaSectionHeader
import com.khazena.khazena.core.designsystem.component.KhazenaTag
import com.khazena.khazena.core.designsystem.component.TagType
import com.khazena.khazena.core.designsystem.revealOnAppear
import khazena.core.presentation.generated.resources.loading
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.placeholderPhoto
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.wallet.domain.MonthlySaving
import com.khazena.khazena.feature.wallet.domain.PaymentReceipt
import com.khazena.khazena.feature.wallet.domain.Visit
import com.khazena.khazena.feature.wallet.domain.Wallet
import com.khazena.khazena.feature.wallet.domain.WalletMembership
import khazena.feature.wallet.presentation.generated.resources.*
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import khazena.core.presentation.generated.resources.Res as CoreRes

@Composable
fun WalletRoot(
    onScanMe: () -> Unit,
    onOpenVisit: (String) -> Unit,
    onOpenPayment: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    viewModel: WalletViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { toast.show(it) }
    WalletScreen(
        state = state,
        toastState = toast,
        onAction = { action ->
            when (action) {
                WalletAction.OnShowQrClick -> onScanMe()
                is WalletAction.OnVisitClick -> onOpenVisit(action.id)
                is WalletAction.OnPaymentClick -> onOpenPayment(action.id)
                WalletAction.OnNotificationsClick -> onOpenNotifications()
                WalletAction.OnManagePlanClick, WalletAction.OnRenewClick -> onOpenPlans()
                WalletAction.OnSeeAllVisitsClick -> onOpenOrderHistory()
                else -> Unit
            }
            viewModel.onAction(action)
        },
    )
}

@Composable
fun WalletScreen(state: WalletState, toastState: MessageToastState, onAction: (WalletAction) -> Unit) {
    StateScreen(
        state = state.content,
        onRefresh = { onAction(WalletAction.OnRefresh) },
        onRetry = { onAction(WalletAction.OnRetry) },
        toastState = toastState,
        header = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(Res.string.wallet_title),
                    style = KhazenaTheme.typography.headingH1,
                    color = KhazenaTheme.colors.textPrimary,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                KhazenaIconButton(
                    KhazenaIcons.Bell,
                    stringResource(Res.string.wallet_notifications),
                    { onAction(WalletAction.OnNotificationsClick) },
                    style = IconButtonStyle.White,
                )
            }
        },
        empty = {},
        loading = { WalletSkeleton() },
    ) { wallet ->
        val expired = wallet.membership.daysLeft(state.today) < 0
        MembershipCard(wallet.membership, state.today, expired, Modifier.revealOnAppear(0))
        if (expired) {
            wallet.membership.renewal?.let { offer ->
                RenewBanner(
                    offer = stringResource(Res.string.wallet_renew_offer, offer.plan.localized(), formatIqd(offer.priceIqd), offer.discountPercent),
                    onRenew = { onAction(WalletAction.OnRenewClick) },
                    modifier = Modifier.revealOnAppear(1),
                )
            }
        } else {
            Row(Modifier.revealOnAppear(1), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KhazenaButton(
                    stringResource(Res.string.wallet_show_qr),
                    { onAction(WalletAction.OnShowQrClick) },
                    Modifier.weight(1f),
                    size = ButtonSize.Block,
                    icon = KhazenaIcons.QrCodeLine,
                    paddingX = 12.dp,
                )
                KhazenaButton(
                    stringResource(Res.string.wallet_manage_plan),
                    { onAction(WalletAction.OnManagePlanClick) },
                    Modifier.weight(1f),
                    variant = ButtonVariant.Secondary,
                    size = ButtonSize.Block,
                    icon = KhazenaIcons.ArrowsClockwise,
                    paddingX = 12.dp,
                )
            }
        }
        SavingsCard(wallet, expired, Modifier.revealOnAppear(2))
        Spacer(Modifier.height(4.dp))
        KhazenaSectionHeader(
            stringResource(Res.string.wallet_recent_visits),
            Modifier.revealOnAppear(3),
            linkLabel = stringResource(Res.string.wallet_see_all),
            onLinkClick = { onAction(WalletAction.OnSeeAllVisitsClick) },
        )
        ListCard(Modifier.revealOnAppear(4)) {
            wallet.recentVisits.forEachIndexed { index, visit ->
                if (index > 0) RowDivider()
                VisitRow(visit, index) { onAction(WalletAction.OnVisitClick(visit.id)) }
            }
        }
        Spacer(Modifier.height(4.dp))
        KhazenaSectionHeader(stringResource(Res.string.wallet_payments), Modifier.revealOnAppear(5))
        ListCard(Modifier.revealOnAppear(6)) {
            wallet.payments.forEachIndexed { index, payment ->
                if (index > 0) RowDivider()
                // The payment for the plan running now gets the lavender tile; older ones sit on beige (Figma 04a).
                PaymentRow(payment, current = index == 0 && !expired) { onAction(WalletAction.OnPaymentClick(payment.id)) }
            }
        }
        SecureNote(Modifier.revealOnAppear(7))
    }
}

@Composable
private fun MembershipCard(membership: WalletMembership, today: LocalDate, expired: Boolean, modifier: Modifier = Modifier) {
    val daysLeft = membership.daysLeft(today)
    KhazenaMembershipCard(
        active = !expired,
        planBadge = stringResource(Res.string.wallet_badge),
        statusLabel = stringResource(if (expired) Res.string.wallet_expired else Res.string.wallet_active),
        memberLabel = stringResource(Res.string.wallet_member),
        memberName = membership.memberName,
        planLabel = stringResource(Res.string.wallet_plan),
        planName = membership.plan.localized(),
        dateLabel = stringResource(if (expired) Res.string.wallet_expired_on else Res.string.wallet_valid_until),
        date = formatDate(membership.expiresOn),
        progress = if (expired) 1f else membership.progress(today),
        progressLabel = if (expired) {
            pluralStringResource(Res.plurals.wallet_expired_ago, abs(daysLeft), abs(daysLeft))
        } else {
            pluralStringResource(Res.plurals.wallet_days_left, daysLeft, daysLeft)
        },
        locked = expired,
        memberId = stringResource(Res.string.wallet_member_id, membership.memberId),
        modifier = modifier,
    )
}

// Figma 04d: a white card under the locked membership card, with an orange renew button and the offer in green.
@Composable
private fun RenewBanner(offer: String, onRenew: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        modifier.fillMaxWidth().clip(KhazenaRadius.block).background(colors.surfaceCard).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.wallet_expired_title), style = type.labelLBold, color = colors.textPrimary)
            Text(stringResource(Res.string.wallet_expired_body), style = type.bodyS, color = colors.textSecondary)
        }
        KhazenaButton(stringResource(Res.string.wallet_renew), onRenew, Modifier.fillMaxWidth(), size = ButtonSize.Block, icon = KhazenaIcons.ArrowsClockwise)
        Text(
            offer,
            style = type.labelXSMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.statusSuccess,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SavingsCard(wallet: Wallet, expired: Boolean, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        modifier.fillMaxWidth().clip(KhazenaRadius.block).background(colors.surfaceCard).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(Res.string.wallet_total_saved), style = type.labelXSMedium, color = colors.textSecondary)
                // Figma: the amount at 28, "IQD" after it at 15 in the secondary colour.
                Text(
                    buildAnnotatedString {
                        append(formatGrouped(wallet.totalSavedIqd))
                        withStyle(SpanStyle(fontSize = 15.sp, color = colors.textSecondary)) { append(" IQD") }
                    },
                    style = type.headingH2Tight,
                    color = colors.textPrimary,
                    maxLines = 1,
                )
            }
            if (expired) {
                // Figma 04d: an ink pill once the plan has expired.
                Text(
                    stringResource(Res.string.wallet_lifetime).uppercase(),
                    style = type.monoTagS,
                    color = colors.textOnDark,
                    modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockInk).padding(horizontal = 10.dp, vertical = 5.dp),
                )
            } else {
                KhazenaTag(stringResource(Res.string.wallet_plan_multiple, planMultiple(wallet.totalSavedIqd, wallet.planPriceIqd)), type = TagType.Discount)
            }
        }
        MonthlyBars(wallet.monthlySavings, highlight = !expired)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat(formatGrouped(wallet.visitCount.toLong()), stringResource(Res.string.wallet_visits), Modifier.weight(1f))
            MiniStat(formatGrouped(wallet.placeCount.toLong()), stringResource(Res.string.wallet_places), Modifier.weight(1f))
            MiniStat(
                "⁦" + stringResource(Res.string.wallet_percent, wallet.averageDiscountPercent) + "⁩",
                stringResource(Res.string.wallet_avg_discount),
                Modifier.weight(1.3f),
            )
        }
    }
}

// Same frame as the loaded wallet (card, actions, savings, recent visits) so content fades in without moving.
@Composable
private fun WalletSkeleton() {
    val colors = KhazenaTheme.colors
    KhazenaShimmer(stringResource(CoreRes.string.loading)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            KhazenaSkeleton(Modifier.fillMaxWidth().height(214.dp), KhazenaRadius.block)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KhazenaSkeleton(Modifier.weight(1f).height(48.dp), KhazenaRadius.pill)
                KhazenaSkeleton(Modifier.weight(1f).height(48.dp), KhazenaRadius.pill)
            }
            KhazenaSkeleton(Modifier.fillMaxWidth().height(261.dp), KhazenaRadius.block)
            Spacer(Modifier.height(4.dp))
            KhazenaSkeleton(Modifier.size(width = 140.dp, height = 22.dp))
            Column(Modifier.fillMaxWidth().clip(KhazenaRadius.block).background(colors.surfaceCard).padding(horizontal = 18.dp, vertical = 6.dp)) {
                repeat(4) {
                    Row(Modifier.fillMaxWidth().height(66.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        KhazenaSkeleton(Modifier.size(44.dp), KhazenaRadius.sm)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            KhazenaSkeleton(Modifier.size(width = 110.dp, height = 13.dp))
                            KhazenaSkeleton(Modifier.size(width = 150.dp, height = 11.dp))
                        }
                    }
                }
            }
        }
    }
}

/** "2.5" for 186,500 saved on a 75,000 plan, rounded to one decimal. */
internal fun planMultiple(savedIqd: Long, planIqd: Long): String {
    if (planIqd <= 0) return "0"
    val tenths = (savedIqd * 10 + planIqd / 2) / planIqd
    return if (tenths % 10 == 0L) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
}

/** "33.5k" for 33,500. */
internal fun compactIqd(iqd: Long): String {
    val tenths = (iqd + 50) / 100
    return if (tenths % 10 == 0L) "${tenths / 10}k" else "${tenths / 10}.${tenths % 10}k"
}

// Figma 04a: past months in lavender, the best month in violet, and the picked month (the current one at first) in ink
// with its amount above it. Tapping another month moves the ink and the amount there; tapping it again goes back.
@Composable
private fun MonthlyBars(months: List<MonthlySaving>, highlight: Boolean) {
    val current = if (highlight) months.lastIndex else -1
    // The best month stays violet even once the plan has expired (Figma 04d); only the ink pick needs a live plan.
    val best = months.indices.maxByOrNull { months[it].savedIqd } ?: -1
    var selected by rememberSaveable(months.size, highlight) { mutableIntStateOf(current) }
    // A month with nothing saved (an expired plan) shows no bar, so it doesn't set the floor (Figma 04d).
    val min = months.filter { it.savedIqd > 0 }.minOfOrNull { it.savedIqd } ?: 0L
    val span = ((months.maxOfOrNull { it.savedIqd } ?: 0L) - min).coerceAtLeast(1L)
    Row(
        Modifier.fillMaxWidth().height(BarMax + 40.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        months.forEachIndexed { index, month ->
            val fraction = ((month.savedIqd - min).toFloat() / span).coerceAtLeast(0f)
            val tone = when {
                index == selected -> BarTone.Picked
                index == best -> BarTone.Best
                else -> BarTone.Other
            }
            MonthBar(month, index, fraction, tone, Modifier.weight(1f)) {
                selected = if (selected == index) current else index
            }
        }
    }
}

private enum class BarTone { Other, Best, Picked }

// The lowest month stands 24dp and the highest 70dp, as in Figma.
private val BarMin = 24.dp
private val BarMax = 70.dp

// Figma's #CFC4FF: the brand violet at about a third over the white card.
private val Lavender @Composable get() = KhazenaTheme.colors.blockViolet.copy(alpha = 0.32f)

@Composable
private fun MonthBar(month: MonthlySaving, index: Int, fraction: Float, tone: BarTone, modifier: Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val picked = tone == BarTone.Picked
    val grow = remember { Animatable(0f) }
    LaunchedEffect(fraction) {
        delay((index * KhazenaMotion.STAGGER).milliseconds)
        grow.animateTo(fraction, tween(KhazenaMotion.LONG + 150, easing = KhazenaMotion.EmphasizedDecelerate))
    }
    val barColor by animateColorAsState(
        when (tone) {
            BarTone.Picked -> colors.blockInk
            BarTone.Best -> colors.blockViolet
            BarTone.Other -> Lavender
        },
        tween(KhazenaMotion.MEDIUM),
        label = "bar",
    )
    val labelColor by animateColorAsState(if (picked) colors.textPrimary else colors.textSecondary, tween(KhazenaMotion.MEDIUM), label = "bar-label")
    // The picked bar springs up a few dp so the move reads as a soft lift.
    val lift by animateDpAsState(if (picked) 4.dp else 0.dp, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow), label = "bar-lift")
    val description = "${month.month.localized()} ${formatIqd(month.savedIqd)}"
    Column(
        modifier
            .fillMaxHeight()
            .pressScale(interaction, pressedScale = 0.92f)
            .selectable(selected = picked, interactionSource = interaction, indication = null, role = Role.Tab) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onClick()
            }
            .clearAndSetSemantics {
                contentDescription = description
                selected = picked
                role = Role.Tab
                onClick { onClick(); true }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedVisibility(
                    visible = picked,
                    enter = fadeIn(tween(KhazenaMotion.MEDIUM)) +
                        scaleIn(spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow), initialScale = 0.6f, transformOrigin = TransformOrigin(0.5f, 1f)) +
                        slideInVertically(tween(KhazenaMotion.MEDIUM, easing = KhazenaMotion.EmphasizedDecelerate)) { it / 2 },
                    exit = fadeOut(tween(KhazenaMotion.SHORT)) + scaleOut(tween(KhazenaMotion.SHORT), targetScale = 0.8f, transformOrigin = TransformOrigin(0.5f, 1f)),
                ) {
                    Text(
                        compactIqd(month.savedIqd),
                        style = type.labelXSMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 13.sp),
                        color = colors.textOnDark,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.blockInk)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(if (month.savedIqd == 0L) 0.dp else BarMin + (BarMax - BarMin) * grow.value + lift)
                        .clip(KhazenaRadius.xs)
                        .background(barColor),
                )
            }
        }
        Text(
            month.month.localized(),
            style = type.labelXSMedium.copy(fontSize = 11.sp, fontWeight = if (picked) FontWeight.SemiBold else FontWeight.Normal),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun MiniStat(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Column(
        modifier.clip(KhazenaRadius.sm).background(colors.surfaceBackground).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(value, style = KhazenaTheme.typography.headingH4, color = colors.textPrimary, maxLines = 1)
        Text(label, style = KhazenaTheme.typography.labelXSMedium, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ListCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().clip(KhazenaRadius.block).background(KhazenaTheme.colors.surfaceCard).padding(horizontal = 8.dp, vertical = 6.dp)) {
        content()
    }
}

@Composable
private fun RowDivider() = HorizontalDivider(Modifier.padding(horizontal = 10.dp), thickness = 1.dp, color = KhazenaTheme.colors.borderDefault)

@Composable
private fun VisitRow(visit: Visit, index: Int, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        Modifier.fillMaxWidth().height(66.dp).clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val photo = demoPhoto(visit.photoKey)
        Image(
            if (photo != null) painterResource(photo) else placeholderPhoto(index),
            null,
            Modifier.size(44.dp).clip(KhazenaRadius.sm),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(visit.storeName.localized(), style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                stringResource(Res.string.wallet_visit_meta, visit.whenLabel.localized(), visit.discountPercent),
                style = type.labelXSMedium,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(formatIqd(visit.paidIqd), style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1)
            Text(
                stringResource(Res.string.wallet_saved_amount, formatGrouped(visit.savedIqd)),
                style = type.labelXSMedium,
                color = colors.statusSuccess,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PaymentRow(payment: PaymentReceipt, current: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        Modifier.fillMaxWidth().clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp).clip(KhazenaRadius.sm).background(if (current) Lavender else colors.surfaceTile),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.FileBold), null, Modifier.size(18.dp), tint = colors.textPrimary)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(payment.title.localized(), style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                "${formatDate(payment.paidOn)} · FIB · ⁦${payment.reference}⁩",
                style = type.labelXSMedium,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(formatIqd(payment.chargedIqd), style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(KhazenaIcons.DownloadSimpleBold), null, Modifier.size(11.dp), tint = colors.textSecondary)
                Text(stringResource(Res.string.wallet_pdf), style = type.monoTagS, color = colors.textSecondary)
            }
        }
    }
}

@Composable
private fun SecureNote(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Row(modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(KhazenaIcons.ShieldCheck), null, Modifier.size(14.dp), tint = colors.textSecondary)
        Spacer(Modifier.width(6.dp))
        Text(stringResource(Res.string.wallet_secure_note), style = KhazenaTheme.typography.labelXSMedium, color = colors.textSecondary)
    }
}

private fun t(en: String) = LocalizedText(en, en, en)

private val PreviewWallet = Wallet(
    membership = WalletMembership("Bandy Kamal", "KZ-4821-0937", t("1-Year Premium"), LocalDate(2026, 10, 12), LocalDate(2027, 10, 12), null),
    totalSavedIqd = 186_500,
    planPriceIqd = 75_000,
    monthlySavings = listOf("Jun" to 21_000L, "Jul" to 26_500L, "Aug" to 31_000L, "Sep" to 29_500L, "Oct" to 33_500L, "Nov" to 27_500L)
        .map { MonthlySaving(t(it.first), it.second) },
    visitCount = 23,
    placeCount = 11,
    averageDiscountPercent = 24,
    recentVisits = emptyList(),
    payments = emptyList(),
)

@Preview(name = "Active", widthDp = 390, heightDp = 1400)
@Composable
private fun WalletActivePreview() = KhazenaTheme {
    WalletScreen(WalletState(ContentState(LoadState.Data(PreviewWallet)), LocalDate(2026, 11, 1)), rememberMessageToastState()) {}
}
