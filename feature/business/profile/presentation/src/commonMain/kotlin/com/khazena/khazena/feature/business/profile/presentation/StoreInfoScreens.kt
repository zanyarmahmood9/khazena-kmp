package com.khazena.khazena.feature.business.profile.presentation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaCheckbox
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaRowBadge
import com.khazena.khazena.core.designsystem.component.KhazenaRowIcon
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsCard
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDefaults
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDivider
import com.khazena.khazena.core.designsystem.popIn
import com.khazena.khazena.core.designsystem.rememberHapticToggle
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.business.profile.domain.BusinessDocument
import com.khazena.khazena.feature.business.profile.domain.StoreProfile
import com.khazena.khazena.feature.business.profile.domain.StoreRepository
import khazena.feature.business.profile.presentation.generated.resources.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.coming_soon

data class StoreInfoState(val profile: StoreProfile? = null, val understood: Boolean = false, val closing: Boolean = false)

sealed interface StoreInfoEvent {
    data class ShowMessage(val message: UiText) : StoreInfoEvent
    data object Closed : StoreInfoEvent
}

/** Read-only store screens (B05f, B05g) and the close-account confirmation (B05i). */
class StoreInfoViewModel(private val repository: StoreRepository) : ViewModel() {
    private val _state = MutableStateFlow(StoreInfoState())
    val state = _state.asStateFlow()
    private val eventChannel = Channel<StoreInfoEvent>()
    val events = eventChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            when (val result = repository.getProfile()) {
                is Result.Success -> _state.update { it.copy(profile = result.data) }
                is Result.Error -> eventChannel.send(StoreInfoEvent.ShowMessage(result.error.toUiText()))
            }
        }
    }

    fun onUnderstoodChange(value: Boolean) = _state.update { it.copy(understood = value) }

    fun closeBusiness() {
        val s = _state.value
        if (!s.understood || s.closing) return
        _state.update { it.copy(closing = true) }
        viewModelScope.launch {
            when (val result = repository.closeBusiness()) {
                is Result.Success -> eventChannel.send(StoreInfoEvent.Closed)
                is Result.Error -> eventChannel.send(StoreInfoEvent.ShowMessage(result.error.toUiText()))
            }
            _state.update { it.copy(closing = false) }
        }
    }
}

@Composable
private fun rememberInfo(viewModel: StoreInfoViewModel, onClosed: () -> Unit = {}): Pair<StoreInfoState, MessageToastState> {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is StoreInfoEvent.ShowMessage -> toast.show(event.message)
            StoreInfoEvent.Closed -> onClosed()
        }
    }
    return state to toast
}

// B05f
@Composable
fun DocumentsRoot(onBack: () -> Unit, viewModel: StoreInfoViewModel = koinViewModel()) {
    val (state, toast) = rememberInfo(viewModel)
    // shortcut: uploading has no Figma flow yet.
    val soon = { toast.show(UiText.Resource(CoreRes.string.coming_soon)) }
    StoreSubScreen(
        title = stringResource(Res.string.row_documents),
        onBack = onBack,
        toastState = toast,
        footer = {
            KhazenaButton(stringResource(Res.string.documents_upload), soon, Modifier.fillMaxWidth(), variant = ButtonVariant.Dark, icon = KhazenaIcons.UploadSimpleBold, iconLeading = true)
        },
    ) {
        val profile = state.profile ?: return@StoreSubScreen
        VerifiedBanner(profile, Modifier.revealOnAppear(0))
        SectionTitle(stringResource(Res.string.documents_title), Modifier.padding(top = 6.dp).revealOnAppear(1))
        KhazenaSettingsCard(Modifier.revealOnAppear(2)) {
            profile.documents.forEachIndexed { index, doc ->
                if (index > 0) KhazenaSettingsDivider()
                DocumentRow(doc, soon)
            }
        }
        InfoNote(stringResource(Res.string.documents_note), Modifier.revealOnAppear(3), icon = KhazenaIcons.ShieldCheck)
    }
}

@Composable
private fun VerifiedBanner(profile: StoreProfile, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val content = colors.textOnDark
    Box(modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(24.dp)).background(colors.statusSuccess)) {
        Box(Modifier.align(Alignment.TopEnd).offset(x = 40.dp, y = (-30).dp).size(150.dp).background(Color.White.copy(alpha = 0.1f), CircleShape))
        Box(Modifier.align(Alignment.CenterEnd).padding(end = 24.dp).size(64.dp).popIn().background(colors.blockSun, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.ShieldCheck), null, Modifier.size(28.dp), tint = colors.textPrimary)
        }
        Column(Modifier.padding(20.dp).padding(end = 96.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.documents_kicker).uppercase(), style = KhazenaTheme.typography.monoKicker, color = content)
            Text(stringResource(Res.string.documents_all_set), style = KhazenaTheme.typography.headingH3, color = content)
            Text(stringResource(Res.string.documents_checked, formatDate(profile.verifiedOn)), style = KhazenaTheme.typography.bodyS.copy(lineHeight = 18.sp), color = content)
        }
    }
}

@Composable
private fun DocumentRow(doc: BusinessDocument, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.fillMaxWidth().height(63.dp).clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KhazenaRowIcon(KhazenaIcons.FileTextBold, colors.surfaceTile, colors.textPrimary)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(doc.name.localized(), style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
            Text(stringResource(Res.string.documents_expires, formatDate(doc.expiresOn)), style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp), color = colors.textSecondary)
        }
        if (doc.verified) KhazenaRowBadge(stringResource(Res.string.verified).uppercase(), colors.statusSuccessTint, colors.statusSuccess)
        Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.size(14.dp), tint = colors.textPrimary)
    }
}

// B05g
@Composable
fun AgreementRoot(onBack: () -> Unit, viewModel: StoreInfoViewModel = koinViewModel()) {
    val (state, toast) = rememberInfo(viewModel)
    val colors = KhazenaTheme.colors
    // shortcut: the full agreement and its PDF aren't hosted yet.
    val soon = { toast.show(UiText.Resource(CoreRes.string.coming_soon)) }
    StoreSubScreen(
        title = stringResource(Res.string.row_agreement),
        onBack = onBack,
        toastState = toast,
        footer = {
            KhazenaButton(stringResource(Res.string.agreement_download), soon, Modifier.fillMaxWidth(), variant = ButtonVariant.Dark, icon = KhazenaIcons.DownloadSimpleBold, iconLeading = true)
        },
    ) {
        val agreement = state.profile?.agreement ?: return@StoreSubScreen
        Row(
            Modifier.revealOnAppear(0).fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(colors.blockInk), contentAlignment = Alignment.Center) {
                Icon(painterResource(KhazenaIcons.FileTextBold), null, Modifier.size(22.dp), tint = colors.blockSun)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(Res.string.agreement_name), style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.Bold, lineHeight = 18.sp), color = colors.textPrimary)
                Text(
                    stringResource(Res.string.agreement_signed, agreement.version, formatDate(agreement.signedOn), agreement.signedBy),
                    style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp),
                    color = colors.textSecondary,
                )
            }
            KhazenaRowBadge(stringResource(Res.string.agreement_active).uppercase(), colors.statusSuccessTint, colors.statusSuccess)
        }
        SectionTitle(stringResource(Res.string.agreement_short), Modifier.padding(top = 6.dp).revealOnAppear(1))
        Text(stringResource(Res.string.agreement_short_body), style = KhazenaTheme.typography.bodyS.copy(lineHeight = 20.sp), color = colors.textSecondary, modifier = Modifier.revealOnAppear(1))
        val points = listOf(
            Triple(colors.blockSun, Res.string.agreement_point1_title, Res.string.agreement_point1_body),
            Triple(colors.blockEmber, Res.string.agreement_point2_title, Res.string.agreement_point2_body),
            Triple(colors.blockViolet, Res.string.agreement_point3_title, Res.string.agreement_point3_body),
            Triple(colors.blockInk, Res.string.agreement_point4_title, Res.string.agreement_point4_body),
        )
        KhazenaSettingsCard(Modifier.revealOnAppear(2)) {
            points.forEachIndexed { index, (tone, title, body) ->
                if (index > 0) KhazenaSettingsDivider()
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(32.dp).background(tone, CircleShape), contentAlignment = Alignment.Center) {
                        Text(
                            "${index + 1}",
                            style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.Bold),
                            color = if (tone == colors.blockSun) colors.textPrimary else colors.textOnDark,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stringResource(title), style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
                        Text(stringResource(body), style = KhazenaTheme.typography.bodyS.copy(fontSize = 13.sp, lineHeight = 18.sp), color = colors.textSecondary)
                    }
                }
            }
        }
        Row(
            Modifier.revealOnAppear(3).fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).clickable(role = Role.Button, onClick = soon).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(Res.string.agreement_read_full), style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary, modifier = Modifier.weight(1f))
            Text(stringResource(Res.string.agreement_pages, agreement.pages), style = KhazenaTheme.typography.labelSMedium, color = colors.textSecondary)
            Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.padding(start = 8.dp).size(12.dp), tint = colors.textPrimary)
        }
    }
}

// B05i
@Composable
fun CloseBusinessRoot(onBack: () -> Unit, onClosed: () -> Unit, viewModel: StoreInfoViewModel = koinViewModel()) {
    val (state, toast) = rememberInfo(viewModel, onClosed)
    val colors = KhazenaTheme.colors
    val profile = state.profile
    StoreSubScreen(
        title = "",
        onBack = onBack,
        toastState = toast,
        footer = {
            KhazenaButton(
                stringResource(Res.string.close_business),
                viewModel::closeBusiness,
                Modifier.fillMaxWidth(),
                variant = ButtonVariant.Danger,
                enabled = state.understood && !state.closing,
            )
            KhazenaButton(stringResource(Res.string.close_keep), onBack, Modifier.fillMaxWidth(), variant = ButtonVariant.Paper)
        },
    ) {
        if (profile == null) return@StoreSubScreen
        ClosedStoreArt(Modifier.revealOnAppear(0))
        Column(Modifier.revealOnAppear(1), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.close_business).uppercase(), style = KhazenaTheme.typography.monoKicker, color = colors.textDanger)
            Text(stringResource(Res.string.close_title), style = KhazenaTheme.typography.headingH2, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            Text(stringResource(Res.string.close_body, profile.details.name), style = KhazenaTheme.typography.bodyM.copy(lineHeight = 21.sp), color = colors.textSecondary)
        }
        KhazenaSettingsCard(Modifier.revealOnAppear(2)) {
            ConsequenceRow(KhazenaIcons.StorefrontBold, danger = true, stringResource(Res.string.close_item1_title), stringResource(Res.string.close_item1_body))
            KhazenaSettingsDivider()
            ConsequenceRow(
                KhazenaIcons.StarBold,
                danger = true,
                stringResource(Res.string.close_item2_title),
                stringResource(Res.string.close_item2_body, profile.rating.toString(), formatGrouped(profile.reviews.toLong())),
            )
            KhazenaSettingsDivider()
            ConsequenceRow(KhazenaIcons.ScanBold, danger = true, stringResource(Res.string.close_item3_title), stringResource(Res.string.close_item3_body))
            KhazenaSettingsDivider()
            ConsequenceRow(KhazenaIcons.UserBold, danger = false, stringResource(Res.string.close_item4_title), stringResource(Res.string.close_item4_body, profile.ownerFirstName))
        }
        Row(
            Modifier
                .revealOnAppear(3)
                .fillMaxWidth()
                .clip(KhazenaRadius.sm)
                .toggleable(state.understood, role = Role.Checkbox, onValueChange = rememberHapticToggle(viewModel::onUnderstoodChange))
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KhazenaCheckbox(state.understood, viewModel::onUnderstoodChange)
            Text(stringResource(Res.string.close_confirm, profile.details.name), style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = 17.sp), color = colors.textPrimary)
        }
    }
}

@Composable
private fun ConsequenceRow(icon: DrawableResource, danger: Boolean, title: String, body: String) {
    val colors = KhazenaTheme.colors
    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        KhazenaRowIcon(icon, if (danger) KhazenaSettingsDefaults.DangerTile else colors.statusSuccessTint, if (danger) colors.statusDanger else colors.statusSuccess)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
            Text(body, style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp), color = colors.textSecondary)
        }
    }
}

/** A shuttered shopfront with a "Closed" sign swinging on it (B05i). */
@Composable
private fun ClosedStoreArt(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(24.dp)).background(KhazenaSettingsDefaults.DangerTile)) {
        Box(Modifier.align(Alignment.BottomStart).offset(x = (-30).dp, y = 40.dp).size(130.dp).background(colors.blockSun, CircleShape))
        Box(Modifier.padding(start = 20.dp, top = 24.dp).size(width = 22.dp, height = 8.dp).background(colors.blockEmber, RoundedCornerShape(4.dp)))
        Box(Modifier.align(Alignment.TopEnd).padding(end = 26.dp, top = 30.dp).size(width = 16.dp, height = 8.dp).background(colors.blockViolet, RoundedCornerShape(4.dp)))
        Box(Modifier.align(Alignment.BottomEnd).padding(end = 30.dp, bottom = 22.dp).size(width = 18.dp, height = 8.dp).background(colors.blockInk, RoundedCornerShape(4.dp)))
        Column(Modifier.align(Alignment.Center).padding(top = 10.dp).width(170.dp)) {
            Box(Modifier.fillMaxWidth().height(26.dp).clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)).background(colors.blockEmber))
            Column(
                Modifier.fillMaxWidth().height(114.dp).background(colors.blockInk).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) { repeat(6) { Box(Modifier.fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.18f))) } }
        }
        Text(
            stringResource(Res.string.closed_sign).uppercase(),
            style = KhazenaTheme.typography.monoTag.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
            color = colors.statusDanger,
            modifier = Modifier.align(Alignment.Center).offset(y = 4.dp).popIn().rotate(-8f).clip(RoundedCornerShape(8.dp)).background(colors.surfaceBackground)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

// B05j
@Composable
fun BusinessClosedScreen(onGoToPersonal: () -> Unit) {
    val colors = KhazenaTheme.colors
    Column(
        Modifier.fillMaxSize().background(colors.surfaceBackground).statusBarsPadding().navigationBarsPadding().padding(horizontal = KhazenaSpacing.screenMargin),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.padding(top = 40.dp).fillMaxWidth().height(230.dp).revealOnAppear(0).clip(RoundedCornerShape(24.dp)).background(colors.blockViolet)) {
            Text(
                stringResource(Res.string.closed_tag_business).uppercase(),
                style = KhazenaTheme.typography.monoTag,
                color = colors.textOnDark,
                modifier = Modifier.padding(start = 22.dp, top = 26.dp).rotate(6f).clip(KhazenaRadius.pill).background(colors.blockInk).padding(horizontal = 12.dp, vertical = 8.dp),
            )
            Box(Modifier.align(Alignment.TopEnd).padding(end = 26.dp, top = 28.dp).size(width = 18.dp, height = 8.dp).background(colors.blockEmber, RoundedCornerShape(4.dp)))
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 80.dp).size(width = 14.dp, height = 8.dp).background(colors.blockInk, RoundedCornerShape(4.dp)))
            Box(Modifier.align(Alignment.BottomStart).padding(start = 30.dp, bottom = 36.dp).size(width = 20.dp, height = 8.dp).background(Color.White, RoundedCornerShape(4.dp)))
            Box(Modifier.align(Alignment.Center).size(110.dp).popIn().background(colors.blockSun, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(KhazenaIcons.ArrowsLeftRightBold), null, Modifier.size(44.dp), tint = colors.textPrimary)
            }
            Text(
                stringResource(Res.string.closed_tag_personal).uppercase(),
                style = KhazenaTheme.typography.monoTag,
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 12.dp).rotate(-6f).clip(KhazenaRadius.pill).background(colors.surfaceBackground)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
        Text(
            stringResource(Res.string.closed_title),
            style = KhazenaTheme.typography.headingH2,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 30.dp).revealOnAppear(1).semantics { heading() },
        )
        Text(
            stringResource(Res.string.closed_body),
            style = KhazenaTheme.typography.bodyM.copy(lineHeight = 21.sp),
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp).revealOnAppear(2),
        )
        Spacer(Modifier.weight(1f))
        KhazenaButton(stringResource(Res.string.closed_go_personal), onGoToPersonal, Modifier.fillMaxWidth().padding(bottom = 12.dp))
    }
}
