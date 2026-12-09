package com.khazena.khazena.feature.business.scan.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.animateScrollToCenter
import com.khazena.khazena.core.designsystem.bleedHorizontally
import com.khazena.khazena.core.designsystem.clearFocusOnTap
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaFilterChip
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSearchField
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.slideByIndex
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.services.domain.Service
import khazena.core.presentation.generated.resources.back
import khazena.feature.business.scan.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

@Composable
fun BillRoot(
    onBack: () -> Unit,
    onOpenReceipt: (String) -> Unit,
    onAddService: () -> Unit,
    viewModel: BillViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is BillEvent.OpenReceipt -> onOpenReceipt(event.receiptId)
            is BillEvent.ShowMessage -> toast.show(event.message)
            BillEvent.Close -> onBack()
        }
    }
    BillScreen(state, toast) { action ->
        when (action) {
            BillAction.OnBackClick -> onBack()
            BillAction.OnNoMenuClick -> onAddService()
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun BillScreen(state: BillState, toastState: MessageToastState, onAction: (BillAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val scroll = rememberScrollState()
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground).clearFocusOnTap()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            KhazenaTopBar(
                title = stringResource(Res.string.bill_title),
                backLabel = stringResource(CoreRes.string.back),
                onBack = { onAction(BillAction.OnBackClick) },
                scrolled = scroll.value > 0,
                backStyle = IconButtonStyle.White,
            )
            Column(Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 16.dp, bottom = 24.dp)) {
                state.member?.let { VerifiedMemberCard(it, Modifier.revealOnAppear(0)) }
                // Adding the first service from B02c's note turns the keypad into the picker.
                AnimatedContent(
                    targetState = state.usesMenu,
                    transitionSpec = { fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) using SizeTransform(clip = false) },
                    label = "bill-mode",
                ) { usesMenu ->
                    if (usesMenu) PickItems(state, onAction) else TypeTotal(state, onAction)
                }
            }
            BillFooter(state, onAction)
        }
        MessageToastHost(toastState, Modifier.align(Alignment.BottomCenter).padding(bottom = 170.dp))
    }
}

// B02c
@Composable
private fun TypeTotal(state: BillState, onAction: (BillAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .revealOnAppear(1)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surfaceCard)
                .border(2.dp, colors.borderSelected, RoundedCornerShape(24.dp))
                .padding(18.dp),
        ) {
            Text(stringResource(Res.string.bill_total_label).uppercase(), style = type.monoKicker, color = colors.textSecondary)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val empty = state.typed.isEmpty()
                Text(
                    if (empty) "0" else formatGrouped(state.subtotal),
                    style = type.displayL.copy(fontSize = 46.sp, lineHeight = 48.sp),
                    color = if (empty) colors.textPlaceholder.copy(alpha = 0.4f) else colors.textPrimary,
                    maxLines = 1,
                    modifier = Modifier.animateContentSize(tween(KhazenaMotion.SHORT)),
                )
                AmountCaret()
                Text("IQD", style = type.monoTag, color = colors.textSecondary, modifier = Modifier.align(Alignment.Bottom).padding(start = 8.dp, bottom = 6.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(stringResource(Res.string.bill_total_hint), style = type.bodyS.copy(fontSize = 13.sp), color = colors.textSecondary)
        }
        Spacer(Modifier.height(12.dp))
        NoMenuNote(Modifier.revealOnAppear(2)) { onAction(BillAction.OnNoMenuClick) }
        Spacer(Modifier.height(16.dp))
        Keypad(Modifier.revealOnAppear(3), onAction)
    }
}

@Composable
private fun AmountCaret() {
    val blink by rememberInfiniteTransition(label = "amount-caret").animateFloat(
        1f, 1f,
        infiniteRepeatable(keyframes { durationMillis = 1000; 1f at 0; 1f at 499; 0f at 500; 0f at 999 }),
        label = "amount-caret-blink",
    )
    Box(Modifier.padding(start = 6.dp).size(width = 2.dp, height = 40.dp).alpha(blink).background(KhazenaTheme.colors.blockEmber))
}

@Composable
private fun NoMenuNote(modifier: Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.statusPendingTint)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(colors.blockSun), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.ListBullets), null, Modifier.size(16.dp), tint = colors.textPrimary)
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.bill_no_menu_title), style = type.labelMSemiBold.copy(fontSize = 14.sp), color = colors.textPrimary)
            Text(stringResource(Res.string.bill_no_menu_body), style = type.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary)
        }
        Icon(painterResource(KhazenaIcons.CaretRightLine), null, Modifier.size(16.dp), tint = colors.textPrimary)
    }
}

private val KeyRows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("000", "0", null))

@Composable
private fun Keypad(modifier: Modifier, onAction: (BillAction) -> Unit) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        KeyRows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    if (key != null) {
                        Key(Modifier.weight(1f), KhazenaTheme.colors.surfaceCard, { onAction(BillAction.OnKey(key)) }) {
                            Text(key, style = KhazenaTheme.typography.headingH3.copy(fontSize = 24.sp), color = KhazenaTheme.colors.textPrimary)
                        }
                    } else {
                        val delete = stringResource(Res.string.bill_delete)
                        Key(Modifier.weight(1f).semantics { contentDescription = delete }, KhazenaTheme.colors.surfaceTile, { onAction(BillAction.OnDeleteKey) }) {
                            Icon(painterResource(KhazenaIcons.BackspaceBold), null, Modifier.size(22.dp), tint = KhazenaTheme.colors.textPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Key(modifier: Modifier, background: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .pressScale(interaction, 0.94f)
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .clickable(interaction, null, role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) { content() }
}

// B02d
@Composable
private fun PickItems(state: BillState, onAction: (BillAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val menu = state.menu ?: return
    val filters = state.filters
    val filter = state.filter.takeIf { it in filters } ?: BillFilter.All
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth().revealOnAppear(1), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.bill_pick_title), style = type.headingH3, color = colors.textPrimary, modifier = Modifier.weight(1f).semantics { heading() })
            AnimatedContent(state.pickedCount, transitionSpec = { countRoll(targetState > initialState) }, label = "picked") { count ->
                Text(pluralStringResource(Res.plurals.bill_picked, count, count).uppercase(), style = type.monoTagS, color = colors.textSecondary)
            }
        }
        Spacer(Modifier.height(14.dp))
        KhazenaSearchField(
            value = state.query,
            onValueChange = { onAction(BillAction.OnQueryChange(it)) },
            placeholder = stringResource(Res.string.bill_search),
            clearContentDescription = stringResource(Res.string.bill_search_clear),
            modifier = Modifier.revealOnAppear(2),
        )
        Spacer(Modifier.height(12.dp))
        val chips = rememberLazyListState()
        // Centre the picked chip, so tapping one near either edge brings its neighbours into view.
        LaunchedEffect(filter, filters) { chips.animateScrollToCenter(filters.indexOf(filter).coerceAtLeast(0)) }
        LazyRow(
            Modifier.bleedHorizontally(KhazenaSpacing.screenMargin).revealOnAppear(3).selectableGroup(),
            state = chips,
            contentPadding = PaddingValues(horizontal = KhazenaSpacing.screenMargin),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filters, key = { it.toString() }) { chip ->
                val onClick = { onAction(BillAction.OnFilterSelect(chip)) }
                when (chip) {
                    BillFilter.All -> KhazenaFilterChip(stringResource(Res.string.bill_filter_all), filter == chip, onClick, count = state.services.size)
                    BillFilter.Popular -> KhazenaFilterChip(stringResource(Res.string.bill_filter_popular), filter == chip, onClick, fire = true)
                    is BillFilter.Category -> KhazenaFilterChip(
                        menu.categories.first { it.id == chip.id }.name.localized(),
                        filter == chip,
                        onClick,
                        count = state.services.count { it.categoryId == chip.id },
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        AnimatedContent(
            targetState = filter,
            transitionSpec = { slideByIndex(filters.indexOf(initialState), filters.indexOf(targetState), rtl) },
            label = "bill-filter",
        ) { shown ->
            val items = state.shown(shown)
            Column(Modifier.fillMaxWidth().animateContentSize(tween(KhazenaMotion.MEDIUM)), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (items.isEmpty()) {
                    Text(
                        stringResource(Res.string.bill_no_match, state.query.trim()),
                        style = type.bodyM,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
                items.forEachIndexed { index, service ->
                    androidx.compose.runtime.key(service.id) {
                        PickRow(service, state.picks[service.id] ?: 0, Modifier.revealOnAppear(index + 4), onAction)
                    }
                }
            }
        }
    }
}

@Composable
private fun PickRow(service: Service, quantity: Int, modifier: Modifier, onAction: (BillAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val border by animateColorAsState(if (quantity > 0) colors.borderSelected else Color.Transparent, tween(KhazenaMotion.SHORT), label = "pick-border")
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceCard)
            .border(2.dp, border, shape)
            .clickable(enabled = quantity == 0, role = Role.Button) { onAction(BillAction.OnAdd(service.id)) }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PickThumb(service)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(service.name.localized(), style = type.labelMSemiBold.copy(fontSize = 15.sp), color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(formatIqd(service.priceIqd).uppercase(), style = type.monoTagS.copy(fontSize = 11.sp), color = colors.textSecondary, maxLines = 1)
        }
        AnimatedContent(
            targetState = quantity > 0,
            transitionSpec = {
                (fadeIn(tween(KhazenaMotion.SHORT)) + scaleIn(tween(KhazenaMotion.MEDIUM), initialScale = 0.85f)) togetherWith
                    (fadeOut(tween(KhazenaMotion.SHORT)) + scaleOut(tween(KhazenaMotion.SHORT), targetScale = 0.85f)) using SizeTransform(clip = false)
            },
            contentAlignment = Alignment.CenterEnd,
            label = "pick-control",
        ) { picked ->
            if (picked) Stepper(service, quantity, onAction) else AddButton { onAction(BillAction.OnAdd(service.id)) }
        }
    }
}

@Composable
private fun PickThumb(service: Service) {
    val colors = KhazenaTheme.colors
    val photo = service.photoKeys.firstOrNull()?.let(::demoPhoto)
    Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(colors.surfaceTile), contentAlignment = Alignment.Center) {
        if (photo != null) {
            Image(painterResource(photo), null, Modifier.size(52.dp), contentScale = ContentScale.Crop)
        } else {
            Icon(painterResource(KhazenaIcons.Camera), null, Modifier.size(18.dp), tint = colors.textSecondary)
        }
    }
}

@Composable
private fun AddButton(onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .pressScale(interaction)
            .height(34.dp)
            .clip(KhazenaRadius.pill)
            .background(colors.surfaceTile)
            .clickable(interaction, null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(painterResource(KhazenaIcons.PlusLine), null, Modifier.size(14.dp), tint = colors.textPrimary)
        Text(stringResource(Res.string.bill_add), style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
    }
}

@Composable
private fun Stepper(service: Service, quantity: Int, onAction: (BillAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val haptics = LocalHapticFeedback.current
    val name = service.name.localized()
    Row(
        Modifier.height(36.dp).clip(KhazenaRadius.pill).background(colors.blockInk).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepButton(KhazenaIcons.MinusBold, stringResource(Res.string.bill_less, name), Color.White.copy(alpha = 0.14f), colors.textOnDark) {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onAction(BillAction.OnRemove(service.id))
        }
        AnimatedContent(quantity, transitionSpec = { countRoll(targetState > initialState) }, label = "quantity") { shown ->
            Text(
                shown.toString(),
                style = KhazenaTheme.typography.labelMSemiBold.copy(fontSize = 15.sp),
                color = colors.textOnDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 26.dp),
            )
        }
        StepButton(KhazenaIcons.PlusBold, stringResource(Res.string.bill_more, name), colors.blockSun, colors.textPrimary) {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onAction(BillAction.OnAdd(service.id))
        }
    }
}

@Composable
private fun StepButton(icon: org.jetbrains.compose.resources.DrawableResource, label: String, background: Color, tint: Color, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier.pressScale(interaction, 0.88f).size(28.dp).clip(CircleShape).background(background).clickable(interaction, null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), label, Modifier.size(13.dp), tint = tint)
    }
}

private fun AnimatedContentTransitionScope<*>.countRoll(up: Boolean): ContentTransform = (slideInVertically(tween(KhazenaMotion.SHORT + 70)) { if (up) it else -it } + fadeIn(tween(KhazenaMotion.SHORT))) togetherWith
        (slideOutVertically(tween(KhazenaMotion.SHORT + 70)) { if (up) -it else it } + fadeOut(tween(KhazenaMotion.SHORT))) using SizeTransform(clip = false)

@Composable
private fun BillFooter(state: BillState, onAction: (BillAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val member = state.member ?: return
    HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
    Column(Modifier.fillMaxWidth().padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 16.dp, bottom = 12.dp).navigationBarsPadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(Res.string.bill_member_pays), style = type.bodyM.copy(fontSize = 15.sp), color = colors.textSecondary)
                Text(
                    if (state.usesMenu) {
                        stringResource(Res.string.bill_summary, formatGrouped(state.subtotal), formatIqd(state.discount))
                    } else {
                        stringResource(Res.string.bill_you_give, formatIqd(state.discount), member.discountPercent)
                    }.uppercase(),
                    style = type.monoTagS.copy(fontSize = 10.sp),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AnimatedContent(state.total, transitionSpec = { countRoll(targetState > initialState) }, label = "member-pays") { total ->
                Text(formatIqd(total), style = type.headingH3.copy(fontSize = 24.sp), color = colors.textPrimary, maxLines = 1)
            }
        }
        Spacer(Modifier.height(14.dp))
        KhazenaButton(stringResource(Res.string.bill_create), { onAction(BillAction.OnCreateClick) }, Modifier.fillMaxWidth(), enabled = state.canCreate)
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Keypad", widthDp = 390, heightDp = 872)
@Composable
private fun BillKeypadPreview() = KhazenaTheme {
    BillScreen(BillState(typed = "30000"), rememberMessageToastState()) {}
}
