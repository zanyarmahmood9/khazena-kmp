package com.khazena.khazena.feature.membership.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.clearFocusOnTap
import com.khazena.khazena.core.designsystem.component.ButtonSize
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaAvatar
import com.khazena.khazena.core.designsystem.component.AvatarStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.membership.domain.SharedPlanInvite
import khazena.core.presentation.generated.resources.close
import khazena.feature.membership.presentation.generated.resources.Res
import khazena.feature.membership.presentation.generated.resources.join_body
import khazena.feature.membership.presentation.generated.resources.join_button
import khazena.feature.membership.presentation.generated.resources.join_button_generic
import khazena.feature.membership.presentation.generated.resources.join_checking
import khazena.feature.membership.presentation.generated.resources.join_code_label
import khazena.feature.membership.presentation.generated.resources.join_days
import khazena.feature.membership.presentation.generated.resources.join_no_payment
import khazena.feature.membership.presentation.generated.resources.join_note
import khazena.feature.membership.presentation.generated.resources.join_owner_premium
import khazena.feature.membership.presentation.generated.resources.join_paste
import khazena.feature.membership.presentation.generated.resources.join_plan_line
import khazena.feature.membership.presentation.generated.resources.join_seats_left
import khazena.feature.membership.presentation.generated.resources.join_title
import khazena.feature.membership.presentation.generated.resources.join_verified
import khazena.feature.membership.presentation.generated.resources.join_your_seat
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

@Composable
fun JoinPlanRoot(onClose: () -> Unit, onJoined: () -> Unit, viewModel: JoinPlanViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.eventFlow) { event ->
        when (event) {
            MembershipEvent.Activated -> onJoined()
            is MembershipEvent.ShowMessage -> toast.show(event.message)
            else -> Unit
        }
    }
    @Suppress("DEPRECATION") // LocalClipboard needs a platform ClipEntry; the text manager is the common path for now.
    val clipboard = LocalClipboardManager.current
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val invite = (state.lookup as? InviteLookup.Found)?.invite
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground).clearFocusOnTap()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
            KhazenaIconButton(
                KhazenaIcons.X,
                stringResource(CoreRes.string.close),
                onClose,
                Modifier.padding(horizontal = KhazenaSpacing.screenMargin, vertical = 8.dp),
                style = IconButtonStyle.White,
            )
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.revealOnAppear(0), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(Res.string.join_title), style = type.headingH2Tight, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                    Text(stringResource(Res.string.join_body), style = type.bodyM, color = colors.textSecondary)
                }
                Column(Modifier.revealOnAppear(1), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(Res.string.join_code_label), style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                    CodeField(
                        code = state.code,
                        verified = invite != null,
                        onCodeChange = viewModel::onCodeChange,
                        onPaste = { clipboard.getText()?.text?.let(viewModel::onCodeChange) },
                    )
                    AnimatedContent(
                        targetState = state.lookup.takeIf { it is InviteLookup.Checking || it is InviteLookup.Failed },
                        transitionSpec = { fadeIn(tween(KhazenaMotion.SHORT)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) },
                        label = "lookup-hint",
                    ) { lookup ->
                        when (lookup) {
                            InviteLookup.Checking -> Text(stringResource(Res.string.join_checking), style = type.bodyS, color = colors.textSecondary)
                            is InviteLookup.Failed -> Text(lookup.message.asString(), style = type.bodyS, color = colors.textDanger)
                            else -> Box(Modifier.height(1.dp))
                        }
                    }
                }
                AnimatedVisibility(
                    visible = invite != null,
                    enter = fadeIn(tween(KhazenaMotion.MEDIUM)) + expandVertically(tween(KhazenaMotion.LONG, easing = KhazenaMotion.EmphasizedDecelerate)),
                    exit = fadeOut(tween(KhazenaMotion.SHORT)) + shrinkVertically(tween(KhazenaMotion.MEDIUM)),
                ) {
                    // Keep the last invite on screen while it animates out.
                    val shown = invite ?: return@AnimatedVisibility
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SharedPlanCard(shown)
                        Row(
                            Modifier.fillMaxWidth().clip(KhazenaRadius.sm).background(colors.surfaceTile).padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(painterResource(KhazenaIcons.InfoBold), null, Modifier.padding(top = 2.dp).size(16.dp), tint = colors.textPrimary)
                            Text(stringResource(Res.string.join_note, shown.ownerName.firstName()), style = type.bodyS, color = colors.textPrimary)
                        }
                    }
                }
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 12.dp, bottom = 8.dp).navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KhazenaButton(
                    invite?.let { stringResource(Res.string.join_button, it.ownerName.firstName()) } ?: stringResource(Res.string.join_button_generic),
                    viewModel::join,
                    Modifier.fillMaxWidth(),
                    enabled = invite != null && invite.seatsLeft > 0 && !state.isJoining,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(KhazenaIcons.ShieldCheck), null, Modifier.size(12.dp), tint = colors.textSecondary)
                    Text(stringResource(Res.string.join_no_payment), style = type.labelXSMedium, color = colors.textSecondary)
                }
            }
        }
        MessageToastHost(toast, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 100.dp))
    }
}

@Composable
private fun CodeField(code: String, verified: Boolean, onCodeChange: (String) -> Unit, onPaste: () -> Unit) {
    val colors = KhazenaTheme.colors
    val shape = RoundedCornerShape(18.dp)
    val label = stringResource(Res.string.join_code_label)
    Row(
        Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(shape)
            .background(colors.surfaceCard)
            .border(2.dp, colors.textPrimary, shape)
            .padding(start = 18.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = code,
            onValueChange = onCodeChange,
            singleLine = true,
            textStyle = KhazenaTheme.typography.headingH3.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.actionPrimary),
            visualTransformation = { TransformedText(AnnotatedString(it.text.uppercase()), OffsetMapping.Identity) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false, imeAction = ImeAction.Done),
            modifier = Modifier.weight(1f).semantics { contentDescription = label },
        )
        AnimatedVisibility(verified, enter = scaleIn(tween(KhazenaMotion.MEDIUM)) + fadeIn(), exit = fadeOut()) {
            Box(Modifier.size(26.dp).background(colors.blockSun, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(KhazenaIcons.Check), null, Modifier.size(14.dp), tint = colors.textPrimary)
            }
        }
        KhazenaButton(stringResource(Res.string.join_paste), onPaste, variant = ButtonVariant.Paper, size = ButtonSize.Inline)
    }
}

// Figma 06f: the plan's seats as bars — the owner, each friend, then the joining member's dashed seat.
@Composable
private fun SharedPlanCard(invite: SharedPlanInvite) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val seatColors = listOf(colors.blockSun, colors.blockEmber, colors.surfaceCard)
    Column(
        Modifier.fillMaxWidth().clip(KhazenaRadius.block).background(colors.blockViolet).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(stringResource(Res.string.join_verified).uppercase(), style = type.monoKicker, color = colors.textOnViolet)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            KhazenaAvatar(invite.ownerName.initials(), style = AvatarStyle.OnColour, large = true)
            Column {
                Text(stringResource(Res.string.join_owner_premium, invite.ownerName), style = type.headingH4, color = colors.textOnViolet)
                Text(
                    stringResource(Res.string.join_plan_line, invite.plan.localized(), formatDate(invite.endsOn)),
                    style = type.bodyS,
                    color = colors.textOnViolet.copy(alpha = 0.85f),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val seats = invite.memberNames.map { it.firstName().uppercase() } + stringResource(Res.string.join_your_seat).uppercase()
            seats.forEachIndexed { index, name ->
                val mine = index == seats.lastIndex
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(KhazenaRadius.pill)
                            .background(if (mine) colors.textOnViolet.copy(alpha = 0.25f) else seatColors[index % seatColors.size])
                            .then(if (mine) Modifier.border(1.dp, colors.textOnViolet, KhazenaRadius.pill) else Modifier),
                    )
                    Text(name, style = type.monoTagS, color = colors.textOnViolet, maxLines = 1)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                pluralStringResource(Res.plurals.join_days, invite.daysLeft, invite.daysLeft).uppercase(),
                style = type.monoTagS,
                color = colors.textPrimary,
                modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockSun).padding(horizontal = 10.dp, vertical = 5.dp),
            )
            Box(Modifier.weight(1f))
            Text(pluralStringResource(Res.plurals.join_seats_left, invite.seatsLeft, invite.seatsLeft), style = type.labelSMedium, color = colors.textOnViolet)
        }
    }
}

internal fun String.firstName(): String = substringBefore(' ')

internal fun String.initials(): String = split(' ').mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")
