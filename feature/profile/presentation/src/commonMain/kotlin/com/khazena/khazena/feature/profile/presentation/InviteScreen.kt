package com.khazena.khazena.feature.profile.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.softReveal
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.share.ShareSheet
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.profile.domain.PlanMember
import com.khazena.khazena.feature.profile.domain.SharedPlan
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.loading
import khazena.feature.profile.presentation.generated.resources.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// shortcut: placeholder domain, like the store links; becomes a real deep link with App Links.
private fun inviteLink(code: String) = "https://khazena.app/invite/$code"

@Composable
fun InviteRoot(onBack: () -> Unit, viewModel: InviteViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    val clipboard = LocalClipboardManager.current
    val plan = (state.content.content as? LoadState.Data)?.value
    InviteScreen(state, toast) { action ->
        when (action) {
            InviteAction.OnBack -> onBack()
            InviteAction.OnCopyCode -> plan?.let {
                clipboard.setText(AnnotatedString(it.code))
                toast.show(UiText.Resource(Res.string.invite_copied))
            }
            else -> Unit
        }
        viewModel.onAction(action)
    }
    if (state.isSharing && plan != null) {
        val link = inviteLink(plan.code)
        ShareSheet(
            subject = stringResource(Res.string.invite_title),
            text = stringResource(Res.string.invite_share_text, plan.code) + "\n" + link,
            link = link,
            onLinkCopied = { toast.show(UiText.Resource(Res.string.invite_link_copied)) },
            onDismiss = { viewModel.onAction(InviteAction.OnShareDismiss) },
        )
    }
}

@Composable
fun InviteScreen(state: InviteState, toastState: MessageToastState, onAction: (InviteAction) -> Unit) {
    val plan = (state.content.content as? LoadState.Data)?.value
    val shared = (plan?.friends?.size ?: 0) > 0
    StateScreen(
        state = state.content,
        onRefresh = { onAction(InviteAction.OnRefresh) },
        onRetry = { onAction(InviteAction.OnRetry) },
        toastState = toastState,
        bottomClearance = 32.dp,
        topBar = { scrolled ->
            AnimatedContent(shared, transitionSpec = { softReveal() }, label = "invite-title") { joined ->
                KhazenaTopBar(
                    title = stringResource(if (joined) Res.string.plan_title else Res.string.invite_title),
                    backLabel = stringResource(Res.string.back),
                    onBack = { onAction(InviteAction.OnBack) },
                    scrolled = scrolled,
                )
            }
        },
        loading = { InviteSkeleton() },
        empty = {},
        footer = {
            if (plan != null && plan.seatsLeft > 0) {
                KhazenaButton(
                    if (shared) pluralStringResource(Res.plurals.plan_invite_more, plan.seatsLeft, plan.seatsLeft) else stringResource(Res.string.invite_share),
                    { onAction(InviteAction.OnShareClick) },
                    Modifier.fillMaxWidth(),
                    icon = KhazenaIcons.Export,
                )
            }
        },
    ) { loaded ->
        // A friend joining swaps the invite pitch (05f) for the plan overview (05f·B) with a soft cross-fade.
        AnimatedContent(loaded.friends.isNotEmpty(), transitionSpec = { softReveal() }, label = "invite-state") { joined ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (joined) SharedPlanContent(loaded, state.today, onAction) else InvitePitch(loaded, onAction)
            }
        }
    }
}

@Composable
private fun InvitePitch(plan: SharedPlan, onAction: (InviteAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val ends = formatDate(plan.endsOn)
    GiftArt(plan, Modifier.revealOnAppear(0))
    Text(
        stringResource(Res.string.invite_headline),
        style = type.headingH2Tight,
        color = colors.textPrimary,
        modifier = Modifier.padding(top = 4.dp).revealOnAppear(1).semantics { heading() },
    )
    Column(Modifier.fillMaxWidth().revealOnAppear(2).clip(KhazenaRadius.card).background(colors.surfaceCard).padding(horizontal = 14.dp)) {
        val steps = listOf(
            Triple(colors.surfaceTile, stringResource(Res.string.invite_step1), stringResource(Res.string.invite_step1_detail, plan.seats)),
            Triple(colors.blockSun, stringResource(Res.string.invite_step2), stringResource(Res.string.invite_step2_detail)),
            Triple(colors.blockEmber, stringResource(Res.string.invite_step3), stringResource(Res.string.invite_step3_detail, ends)),
        )
        steps.forEachIndexed { index, (color, title, detail) ->
            if (index > 0) HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(28.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
                    Text("${index + 1}", style = type.monoTag.copy(fontSize = 13.sp, letterSpacing = 0.sp), color = colors.textPrimary)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = type.bodyM.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
                    Text(detail, style = type.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary)
                }
            }
        }
    }
    CodeTicket(plan.code, Modifier.revealOnAppear(3)) { onAction(InviteAction.OnCopyCode) }
    Text(
        stringResource(Res.string.invite_note, plan.seatsLeft, ends).uppercase(),
        style = type.monoKicker,
        color = colors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().revealOnAppear(4),
    )
}

// Figma 05f: a gift on a violet panel, the owner on the left, two open seats on the right.
@Composable
private fun GiftArt(plan: SharedPlan, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val owner = plan.members.firstOrNull { it.isOwner }
    Box(modifier.fillMaxWidth().height(216.dp).clip(RoundedCornerShape(24.dp)).background(colors.blockViolet)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
            Text(stringResource(Res.string.invite_kicker).uppercase(), style = type.monoKicker, color = colors.textOnDark, modifier = Modifier.weight(1f))
            Text(stringResource(Res.string.invite_you_plus, plan.seats).uppercase(), style = type.monoKicker, color = colors.textOnDark)
        }
        Box(Modifier.align(Alignment.TopStart).offset(44.dp, 50.dp).size(14.dp, 6.dp).rotate(30f).background(colors.blockEmber, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.BottomStart).offset(26.dp, (-60).dp).size(22.dp, 7.dp).rotate(-30f).background(colors.blockSun, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.TopEnd).offset((-24).dp, 52.dp).size(14.dp, 6.dp).rotate(-35f).background(colors.surfaceCard, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.BottomEnd).offset((-18).dp, (-46).dp).size(16.dp, 6.dp).rotate(30f).background(colors.blockEmber, KhazenaRadius.pill))
        Box(
            Modifier.align(Alignment.CenterStart).offset(x = 30.dp, y = 10.dp).size(52.dp).background(colors.textOnDark, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(owner?.initials.orEmpty(), style = type.headingH4.copy(fontSize = 20.sp, letterSpacing = (-0.03).em), color = colors.blockViolet)
        }
        Gift(Modifier.align(Alignment.Center).offset(y = 14.dp))
        Column(Modifier.align(Alignment.CenterEnd).offset(x = (-30).dp, y = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(plan.seats) { i -> OpenSeat(Modifier.offset(x = if (i == 0) (-8).dp else 0.dp)) }
        }
        Text(
            pluralStringResource(Res.plurals.invite_seats_tag, plan.seats, plan.seats).uppercase(),
            style = type.monoKicker,
            color = colors.textPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 14.dp)
                .clip(KhazenaRadius.pill)
                .background(colors.textOnDark)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun Gift(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.size(width = 128.dp, height = 140.dp)) {
        // Bow loops, then the box, lid, ribbon and knot.
        Box(Modifier.align(Alignment.TopCenter).offset(x = (-22).dp, y = 6.dp).size(44.dp, 18.dp).rotate(-35f).background(colors.blockEmber, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.TopCenter).offset(x = 22.dp, y = 6.dp).size(44.dp, 18.dp).rotate(35f).background(colors.blockEmber, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.BottomCenter).size(width = 116.dp, height = 92.dp).clip(RoundedCornerShape(16.dp)).background(colors.blockSun))
        Box(Modifier.align(Alignment.TopCenter).offset(y = 30.dp).size(width = 128.dp, height = 26.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFB800)))
        Box(Modifier.align(Alignment.BottomCenter).size(width = 20.dp, height = 110.dp).background(colors.blockEmber))
        Box(Modifier.align(Alignment.TopCenter).offset(y = 16.dp).size(24.dp).background(colors.blockInk, CircleShape))
    }
}

@Composable
private fun OpenSeat(modifier: Modifier = Modifier) {
    val ring = KhazenaTheme.colors.textOnDark
    Box(modifier.size(46.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(46.dp)) {
            drawCircle(ring.copy(alpha = 0.16f))
            drawCircle(ring, style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))))
        }
        Icon(painterResource(KhazenaIcons.PlusBold), null, Modifier.size(14.dp), tint = ring)
    }
}

@Composable
private fun SharedPlanContent(plan: SharedPlan, today: LocalDate, onAction: (InviteAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val ends = formatDate(plan.endsOn)
    val daysLeft = today.daysUntil(plan.endsOn).coerceAtLeast(0)
    Column(
        Modifier.fillMaxWidth().revealOnAppear(0).clip(RoundedCornerShape(24.dp)).background(colors.blockViolet).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(Res.string.plan_kicker, plan.plan.localized()).uppercase(),
                style = type.monoKicker,
                color = colors.textOnDark,
                modifier = Modifier.weight(1f),
            )
            Text(
                pluralStringResource(Res.plurals.plan_days_left, daysLeft, daysLeft).uppercase(),
                style = type.monoKicker,
                color = colors.textPrimary,
                modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockSun).padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
        Text(
            pluralStringResource(Res.plurals.plan_friends_joined, plan.friends.size, plan.friends.size),
            style = type.headingH2Tight,
            color = colors.textOnDark,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(pluralStringResource(Res.plurals.plan_seats_left, plan.seatsLeft, plan.seatsLeft), style = type.bodyS, color = colors.textOnDark)
        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SeatBar(colors.blockSun, stringResource(Res.string.plan_you), Modifier.weight(1f))
            plan.friends.forEach { SeatBar(colors.blockEmber, stringResource(Res.string.plan_friend), Modifier.weight(1f)) }
            repeat(plan.seatsLeft) { SeatBar(colors.textOnDark.copy(alpha = 0.3f), stringResource(Res.string.plan_free), Modifier.weight(1f)) }
        }
        Row(Modifier.padding(top = 12.dp)) {
            Text(stringResource(Res.string.plan_started, formatDate(plan.startedOn)), style = type.bodyS, color = colors.textOnDark.copy(alpha = 0.7f), modifier = Modifier.weight(1f))
            Text(stringResource(Res.string.plan_ends, ends), style = type.labelSMedium.copy(fontWeight = FontWeight.Bold), color = colors.textOnDark)
        }
    }
    Text(
        stringResource(Res.string.plan_members).uppercase(),
        style = type.monoKicker,
        color = colors.textSecondary,
        modifier = Modifier.padding(start = 2.dp, top = 4.dp).revealOnAppear(1).semantics { heading() },
    )
    Column(Modifier.fillMaxWidth().revealOnAppear(2).clip(KhazenaRadius.card).background(colors.surfaceCard).padding(horizontal = 14.dp)) {
        plan.members.forEachIndexed { index, member ->
            if (index > 0) HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
            MemberRow(member)
        }
        repeat(plan.seatsLeft) {
            HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
            OpenSeatRow(plan.seatsLeft) { onAction(InviteAction.OnShareClick) }
        }
    }
    Row(
        Modifier.fillMaxWidth().revealOnAppear(3).clip(KhazenaRadius.card).background(colors.surfaceTile).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(KhazenaIcons.InfoBold), null, Modifier.padding(top = 1.dp).size(16.dp), tint = colors.textPrimary)
        Text(stringResource(Res.string.plan_note, ends), style = type.bodyS, color = colors.textPrimary)
    }
    CodeTicket(plan.code, Modifier.revealOnAppear(4)) { onAction(InviteAction.OnCopyCode) }
}

@Composable
private fun SeatBar(color: Color, label: String, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.fillMaxWidth().height(6.dp).background(color, KhazenaRadius.pill))
        Text(label.uppercase(), style = KhazenaTheme.typography.monoKicker.copy(fontSize = 9.sp), color = KhazenaTheme.colors.textOnDark)
    }
}

@Composable
private fun MemberRow(member: PlanMember) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).background(if (member.isOwner) colors.blockViolet else colors.blockEmber, CircleShape), contentAlignment = Alignment.Center) {
            Text(member.initials, style = type.labelMSemiBold, color = if (member.isOwner) colors.textOnViolet else colors.textPrimary)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(member.name, style = type.labelMSemiBold, color = colors.textPrimary)
            Text(
                if (member.isOwner) {
                    stringResource(Res.string.plan_owner_meta, member.visits)
                } else {
                    stringResource(Res.string.plan_joined_meta, member.joinedOn?.let { formatDate(it) }.orEmpty(), member.visits)
                },
                style = type.bodyS.copy(fontSize = 12.sp),
                color = colors.textSecondary,
            )
        }
        Text(
            stringResource(if (member.isOwner) Res.string.plan_owner else Res.string.plan_joined).uppercase(),
            style = type.monoTagS,
            color = colors.textPrimary,
            modifier = Modifier.clip(KhazenaRadius.pill).background(if (member.isOwner) colors.blockSun else colors.surfaceTile).padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun OpenSeatRow(left: Int, onInvite: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onInvite).padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(40.dp)) {
                drawCircle(colors.blockViolet.copy(alpha = 0.08f))
                drawCircle(colors.blockViolet, style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))))
            }
            Icon(painterResource(KhazenaIcons.PlusBold), null, Modifier.size(12.dp), tint = colors.blockViolet)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(pluralStringResource(Res.plurals.plan_seat_left_row, left, left), style = type.labelMSemiBold, color = colors.textPrimary)
            Text(stringResource(Res.string.plan_fill), style = type.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary)
        }
        Text(
            stringResource(Res.string.plan_invite).uppercase(),
            style = type.monoTagS,
            color = colors.textPrimary,
            modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockEmber).padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

// A ticket: the code on the left, a dashed tear and the copy button on the right, notches cut into both edges.
@Composable
private fun CodeTicket(code: String, modifier: Modifier = Modifier, onCopy: () -> Unit) {
    val colors = KhazenaTheme.colors
    val background = colors.surfaceBackground
    Box(modifier.fillMaxWidth().height(76.dp).clip(KhazenaRadius.card).background(colors.surfaceCard)) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(background, 9.dp.toPx(), Offset(0f, size.height / 2))
            drawCircle(background, 9.dp.toPx(), Offset(size.width, size.height / 2))
        }
        Row(Modifier.fillMaxWidth().fillMaxHeight().padding(start = 22.dp, end = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(Res.string.invite_code_label).uppercase(), style = KhazenaTheme.typography.monoKicker, color = colors.textSecondary)
                Text("⁦$code⁩", style = KhazenaTheme.typography.headingH2Tight, color = colors.textPrimary, maxLines = 1)
            }
            Canvas(Modifier.width(1.dp).height(52.dp)) {
                drawLine(colors.borderStrong, Offset(0f, 0f), Offset(0f, size.height), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())))
            }
            Spacer(Modifier.width(14.dp))
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(colors.surfaceTile).border(1.dp, colors.borderDefault, CircleShape)
                    .clickable(role = Role.Button, onClickLabel = stringResource(Res.string.invite_copy), onClick = rememberHapticClick(HapticFeedbackType.Confirm, onClick = onCopy)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.CopyBold), stringResource(Res.string.invite_copy), Modifier.size(16.dp), tint = colors.textPrimary)
            }
        }
    }
}

// Same frame as the invite pitch (art, headline, steps, code) so it fades in without moving.
@Composable
private fun InviteSkeleton() {
    KhazenaShimmer(stringResource(CoreRes.string.loading)) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            KhazenaSkeleton(Modifier.fillMaxWidth().height(216.dp), RoundedCornerShape(24.dp))
            KhazenaSkeleton(Modifier.padding(top = 4.dp).fillMaxWidth(0.8f).height(52.dp))
            KhazenaSkeleton(Modifier.fillMaxWidth().height(186.dp), KhazenaRadius.card)
            KhazenaSkeleton(Modifier.fillMaxWidth().height(76.dp), KhazenaRadius.card)
        }
    }
}
