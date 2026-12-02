package com.khazena.khazena.feature.profile.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaLogo
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.component.KhazenaStateCard
import com.khazena.khazena.core.designsystem.component.KhazenaTag
import com.khazena.khazena.core.designsystem.component.KhazenaToggle
import com.khazena.khazena.core.designsystem.component.TagType
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.language.LanguageSheet
import com.khazena.khazena.core.presentation.language.nativeName
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.profile.domain.Gender
import com.khazena.khazena.feature.profile.domain.LinkedBusiness
import com.khazena.khazena.feature.profile.domain.PersonalDetails
import com.khazena.khazena.feature.profile.domain.ProfileMembership
import com.khazena.khazena.feature.profile.domain.ProfileStats
import com.khazena.khazena.feature.profile.domain.UserProfile
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.coming_soon
import khazena.core.presentation.generated.resources.loading
import khazena.core.presentation.generated.resources.tab_profile
import khazena.feature.profile.presentation.generated.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// shortcut: kept in step with androidApp versionName by hand until a shared build-config exists.
private const val APP_VERSION = "1.0.0"
private const val COPYRIGHT_YEAR = 2026

@Composable
fun ProfileRoot(
    onSignIn: () -> Unit,
    onOpenGallery: (() -> Unit)?,
    onOpenPersonalDetails: () -> Unit,
    onOpenDeleteAccount: () -> Unit,
    onOpenWallet: () -> Unit,
    onJoinAsMerchant: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenInvite: () -> Unit,
    onOpenSavedPlaces: () -> Unit,
    onDemoAppStatus: (() -> Unit)?,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is ProfileEvent.ShowMessage -> toast.show(event.message)
        }
    }
    ProfileScreen(
        state = state,
        toastState = toast,
        isDebug = onOpenGallery != null,
        onAction = { action ->
            when (action) {
                ProfileAction.OnSignInClick -> onSignIn()
                ProfileAction.OnGalleryClick -> onOpenGallery?.invoke()
                ProfileAction.OnPersonalDetailsClick -> onOpenPersonalDetails()
                ProfileAction.OnDeleteAccountClick -> onOpenDeleteAccount()
                ProfileAction.OnMembershipClick -> onOpenWallet()
                ProfileAction.OnJoinAsMerchantClick -> onJoinAsMerchant()
                // The city is picked on Personal details (Figma 05b).
                ProfileAction.OnCityClick -> onOpenPersonalDetails()
                ProfileAction.OnOrderHistoryClick -> onOpenOrderHistory()
                ProfileAction.OnInviteClick -> onOpenInvite()
                // Contact support lands on Help & support, where "Talk to us" sits at the top (Figma 05e).
                ProfileAction.OnHelpClick, ProfileAction.OnContactClick -> onOpenHelp()
                ProfileAction.OnSavedPlacesClick -> onOpenSavedPlaces()
                ProfileAction.OnDemoAppStatusClick -> onDemoAppStatus?.invoke()
                // shortcut: terms have no design yet.
                ProfileAction.OnTermsClick -> toast.show(UiText.Resource(CoreRes.string.coming_soon))
                else -> Unit
            }
            viewModel.onAction(action)
        },
    )
}

@Composable
fun ProfileScreen(
    state: ProfileState,
    toastState: MessageToastState,
    isDebug: Boolean,
    onAction: (ProfileAction) -> Unit,
) {
    StateScreen(
        state = state.profile,
        onRefresh = { onAction(ProfileAction.OnRefresh) },
        onRetry = { onAction(ProfileAction.OnRetry) },
        toastState = toastState,
        header = {
            Text(
                stringResource(CoreRes.string.tab_profile),
                style = KhazenaTheme.typography.headingH1,
                color = KhazenaTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        },
        loading = { ProfileSkeleton() },
        empty = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                KhazenaStateCard(
                    icon = KhazenaIcons.User,
                    badge = stringResource(Res.string.profile_signed_out_badge),
                    title = stringResource(Res.string.profile_signed_out_title),
                    body = stringResource(Res.string.profile_signed_out_body),
                    actionLabel = stringResource(Res.string.profile_signed_out_action),
                    onAction = { onAction(ProfileAction.OnSignInClick) },
                )
                Group(stringResource(Res.string.group_preferences)) { PreferenceRows(state, null, onAction) }
            }
        },
        footer = {
            if (isDebug) {
                Card {
                    SettingsRow(KhazenaIcons.Info, stringResource(Res.string.demo_data), state.demoMode.name) { onAction(ProfileAction.OnDemoModeClick) }
                    RowDivider()
                    SettingsRow(
                        KhazenaIcons.UserBold,
                        stringResource(Res.string.demo_session),
                        stringResource(if (state.isSignedIn) Res.string.demo_signed_in else Res.string.demo_signed_out),
                    ) { onAction(ProfileAction.OnDemoSessionClick) }
                    RowDivider()
                    SettingsRow(KhazenaIcons.WarningBold, stringResource(Res.string.demo_app_status), null) { onAction(ProfileAction.OnDemoAppStatusClick) }
                    RowDivider()
                    SettingsRow(KhazenaIcons.ListBullets, stringResource(Res.string.component_gallery), null) { onAction(ProfileAction.OnGalleryClick) }
                }
            }
            Text(
                stringResource(Res.string.profile_footer, APP_VERSION) + "\n" + stringResource(Res.string.profile_copyright, COPYRIGHT_YEAR),
                style = KhazenaTheme.typography.bodyS.copy(fontSize = 11.sp, lineHeight = 13.sp),
                color = KhazenaTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        },
    ) { profile ->
        if (profile != null) SignedInContent(profile, state, onAction)
    }
    if (state.isLanguageSheetOpen) {
        LanguageSheet(
            picked = state.pickedLanguage,
            onPick = { onAction(ProfileAction.OnPickLanguage(it)) },
            onApply = { onAction(ProfileAction.OnApplyLanguage) },
            onDismiss = { onAction(ProfileAction.OnDismissLanguageSheet) },
        )
    }
}

@Composable
private fun SignedInContent(profile: UserProfile, state: ProfileState, onAction: (ProfileAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        IdentityCard(profile, state.today, Modifier.revealOnAppear(0)) { onAction(ProfileAction.OnPersonalDetailsClick) }
        Group(stringResource(Res.string.group_account), Modifier.revealOnAppear(1)) {
            SettingsRow(KhazenaIcons.UserBold, stringResource(Res.string.row_personal)) { onAction(ProfileAction.OnPersonalDetailsClick) }
            RowDivider()
            SettingsRow(
                KhazenaIcons.ReceiptBold,
                stringResource(Res.string.row_orders),
                pluralStringResource(Res.plurals.row_orders_value, profile.stats.visits, profile.stats.visits),
            ) { onAction(ProfileAction.OnOrderHistoryClick) }
            RowDivider()
            SettingsRow(KhazenaIcons.HeartBold, stringResource(Res.string.row_saved), formatGrouped(profile.stats.savedPlaces.toLong())) {
                onAction(ProfileAction.OnSavedPlacesClick)
            }
            RowDivider()
            SettingsRow(KhazenaIcons.CreditCardBold, stringResource(Res.string.row_membership)) { onAction(ProfileAction.OnMembershipClick) }
            RowDivider()
            SettingsRow(
                KhazenaIcons.GiftBold,
                stringResource(Res.string.row_invite),
                tile = RowTile.Sun,
                trailing = { SunBadge(pluralStringResource(Res.plurals.row_invite_badge, state.inviteSeatsLeft, state.inviteSeatsLeft)) },
            ) { onAction(ProfileAction.OnInviteClick) }
        }
        Group(stringResource(Res.string.group_preferences), Modifier.revealOnAppear(2)) { PreferenceRows(state, profile, onAction) }
        Group(stringResource(Res.string.group_support), Modifier.revealOnAppear(3)) {
            SettingsRow(KhazenaIcons.Question, stringResource(Res.string.row_help)) { onAction(ProfileAction.OnHelpClick) }
            RowDivider()
            SettingsRow(
                KhazenaIcons.ChatCircleBold,
                stringResource(Res.string.row_contact),
                trailing = { OnlineBadge(stringResource(Res.string.row_online)) },
            ) { onAction(ProfileAction.OnContactClick) }
            RowDivider()
            SettingsRow(KhazenaIcons.FileBold, stringResource(Res.string.row_terms)) { onAction(ProfileAction.OnTermsClick) }
        }
        Group(stringResource(Res.string.group_business), Modifier.revealOnAppear(4)) {
            SettingsRow(
                KhazenaIcons.StorefrontBold,
                stringResource(Res.string.row_merchant),
                tile = RowTile.Sun,
                trailing = { SunBadge(stringResource(Res.string.row_free)) },
            ) { onAction(ProfileAction.OnJoinAsMerchantClick) }
        }
        Card(Modifier.revealOnAppear(5)) {
            SessionRow(KhazenaIcons.SignOut, stringResource(Res.string.log_out), danger = false) { onAction(ProfileAction.OnLogOutClick) }
            RowDivider()
            SessionRow(KhazenaIcons.Trash, stringResource(Res.string.delete_account), danger = true) { onAction(ProfileAction.OnDeleteAccountClick) }
        }
    }
}

// Same frame as the signed-in content (identity card, then labelled groups of 56dp rows) so it fades in without moving.
@Composable
private fun ProfileSkeleton() {
    KhazenaShimmer(stringResource(CoreRes.string.loading)) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            KhazenaSkeleton(Modifier.fillMaxWidth().height(291.dp), KhazenaRadius.card)
            listOf(5, 3).forEach { rows ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KhazenaSkeleton(Modifier.padding(start = 2.dp).size(width = 72.dp, height = 11.dp))
                    Column(
                        Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(KhazenaTheme.colors.surfaceCard).padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        repeat(rows) {
                            Row(
                                Modifier.fillMaxWidth().height(56.dp).padding(start = 10.dp, end = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                KhazenaSkeleton(Modifier.size(36.dp), TileShape)
                                KhazenaSkeleton(Modifier.size(width = 140.dp, height = 13.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.PreferenceRows(state: ProfileState, profile: UserProfile?, onAction: (ProfileAction) -> Unit) {
    SettingsRow(KhazenaIcons.GlobeBold, stringResource(Res.string.row_language), state.language?.nativeName) { onAction(ProfileAction.OnLanguageClick) }
    RowDivider()
    if (profile != null) {
        SettingsRow(KhazenaIcons.MapPinBold, stringResource(Res.string.row_city), profile.details.city.localized()) { onAction(ProfileAction.OnCityClick) }
        RowDivider()
    }
    ToggleRow(KhazenaIcons.BellBold, stringResource(Res.string.notifications), state.notificationsEnabled) {
        onAction(ProfileAction.OnNotificationsToggle(it))
    }
}

// Figma 05a type, read from the file: titles Instrument Medium 15, values Medium 13, badges DM Mono 11 at 2%.
private val RowTitle @Composable get() = KhazenaTheme.typography.bodyM.copy(fontWeight = FontWeight.Medium, lineHeight = 18.sp)
private val RowValue @Composable get() = KhazenaTheme.typography.labelSMedium
private val BadgeText @Composable get() = KhazenaTheme.typography.monoTag.copy(fontSize = 11.sp, lineHeight = 14.sp)
private val ChevronColor = Color(0xFFB5AEA3)
private val SunTint = Color(0xFFFFF0C2)
private val DangerTint = Color(0xFFFDE8E8)
private val TileShape = RoundedCornerShape(12.dp)

private enum class RowTile { Plain, Sun }

@Composable
private fun IdentityCard(profile: UserProfile, today: LocalDate, modifier: Modifier = Modifier, onEdit: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(68.dp).background(colors.blockViolet, CircleShape).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                Text(profile.initials, style = type.headingH3.copy(fontSize = 24.sp, lineHeight = 24.sp), color = colors.textOnViolet)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    profile.details.fullName,
                    style = type.labelXLBold.copy(fontSize = 20.sp, lineHeight = 24.sp),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(KhazenaIcons.MapPinBold), null, Modifier.size(13.dp), tint = colors.textSecondary)
                    Text(
                        "${profile.details.city.localized()}, ${profile.details.country.localized()}",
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
                    .clickable(role = Role.Button, onClickLabel = stringResource(Res.string.profile_edit), onClick = onEdit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.Pencil), stringResource(Res.string.profile_edit), Modifier.size(18.dp), tint = colors.textPrimary)
            }
        }
        profile.membership?.let { MembershipPass(it, today) }
        StatsRow(profile.stats)
    }
}

@Composable
private fun MembershipPass(membership: ProfileMembership, today: LocalDate) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val daysLeft = membership.daysLeft(today)
    val active = daysLeft >= 0
    val content = colors.textOnDark
    val fill by animateFloatAsState(
        if (active) membership.remaining(today) else 0f,
        tween(KhazenaMotion.LONG + 150, easing = KhazenaMotion.EmphasizedDecelerate),
        label = "pass-remaining",
    )
    Box(Modifier.fillMaxWidth().height(118.dp).clip(KhazenaRadius.card).background(if (active) colors.blockViolet else colors.blockInk)) {
        Image(
            painterResource(KhazenaLogo.Watermark),
            null,
            Modifier.align(Alignment.CenterEnd).offset(x = 20.dp).size(width = 117.dp, height = 129.dp),
        )
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.profile_member_kicker).uppercase(), style = type.monoKicker, color = content, modifier = Modifier.weight(1f))
                KhazenaTag(
                    stringResource(if (active) Res.string.profile_active else Res.string.profile_expired),
                    type = if (active) TagType.Live else TagType.Expired,
                )
            }
            Text(
                membership.plan.localized(),
                style = type.headingH3.copy(letterSpacing = (-0.03).em, lineHeight = 26.sp),
                color = content,
                maxLines = 1,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(content.copy(alpha = 0.25f))) {
                Box(Modifier.fillMaxWidth(fill).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(colors.blockSun))
            }
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (active) pluralStringResource(Res.plurals.profile_days_left, daysLeft, daysLeft) else "",
                    style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = 16.sp),
                    color = content,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(if (active) Res.string.profile_renews else Res.string.profile_expired_on, formatDate(membership.expiresOn)).uppercase(),
                    style = type.monoKicker,
                    color = content,
                )
            }
        }
    }
}

@Composable
private fun StatsRow(stats: ProfileStats) {
    Row(Modifier.fillMaxWidth().height(37.dp), verticalAlignment = Alignment.CenterVertically) {
        Stat(compactIqd(stats.savedIqd), stringResource(Res.string.profile_stat_saved), Modifier.weight(1f))
        StatDivider()
        Stat(formatGrouped(stats.visits.toLong()), stringResource(Res.string.profile_stat_visits), Modifier.weight(1f))
        StatDivider()
        Stat(formatGrouped(stats.savedPlaces.toLong()), stringResource(Res.string.profile_stat_places), Modifier.weight(1f))
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, style = KhazenaTheme.typography.labelXLBold.copy(lineHeight = 22.sp), color = KhazenaTheme.colors.textPrimary, maxLines = 1)
        Text(
            label,
            style = KhazenaTheme.typography.labelXSMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
            color = KhazenaTheme.colors.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun StatDivider() = Box(Modifier.width(1.dp).height(34.dp).background(KhazenaTheme.colors.borderDefault))

/** "186.5k" for 186,500. */
internal fun compactIqd(iqd: Long): String {
    val tenths = (iqd + 50) / 100
    return if (tenths % 10 == 0L) "${tenths / 10}k" else "${tenths / 10}.${tenths % 10}k"
}

@Composable
private fun Group(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title.uppercase(),
            style = KhazenaTheme.typography.monoKicker,
            color = KhazenaTheme.colors.textSecondary,
            modifier = Modifier.padding(start = 2.dp).semantics { heading() },
        )
        Card(content = content)
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(KhazenaRadius.card).background(KhazenaTheme.colors.surfaceCard).padding(6.dp), content = content)
}

@Composable
private fun RowDivider() = HorizontalDivider(thickness = 1.dp, color = KhazenaTheme.colors.borderDefault)

@Composable
private fun SettingsRow(
    icon: DrawableResource,
    title: String,
    value: String? = null,
    tile: RowTile = RowTile.Plain,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(KhazenaRadius.sm)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 10.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon, if (tile == RowTile.Sun) SunTint else KhazenaTheme.colors.surfaceTile, KhazenaTheme.colors.textPrimary)
        Text(title, style = RowTitle, color = KhazenaTheme.colors.textPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (value != null) Text(value, style = RowValue, color = KhazenaTheme.colors.textSecondary, maxLines = 1)
        trailing?.invoke()
        Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.size(14.dp), tint = ChevronColor)
    }
}

@Composable
private fun SessionRow(icon: DrawableResource, title: String, danger: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val tint = if (danger) colors.textDanger else colors.textPrimary
    Row(
        Modifier.fillMaxWidth().height(60.dp).clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon, if (danger) DangerTint else colors.surfaceTile, tint)
        Text(title, style = RowTitle.copy(fontWeight = FontWeight.SemiBold), color = tint, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ToggleRow(icon: DrawableResource, title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(KhazenaRadius.sm)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(start = 10.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon, KhazenaTheme.colors.surfaceTile, KhazenaTheme.colors.textPrimary)
        Text(title, style = RowTitle, color = KhazenaTheme.colors.textPrimary, modifier = Modifier.weight(1f))
        KhazenaToggle(checked, onCheckedChange, Modifier.clearAndSetSemantics {})
    }
}

@Composable
private fun RowIcon(icon: DrawableResource, container: Color, tint: Color) {
    Box(Modifier.size(36.dp).clip(TileShape).background(container), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), null, Modifier.size(18.dp), tint = tint)
    }
}

@Composable
private fun SunBadge(label: String) {
    Text(
        label,
        style = BadgeText,
        color = KhazenaTheme.colors.textPrimary,
        maxLines = 1,
        modifier = Modifier.clip(KhazenaRadius.pill).background(KhazenaTheme.colors.blockSun).padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun OnlineBadge(label: String) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.height(24.dp).clip(KhazenaRadius.pill).background(colors.surfaceTile).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(colors.statusLive, CircleShape))
        Text(label.uppercase(), style = KhazenaTheme.typography.monoKicker, color = colors.textPrimary, maxLines = 1)
    }
}

private val previewProfile = UserProfile(
    details = PersonalDetails(
        "Bandy Kamal", "bandy.kamal@gmail.com", "Google",
        LocalizedText("عێراق", "Iraq", "العراق"), LocalizedText("سلێمانی", "Sulaymaniyah", "السليمانية"), Gender.Male,
    ),
    phone = "+964 750 482 1093",
    membership = ProfileMembership(LocalizedText("ساڵانە", "1-Year Premium", "سنوي"), LocalDate(2026, 10, 12), LocalDate(2027, 10, 12)),
    stats = ProfileStats(186_500, 23, 6, 4),
    inviteSeats = 2,
    linkedBusiness = LinkedBusiness(LocalizedText("ئازمەڕ", "Azmar Grill", "أزمر"), 4.8, 126, 30),
)

@Preview(name = "Data", widthDp = 390, heightDp = 1500)
@Composable
private fun ProfileDataPreview() = KhazenaTheme {
    ProfileScreen(
        ProfileState(profile = ContentState(LoadState.Data(previewProfile)), today = LocalDate(2026, 11, 1)),
        rememberMessageToastState(),
        isDebug = false,
    ) {}
}

@Preview(name = "Signed out", widthDp = 390, heightDp = 844)
@Composable
private fun ProfileSignedOutPreview() = KhazenaTheme {
    ProfileScreen(ProfileState(profile = ContentState(LoadState.Empty), isSignedIn = false), rememberMessageToastState(), isDebug = true) {}
}
