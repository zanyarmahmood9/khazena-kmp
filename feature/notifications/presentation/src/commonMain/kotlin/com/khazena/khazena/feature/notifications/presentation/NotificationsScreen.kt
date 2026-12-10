package com.khazena.khazena.feature.notifications.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.khazena.khazena.core.designsystem.animateScrollToCenter
import com.khazena.khazena.core.designsystem.bleedHorizontally
import com.khazena.khazena.core.designsystem.slideByIndex
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonSize
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaChip
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaInfoBanner
import com.khazena.khazena.core.designsystem.component.KhazenaLogo
import com.khazena.khazena.core.designsystem.component.KhazenaTag
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.component.TagType
import com.khazena.khazena.core.designsystem.revealOnAppear
import khazena.core.presentation.generated.resources.loading
import khazena.core.presentation.generated.resources.Res as CoreRes
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.StateScreen
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.notifications.domain.AppNotification
import com.khazena.khazena.feature.notifications.domain.NotificationFilter
import com.khazena.khazena.feature.notifications.domain.NotificationGroup
import com.khazena.khazena.feature.notifications.domain.NotificationKind
import com.khazena.khazena.feature.notifications.domain.NotificationTarget
import com.khazena.khazena.feature.notifications.domain.WeeklySavings
import khazena.feature.notifications.presentation.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NotificationsRoot(
    onBack: () -> Unit,
    onExplore: () -> Unit,
    onOpenTarget: (NotificationTarget) -> Unit,
    viewModel: NotificationsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { toast.show(it) }
    NotificationsScreen(state, toast) { action ->
        when (action) {
            NotificationsAction.OnBack -> onBack()
            NotificationsAction.OnExploreClick -> onExplore()
            is NotificationsAction.OnNotificationClick -> action.target?.let(onOpenTarget)
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun NotificationsScreen(state: NotificationsState, toastState: MessageToastState, onAction: (NotificationsAction) -> Unit) {
    val feed = (state.content.content as? LoadState.Data)?.value
    val unread = feed?.unreadCount ?: 0
    val title = stringResource(Res.string.notifications_title)
    StateScreen(
        state = state.content,
        onRefresh = { onAction(NotificationsAction.OnRefresh) },
        onRetry = { onAction(NotificationsAction.OnRetry) },
        toastState = toastState,
        bottomClearance = 32.dp,
        topBar = { scrolled ->
            KhazenaTopBar(
                title = title.removeSuffix("."),
                backLabel = stringResource(Res.string.notifications_back),
                onBack = { onAction(NotificationsAction.OnBack) },
                scrolled = scrolled,
                titleVisible = scrolled,
                action = if (unread > 0) {
                    {
                        Text(
                            stringResource(Res.string.notifications_mark_all),
                            style = KhazenaTheme.typography.labelMSemiBold,
                            color = KhazenaTheme.colors.textPrimary,
                            modifier = Modifier.textClickable { onAction(NotificationsAction.OnMarkAllRead) },
                        )
                    }
                } else {
                    null
                },
            )
        },
        header = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(Res.string.notifications_new, unread).uppercase(),
                    style = KhazenaTheme.typography.monoKicker,
                    color = KhazenaTheme.colors.textSecondary,
                )
                Text(title, style = KhazenaTheme.typography.headingH1, color = KhazenaTheme.colors.textPrimary, modifier = Modifier.semantics { heading() })
            }
            if (!state.pushEnabled) KhazenaInfoBanner(stringResource(Res.string.notifications_push_off))
        },
        empty = { CaughtUp { onAction(NotificationsAction.OnExploreClick) } },
        loading = { NotificationsSkeleton() },
    ) { data ->
        data.weekly?.let { WeeklyCard(it, Modifier.revealOnAppear(0)) }
        FilterRow(state.filter, unread, Modifier.revealOnAppear(1)) { onAction(NotificationsAction.OnFilterClick(it)) }
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        // Keyed on the filter only, so marking a card read updates it in place instead of replaying the slide.
        AnimatedContent(
            targetState = state.filter,
            transitionSpec = { slideByIndex(initialState.ordinal, targetState.ordinal, rtl) },
            label = "notifications-filter",
        ) { filter ->
            val visible = data.visible(filter)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (visible.isEmpty()) {
                    Text(
                        stringResource(Res.string.notifications_none_here),
                        style = KhazenaTheme.typography.bodyM,
                        color = KhazenaTheme.colors.textSecondary,
                        modifier = Modifier.padding(vertical = 24.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                }
                var index = 0
                NotificationGroup.entries.forEach { group ->
                    val items = visible.filter { it.group == group }
                    if (items.isNotEmpty()) {
                        Text(
                            stringResource(group.label),
                            style = KhazenaTheme.typography.headingH3,
                            color = KhazenaTheme.colors.textPrimary,
                            modifier = Modifier.padding(top = if (group == visible.first().group) 4.dp else 14.dp).revealOnAppear(index++).semantics { heading() },
                        )
                        items.forEach { item ->
                            NotificationCard(item, Modifier.revealOnAppear(index++)) {
                                onAction(NotificationsAction.OnNotificationClick(item.id, item.target))
                            }
                        }
                    }
                }
            }
        }
    }
}

// Same frame as the feed (weekly card, chips, a group of cards) so it fades in without moving.
@Composable
private fun NotificationsSkeleton() {
    val colors = KhazenaTheme.colors
    KhazenaShimmer(stringResource(CoreRes.string.loading)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            KhazenaSkeleton(Modifier.fillMaxWidth().height(124.dp), KhazenaRadius.block)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(56, 82, 70, 66).forEach { KhazenaSkeleton(Modifier.size(width = it.dp, height = 36.dp), KhazenaRadius.pill) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KhazenaSkeleton(Modifier.padding(top = 4.dp).size(width = 80.dp, height = 22.dp))
                repeat(3) {
                    Row(
                        Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        KhazenaSkeleton(Modifier.size(44.dp), KhazenaRadius.sm)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            KhazenaSkeleton(Modifier.fillMaxWidth(0.7f).height(14.dp))
                            KhazenaSkeleton(Modifier.fillMaxWidth().height(11.dp))
                            KhazenaSkeleton(Modifier.fillMaxWidth(0.5f).height(11.dp))
                        }
                    }
                }
            }
        }
    }
}

private val NotificationGroup.label: StringResource
    get() = when (this) {
        NotificationGroup.Today -> Res.string.notifications_today
        NotificationGroup.ThisWeek -> Res.string.notifications_this_week
        NotificationGroup.Earlier -> Res.string.notifications_earlier
    }

private val NotificationFilter.label: StringResource
    get() = when (this) {
        NotificationFilter.All -> Res.string.notifications_filter_all
        NotificationFilter.Savings -> Res.string.notifications_filter_savings
        NotificationFilter.Visits -> Res.string.notifications_filter_visits
        NotificationFilter.Deals -> Res.string.notifications_filter_deals
        NotificationFilter.Membership -> Res.string.notifications_filter_membership
    }

@Composable
private fun WeeklyCard(weekly: WeeklySavings, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        modifier.fillMaxWidth().clip(KhazenaRadius.block).background(colors.blockSun).padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(Res.string.notifications_week_kicker).uppercase(), style = type.monoKicker, color = colors.textPrimary)
            Text(stringResource(Res.string.notifications_week_saved, formatIqd(weekly.savedIqd)), style = type.headingH2Tight, color = colors.textPrimary)
            Text(stringResource(Res.string.notifications_week_meta, weekly.visits, weekly.stores), style = type.labelXSMedium, color = colors.textPrimary)
        }
        Box(Modifier.size(52.dp).background(colors.blockInk, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.Wallet), null, Modifier.size(24.dp), tint = colors.blockSun)
        }
    }
}

@Composable
private fun FilterRow(selected: NotificationFilter, unread: Int, modifier: Modifier = Modifier, onSelect: (NotificationFilter) -> Unit) {
    val row = rememberLazyListState()
    // Centre the picked chip, so tapping one near either edge brings its neighbours into view.
    LaunchedEffect(selected) { row.animateScrollToCenter(selected.ordinal) }
    // Bleeds to the screen edges so the chips scroll under the margin.
    LazyRow(
        modifier.fillMaxWidth().bleedHorizontally(KhazenaSpacing.screenMargin).selectableGroup(),
        state = row,
        contentPadding = PaddingValues(horizontal = KhazenaSpacing.screenMargin),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(NotificationFilter.entries) { filter ->
            // Figma 09a: "All" carries the unread count.
            KhazenaChip(
                stringResource(filter.label),
                selected = filter == selected,
                onClick = { onSelect(filter) },
                count = unread.takeIf { filter == NotificationFilter.All && it > 0 },
            )
        }
    }
}

@Composable
private fun NotificationCard(item: AppNotification, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val unreadLabel = stringResource(Res.string.notifications_unread)
    val dot by animateFloatAsState(if (item.unread) 1f else 0f, label = "unread-dot")
    Row(
        modifier
            .fillMaxWidth()
            .clip(KhazenaRadius.card)
            .background(colors.surfaceCard)
                        .clickable(role = Role.Button, onClick = onClick)
            .semantics { if (item.unread) contentDescription = unreadLabel }
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KindTile(item.kind)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Text(
                    item.title.localized(),
                    style = type.labelMSemiBold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(item.timeLabel.localized().uppercase(), style = type.monoTagS, color = colors.textSecondary, maxLines = 1, modifier = Modifier.padding(top = 2.dp))
                if (dot > 0f) {
                    Box(
                        Modifier.padding(top = 5.dp).size(8.dp).graphicsLayer { scaleX = dot; scaleY = dot; alpha = dot }
                            .background(colors.actionPrimary, CircleShape),
                    )
                }
            }
            Text(item.body.localized(), style = type.bodyS, color = colors.textSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
            when (val target = item.target) {
                is NotificationTarget.RateVisit -> KhazenaButton(
                    stringResource(Res.string.notifications_action_rate),
                    onClick,
                    Modifier.padding(top = 8.dp),
                    size = ButtonSize.M,
                )
                is NotificationTarget.VisitReceipt -> KhazenaTag(
                    stringResource(Res.string.notifications_action_receipt),
                    Modifier.padding(top = 8.dp),
                    type = TagType.Verified,
                )
                is NotificationTarget.Store -> item.dealPercent?.takeIf { item.kind == NotificationKind.Deal }?.let { percent ->
                    KhazenaTag(stringResource(Res.string.notifications_action_deal, percent), Modifier.padding(top = 8.dp), type = TagType.Discount)
                }
                else -> Unit
            }
        }
    }
}

// Figma 09a: each kind's tile colour and glyph.
@Composable
private fun KindTile(kind: NotificationKind) {
    val colors = KhazenaTheme.colors
    val (container, tint) = when (kind) {
        NotificationKind.Saving, NotificationKind.Review -> colors.blockSun to colors.textPrimary
        NotificationKind.Visit, NotificationKind.Receipt -> colors.blockViolet to colors.textOnViolet
        NotificationKind.Deal -> colors.blockEmber to colors.textPrimary
        NotificationKind.Membership -> colors.blockInk to colors.textOnDark
        NotificationKind.Tip -> colors.surfaceTile to colors.textPrimary
    }
    Box(Modifier.size(44.dp).clip(KhazenaRadius.sm).background(container), contentAlignment = Alignment.Center) {
        if (kind == NotificationKind.Membership) {
            Image(painterResource(KhazenaLogo.MarkOnInk), null, Modifier.size(width = 16.dp, height = 18.dp))
        } else {
            val icon = when (kind) {
                NotificationKind.Saving, NotificationKind.Visit -> KhazenaIcons.Check
                NotificationKind.Deal -> KhazenaIcons.HeartFill
                NotificationKind.Review -> KhazenaIcons.StarFill
                NotificationKind.Tip -> KhazenaIcons.QrCode
                else -> KhazenaIcons.Wallet
            }
            Icon(painterResource(icon), null, Modifier.size(20.dp), tint = tint)
        }
    }
}

// Figma 09b: two tilted colour blocks behind a blank notification card, with a bell badge.
@Composable
private fun CaughtUp(onExplore: () -> Unit) {
    val colors = KhazenaTheme.colors
    Column(Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(width = 240.dp, height = 214.dp).revealOnAppear(0)) {
            Block(colors.blockViolet, x = 30, y = 36, angle = -8f)
            Block(colors.blockEmber, x = 100, y = 24, angle = 7f)
            Column(
                Modifier.offset(56.dp, 22.dp).size(width = 128.dp, height = 168.dp).clip(KhazenaRadius.tile).background(colors.surfaceCard).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.size(32.dp).clip(KhazenaRadius.xs).background(colors.blockSun))
                listOf(0.9f, 0.7f, 0.8f, 0.5f).forEach { width ->
                    Box(Modifier.fillMaxWidth(width).height(8.dp).clip(KhazenaRadius.pill).background(colors.surfaceTile))
                }
            }
            Box(
                Modifier.offset(160.dp, 4.dp).size(64.dp).background(colors.blockInk, CircleShape).border(4.dp, colors.surfaceBackground, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.Bell), null, Modifier.size(28.dp), tint = colors.blockSun)
            }
        }
        Text(
            stringResource(Res.string.notifications_caught_up_title),
            style = KhazenaTheme.typography.headingH2Tight,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 34.dp).revealOnAppear(1),
        )
        Text(
            stringResource(Res.string.notifications_caught_up_body),
            style = KhazenaTheme.typography.bodyM,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp, start = 10.dp, end = 10.dp).revealOnAppear(2),
        )
        KhazenaButton(
            stringResource(Res.string.notifications_explore),
            onExplore,
            Modifier.padding(top = 28.dp).revealOnAppear(3),
            variant = ButtonVariant.Primary,
        )
    }
}

@Composable
private fun Block(color: Color, x: Int, y: Int, angle: Float) {
    Box(Modifier.offset(x.dp, y.dp).size(width = 110.dp, height = 150.dp).rotate(angle).clip(KhazenaRadius.tile).background(color))
}
