package com.khazena.khazena.feature.business.home.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaLoadingSlot
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.AccountMode
import com.khazena.khazena.core.designsystem.component.ButtonSize
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.KhazenaAccountRing
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaLogo
import com.khazena.khazena.core.designsystem.component.KhazenaNotificationsButton
import com.khazena.khazena.core.designsystem.component.KhazenaSearchField
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.component.KhazenaSkeletonText
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaSectionHeader
import com.khazena.khazena.core.designsystem.component.KhazenaWordmark
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.merchant.MerchantStage
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.home.domain.BusinessHome
import com.khazena.khazena.feature.business.home.domain.BusinessToday
import com.khazena.khazena.feature.business.home.domain.MemberOffer
import com.khazena.khazena.feature.business.home.domain.SetupStep
import com.khazena.khazena.feature.business.home.domain.StoreVisit
import khazena.core.presentation.generated.resources.switch_to_personal
import khazena.feature.business.home.presentation.generated.resources.Res
import khazena.feature.business.home.presentation.generated.resources.business_home_add
import khazena.feature.business.home.presentation.generated.resources.business_home_almost_there
import khazena.feature.business.home.presentation.generated.resources.business_home_check_report
import khazena.feature.business.home.presentation.generated.resources.business_home_edit
import khazena.feature.business.home.presentation.generated.resources.business_home_edit_offer
import khazena.feature.business.home.presentation.generated.resources.business_home_enter_code
import khazena.feature.business.home.presentation.generated.resources.business_home_finish_body
import khazena.feature.business.home.presentation.generated.resources.business_home_finish_title
import khazena.feature.business.home.presentation.generated.resources.business_home_go_live_body
import khazena.feature.business.home.presentation.generated.resources.business_home_go_live_title
import khazena.feature.business.home.presentation.generated.resources.business_home_greeting_afternoon
import khazena.feature.business.home.presentation.generated.resources.business_home_greeting_evening
import khazena.feature.business.home.presentation.generated.resources.business_home_greeting_morning
import khazena.feature.business.home.presentation.generated.resources.business_home_in_review
import khazena.feature.business.home.presentation.generated.resources.business_home_live
import khazena.feature.business.home.presentation.generated.resources.business_home_no_visits_body
import khazena.feature.business.home.presentation.generated.resources.business_home_no_visits_title
import khazena.feature.business.home.presentation.generated.resources.business_home_notifications_unread
import khazena.feature.business.home.presentation.generated.resources.business_home_offer_kicker
import khazena.feature.business.home.presentation.generated.resources.business_home_offer_live_note
import khazena.feature.business.home.presentation.generated.resources.business_home_offer_seen
import khazena.feature.business.home.presentation.generated.resources.business_home_offer_title
import khazena.feature.business.home.presentation.generated.resources.business_home_open_until
import khazena.feature.business.home.presentation.generated.resources.business_home_post_deal
import khazena.feature.business.home.presentation.generated.resources.business_home_preview
import khazena.feature.business.home.presentation.generated.resources.business_home_price_reports
import khazena.feature.business.home.presentation.generated.resources.business_home_rating_out_of
import khazena.feature.business.home.presentation.generated.resources.business_home_read_reviews
import khazena.feature.business.home.presentation.generated.resources.business_home_ready
import khazena.feature.business.home.presentation.generated.resources.business_home_recent
import khazena.feature.business.home.presentation.generated.resources.business_home_review_body
import khazena.feature.business.home.presentation.generated.resources.business_home_review_kicker
import khazena.feature.business.home.presentation.generated.resources.business_home_review_title
import khazena.feature.business.home.presentation.generated.resources.business_home_reviews
import khazena.feature.business.home.presentation.generated.resources.business_home_reviews_kicker
import khazena.feature.business.home.presentation.generated.resources.business_home_reviews_new
import khazena.feature.business.home.presentation.generated.resources.business_home_saved_kicker
import khazena.feature.business.home.presentation.generated.resources.business_home_saved_title
import khazena.feature.business.home.presentation.generated.resources.business_home_scan_member
import khazena.feature.business.home.presentation.generated.resources.business_home_search_hint
import khazena.feature.business.home.presentation.generated.resources.business_home_see_all
import khazena.feature.business.home.presentation.generated.resources.business_home_setup_hours
import khazena.feature.business.home.presentation.generated.resources.business_home_setup_offer
import khazena.feature.business.home.presentation.generated.resources.business_home_setup_photos
import khazena.feature.business.home.presentation.generated.resources.business_home_setup_photos_note
import khazena.feature.business.home.presentation.generated.resources.business_home_setup_progress
import khazena.feature.business.home.presentation.generated.resources.business_home_setup_services
import khazena.feature.business.home.presentation.generated.resources.business_home_setup_services_note
import khazena.feature.business.home.presentation.generated.resources.business_home_setup_store_details
import khazena.feature.business.home.presentation.generated.resources.business_home_setup_store_details_note
import khazena.feature.business.home.presentation.generated.resources.business_home_stat_discounts
import khazena.feature.business.home.presentation.generated.resources.business_home_stat_first_visits
import khazena.feature.business.home.presentation.generated.resources.business_home_stat_new
import khazena.feature.business.home.presentation.generated.resources.business_home_stat_rating
import khazena.feature.business.home.presentation.generated.resources.business_home_stat_rating_today
import khazena.feature.business.home.presentation.generated.resources.business_home_step_live
import khazena.feature.business.home.presentation.generated.resources.business_home_step_submitted
import khazena.feature.business.home.presentation.generated.resources.business_home_store_page
import khazena.feature.business.home.presentation.generated.resources.business_home_store_page_pending
import khazena.feature.business.home.presentation.generated.resources.business_home_store_page_summary
import khazena.feature.business.home.presentation.generated.resources.business_home_today_bills
import khazena.feature.business.home.presentation.generated.resources.business_home_today_first
import khazena.feature.business.home.presentation.generated.resources.business_home_today_kicker
import khazena.feature.business.home.presentation.generated.resources.business_home_view
import khazena.feature.business.home.presentation.generated.resources.business_home_visit_discount
import khazena.feature.business.home.presentation.generated.resources.business_home_visit_meta
import khazena.feature.business.home.presentation.generated.resources.business_home_visitors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.loading

@Composable
fun BusinessHomeRoot(
    onSwitchAccount: () -> Unit,
    onScanMember: () -> Unit,
    onEnterCode: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenServices: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenStore: () -> Unit,
    canSwitchDemoStage: Boolean,
    viewModel: BusinessHomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is BusinessHomeEvent.ShowMessage -> toast.show(event.message)
        }
    }
    BusinessHomeScreen(
        state = state,
        toastState = toast,
        canSwitchDemoStage = canSwitchDemoStage,
        onAction = { action ->
            when (action) {
                BusinessHomeAction.OnSwitchAccountClick -> onSwitchAccount()
                BusinessHomeAction.OnNotificationsClick -> onOpenNotifications()
                BusinessHomeAction.OnScanMemberClick -> onScanMember()
                BusinessHomeAction.OnEnterCodeClick -> onEnterCode()
                BusinessHomeAction.OnOpenServicesClick -> onOpenServices()
                BusinessHomeAction.OnOpenReportsClick -> onOpenReports()
                BusinessHomeAction.OnOpenStoreClick -> onOpenStore()
                else -> Unit
            }
            viewModel.onAction(action)
        },
    )
}

@Composable
fun BusinessHomeScreen(
    state: BusinessHomeState,
    toastState: MessageToastState,
    onAction: (BusinessHomeAction) -> Unit,
    canSwitchDemoStage: Boolean = false,
) {
    val home = (state.content.content as? LoadState.Data)?.value
    StateScreen(
        state = state.content,
        onRefresh = { onAction(BusinessHomeAction.OnRefresh) },
        onRetry = { onAction(BusinessHomeAction.OnRetry) },
        toastState = toastState,
        header = { BusinessHeader(home, state, canSwitchDemoStage, onAction) },
        loading = { BusinessHomeSkeleton(state.stage) },
        empty = {},
    ) { data ->
        val day = Weekdays[state.weekday]
        Column(Modifier.fillMaxWidth()) {
            when (data.stage) {
                MerchantStage.InReview -> InReviewContent(data, onAction)
                MerchantStage.FirstDay -> FirstDayContent(data, day, onAction)
                MerchantStage.Live -> LiveContent(data, day, onAction)
            }
        }
    }
}

@Composable
private fun InReviewContent(home: BusinessHome, onAction: (BusinessHomeAction) -> Unit) {
    ReviewCard(home.storeName.localized(), Modifier.revealOnAppear(0))
    Spacer(Modifier.height(SectionGap))
    SetupSection(home, Res.string.business_home_go_live_title, Res.string.business_home_go_live_body, onAction, Modifier.revealOnAppear(1))
    Spacer(Modifier.height(SectionGap))
    TitleRow(stringResource(Res.string.business_home_store_page), stringResource(Res.string.business_home_preview))
    Spacer(Modifier.height(TitleGap))
    StorePageCard(
        home,
        note = stringResource(Res.string.business_home_store_page_pending),
        pill = stringResource(Res.string.business_home_preview),
        onClick = { onAction(BusinessHomeAction.OnOpenStoreClick) },
        modifier = Modifier.revealOnAppear(2),
    )
}

@Composable
private fun FirstDayContent(home: BusinessHome, day: Weekday, onAction: (BusinessHomeAction) -> Unit) {
    TodayCard(home.today, day, onAction, Modifier.revealOnAppear(0))
    Spacer(Modifier.height(12.dp))
    StatsRow(home.today, Modifier.revealOnAppear(1))
    Spacer(Modifier.height(SectionGap))
    SetupSection(home, Res.string.business_home_finish_title, Res.string.business_home_finish_body, onAction, Modifier.revealOnAppear(2))
    Spacer(Modifier.height(SectionGap))
    TitleRow(stringResource(Res.string.business_home_recent))
    Spacer(Modifier.height(TitleGap))
    NoVisitsCard(Modifier.revealOnAppear(3))
    Spacer(Modifier.height(SectionGap))
    TitleRow(stringResource(Res.string.business_home_offer_title), stringResource(Res.string.business_home_live))
    Spacer(Modifier.height(TitleGap))
    OfferCard(home.offer, stringResource(Res.string.business_home_offer_live_note), onAction, Modifier.revealOnAppear(4))
}

@Composable
private fun LiveContent(home: BusinessHome, day: Weekday, onAction: (BusinessHomeAction) -> Unit) {
    val edit = stringResource(Res.string.business_home_edit)
    val seeAll = stringResource(Res.string.business_home_see_all)
    TodayCard(home.today, day, onAction, Modifier.revealOnAppear(0))
    Spacer(Modifier.height(12.dp))
    StatsRow(home.today, Modifier.revealOnAppear(1))
    Spacer(Modifier.height(LinkedSectionGap))
    KhazenaSectionHeader(stringResource(Res.string.business_home_offer_title), linkLabel = edit, onLinkClick = { onAction(BusinessHomeAction.OnOpenStoreClick) })
    Spacer(Modifier.height(LinkedTitleGap))
    OfferCard(
        home.offer,
        stringResource(Res.string.business_home_offer_seen, formatGrouped(home.offerSeenThisWeek.toLong()), home.savedBy),
        onAction,
        Modifier.revealOnAppear(2),
    )
    if (home.visits.isNotEmpty()) {
        Spacer(Modifier.height(LinkedSectionGap))
        KhazenaSectionHeader(stringResource(Res.string.business_home_recent), linkLabel = seeAll, onLinkClick = { onAction(BusinessHomeAction.OnOpenReportsClick) })
        Spacer(Modifier.height(LinkedTitleGap))
        VisitsCard(home.visits, Modifier.revealOnAppear(3))
    }
    Spacer(Modifier.height(LinkedSectionGap))
    KhazenaSectionHeader(stringResource(Res.string.business_home_reviews), linkLabel = seeAll, onLinkClick = { onAction(BusinessHomeAction.OnOpenReportsClick) })
    Spacer(Modifier.height(LinkedTitleGap))
    ReviewsCard(home, day, onAction, Modifier.revealOnAppear(4))
    Spacer(Modifier.height(LinkedSectionGap))
    KhazenaSectionHeader(stringResource(Res.string.business_home_store_page), linkLabel = edit, onLinkClick = { onAction(BusinessHomeAction.OnOpenStoreClick) })
    Spacer(Modifier.height(LinkedTitleGap))
    StorePageCard(
        home,
        note = stringResource(Res.string.business_home_store_page_summary, home.services, home.photos),
        pill = stringResource(Res.string.business_home_view),
        onClick = { onAction(BusinessHomeAction.OnOpenStoreClick) },
        modifier = Modifier.revealOnAppear(5),
    )
    if (home.savedBy > 0) {
        Spacer(Modifier.height(SectionGap))
        SavedCard(home.savedBy, { onAction(BusinessHomeAction.OnOpenStoreClick) }, Modifier.revealOnAppear(6))
    }
}

// Mirrors the top of each stage's page (card heights, gaps, section headers) so data lands in place.
@Composable
private fun BusinessHomeSkeleton(stage: MerchantStage) {
    KhazenaShimmer(stringResource(CoreRes.string.loading)) {
        Column(Modifier.fillMaxWidth()) {
            if (stage == MerchantStage.InReview) {
                KhazenaSkeleton(Modifier.fillMaxWidth().height(252.dp), KhazenaRadius.block)
                Spacer(Modifier.height(SectionGap))
                SetupSkeleton()
                return@Column
            }
            KhazenaSkeleton(Modifier.fillMaxWidth().height(196.dp), KhazenaRadius.block)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().height(86.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(3) { KhazenaSkeleton(Modifier.weight(1f).height(77.dp), RoundedCornerShape(20.dp)) }
            }
            if (stage == MerchantStage.FirstDay) {
                Spacer(Modifier.height(SectionGap))
                SetupSkeleton()
            } else {
                Spacer(Modifier.height(LinkedSectionGap))
                Row(Modifier.fillMaxWidth().height(30.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    KhazenaSkeleton(Modifier.size(width = 190.dp, height = 22.dp))
                    KhazenaSkeleton(Modifier.size(width = 36.dp, height = 14.dp))
                }
                Spacer(Modifier.height(LinkedTitleGap))
                KhazenaSkeleton(Modifier.fillMaxWidth().height(236.dp), KhazenaRadius.block)
            }
        }
    }
}

@Composable
private fun SetupSkeleton() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        KhazenaSkeleton(Modifier.size(width = 200.dp, height = 22.dp))
        KhazenaSkeleton(Modifier.size(width = 56.dp, height = 12.dp))
    }
    Spacer(Modifier.height(18.dp))
    KhazenaSkeleton(Modifier.fillMaxWidth().height(8.dp), RoundedCornerShape(4.dp))
    Spacer(Modifier.height(12.dp))
    KhazenaSkeletonText(KhazenaTheme.typography.bodyM.copy(fontSize = 14.sp, lineHeight = 1.4.em), listOf(300.dp, 220.dp))
    Spacer(Modifier.height(14.dp))
    KhazenaSkeleton(Modifier.fillMaxWidth().height(260.dp), RoundedCornerShape(20.dp))
}

// Figma spaces blocks 32 apart; titles sit 14 above plain blocks, and the 30dp linked header 8 above its block.
private val SectionGap = 32.dp
private val TitleGap = 14.dp
private val LinkedSectionGap = 30.dp
private val LinkedTitleGap = 8.dp

@Composable
private fun BusinessHeader(home: BusinessHome?, state: BusinessHomeState, canSwitchDemoStage: Boolean, onAction: (BusinessHomeAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Box(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(KhazenaLogo.MarkOnPaper), null, Modifier.size(width = 22.9412.dp, height = 26.dp))
            KhazenaWordmark(type.headingH2Tight.copy(lineHeight = TextUnit.Unspecified), colors.textPrimary)
        }
        Row(Modifier.align(Alignment.TopEnd).offset(y = (-8).dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            KhazenaAccountRing(
                mode = AccountMode.Business,
                contentDescription = stringResource(CoreRes.string.switch_to_personal),
                onClick = { onAction(BusinessHomeAction.OnSwitchAccountClick) },
            )
            KhazenaNotificationsButton(
                unread = state.unreadNotifications,
                label = stringResource(Res.string.business_home_notifications_unread, state.unreadNotifications),
                onClick = { onAction(BusinessHomeAction.OnNotificationsClick) },
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        // While loading, placeholders hold the status line and greeting rows; the real ones cross-fade in on the same spot.
        KhazenaLoadingSlot(
            value = home,
            placeholder = { KhazenaSkeleton(Modifier.size(width = 210.dp, height = 22.dp), KhazenaRadius.pill) },
            modifier = Modifier.padding(top = 61.dp),
        ) {
            StoreStatus(
                it,
                Weekdays[state.weekday].full.localized(),
                // Debug builds: long-press the status to step through B01a, B01b and B01.
                if (canSwitchDemoStage) Modifier.pointerInput(Unit) { detectTapGestures(onLongPress = { onAction(BusinessHomeAction.OnDemoStageClick) }) } else Modifier,
            )
        }
        Column(Modifier.padding(top = 92.dp)) {
            val name = home?.storeName?.localized()
            val line = stringResource(if (state.stage == MerchantStage.InReview) Res.string.business_home_almost_there else Res.string.business_home_ready)
            Column(Modifier.semantics(mergeDescendants = true) { heading() }) {
                KhazenaLoadingSlot(name, placeholder = { KhazenaSkeletonText(type.headingH1, listOf(250.dp)) }) {
                    Text(greeting(state.daypart, it), style = type.headingH1, color = colors.textPrimary)
                }
                Text(line, style = type.headingH1, color = colors.textPrimary)
            }
            Spacer(Modifier.height(19.4.dp))
            // shortcut: business search has no screen yet; wire it when B03/B04 add one.
            KhazenaSearchField(stringResource(Res.string.business_home_search_hint), { onAction(BusinessHomeAction.OnSearchClick) })
        }
    }
}

@Composable
private fun greeting(daypart: Daypart, name: String): String = stringResource(
    when (daypart) {
        Daypart.Morning -> Res.string.business_home_greeting_morning
        Daypart.Afternoon -> Res.string.business_home_greeting_afternoon
        Daypart.Evening -> Res.string.business_home_greeting_evening
    },
    name,
)

@Composable
private fun StoreStatus(home: BusinessHome, day: String, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val kicker = KhazenaTheme.typography.monoKicker.copy(lineHeight = TextUnit.Unspecified)
    val inReview = home.stage == MerchantStage.InReview
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("${day.uppercase()} ·", style = kicker, color = colors.textSecondary, maxLines = 1)
        Row(
            Modifier.height(22.dp).clip(KhazenaRadius.pill).background(colors.surfaceCard).padding(start = 8.dp, end = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(6.dp).background(if (inReview) colors.blockSun else colors.statusLive, CircleShape))
            Text(
                (if (inReview) stringResource(Res.string.business_home_in_review) else stringResource(Res.string.business_home_open_until, home.closesAt)).uppercase(),
                style = kicker,
                color = colors.textPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ReviewCard(storeName: String, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val kicker = type.monoKicker.copy(lineHeight = TextUnit.Unspecified)
    val tilt = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -6f else 6f
    Box(modifier.fillMaxWidth().height(252.dp).clip(KhazenaRadius.block).background(colors.blockSun)) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 29.17.dp, end = 23.52.dp)
                .size(64.dp)
                .rotate(tilt)
                .background(colors.blockInk, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.Clock), null, Modifier.size(30.dp), tint = colors.blockSun)
        }
        Text(
            stringResource(Res.string.business_home_review_kicker).uppercase(),
            style = kicker,
            color = colors.textPrimary,
            maxLines = 1,
            modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 100.dp),
        )
        Text(
            stringResource(Res.string.business_home_review_title, storeName),
            style = type.headingH2.tracked(fontSize = 30.sp, lineHeight = 1.0.em, tracking = -0.03),
            color = colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            // Clears the clock tile instead of Figma's fixed 220dp box, which wraps early with real font metrics.
            modifier = Modifier.padding(start = 20.dp, top = 46.dp, end = 96.dp),
        )
        Text(
            stringResource(Res.string.business_home_review_body),
            style = type.labelSMedium.copy(fontSize = 14.sp, lineHeight = 1.4.em),
            color = colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 20.dp, top = 118.dp, end = 20.dp).width(310.dp),
        )
        Row(
            Modifier.padding(start = 20.dp, top = 198.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepChip(stringResource(Res.string.business_home_step_submitted), colors.blockInk, colors.textOnDark) {
                Icon(painterResource(KhazenaIcons.CheckLine), null, Modifier.size(12.dp), tint = colors.blockSun)
            }
            StepChip(stringResource(Res.string.business_home_in_review), colors.surfaceCard, colors.textPrimary) {
                Box(Modifier.size(6.dp).background(colors.blockEmber, CircleShape))
            }
            Box(
                Modifier.height(31.dp).border(1.5.dp, colors.blockInk, KhazenaRadius.pill).padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(Res.string.business_home_step_live).uppercase(), style = kicker, color = colors.textPrimary, maxLines = 1)
            }
        }
    }
}


@Composable
private fun StepChip(text: String, background: Color, content: Color, lead: @Composable () -> Unit) {
    Row(
        Modifier.height(28.dp).clip(KhazenaRadius.pill).background(background).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        lead()
        Text(text.uppercase(), style = KhazenaTheme.typography.monoKicker.copy(lineHeight = TextUnit.Unspecified), color = content, maxLines = 1)
    }
}

@Composable
private fun TitleRow(title: String, kicker: String? = null) {
    val colors = KhazenaTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            style = KhazenaTheme.typography.headingH3.tracked(lineHeight = 1.0.em, tracking = -0.03),
            color = colors.textPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (kicker != null) {
            Text(kicker.uppercase(), style = KhazenaTheme.typography.monoKicker.copy(lineHeight = TextUnit.Unspecified), color = colors.textSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun SetupSection(
    home: BusinessHome,
    title: StringResource,
    body: StringResource,
    onAction: (BusinessHomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KhazenaTheme.colors
    val done = home.setupDone.size
    val total = SetupStep.entries.size
    val progress by animateFloatAsState(done / total.toFloat(), tween(KhazenaMotion.MEDIUM), label = "setup")
    Column(modifier.fillMaxWidth()) {
        TitleRow(stringResource(title), stringResource(Res.string.business_home_setup_progress, done, total))
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(colors.borderDefault)) {
            Box(Modifier.fillMaxWidth(progress).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(colors.blockInk))
        }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(body), style = KhazenaTheme.typography.bodyM.copy(fontSize = 14.sp, lineHeight = 1.4.em), color = colors.textSecondary)
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(horizontal = 16.dp, vertical = 4.dp)) {
            SetupStep.entries.forEachIndexed { index, step ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.surfaceTile))
                val (label, note) = step.texts(home)
                val opensServices = step == SetupStep.ServiceList
                SetupRow(label, note, step in home.setupDone) {
                    onAction(if (opensServices) BusinessHomeAction.OnOpenServicesClick else BusinessHomeAction.OnOpenStoreClick)
                }
            }
        }
    }
}

@Composable
private fun SetupStep.texts(home: BusinessHome): Pair<String, String> = when (this) {
    SetupStep.StoreDetails -> stringResource(Res.string.business_home_setup_store_details) to stringResource(Res.string.business_home_setup_store_details_note)
    SetupStep.OpeningHours -> stringResource(Res.string.business_home_setup_hours) to home.hours.localized()
    SetupStep.MemberOffer -> stringResource(Res.string.business_home_setup_offer) to home.offer.title.localized()
    SetupStep.Photos -> stringResource(Res.string.business_home_setup_photos) to stringResource(Res.string.business_home_setup_photos_note)
    SetupStep.ServiceList -> stringResource(Res.string.business_home_setup_services) to stringResource(Res.string.business_home_setup_services_note)
}

@Composable
private fun SetupRow(label: String, note: String, done: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        Modifier.fillMaxWidth().clickable(enabled = done, role = Role.Button, onClick = onClick).padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (done) {
            Box(Modifier.size(28.dp).background(colors.blockInk, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(KhazenaIcons.CheckLine), null, Modifier.size(16.dp), tint = colors.blockSun)
            }
        } else {
            DashedCircle()
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                label,
                style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
                color = if (done) colors.textSecondary else colors.textPrimary,
                maxLines = 1,
            )
            Text(note, style = type.bodyS.copy(lineHeight = 1.4.em), color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (done) {
            Icon(painterResource(KhazenaIcons.CaretRightLine), null, Modifier.size(16.dp), tint = colors.textSecondary)
        } else {
            Text(
                stringResource(Res.string.business_home_add),
                style = type.buttonM.copy(fontSize = 13.sp, lineHeight = 16.sp),
                color = colors.textOnDark,
                modifier = Modifier
                    .clip(KhazenaRadius.pill)
                    .background(colors.blockInk)
                    .clickable(role = Role.Button, onClick = onClick)
                    .padding(horizontal = 16.dp, vertical = 9.dp),
            )
        }
    }
}

@Composable
private fun DashedCircle() {
    val color = KhazenaTheme.colors.textSecondary
    androidx.compose.foundation.Canvas(Modifier.size(28.dp)) {
        val stroke = 1.5.dp.toPx()
        drawCircle(
            color = color,
            radius = size.minDimension / 2 - stroke / 2,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = stroke,
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())),
            ),
        )
    }
}

@Composable
private fun TodayCard(today: BusinessToday, day: Weekday, onAction: (BusinessHomeAction) -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val body = if (today.visitors == 0) {
        stringResource(Res.string.business_home_today_first)
    } else {
        stringResource(Res.string.business_home_today_bills, formatIqd(today.billsIqd))
    }
    HeroCard(
        background = colors.blockEmber,
        content = colors.textPrimary,
        kicker = stringResource(Res.string.business_home_today_kicker),
        day = day.short.localized(),
        figure = pluralStringResource(Res.plurals.business_home_visitors, today.visitors, today.visitors),
        body = body,
        modifier = modifier,
    ) {
        KhazenaButton(stringResource(Res.string.business_home_scan_member), { onAction(BusinessHomeAction.OnScanMemberClick) }, variant = ButtonVariant.Dark, size = ButtonSize.Block)
        KhazenaButton(
            stringResource(Res.string.business_home_enter_code),
            { onAction(BusinessHomeAction.OnEnterCodeClick) },
            variant = ButtonVariant.Paper,
            size = ButtonSize.Block,
            paddingX = 20.dp,
        )
    }
}

@Composable
private fun ReviewsCard(home: BusinessHome, day: Weekday, onAction: (BusinessHomeAction) -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val news = pluralStringResource(Res.plurals.business_home_reviews_new, home.newReviewsThisWeek, home.newReviewsThisWeek)
    val reports = if (home.priceReports > 0) " · " + pluralStringResource(Res.plurals.business_home_price_reports, home.priceReports, home.priceReports) else ""
    HeroCard(
        background = colors.blockInk,
        content = colors.textOnDark,
        kicker = stringResource(Res.string.business_home_reviews_kicker),
        day = day.short.localized(),
        figure = "⁦" + stringResource(Res.string.business_home_rating_out_of, formatRating(home.rating)) + "⁩",
        body = "$news$reports.",
        modifier = modifier,
    ) {
        KhazenaButton(stringResource(Res.string.business_home_check_report), { onAction(BusinessHomeAction.OnOpenReportsClick) }, size = ButtonSize.Block)
        KhazenaButton(
            stringResource(Res.string.business_home_read_reviews),
            { onAction(BusinessHomeAction.OnOpenReportsClick) },
            variant = ButtonVariant.Paper,
            size = ButtonSize.Block,
            paddingX = 20.dp,
        )
    }
}

// The 196dp block shared by Today (ember) and Reviews (ink): kicker, big figure, one line, two buttons.
@Composable
private fun HeroCard(
    background: Color,
    content: Color,
    kicker: String,
    day: String,
    figure: String,
    body: String,
    modifier: Modifier = Modifier,
    buttons: @Composable () -> Unit,
) {
    val type = KhazenaTheme.typography
    val mono = type.monoKicker.copy(lineHeight = TextUnit.Unspecified)
    Box(modifier.fillMaxWidth().height(196.dp).clip(KhazenaRadius.block).background(background)) {
        Image(painterResource(KhazenaLogo.Watermark), null, Modifier.offset(251.5.dp, 86.5.dp).size(112.5.dp, 127.5.dp))
        Text(kicker.uppercase(), style = mono, color = content, maxLines = 1, modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 64.dp))
        Text(day.uppercase(), style = mono, color = content, maxLines = 1, modifier = Modifier.align(Alignment.TopEnd).padding(top = 20.dp, end = 20.dp))
        Text(
            figure,
            style = type.displayL.tracked(lineHeight = TextUnit.Unspecified, tracking = -0.04),
            color = content,
            maxLines = 1,
            modifier = Modifier.padding(start = 20.dp, top = 46.dp),
        )
        Text(
            body,
            style = type.labelMSemiBold.copy(fontWeight = FontWeight.Medium, lineHeight = TextUnit.Unspecified),
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 20.dp, top = 96.dp, end = 20.dp),
        )
        Row(Modifier.padding(start = 20.dp, top = 128.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { buttons() }
    }
}

@Composable
private fun StatsRow(today: BusinessToday, modifier: Modifier = Modifier) {
    val rating = today.rating
    Row(modifier.fillMaxWidth().height(86.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatTile(compact(today.discountsIqd), stringResource(Res.string.business_home_stat_discounts))
        StatTile(today.firstVisits.toString(), stringResource(Res.string.business_home_stat_first_visits))
        if (rating == null) {
            StatTile(stringResource(Res.string.business_home_stat_new), stringResource(Res.string.business_home_stat_rating))
        } else {
            StatTile(formatRating(rating), stringResource(Res.string.business_home_stat_rating_today))
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.StatTile(value: String, label: String) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        Modifier.weight(1f).height(77.dp).clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(value, style = type.headingH2Tight.copy(lineHeight = 31.sp), color = colors.textPrimary, maxLines = 1)
        Text(
            label.uppercase(),
            style = type.monoKicker.tracked(lineHeight = 14.sp, tracking = 0.04),
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NoVisitsCard(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).background(colors.surfaceTile, KhazenaRadius.sm), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.Scan), null, Modifier.size(22.dp), tint = colors.textPrimary)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(Res.string.business_home_no_visits_title),
                style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
                color = colors.textPrimary,
            )
            Text(stringResource(Res.string.business_home_no_visits_body), style = type.bodyS.copy(lineHeight = 1.4.em), color = colors.textSecondary)
        }
    }
}

@Composable
private fun OfferCard(offer: MemberOffer, note: String, onAction: (BusinessHomeAction) -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val kicker = type.monoKicker.copy(lineHeight = TextUnit.Unspecified)
    Box(modifier.fillMaxWidth().height(236.dp).clip(KhazenaRadius.block).background(colors.blockSun)) {
        Text(stringResource(Res.string.business_home_offer_kicker).uppercase(), style = kicker, color = colors.textPrimary, modifier = Modifier.padding(start = 20.dp, top = 20.dp))
        Text(
            "● " + stringResource(Res.string.business_home_live).uppercase(),
            style = kicker,
            color = colors.textPrimary.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 20.dp, end = 16.dp),
        )
        Box(
            Modifier
                .padding(start = 16.dp, end = 16.dp, top = 46.dp)
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surfaceCard),
        ) {
            Photo(offer.photoKey, Modifier.padding(14.dp).size(84.dp))
            val textModifier = Modifier.padding(start = 112.dp, end = 16.dp)
            Text(
                offer.title.localized(),
                style = type.labelLBold.copy(fontSize = 17.sp, lineHeight = 1.18.em),
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = textModifier.padding(top = 16.dp),
            )
            Text(
                note,
                style = type.labelSMedium.copy(lineHeight = 1.18.em),
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = textModifier.padding(top = 60.dp),
            )
        }
        KhazenaButton(
            stringResource(Res.string.business_home_edit_offer),
            { onAction(BusinessHomeAction.OnOpenStoreClick) },
            Modifier.padding(start = 16.dp, top = 172.dp),
            size = ButtonSize.Block,
        )
        Text(
            "⁦${offer.discountPercent}%⁩",
            style = type.headingH2.copy(lineHeight = TextUnit.Unspecified),
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 178.dp, end = 17.dp),
        )
    }
}

@Composable
private fun VisitsCard(visits: List<StoreVisit>, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).padding(horizontal = 8.dp, vertical = 6.dp)) {
        visits.forEachIndexed { index, visit ->
            val (tone, onTone) = when (index % 3) {
                0 -> colors.surfaceTile to colors.textPrimary
                1 -> colors.blockViolet to colors.textOnViolet
                else -> colors.blockSun to colors.textPrimary
            }
            VisitRow(visit, tone, onTone)
        }
    }
}

@Composable
private fun VisitRow(visit: StoreVisit, tone: Color, onTone: Color) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val meta = type.labelXSMedium.copy(lineHeight = 15.sp)
    Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).background(tone, CircleShape), contentAlignment = Alignment.Center) {
            Text(visit.memberName.initials(), style = type.labelAvatarM, color = onTone)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(visit.memberName, style = type.labelMSemiBold.copy(lineHeight = 17.sp), color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                stringResource(Res.string.business_home_visit_meta, visit.time, visit.discountPercent),
                style = meta.copy(fontWeight = FontWeight.Normal),
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(formatIqd(visit.billIqd), style = type.labelMSemiBold.copy(lineHeight = 17.sp), color = colors.textPrimary, maxLines = 1)
            Text(
                stringResource(Res.string.business_home_visit_discount, formatGrouped(visit.discountIqd)),
                style = meta.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StorePageCard(home: BusinessHome, note: String, pill: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        modifier
            .fillMaxWidth()
            .height(86.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceCard)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 11.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Photo(home.photoKey, Modifier.size(64.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(home.storeName.localized(), style = type.labelLBold.copy(lineHeight = 20.sp), color = colors.textPrimary, maxLines = 1)
            Text(note, style = type.labelXSMedium.copy(lineHeight = 15.sp), color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            pill.uppercase(),
            style = type.monoTag.tracked(lineHeight = 16.sp, tracking = 0.04),
            color = colors.textPrimary,
            modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockSun).padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun SavedCard(savedBy: Int, onPostDeal: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Box(modifier.fillMaxWidth().height(150.dp).clip(KhazenaRadius.block).background(colors.blockViolet)) {
        Image(painterResource(KhazenaLogo.MarkOnViolet), null, Modifier.align(Alignment.TopEnd).padding(top = 20.dp, end = 14.dp).size(48.dp, 54.4.dp))
        Text(
            stringResource(Res.string.business_home_saved_kicker).uppercase(),
            style = type.monoKicker.copy(lineHeight = TextUnit.Unspecified),
            color = colors.textOnDark,
            modifier = Modifier.padding(start = 20.dp, top = 20.dp),
        )
        Text(
            stringResource(Res.string.business_home_saved_title, savedBy),
            style = type.headingH2Tight.copy(lineHeight = 1.04.em),
            color = colors.textOnDark,
            maxLines = 2,
            modifier = Modifier.padding(start = 20.dp, top = 44.dp).width(212.dp),
        )
        KhazenaButton(
            stringResource(Res.string.business_home_post_deal),
            onPostDeal,
            Modifier.padding(start = 20.dp, top = 100.dp),
            variant = ButtonVariant.Dark,
            size = ButtonSize.Inline,
        )
    }
}

@Composable
private fun Photo(key: String, modifier: Modifier) {
    val photo: DrawableResource? = demoPhoto(key)
    if (photo == null) {
        Box(modifier.background(KhazenaTheme.colors.surfaceTile, KhazenaRadius.sm))
    } else {
        Image(painterResource(photo), null, modifier.clip(KhazenaRadius.sm), contentScale = ContentScale.Crop)
    }
}

// Figma tracks headings and mono text; Arabic-script text keeps the design system's 0 so its letters still join.
private fun TextStyle.tracked(
    fontSize: TextUnit = this.fontSize,
    lineHeight: TextUnit = this.lineHeight,
    tracking: Double,
): TextStyle = copy(
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = if (letterSpacing.value == 0f) letterSpacing else tracking.em,
)

private fun String.initials() = split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("")

/** 93,600 → "93.6k". */
internal fun compact(value: Long): String {
    if (value < 1_000) return value.toString()
    val tenths = value / 100
    return if (tenths % 10 == 0L) "${tenths / 10}k" else "${tenths / 10}.${tenths % 10}k"
}

internal fun formatRating(value: Double): String {
    val tenths = (value * 10).roundToInt()
    return "${tenths / 10}.${tenths % 10}"
}

private class Weekday(val full: LocalizedText, val short: LocalizedText)

private fun weekday(ckb: String, en: String, ar: String) = Weekday(LocalizedText(ckb, en, ar), LocalizedText(ckb, en.take(3), ar))

// Monday first, as kotlinx-datetime's DayOfWeek.ordinal counts.
private val Weekdays = listOf(
    weekday("دووشەممە", "Monday", "الاثنين"),
    weekday("سێشەممە", "Tuesday", "الثلاثاء"),
    weekday("چوارشەممە", "Wednesday", "الأربعاء"),
    weekday("پێنجشەممە", "Thursday", "الخميس"),
    weekday("هەینی", "Friday", "الجمعة"),
    weekday("شەممە", "Saturday", "السبت"),
    weekday("یەکشەممە", "Sunday", "الأحد"),
)

private val previewHome = BusinessHome(
    storeName = LocalizedText("ئازمەڕ گریل", "Azmar Grill", "أزمر غريل"),
    photoKey = "photo_azmar",
    stage = MerchantStage.Live,
    closesAt = "11 PM",
    hours = LocalizedText("", "Sat to Thu, 11 AM to 11 PM", ""),
    setupDone = SetupStep.entries.toSet(),
    today = BusinessToday(18, 312_000, 93_600, 6, 4.8),
    offer = MemberOffer(LocalizedText("", "30% off everything", ""), 30, "photo_azmar"),
    offerSeenThisWeek = 1_240,
    savedBy = 86,
    visits = listOf(StoreVisit("v1", "Roam Ahmed", "2:14 PM", 30, 21_000, 9_000), StoreVisit("v2", "Lana Karim", "1:40 PM", 30, 31_500, 13_500)),
    rating = 4.8,
    newReviewsThisWeek = 4,
    priceReports = 1,
    services = 5,
    photos = 12,
)

@Composable
private fun StagePreview(home: BusinessHome) = KhazenaTheme {
    BusinessHomeScreen(BusinessHomeState(ContentState(LoadState.Data(home)), weekday = 3, unreadNotifications = 3), rememberMessageToastState(), {})
}

@Preview(name = "B01 · Live", widthDp = 390, heightDp = 1900)
@Composable
private fun LivePreview() = StagePreview(previewHome)

@Preview(name = "B01b · First day", widthDp = 390, heightDp = 1666)
@Composable
private fun FirstDayPreview() = StagePreview(
    previewHome.copy(stage = MerchantStage.FirstDay, today = BusinessToday(0, 0, 0, 0, null), visits = emptyList(), setupDone = setOf(SetupStep.StoreDetails, SetupStep.OpeningHours, SetupStep.MemberOffer)),
)

@Preview(name = "B01a · In review", widthDp = 390, heightDp = 1318)
@Composable
private fun InReviewPreview() = StagePreview(previewHome.copy(stage = MerchantStage.InReview, setupDone = setOf(SetupStep.StoreDetails, SetupStep.OpeningHours, SetupStep.MemberOffer)))
