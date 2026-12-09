package com.khazena.khazena.feature.business.profile.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaOnlineBadge
import com.khazena.khazena.core.designsystem.component.KhazenaRowBadge
import com.khazena.khazena.core.designsystem.component.KhazenaSessionRow
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsCard
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDefaults
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDivider
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsGroup
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsRow
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsToggleRow
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.component.KhazenaStateCard
import com.khazena.khazena.core.designsystem.component.KhazenaTag
import com.khazena.khazena.core.designsystem.component.StateTone
import com.khazena.khazena.core.designsystem.component.TagType
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.popIn
import com.khazena.khazena.core.designsystem.component.KhazenaLogo
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.language.LanguageSheet
import com.khazena.khazena.core.presentation.language.nativeName
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.profile.domain.StoreProfile
import khazena.feature.business.profile.presentation.generated.resources.*
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.loading
import khazena.core.presentation.generated.resources.notifications

private const val APP_VERSION = "1.0.0"
private const val COPYRIGHT_YEAR = 2026

@Composable
fun StoreRoot(
    onOpenDetails: () -> Unit,
    onOpenHours: () -> Unit,
    onOpenOffer: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenAgreement: () -> Unit,
    onOpenHelp: () -> Unit,
    onSwitchToPersonal: () -> Unit,
    onCloseBusiness: () -> Unit,
    viewModel: StoreViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is StoreEvent.ShowMessage -> toast.show(event.message)
            StoreEvent.LoggedOut -> onSwitchToPersonal()
        }
    }
    StoreScreen(
        state = state,
        toastState = toast,
        onAction = { action ->
            when (action) {
                StoreAction.OnStoreDetailsClick -> onOpenDetails()
                StoreAction.OnLocationClick -> onOpenHours()
                StoreAction.OnOfferClick -> onOpenOffer()
                StoreAction.OnDocumentsClick -> onOpenDocuments()
                StoreAction.OnAgreementClick -> onOpenAgreement()
                StoreAction.OnHelpClick -> onOpenHelp()
                StoreAction.OnSwitchToPersonalClick -> onSwitchToPersonal()
                StoreAction.OnCloseBusinessClick -> onCloseBusiness()
                else -> Unit
            }
            viewModel.onAction(action)
        },
    )
}

@Composable
fun StoreScreen(state: StoreState, toastState: MessageToastState, onAction: (StoreAction) -> Unit) {
    StateScreen(
        state = state.content,
        onRefresh = { onAction(StoreAction.OnRefresh) },
        onRetry = { onAction(StoreAction.OnRetry) },
        toastState = toastState,
        header = {
            Text(
                stringResource(Res.string.profile_title),
                style = KhazenaTheme.typography.headingH1,
                color = KhazenaTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        },
        loading = { StoreSkeleton() },
        empty = {
            KhazenaStateCard(
                icon = KhazenaIcons.Storefront,
                badge = stringResource(Res.string.store_empty_badge),
                title = stringResource(Res.string.store_empty_title),
                body = stringResource(Res.string.store_empty_body),
                tone = StateTone.Violet,
            )
        },
        footer = {
            Text(
                stringResource(Res.string.profile_footer, APP_VERSION, COPYRIGHT_YEAR),
                style = KhazenaTheme.typography.bodyS.copy(fontSize = 11.sp, lineHeight = 13.sp),
                color = KhazenaTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        },
    ) { profile ->
        if (profile != null) ProfileContent(profile, state, onAction)
    }
    if (state.isLanguageSheetOpen) {
        LanguageSheet(
            picked = state.pickedLanguage,
            onPick = { onAction(StoreAction.OnPickLanguage(it)) },
            onApply = { onAction(StoreAction.OnApplyLanguage) },
            onDismiss = { onAction(StoreAction.OnDismissLanguageSheet) },
        )
    }
    val profile = (state.content.content as? LoadState.Data)?.value
    if (state.isLogOutSheetOpen && profile != null) LogOutSheet(profile.details.name, onAction)
}

@Composable
private fun ProfileContent(profile: StoreProfile, state: StoreState, onAction: (StoreAction) -> Unit) {
    val colors = KhazenaTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        IdentityCard(profile, Modifier.revealOnAppear(0)) { onAction(StoreAction.OnStoreDetailsClick) }
        KhazenaSettingsGroup(stringResource(Res.string.group_store), Modifier.revealOnAppear(1)) {
            KhazenaSettingsRow(KhazenaIcons.StorefrontBold, stringResource(Res.string.row_store_details)) { onAction(StoreAction.OnStoreDetailsClick) }
            KhazenaSettingsDivider()
            KhazenaSettingsRow(KhazenaIcons.MapPinBold, stringResource(Res.string.row_location_hours), state.now?.let { openStatus(profile, it) }) {
                onAction(StoreAction.OnLocationClick)
            }
            KhazenaSettingsDivider()
            KhazenaSettingsRow(
                KhazenaIcons.TagBold,
                stringResource(Res.string.row_member_offer),
                trailing = { KhazenaRowBadge(stringResource(Res.string.offer_badge, profile.offer.amountLabel()).uppercase(), colors.blockEmber, colors.textOnDark) },
            ) { onAction(StoreAction.OnOfferClick) }
        }
        KhazenaSettingsGroup(stringResource(Res.string.group_documents), Modifier.revealOnAppear(2)) {
            KhazenaSettingsRow(
                KhazenaIcons.FileTextBold,
                stringResource(Res.string.row_documents),
                trailing = {
                    if (profile.documents.all { it.verified }) KhazenaRowBadge(stringResource(Res.string.verified).uppercase(), colors.statusSuccessTint, colors.statusSuccess)
                },
            ) { onAction(StoreAction.OnDocumentsClick) }
        }
        KhazenaSettingsGroup(stringResource(Res.string.group_preferences), Modifier.revealOnAppear(3)) {
            KhazenaSettingsRow(KhazenaIcons.GlobeBold, stringResource(Res.string.row_language), state.language?.nativeName) { onAction(StoreAction.OnLanguageClick) }
            KhazenaSettingsDivider()
            KhazenaSettingsToggleRow(KhazenaIcons.BellBold, stringResource(CoreRes.string.notifications), state.notificationsEnabled) {
                onAction(StoreAction.OnNotificationsToggle(it))
            }
        }
        KhazenaSettingsGroup(stringResource(Res.string.group_support), Modifier.revealOnAppear(4)) {
            KhazenaSettingsRow(KhazenaIcons.Question, stringResource(Res.string.row_help)) { onAction(StoreAction.OnHelpClick) }
            KhazenaSettingsDivider()
            KhazenaSettingsRow(
                KhazenaIcons.ChatCircleBold,
                stringResource(Res.string.row_contact),
                trailing = { KhazenaOnlineBadge(stringResource(Res.string.row_online)) },
            ) { onAction(StoreAction.OnHelpClick) }
            KhazenaSettingsDivider()
            KhazenaSettingsRow(KhazenaIcons.FileBold, stringResource(Res.string.row_agreement)) { onAction(StoreAction.OnAgreementClick) }
        }
        KhazenaSettingsGroup(stringResource(Res.string.group_personal), Modifier.revealOnAppear(5)) {
            KhazenaSettingsRow(
                KhazenaIcons.ArrowsLeftRightBold,
                stringResource(Res.string.row_switch_personal),
                tile = KhazenaSettingsDefaults.VioletTile,
                trailing = { KhazenaRowBadge(profile.ownerFirstName, colors.blockViolet, colors.textOnViolet) },
            ) { onAction(StoreAction.OnSwitchToPersonalClick) }
        }
        KhazenaSettingsCard(Modifier.revealOnAppear(6)) {
            KhazenaSessionRow(KhazenaIcons.SignOut, stringResource(Res.string.log_out), danger = false) { onAction(StoreAction.OnLogOutClick) }
            KhazenaSettingsDivider()
            KhazenaSessionRow(KhazenaIcons.Trash, stringResource(Res.string.close_business), danger = true) { onAction(StoreAction.OnCloseBusinessClick) }
        }
    }
}

/** "Open · 11 PM" while today's hours are running, otherwise "Closed now". */
@Composable
private fun openStatus(profile: StoreProfile, now: LocalDateTime): String {
    val today = profile.hours.firstOrNull { it.day == now.dayOfWeek }
    val opens = today?.opens
    val closes = today?.closes
    val time = now.time
    val open = opens != null && closes != null && if (closes > opens) time in opens..closes else time >= opens || time < closes
    return if (open) stringResource(Res.string.open_until, formatTime(closes!!, withMinutes = closes.minute != 0)) else stringResource(Res.string.closed_now)
}

@Composable
private fun IdentityCard(profile: StoreProfile, modifier: Modifier = Modifier, onEdit: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            StoreLogo(profile, Modifier.size(68.dp), RoundedCornerShape(18.dp), 24.sp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    profile.details.name,
                    style = type.labelXLBold.copy(fontSize = 20.sp, lineHeight = 24.sp),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(KhazenaIcons.MapPinBold), null, Modifier.size(13.dp), tint = colors.textSecondary)
                    Text(
                        stringResource(Res.string.category_city, profile.details.category.label(), profile.city.localized()),
                        style = type.bodyS,
                        color = colors.textSecondary,
                        maxLines = 1,
                    )
                }
            }
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceTile)
                    .clickable(role = Role.Button, onClickLabel = stringResource(Res.string.edit_profile), onClick = onEdit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.Pencil), stringResource(Res.string.edit_profile), Modifier.size(18.dp), tint = colors.textPrimary)
            }
        }
        PartnerPass(profile)
        Row(Modifier.fillMaxWidth().height(37.dp), verticalAlignment = Alignment.CenterVertically) {
            Stat(profile.rating.toString(), stringResource(Res.string.stat_rating), Modifier.weight(1f))
            StatDivider()
            Stat(formatGrouped(profile.reviews.toLong()), stringResource(Res.string.stat_reviews), Modifier.weight(1f))
            StatDivider()
            Stat(formatGrouped(profile.savedYou.toLong()), stringResource(Res.string.stat_saved_you), Modifier.weight(1f))
        }
    }
}

/** The store's logo photo, or its initials on ink (B05b·4 "Members see your store's initials instead"). */
@Composable
internal fun StoreLogo(profile: StoreProfile, modifier: Modifier, shape: androidx.compose.ui.graphics.Shape, fontSize: androidx.compose.ui.unit.TextUnit) {
    val photo = profile.logoPhotoKey?.let(::demoPhoto)
    Box(modifier.clip(shape).background(KhazenaTheme.colors.blockInk).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        if (photo != null) {
            Image(painterResource(photo), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Text(profile.initials, style = KhazenaTheme.typography.headingH3.copy(fontSize = fontSize, lineHeight = fontSize), color = KhazenaTheme.colors.blockSun)
        }
    }
}

// Figma B05a: ember pass with the live offer, mirroring the member's pass on the personal profile.
@Composable
private fun PartnerPass(profile: StoreProfile) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val content = colors.textOnDark
    Box(Modifier.fillMaxWidth().height(118.dp).clip(KhazenaRadius.card).background(colors.blockEmber)) {
        Image(
            painterResource(KhazenaLogo.Watermark),
            null,
            Modifier.align(Alignment.CenterEnd).offset(x = 20.dp, y = 8.dp).size(width = 117.dp, height = 129.dp),
        )
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.partner_kicker).uppercase(), style = type.monoKicker, color = content, modifier = Modifier.weight(1f))
                KhazenaTag(stringResource(Res.string.live), type = TagType.Live)
            }
            Text(
                profile.offer.headline(),
                style = type.headingH3.copy(letterSpacing = (-0.03).em, lineHeight = 26.sp),
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(if (profile.offer.serviceIds == null) Res.string.partner_every_visit else Res.string.partner_selected),
                    style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = 16.sp),
                    color = content,
                    modifier = Modifier.weight(1f),
                )
                Text(stringResource(Res.string.partner_since, formatMonthYear(profile.partnerSince)).uppercase(), style = type.monoKicker, color = content)
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, style = KhazenaTheme.typography.labelXLBold.copy(lineHeight = 22.sp), color = KhazenaTheme.colors.textPrimary, maxLines = 1)
        Text(label, style = KhazenaTheme.typography.labelXSMedium.copy(fontSize = 11.sp, lineHeight = 13.sp), color = KhazenaTheme.colors.textSecondary, maxLines = 1)
    }
}

@Composable
private fun StatDivider() = Box(Modifier.width(1.dp).height(34.dp).background(KhazenaTheme.colors.borderDefault))

// Same frame as the loaded tab: identity card, then labelled groups of 56dp rows.
@Composable
private fun StoreSkeleton() {
    KhazenaShimmer(stringResource(CoreRes.string.loading)) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            KhazenaSkeleton(Modifier.fillMaxWidth().height(291.dp), KhazenaRadius.card)
            listOf(3, 1).forEach { rows ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KhazenaSkeleton(Modifier.padding(start = 2.dp).size(width = 72.dp, height = 11.dp))
                    KhazenaSkeleton(Modifier.fillMaxWidth().height(12.dp + 57.dp * rows), KhazenaRadius.card)
                }
            }
        }
    }
}

// B05h
@Composable
private fun LogOutSheet(storeName: String, onAction: (StoreAction) -> Unit) {
    val colors = KhazenaTheme.colors
    KhazenaBottomSheet(onDismiss = { onAction(StoreAction.OnLogOutDismiss) }) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 12.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(width = 120.dp, height = 96.dp).popIn()) {
                Box(Modifier.padding(start = 18.dp, top = 4.dp).size(width = 64.dp, height = 88.dp).clip(RoundedCornerShape(14.dp)).background(colors.blockViolet))
                Box(
                    Modifier.align(Alignment.BottomEnd).padding(end = 2.dp).size(52.dp).clip(CircleShape).background(colors.blockSun),
                    contentAlignment = Alignment.Center,
                ) { Icon(painterResource(KhazenaIcons.SignOut), null, Modifier.size(24.dp), tint = colors.textPrimary) }
            }
            Text(
                stringResource(Res.string.logout_title, storeName),
                style = KhazenaTheme.typography.headingH3,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp).semantics { heading() },
            )
            Text(
                stringResource(Res.string.logout_body),
                style = KhazenaTheme.typography.bodyS.copy(lineHeight = 20.sp),
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp, bottom = 30.dp),
            )
            KhazenaButton(
                stringResource(Res.string.log_out),
                { this@KhazenaBottomSheet.hide { onAction(StoreAction.OnLogOutConfirm) } },
                Modifier.fillMaxWidth(),
                variant = ButtonVariant.Dark,
                icon = KhazenaIcons.SignOut,
                iconLeading = true,
            )
            KhazenaButton(
                stringResource(Res.string.cancel),
                { this@KhazenaBottomSheet.hide { onAction(StoreAction.OnLogOutDismiss) } },
                Modifier.fillMaxWidth().padding(top = 12.dp),
                variant = ButtonVariant.Paper,
            )
        }
    }
}
