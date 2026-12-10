package com.khazena.khazena.feature.profile.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSearchField
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.profile.domain.FaqEntry
import com.khazena.khazena.feature.profile.domain.SupportContacts
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.coming_soon
import khazena.core.presentation.generated.resources.loading
import khazena.feature.profile.presentation.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HelpRoot(onBack: () -> Unit, viewModel: HelpViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    val uri = LocalUriHandler.current
    val contacts = (state.content.content as? LoadState.Data)?.value?.contacts
    // Opening another app can fail (no mail app, no dialer on a tablet); stay put rather than crash.
    fun open(link: String) = runCatching { uri.openUri(link) }.onFailure { toast.show(UiText.Resource(CoreRes.string.coming_soon)) }
    HelpScreen(state, toast) { action ->
        when (action) {
            HelpAction.OnBack -> onBack()
            HelpAction.OnWhatsAppClick -> contacts?.let { open("https://wa.me/${it.whatsapp.filter(Char::isDigit)}") }
            HelpAction.OnCallClick -> contacts?.let { open("tel:${it.phone}") }
            HelpAction.OnEmailClick -> contacts?.let { open("mailto:${it.email}") }
            // shortcut: the problem report form isn't designed yet.
            HelpAction.OnReportClick -> toast.show(UiText.Resource(CoreRes.string.coming_soon))
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun HelpScreen(state: HelpState, toastState: MessageToastState, onAction: (HelpAction) -> Unit) {
    StateScreen(
        state = state.content,
        onRefresh = { onAction(HelpAction.OnRefresh) },
        onRetry = { onAction(HelpAction.OnRetry) },
        toastState = toastState,
        bottomClearance = 32.dp,
        topBar = { scrolled ->
            KhazenaTopBar(
                title = stringResource(Res.string.help_title),
                backLabel = stringResource(Res.string.back),
                onBack = { onAction(HelpAction.OnBack) },
                scrolled = scrolled,
            )
        },
        header = {
            KhazenaSearchField(
                value = state.query,
                onValueChange = { onAction(HelpAction.OnQueryChange(it)) },
                placeholder = stringResource(Res.string.help_search),
                clearContentDescription = stringResource(Res.string.help_clear),
            )
        },
        loading = { HelpSkeleton() },
        empty = {},
    ) { help ->
        SectionTitle(stringResource(Res.string.help_talk), Modifier.padding(top = 8.dp).revealOnAppear(0))
        ContactTiles(help.contacts, Modifier.revealOnAppear(1), onAction)
        SectionTitle(stringResource(Res.string.help_faq), Modifier.padding(top = 12.dp).revealOnAppear(2))
        val faqs = help.matching(state.query)
        Column(
            Modifier.fillMaxWidth().revealOnAppear(3).clip(KhazenaRadius.card).background(KhazenaTheme.colors.surfaceCard)
                .animateContentSize(tween(KhazenaMotion.MEDIUM)).padding(horizontal = 16.dp),
        ) {
            if (faqs.isEmpty()) {
                Text(
                    stringResource(Res.string.help_no_match, state.query.trim()),
                    style = KhazenaTheme.typography.bodyS,
                    color = KhazenaTheme.colors.textSecondary,
                    modifier = Modifier.padding(vertical = 18.dp),
                )
            }
            faqs.forEachIndexed { index, faq ->
                if (index > 0) HorizontalDivider(thickness = 1.dp, color = KhazenaTheme.colors.borderDefault)
                FaqRow(faq, faq.id in state.expanded) { onAction(HelpAction.OnFaqClick(faq.id)) }
            }
        }
        ReportCard(Modifier.padding(top = 4.dp).revealOnAppear(4)) { onAction(HelpAction.OnReportClick) }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = KhazenaTheme.typography.headingH4, color = KhazenaTheme.colors.textPrimary, modifier = modifier.semantics { heading() })
}

@Composable
private fun ContactTiles(contacts: SupportContacts, modifier: Modifier, onAction: (HelpAction) -> Unit) {
    val colors = KhazenaTheme.colors
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ContactTile(
            KhazenaIcons.ChatCircleBold, colors.statusSuccessTint, colors.statusSuccess,
            stringResource(Res.string.help_whatsapp), stringResource(Res.string.help_whatsapp_detail), mono = false, Modifier.weight(1f),
        ) { onAction(HelpAction.OnWhatsAppClick) }
        ContactTile(
            KhazenaIcons.PhoneBold, colors.blockViolet.copy(alpha = 0.18f), colors.blockViolet,
            stringResource(Res.string.help_call), contacts.phoneHours, mono = true, Modifier.weight(1f),
        ) { onAction(HelpAction.OnCallClick) }
        ContactTile(
            KhazenaIcons.EnvelopeBold, Color(0xFFFFF0C2), colors.textPrimary,
            stringResource(Res.string.help_email), stringResource(Res.string.help_email_detail), mono = false, Modifier.weight(1f),
        ) { onAction(HelpAction.OnEmailClick) }
    }
}

@Composable
private fun ContactTile(
    icon: DrawableResource,
    container: Color,
    tint: Color,
    title: String,
    detail: String,
    mono: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        modifier.clip(KhazenaRadius.card).background(colors.surfaceCard).clickable(role = Role.Button, onClick = onClick).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(container), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(18.dp), tint = tint)
        }
        Text(title, style = type.bodyM.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary, modifier = Modifier.padding(top = 8.dp), maxLines = 1)
        Text(
            if (mono) detail.uppercase() else detail,
            style = if (mono) type.monoTagS.copy(fontSize = 10.sp) else type.labelXSMedium.copy(fontSize = 11.sp),
            color = colors.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun FaqRow(faq: FaqEntry, expanded: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val turn by animateFloatAsState(if (expanded) 180f else 0f, tween(KhazenaMotion.MEDIUM), label = "faq-caret")
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
            .padding(vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                faq.question.localized(),
                style = KhazenaTheme.typography.labelMSemiBold,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Icon(painterResource(KhazenaIcons.CaretDownBold), null, Modifier.size(14.dp).rotate(turn), tint = colors.textPrimary)
        }
        AnimatedVisibility(
            expanded,
            enter = expandVertically(tween(KhazenaMotion.MEDIUM)) + fadeIn(tween(KhazenaMotion.MEDIUM)),
            exit = shrinkVertically(tween(KhazenaMotion.MEDIUM)) + fadeOut(tween(KhazenaMotion.SHORT)),
        ) {
            Text(
                faq.answer.localized(),
                style = KhazenaTheme.typography.bodyS,
                color = colors.textSecondary,
                modifier = Modifier.padding(top = 8.dp, end = 24.dp),
            )
        }
    }
}

@Composable
private fun ReportCard(modifier: Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(
        modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).clickable(role = Role.Button, onClick = onClick).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(colors.statusDangerTint), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.FlagBold), null, Modifier.size(18.dp), tint = colors.statusDanger)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(Res.string.help_report), style = KhazenaTheme.typography.labelMSemiBold, color = colors.textPrimary)
            Text(stringResource(Res.string.help_report_detail), style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary)
        }
        Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.size(14.dp), tint = Color(0xFFB5AEA3))
    }
}

// Same frame as the loaded page (contact tiles, then the FAQ card) so it fades in without moving.
@Composable
private fun HelpSkeleton() {
    KhazenaShimmer(stringResource(CoreRes.string.loading)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            KhazenaSkeleton(Modifier.padding(top = 8.dp).size(width = 110.dp, height = 22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(3) { KhazenaSkeleton(Modifier.weight(1f).height(108.dp), KhazenaRadius.card) }
            }
            KhazenaSkeleton(Modifier.padding(top = 12.dp).size(width = 160.dp, height = 22.dp))
            KhazenaSkeleton(Modifier.fillMaxWidth().height(300.dp), KhazenaRadius.card)
        }
    }
}
