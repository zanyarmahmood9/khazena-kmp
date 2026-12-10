package com.khazena.khazena.feature.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaCheckbox
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.rememberHapticToggle
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.profile.domain.LinkedBusiness
import com.khazena.khazena.feature.profile.domain.UserProfile
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.coming_soon
import khazena.feature.profile.presentation.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DeleteAccountRoot(
    onBack: () -> Unit,
    onDeleted: (firstName: String) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: DeleteAccountViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.eventFlow) { event ->
        when (event) {
            is DeleteAccountEvent.Deleted -> onDeleted(event.firstName)
            DeleteAccountEvent.LoggedOut -> onLoggedOut()
            is DeleteAccountEvent.ShowMessage -> toast.show(event.message)
        }
    }
    DeleteAccountScreen(state, toast) { action ->
        when (action) {
            DeleteAccountAction.OnBack -> onBack()
            // shortcut: store transfers go through support, which isn't built yet.
            DeleteAccountAction.OnTransferClick -> toast.show(UiText.Resource(CoreRes.string.coming_soon))
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun DeleteAccountScreen(state: DeleteAccountState, toastState: MessageToastState, onAction: (DeleteAccountAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val scroll = rememberScrollState()
    val profile = (state.profile as? LoadState.Data)?.value
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            KhazenaTopBar(
                title = stringResource(Res.string.delete_account),
                backLabel = stringResource(Res.string.back),
                onBack = { onAction(DeleteAccountAction.OnBack) },
                scrolled = scroll.value > 0,
            )
            Column(Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 8.dp, bottom = 24.dp)) {
                LoadStateContent(state.profile, onRetry = { onAction(DeleteAccountAction.OnRetry) }, empty = {}, modifier = Modifier.fillMaxWidth()) {
                    DeleteContent(it, state, onAction)
                }
            }
            if (profile != null) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 12.dp, bottom = 12.dp).navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KhazenaButton(
                        stringResource(Res.string.delete_button),
                        { onAction(DeleteAccountAction.OnDeleteClick) },
                        Modifier.fillMaxWidth(),
                        variant = ButtonVariant.Danger,
                        enabled = state.confirmed && !state.isDeleting,
                    )
                    KhazenaButton(
                        stringResource(Res.string.keep_button),
                        { onAction(DeleteAccountAction.OnBack) },
                        Modifier.fillMaxWidth(),
                        variant = ButtonVariant.Secondary,
                    )
                }
            }
        }
        MessageToastHost(toastState, Modifier.align(Alignment.BottomCenter).padding(bottom = 170.dp))
    }
    val business = profile?.linkedBusiness
    if (state.isBusinessWarningOpen && business != null) {
        BusinessWarningSheet(profile, business, onAction)
    }
}

@Composable
private fun DeleteContent(profile: UserProfile, state: DeleteAccountState, onAction: (DeleteAccountAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
        GoodbyeGraphic(profile.details.fullName, Modifier.revealOnAppear(0))
        Column(Modifier.revealOnAppear(1), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.delete_account).uppercase(), style = type.monoKicker, color = colors.textDanger)
            Text(stringResource(Res.string.delete_headline), style = type.headingH2Tight, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            Text(stringResource(Res.string.delete_body), style = type.bodyM, color = colors.textSecondary)
        }
        Column(Modifier.fillMaxWidth().revealOnAppear(2).clip(KhazenaRadius.card).background(colors.surfaceCard).padding(horizontal = 16.dp)) {
            val stats = profile.stats
            val losses = buildList {
                profile.membership?.let { membership ->
                    val days = membership.daysLeft(state.today).coerceAtLeast(0)
                    add(Triple(KhazenaIcons.CreditCardBold, stringResource(Res.string.lose_membership), pluralStringResource(Res.plurals.lose_membership_detail, days, days)))
                }
                add(
                    Triple(
                        KhazenaIcons.ReceiptBold,
                        stringResource(Res.string.lose_savings, formatIqd(stats.savedIqd)),
                        pluralStringResource(Res.plurals.lose_savings_detail, stats.visits, stats.visits),
                    ),
                )
                add(
                    Triple(
                        KhazenaIcons.HeartBold,
                        pluralStringResource(Res.plurals.lose_places, stats.savedPlaces, stats.savedPlaces),
                        stringResource(Res.string.lose_places_detail),
                    ),
                )
                add(Triple(KhazenaIcons.StarBold, stringResource(Res.string.lose_reviews), stringResource(Res.string.lose_reviews_detail)))
                if (profile.inviteSeats > 0) {
                    add(Triple(KhazenaIcons.UsersThree, stringResource(Res.string.lose_shared), stringResource(Res.string.lose_shared_detail)))
                }
            }
            losses.forEachIndexed { index, (icon, title, detail) ->
                if (index > 0) HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
                LossRow(icon, title, detail)
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .revealOnAppear(3)
                .clip(KhazenaRadius.card)
                .background(colors.surfaceCard)
                .clickable(role = Role.Button) { onAction(DeleteAccountAction.OnLogOutInsteadClick) }
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(colors.blockSun), contentAlignment = Alignment.Center) {
                Icon(painterResource(KhazenaIcons.PauseCircleBold), null, Modifier.size(18.dp), tint = colors.textPrimary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(Res.string.break_title), style = type.bodyM.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
                Text(stringResource(Res.string.break_body), style = type.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary)
            }
            Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.size(14.dp), tint = Color(0xFFB5AEA3))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .revealOnAppear(4)
                .clip(KhazenaRadius.sm)
                .toggleable(value = state.confirmed, role = Role.Checkbox, onValueChange = rememberHapticToggle { onAction(DeleteAccountAction.OnConfirmChange(it)) })
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KhazenaCheckbox(state.confirmed, { onAction(DeleteAccountAction.OnConfirmChange(it)) }, Modifier.clearAndSetSemantics {})
            Text(stringResource(Res.string.delete_confirm), style = type.bodyS, color = colors.textPrimary, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun LossRow(icon: DrawableResource, title: String, detail: String) {
    val colors = KhazenaTheme.colors
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(colors.statusDangerTint), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(18.dp), tint = colors.statusDanger)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = KhazenaTheme.typography.bodyM.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
            Text(detail, style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary)
        }
    }
}

// Figma 05j: a peach panel with an ember sun rising behind a tilted member card and a waving-hand badge.
@Composable
private fun GoodbyeGraphic(name: String, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(28.dp)).background(colors.statusDangerTint)) {
        Box(Modifier.align(Alignment.TopEnd).offset(x = 50.dp, y = (-60).dp).size(170.dp).background(colors.blockEmber, CircleShape))
        Box(Modifier.align(Alignment.TopStart).offset(32.dp, 26.dp).size(22.dp, 8.dp).background(colors.blockViolet, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.BottomStart).offset(32.dp, (-26).dp).size(16.dp, 8.dp).background(colors.blockInk, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.BottomEnd).offset((-40).dp, (-22).dp).size(18.dp, 8.dp).background(colors.blockSun, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.Center).offset(y = 2.dp)) {
            Column(
                Modifier
                    .rotate(-8f)
                    .size(width = 186.dp, height = 116.dp)
                    .clip(KhazenaRadius.card)
                    .background(colors.blockViolet)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(Res.string.profile_member_kicker).uppercase(), style = KhazenaTheme.typography.monoKicker.copy(fontSize = 9.sp), color = colors.textOnDark)
                Text(name, style = KhazenaTheme.typography.headingH4.copy(fontSize = 17.sp), color = colors.textOnDark, maxLines = 1)
                Spacer(Modifier.weight(1f))
                Box(Modifier.fillMaxWidth(0.85f).height(6.dp).background(colors.blockSun, KhazenaRadius.pill))
            }
            WaveBadge(58.dp, Modifier.align(Alignment.BottomEnd).offset(x = 24.dp, y = 14.dp))
        }
    }
}

@Composable
private fun WaveBadge(size: Dp, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(
        modifier.size(size).background(colors.blockInk, CircleShape).border(4.dp, colors.statusDangerTint, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(KhazenaIcons.HandWaving), null, Modifier.size(size * 0.45f), tint = colors.blockSun)
    }
}

@Composable
private fun BusinessWarningSheet(profile: UserProfile, business: LinkedBusiness, onAction: (DeleteAccountAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val name = business.name.localized()
    KhazenaBottomSheet(onDismiss = { onAction(DeleteAccountAction.OnDismissBusinessWarning) }) {
        val sheet = this
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(KhazenaIcons.WarningBold), null, Modifier.size(14.dp), tint = colors.statusDanger)
                    Text(stringResource(Res.string.biz_kicker).uppercase(), style = type.monoKicker, color = colors.statusDanger)
                }
                Text(stringResource(Res.string.biz_title, name), style = type.headingH2Tight, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            }
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceCard)
                    .clickable(role = Role.Button) { sheet.hide { onAction(DeleteAccountAction.OnDismissBusinessWarning) } },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.X), stringResource(Res.string.close), Modifier.size(16.dp), tint = colors.textPrimary)
            }
        }
        Box(Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(24.dp)).background(colors.statusDangerTint)) {
            Box(Modifier.align(Alignment.CenterEnd).offset(x = 60.dp, y = (-20).dp).size(150.dp).background(colors.blockEmber, CircleShape))
            Row(Modifier.align(Alignment.Center), horizontalArrangement = Arrangement.spacedBy((-6).dp), verticalAlignment = Alignment.CenterVertically) {
                AccountCard(stringResource(Res.string.biz_personal), profile.firstName, colors.blockViolet, colors.blockSun, Modifier.rotate(-6f))
                Box(
                    Modifier.size(44.dp).background(colors.blockSun, CircleShape).border(4.dp, colors.statusDangerTint, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(KhazenaIcons.LinkLine), null, Modifier.size(18.dp), tint = colors.textPrimary)
                }
                AccountCard(stringResource(Res.string.biz_business), name, colors.blockInk, colors.blockEmber, Modifier.rotate(6f))
            }
        }
        Text(stringResource(Res.string.biz_body, name), style = type.bodyM, color = colors.textSecondary)
        Column(Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(horizontal = 14.dp)) {
            listOf(
                KhazenaIcons.StorefrontBold to stringResource(Res.string.biz_lose_page),
                KhazenaIcons.StarBold to stringResource(Res.string.biz_lose_reviews, business.rating.toString(), business.reviewCount),
                KhazenaIcons.TagBold to stringResource(Res.string.biz_lose_offer, business.discountPercent),
                KhazenaIcons.ScanBold to stringResource(Res.string.biz_lose_scan),
            ).forEachIndexed { index, (icon, line) ->
                if (index > 0) HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(colors.statusDangerTint), contentAlignment = Alignment.Center) {
                        Icon(painterResource(icon), null, Modifier.size(16.dp), tint = colors.statusDanger)
                    }
                    Text(line, style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().textClickable { onAction(DeleteAccountAction.OnTransferClick) },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(painterResource(KhazenaIcons.ChatCircleBold), null, Modifier.padding(top = 2.dp).size(14.dp), tint = colors.textPrimary)
            Text(stringResource(Res.string.biz_transfer), style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        }
        KhazenaButton(
            stringResource(Res.string.biz_delete_both),
            { hide { onAction(DeleteAccountAction.OnConfirmDeleteBoth) } },
            Modifier.fillMaxWidth(),
            variant = ButtonVariant.Danger,
        )
        KhazenaButton(
            stringResource(Res.string.biz_keep),
            { hide { onAction(DeleteAccountAction.OnDismissBusinessWarning) } },
            Modifier.fillMaxWidth(),
            variant = ButtonVariant.Secondary,
        )
    }
}

@Composable
private fun AccountCard(kicker: String, title: String, color: Color, bar: Color, modifier: Modifier = Modifier) {
    val content = KhazenaTheme.colors.textOnDark
    Column(
        modifier.size(width = 118.dp, height = 84.dp).clip(KhazenaRadius.sm).background(color).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(kicker.uppercase(), style = KhazenaTheme.typography.monoKicker.copy(fontSize = 9.sp), color = content)
        Text(title, style = KhazenaTheme.typography.headingH4.copy(fontSize = 16.sp), color = content, maxLines = 1)
        Spacer(Modifier.weight(1f))
        Box(Modifier.fillMaxWidth(0.7f).height(5.dp).background(bar, KhazenaRadius.pill))
    }
}

@Composable
fun AccountDeletedScreen(firstName: String, onDone: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        Modifier.fillMaxSize().background(colors.surfaceBackground).statusBarsPadding().navigationBarsPadding().padding(horizontal = KhazenaSpacing.screenMargin),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Figma 05k: a violet panel with an ember sun setting, a sun badge waving, and a tilted "Account deleted" tag.
        Box(Modifier.padding(top = 32.dp).fillMaxWidth().height(176.dp).revealOnAppear(0).clip(RoundedCornerShape(28.dp)).background(colors.blockViolet)) {
            Box(Modifier.align(Alignment.BottomStart).offset(x = (-30).dp, y = 70.dp).size(170.dp).background(colors.blockEmber, CircleShape))
            Box(Modifier.align(Alignment.TopStart).offset(24.dp, 22.dp).size(18.dp, 8.dp).background(colors.blockSun, KhazenaRadius.pill))
            Box(Modifier.align(Alignment.TopEnd).offset((-24).dp, 22.dp).size(16.dp, 8.dp).background(colors.surfaceCard, KhazenaRadius.pill))
            Box(Modifier.align(Alignment.CenterEnd).offset((-60).dp, (-8).dp).size(12.dp, 7.dp).background(colors.blockInk, KhazenaRadius.pill))
            Box(Modifier.align(Alignment.Center).offset(y = (-14).dp).size(96.dp).background(colors.blockSun, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(KhazenaIcons.HandWaving), null, Modifier.size(42.dp), tint = colors.blockInk)
            }
            Text(
                stringResource(Res.string.deleted_tag).uppercase(),
                style = type.monoKicker,
                color = colors.textPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-16).dp, y = (-22).dp)
                    .rotate(-6f)
                    .clip(KhazenaRadius.pill)
                    .background(colors.surfaceBackground)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        Text(
            stringResource(Res.string.deleted_title, firstName),
            style = type.headingH1,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 28.dp).revealOnAppear(1).semantics { heading() },
        )
        Text(
            stringResource(Res.string.deleted_body),
            style = type.bodyM,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp, start = 10.dp, end = 10.dp).revealOnAppear(2),
        )
        Spacer(Modifier.weight(1f))
        KhazenaButton(stringResource(Res.string.done), onDone, Modifier.fillMaxWidth().padding(bottom = 12.dp))
    }
}
