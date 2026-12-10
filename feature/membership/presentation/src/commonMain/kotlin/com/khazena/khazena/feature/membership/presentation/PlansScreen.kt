package com.khazena.khazena.feature.membership.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaCheckbox
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaRadio
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.designsystem.rememberHapticToggle
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.membership.domain.MembershipPlan
import khazena.core.presentation.generated.resources.close
import khazena.core.presentation.generated.resources.coming_soon
import khazena.feature.membership.presentation.generated.resources.Res
import khazena.feature.membership.presentation.generated.resources.consent
import khazena.feature.membership.presentation.generated.resources.invite_body
import khazena.feature.membership.presentation.generated.resources.invite_free
import khazena.feature.membership.presentation.generated.resources.invite_title
import khazena.feature.membership.presentation.generated.resources.merchant_rules
import khazena.feature.membership.presentation.generated.resources.pay_accept_first
import khazena.feature.membership.presentation.generated.resources.pay_amount
import khazena.feature.membership.presentation.generated.resources.pay_cash
import khazena.feature.membership.presentation.generated.resources.pay_secure
import khazena.feature.membership.presentation.generated.resources.plans_best_value
import khazena.feature.membership.presentation.generated.resources.plans_or
import khazena.feature.membership.presentation.generated.resources.plans_per_month
import khazena.feature.membership.presentation.generated.resources.plans_save
import khazena.feature.membership.presentation.generated.resources.plans_subtitle
import khazena.feature.membership.presentation.generated.resources.plans_title
import khazena.feature.membership.presentation.generated.resources.restore
import khazena.feature.membership.presentation.generated.resources.subscription_policy
import khazena.feature.membership.presentation.generated.resources.terms_of_service
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

@Composable
fun PlansRoot(
    onClose: () -> Unit,
    onOpenInvoice: (String) -> Unit,
    onOpenJoin: () -> Unit,
    onActivated: () -> Unit,
    viewModel: PlansViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.eventFlow) { event ->
        when (event) {
            MembershipEvent.Activated -> onActivated()
            is MembershipEvent.OpenInvoice -> onOpenInvoice(event.planId)
            is MembershipEvent.ShowMessage -> toast.show(event.message)
            MembershipEvent.InvoiceSubmitted -> Unit
        }
    }
    PlansScreen(state, toast) { action ->
        when (action) {
            PlansAction.OnClose -> onClose()
            PlansAction.OnInviteClick -> onOpenJoin()
            // shortcut: the terms and policies have no design yet.
            PlansAction.OnTermsLinkClick -> toast.show(UiText.Resource(CoreRes.string.coming_soon))
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun PlansScreen(state: PlansState, toastState: MessageToastState, onAction: (PlansAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = KhazenaSpacing.screenMargin, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KhazenaIconButton(KhazenaIcons.X, stringResource(CoreRes.string.close), { onAction(PlansAction.OnClose) }, style = IconButtonStyle.White)
                Spacer(Modifier.weight(1f))
                Text(
                    stringResource(Res.string.restore),
                    style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textSecondary,
                    modifier = Modifier.textClickable { onAction(PlansAction.OnRestoreClick) }.padding(8.dp),
                )
            }
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.revealOnAppear(0), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(Res.string.plans_title), style = type.headingH2Tight, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                    Text(stringResource(Res.string.plans_subtitle), style = type.bodyM, color = colors.textSecondary)
                }
                LoadStateContent(state.plans, onRetry = { onAction(PlansAction.OnRetry) }, empty = {}, modifier = Modifier.fillMaxWidth()) { plans ->
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        plans.forEachIndexed { index, plan ->
                            PlanCard(plan, plan.id == state.selectedId, Modifier.revealOnAppear(index + 1)) { onAction(PlansAction.OnPlanClick(plan.id)) }
                        }
                        OrDivider(Modifier.revealOnAppear(plans.size + 1))
                        InviteCodeCard(Modifier.revealOnAppear(plans.size + 2)) { onAction(PlansAction.OnInviteClick) }
                        Consent(state.termsAccepted, Modifier.revealOnAppear(plans.size + 3), onAction)
                    }
                }
            }
            if (state.plans is LoadState.Data) Footer(state, onAction)
        }
        MessageToastHost(toastState, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 140.dp))
    }
}

@Composable
private fun PlanCard(plan: MembershipPlan, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val border by animateDpAsState(if (selected) 2.dp else 0.dp, tween(KhazenaMotion.SHORT), label = "plan-border")
    val borderColor by animateColorAsState(if (selected) colors.textPrimary else colors.surfaceCard, tween(KhazenaMotion.SHORT), label = "plan-border-color")
    Box(modifier.padding(top = if (plan.isBestValue) 10.dp else 0.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(KhazenaRadius.card)
                .background(colors.surfaceCard)
                .border(border, borderColor, KhazenaRadius.card)
                .selectable(selected = selected, role = Role.RadioButton, onClick = rememberHapticClick(haptic = !selected, onClick = onClick))
                .padding(horizontal = 16.dp)
                .padding(top = if (plan.isBestValue) 22.dp else 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                PlanIcon(Modifier.size(44.dp))
                Column(Modifier.weight(1f)) {
                    Text(plan.name.localized(), style = type.headingH4, color = colors.textPrimary)
                    Text(plan.tagline.localized(), style = type.bodyS, color = colors.textSecondary)
                }
                KhazenaRadio(selected, onClick, Modifier.clearAndSetSemantics {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(formatGrouped(plan.priceIqd), style = type.headingH1.copy(fontSize = 30.sp), color = colors.textPrimary)
                Column(Modifier.weight(1f)) {
                    Text(
                        formatIqd(plan.originalPriceIqd),
                        style = type.bodyS.copy(textDecoration = TextDecoration.LineThrough),
                        color = colors.textSecondary,
                    )
                    Text(stringResource(Res.string.plans_per_month, formatGrouped(plan.monthlyIqd)), style = type.bodyS, color = colors.textSecondary)
                }
                Text(
                    stringResource(Res.string.plans_save, plan.savePercent),
                    style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                    modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockSun).padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
        if (plan.isBestValue) {
            Row(
                Modifier
                    .offset(x = 14.dp, y = (-10).dp)
                    .clip(KhazenaRadius.pill)
                    .background(colors.blockSun)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(KhazenaIcons.StarFill), null, Modifier.size(11.dp), tint = colors.textPrimary)
                Text(stringResource(Res.string.plans_best_value, plan.savePercent).uppercase(), style = type.monoTagS, color = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun OrDivider(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = colors.borderDefault)
        Text(stringResource(Res.string.plans_or).uppercase(), style = KhazenaTheme.typography.monoKicker, color = colors.textSecondary)
        HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = colors.borderDefault)
    }
}

/** The violet "Have an invite code?" card, shared with the Premium required sheet. */
@Composable
internal fun InviteCodeCard(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        modifier
            .fillMaxWidth()
            .clip(KhazenaRadius.card)
            .background(colors.blockViolet)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(colors.blockSun), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.TicketBold), null, Modifier.size(22.dp), tint = colors.textPrimary)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(Res.string.invite_title), style = type.labelLBold, color = colors.textOnViolet)
            Text(stringResource(Res.string.invite_body), style = type.bodyS, color = colors.textOnViolet.copy(alpha = 0.85f))
        }
        Text(
            stringResource(Res.string.invite_free).uppercase(),
            style = type.monoTagS,
            color = colors.textPrimary,
            modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockSun).padding(horizontal = 8.dp, vertical = 4.dp),
        )
        Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.size(14.dp), tint = colors.textOnViolet)
    }
}

@Composable
private fun Consent(accepted: Boolean, modifier: Modifier = Modifier, onAction: (PlansAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val links = TextLinkStyles(SpanStyle(fontWeight = FontWeight.SemiBold, color = colors.textPrimary, textDecoration = TextDecoration.Underline))
    val names = listOf(stringResource(Res.string.terms_of_service), stringResource(Res.string.subscription_policy), stringResource(Res.string.merchant_rules))
    val template = stringResource(Res.string.consent, "\u0000", "\u0001", "\u0002")
    val text = buildAnnotatedString {
        template.forEach { char ->
            val index = char.code
            if (index < names.size) {
                withLink(LinkAnnotation.Clickable(names[index], links) { onAction(PlansAction.OnTermsLinkClick) }) { append(names[index]) }
            } else {
                append(char)
            }
        }
    }
    Row(
        modifier
            .fillMaxWidth()
            .clip(KhazenaRadius.sm)
            .toggleable(value = accepted, role = Role.Checkbox, onValueChange = rememberHapticToggle { onAction(PlansAction.OnTermsChange(it)) })
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        KhazenaCheckbox(accepted, { onAction(PlansAction.OnTermsChange(it)) }, Modifier.clearAndSetSemantics {})
        Text(text, style = KhazenaTheme.typography.bodyS, color = colors.textSecondary, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun Footer(state: PlansState, onAction: (PlansAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val plan = state.selected
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.surfaceCard.copy(alpha = 0.6f))
            .padding(horizontal = KhazenaSpacing.screenMargin)
            .padding(top = 12.dp, bottom = 8.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KhazenaButton(
            stringResource(Res.string.pay_amount, formatIqd(plan?.priceIqd ?: 0)),
            { onAction(PlansAction.OnPayClick) },
            Modifier.fillMaxWidth(),
            icon = KhazenaIcons.Lock,
            enabled = state.canPay,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(KhazenaIcons.ShieldCheck), null, Modifier.size(12.dp), tint = colors.textSecondary)
            Text(
                stringResource(if (state.termsAccepted) Res.string.pay_secure else Res.string.pay_accept_first),
                style = type.labelXSMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
        if (state.termsAccepted) {
            Text(
                stringResource(Res.string.pay_cash),
                style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline),
                color = colors.textPrimary,
                modifier = Modifier.textClickable { onAction(PlansAction.OnPayCashClick) }.padding(4.dp),
            )
        }
    }
}

/** The plan's app-icon tile: a violet card with the K mark on a sun corner (Figma 06a). */
@Composable
internal fun PlanIcon(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.clip(RoundedCornerShape(12.dp)).background(colors.blockViolet)) {
        Box(Modifier.align(Alignment.TopEnd).offset(x = 10.dp, y = (-10).dp).size(28.dp).background(colors.blockSun, RoundedCornerShape(50)))
        Box(
            Modifier
                .align(Alignment.Center)
                .offset(y = 3.dp)
                .fillMaxWidth(0.62f)
                .height(18.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.surfaceCard),
        ) {
            Text(
                "K",
                style = KhazenaTheme.typography.labelXSMedium.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                color = colors.blockViolet,
                modifier = Modifier.padding(start = 3.dp),
            )
            Box(Modifier.align(Alignment.BottomStart).padding(start = 3.dp, bottom = 3.dp).size(10.dp, 2.dp).background(colors.blockEmber, KhazenaRadius.pill))
        }
    }
}
