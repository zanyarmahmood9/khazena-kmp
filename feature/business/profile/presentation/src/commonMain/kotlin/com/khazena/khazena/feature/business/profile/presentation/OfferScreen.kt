package com.khazena.khazena.feature.business.profile.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.feature.business.profile.domain.minimumBillFor
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDefaults
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.animateScrollToCenter
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaCheckbox
import com.khazena.khazena.core.designsystem.component.KhazenaFilterChip
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaKeypad
import com.khazena.khazena.core.designsystem.component.KhazenaRadio
import com.khazena.khazena.core.designsystem.component.KhazenaSearchField
import com.khazena.khazena.core.designsystem.component.KhazenaSegmentedControl
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsCard
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDivider
import com.khazena.khazena.core.designsystem.component.KhazenaSheetHeader
import com.khazena.khazena.core.designsystem.component.KhazenaTag
import com.khazena.khazena.core.designsystem.component.TagType
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.profile.domain.OfferKind
import com.khazena.khazena.feature.business.profile.domain.PERCENT_MAX
import com.khazena.khazena.feature.business.profile.domain.PERCENT_MIN
import com.khazena.khazena.feature.business.profile.domain.StoreOffer
import com.khazena.khazena.feature.business.profile.domain.discountOn
import com.khazena.khazena.feature.business.services.domain.Service
import khazena.feature.business.profile.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.close
import khazena.core.presentation.generated.resources.coming_soon

@Composable
fun OfferRoot(onBack: () -> Unit, viewModel: OfferViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { toast.show(it) }
    OfferScreen(state, toast) { action ->
        when (action) {
            OfferAction.OnBack -> onBack()
            // shortcut: minimum bill, days and times editors have no Figma frames yet.
            OfferAction.OnRuleClick -> toast.show(UiText.Resource(CoreRes.string.coming_soon))
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

// B05e, B05e·2, B05e·3
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfferScreen(state: OfferState, toastState: MessageToastState, onAction: (OfferAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val fixed = state.kind == OfferKind.Fixed
    StoreSubScreen(
        title = stringResource(Res.string.row_member_offer),
        onBack = { onAction(OfferAction.OnBack) },
        toastState = toastState,
        footer = {
            val label = if (state.selectedOnly && state.serviceIds.isNotEmpty()) {
                pluralStringResource(Res.plurals.offer_submit_services, state.serviceIds.size, state.serviceIds.size)
            } else {
                stringResource(Res.string.offer_submit)
            }
            KhazenaButton(label, { onAction(OfferAction.OnSubmitClick) }, Modifier.fillMaxWidth(), enabled = state.canSubmit)
        },
    ) {
        val profile = state.profile ?: return@StoreSubScreen
        OfferPreview(state.offer, profile.details.name, state.isLive, Modifier.revealOnAppear(0))
        SectionTitle(stringResource(Res.string.offer_discount), Modifier.padding(top = 6.dp).revealOnAppear(1))
        KhazenaSegmentedControl(
            options = listOf(stringResource(Res.string.offer_percentage), stringResource(Res.string.offer_fixed)),
            selectedIndex = if (fixed) 1 else 0,
            onSelect = { onAction(OfferAction.OnKindChange(if (it == 0) OfferKind.Percent else OfferKind.Fixed)) },
            modifier = Modifier.revealOnAppear(1),
        )
        AnimatedContent(state.kind, transitionSpec = { fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) using SizeTransform(clip = false) }, label = "presets") { kind ->
            val presets = if (kind == OfferKind.Percent) PercentPresets else FixedPresets
            val value = if (kind == OfferKind.Percent) state.percent else state.fixedIqd
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset ->
                    PresetChip(selected = preset == value, onClick = { onAction(OfferAction.OnPresetClick(preset)) }) {
                        if (kind == OfferKind.Percent) {
                            Text(stringResource(Res.string.offer_percent, preset), style = ChipText, color = it)
                        } else {
                            Text(formatGrouped(preset.toLong()), style = ChipText, color = it)
                            Text(stringResource(Res.string.iqd), style = KhazenaTheme.typography.monoTagS, color = it, modifier = Modifier.padding(start = 6.dp, top = 3.dp))
                        }
                    }
                }
                val custom = value !in presets
                PresetChip(selected = custom, tile = true, onClick = { onAction(OfferAction.OnCustomClick) }) {
                    Text(
                        if (custom) (if (kind == OfferKind.Percent) stringResource(Res.string.offer_percent, value) else stringResource(Res.string.offer_iqd, formatGrouped(value.toLong())))
                        else stringResource(Res.string.offer_custom),
                        style = ChipText,
                        color = it,
                    )
                }
            }
        }
        SectionTitle(stringResource(Res.string.offer_applies), Modifier.padding(top = 6.dp).revealOnAppear(2))
        AppliesOption(
            stringResource(Res.string.offer_every_item),
            stringResource(Res.string.offer_every_item_body),
            selected = !state.selectedOnly,
            modifier = Modifier.revealOnAppear(2),
        ) { onAction(OfferAction.OnAppliesToChange(false)) }
        AppliesOption(
            stringResource(Res.string.offer_selected),
            if (state.selectedOnly) stringResource(Res.string.offer_selected_count, state.serviceIds.size, state.services.size) else stringResource(Res.string.offer_selected_body),
            selected = state.selectedOnly,
            modifier = Modifier.revealOnAppear(3),
        ) { onAction(OfferAction.OnAppliesToChange(true)) }
        AnimatedVisibility(
            state.selectedOnly,
            enter = fadeIn(tween(KhazenaMotion.MEDIUM)) + expandVertically(tween(KhazenaMotion.MEDIUM)),
            exit = fadeOut(tween(KhazenaMotion.SHORT)) + shrinkVertically(tween(KhazenaMotion.MEDIUM)),
        ) { MenuPicker(state, onAction) }
        SectionTitle(stringResource(Res.string.offer_rules), Modifier.padding(top = 6.dp).revealOnAppear(4))
        KhazenaSettingsCard(Modifier.revealOnAppear(4)) {
            RuleRow(
                stringResource(Res.string.rule_min_bill),
                state.offer.minimumBillIqd?.let { stringResource(Res.string.offer_iqd, formatGrouped(it)) } ?: stringResource(Res.string.rule_none),
            ) { onAction(OfferAction.OnRuleClick) }
            KhazenaSettingsDivider()
            RuleRow(stringResource(Res.string.rule_days), stringResource(Res.string.rule_every_day)) { onAction(OfferAction.OnRuleClick) }
            KhazenaSettingsDivider()
            RuleRow(stringResource(Res.string.rule_times), stringResource(Res.string.rule_all_hours)) { onAction(OfferAction.OnRuleClick) }
        }
        InfoNote(stringResource(if (fixed) Res.string.offer_note_fixed else Res.string.offer_note), Modifier.revealOnAppear(5), icon = KhazenaIcons.ClockLine)
    }
    state.customSheet?.let { CustomSheet(it, state, onAction) }
}

private val ChipText @Composable get() = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp)

@Composable
private fun PresetChip(selected: Boolean, onClick: () -> Unit, tile: Boolean = false, content: @Composable (Color) -> Unit) {
    val colors = KhazenaTheme.colors
    val background by animateColorAsState(if (selected) colors.actionSelected else if (tile) colors.surfaceTile else colors.surfaceCard, tween(KhazenaMotion.MEDIUM), label = "chip")
    val text by animateColorAsState(if (selected) colors.blockSun else colors.textPrimary, tween(KhazenaMotion.MEDIUM), label = "chip-text")
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .pressScale(interaction)
            .height(38.dp)
            .clip(KhazenaRadius.pill)
            .background(background)
            .selectable(selected, interaction, null, role = Role.RadioButton, onClick = rememberHapticClick(haptic = !selected, onClick = onClick))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content(text) }
}

/** The sun "What members see" card; the big figure rolls to each new amount (B05e). */
@Composable
private fun OfferPreview(offer: StoreOffer, storeName: String, live: Boolean, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Box(modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(24.dp)).background(colors.blockSun)) {
        Box(Modifier.align(Alignment.TopEnd).offset(x = 40.dp, y = (-18).dp).size(120.dp).background(colors.blockEmber, CircleShape))
        Box(Modifier.align(Alignment.BottomEnd).offset(x = (-16).dp, y = (-18).dp).size(56.dp).rotate(-12f).clip(RoundedCornerShape(14.dp)).background(colors.blockViolet))
        Column(Modifier.padding(20.dp)) {
            Text(stringResource(Res.string.offer_preview_kicker).uppercase(), style = type.monoKicker, color = colors.textPrimary)
            Row(verticalAlignment = Alignment.Bottom) {
                AnimatedContent(offer.kind to offer.value, transitionSpec = { countRoll(targetState.second > initialState.second) }, label = "offer-figure") { (kind, value) ->
                    Text(
                        if (kind == OfferKind.Percent) stringResource(Res.string.offer_minus_percent, value) else "−${formatGrouped(value.toLong())}",
                        style = type.displayXL.copy(fontSize = 56.sp, lineHeight = 64.sp, letterSpacing = (-0.04).em),
                        color = colors.textPrimary,
                        maxLines = 1,
                    )
                }
                if (offer.kind == OfferKind.Fixed) {
                    Text(stringResource(Res.string.iqd), style = type.headingH3, color = colors.textPrimary, modifier = Modifier.padding(start = 8.dp, bottom = 12.dp))
                }
            }
            val ids = offer.serviceIds
            Text(
                when {
                    ids != null -> pluralStringResource(Res.plurals.offer_preview_services, ids.size, ids.size, storeName)
                    offer.kind == OfferKind.Fixed -> stringResource(Res.string.offer_preview_bill, storeName)
                    else -> stringResource(Res.string.offer_preview_everything, storeName)
                },
                style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AnimatedVisibility(live, Modifier.align(Alignment.TopEnd).padding(18.dp), enter = fadeIn(tween(KhazenaMotion.MEDIUM)), exit = fadeOut(tween(KhazenaMotion.SHORT))) {
            KhazenaTag(stringResource(Res.string.live), type = TagType.Live)
        }
    }
}

internal fun AnimatedContentTransitionScope<*>.countRoll(up: Boolean): ContentTransform =
    (slideInVertically(tween(KhazenaMotion.MEDIUM)) { if (up) it else -it } + fadeIn(tween(KhazenaMotion.MEDIUM))) togetherWith
        (slideOutVertically(tween(KhazenaMotion.MEDIUM)) { if (up) -it else it } + fadeOut(tween(KhazenaMotion.SHORT))) using SizeTransform(clip = false)

@Composable
private fun AppliesOption(title: String, body: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val border by animateColorAsState(if (selected) colors.borderSelected else colors.surfaceCard, tween(KhazenaMotion.MEDIUM), label = "applies-border")
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceCard)
            .border(1.5.dp, border, RoundedCornerShape(18.dp))
            .selectable(selected, role = Role.RadioButton, onClick = rememberHapticClick(haptic = !selected, onClick = onClick))
            .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
            Text(body, style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp), color = colors.textSecondary)
        }
        KhazenaRadio(selected, onClick)
    }
}

// B05e·3
@Composable
private fun MenuPicker(state: OfferState, onAction: (OfferAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val menu = state.menu ?: return
    Column(Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(Res.string.picker_title), style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
                Text(
                    stringResource(Res.string.picker_summary, state.serviceIds.size, state.offer.amountLabel()),
                    style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp),
                    color = colors.textSecondary,
                )
            }
            val all = state.services.isNotEmpty() && state.serviceIds.containsAll(state.services.map { it.id })
            Text(
                stringResource(if (all) Res.string.picker_clear else Res.string.picker_select_all),
                style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                modifier = Modifier.clip(KhazenaRadius.pill).background(colors.surfaceTile).clickable(role = Role.Button) { onAction(OfferAction.OnSelectAllClick) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            )
        }
        KhazenaSearchField(
            value = state.query,
            onValueChange = { onAction(OfferAction.OnQueryChange(it)) },
            placeholder = stringResource(Res.string.picker_search),
            clearContentDescription = stringResource(Res.string.clear_search),
            height = 42.dp,
        )
        val filters = listOf<String?>(null) + menu.categories.map { it.id }
        val chips = rememberLazyListState()
        val selectedIndex = filters.indexOf(state.categoryId).coerceAtLeast(0)
        LaunchedEffect(selectedIndex, filters.size) { chips.animateScrollToCenter(selectedIndex) }
        LazyRow(state = chips, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(filters) { _, id ->
                val category = menu.categories.firstOrNull { it.id == id }
                val count = if (id == null) state.serviceIds.size else state.services.count { it.categoryId == id && it.id in state.serviceIds }
                KhazenaFilterChip(
                    label = category?.name?.localized() ?: stringResource(Res.string.picker_all),
                    selected = id == state.categoryId,
                    onClick = { onAction(OfferAction.OnCategoryFilter(id)) },
                    count = count.takeIf { it > 0 },
                )
            }
        }
        Column {
            state.pickerRows.forEachIndexed { index, service ->
                if (index > 0) HorizontalDivider(thickness = 1.dp, color = colors.borderDefault, modifier = Modifier.padding(vertical = 2.dp))
                PickerRow(
                    service,
                    category = menu.categories.firstOrNull { it.id == service.categoryId }?.name?.localized().orEmpty(),
                    checked = service.id in state.serviceIds,
                    priceAfter = if (state.kind == OfferKind.Percent) service.priceIqd * (100 - state.percent) / 100 else null,
                ) { onAction(OfferAction.OnServiceToggle(service.id)) }
            }
        }
        if (state.hiddenCount > 0) {
            Row(
                Modifier.fillMaxWidth().clip(KhazenaRadius.sm).clickable(role = Role.Button) { onAction(OfferAction.OnShowAllClick) }.padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(Res.string.picker_show_all, state.services.size), style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                Icon(painterResource(KhazenaIcons.CaretDownBold), null, Modifier.size(12.dp), tint = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun PickerRow(service: Service, category: String, checked: Boolean, priceAfter: Long?, onToggle: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.fillMaxWidth().clip(KhazenaRadius.sm).clickable(role = Role.Checkbox, onClick = rememberHapticClick(onClick = onToggle)).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val photo = service.photoKeys.firstOrNull()?.let(::demoPhoto)
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colors.surfaceTile), contentAlignment = Alignment.Center) {
            if (photo != null) {
                Image(painterResource(photo), null, Modifier.size(44.dp), contentScale = ContentScale.Crop)
            } else {
                Icon(painterResource(KhazenaIcons.Camera), null, Modifier.size(16.dp), tint = colors.textSecondary)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(service.name.localized(), style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 17.sp), color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                stringResource(Res.string.picker_row_meta, category, formatGrouped(service.priceIqd)),
                style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
        AnimatedVisibility(checked && priceAfter != null, enter = fadeIn(tween(KhazenaMotion.MEDIUM)), exit = fadeOut(tween(KhazenaMotion.SHORT))) {
            Text(
                formatGrouped(priceAfter ?: 0),
                style = KhazenaTheme.typography.monoTagS,
                color = colors.textPrimary,
                modifier = Modifier.clip(KhazenaRadius.pill).background(KhazenaSun).padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        KhazenaCheckbox(checked, { onToggle() })
    }
}

private val KhazenaSun = KhazenaSettingsDefaults.SunTile

@Composable
private fun RuleRow(title: String, value: String, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.fillMaxWidth().height(50.dp).clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary, modifier = Modifier.weight(1f))
        AnimatedContent(value, transitionSpec = { fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) }, label = "rule") {
            Text(it, style = KhazenaTheme.typography.labelSMedium, color = colors.textSecondary)
        }
        Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.padding(start = 8.dp).size(12.dp), tint = colors.textPrimary)
    }
}

// B05e·4 and B05e·5
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomSheet(kind: OfferKind, state: OfferState, onAction: (OfferAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val percent = kind == OfferKind.Percent
    val value = state.typedValue
    KhazenaBottomSheet(onDismiss = { onAction(OfferAction.OnSheetDismiss) }) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            KhazenaSheetHeader(
                kicker = stringResource(if (percent) Res.string.custom_percent_kicker else Res.string.custom_amount_kicker),
                title = stringResource(if (percent) Res.string.custom_percent_title else Res.string.custom_amount_title),
                closeLabel = stringResource(CoreRes.string.close),
                onClose = { this@KhazenaBottomSheet.hide { onAction(OfferAction.OnSheetDismiss) } },
            )
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.surfaceCard).border(1.5.dp, colors.borderSelected, RoundedCornerShape(20.dp)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StepButton(up = false, onAction)
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (percent) state.typed.ifEmpty { "0" } else formatGrouped(value.toLong()),
                            style = type.displayXL.copy(fontSize = if (percent) 52.sp else 40.sp, lineHeight = 56.sp, letterSpacing = (-0.04).em),
                            color = colors.textPrimary,
                            maxLines = 1,
                        )
                        BlinkingCaret(Modifier.padding(horizontal = 6.dp).height(if (percent) 44.dp else 34.dp))
                        Text(if (percent) "%" else stringResource(Res.string.iqd), style = if (percent) type.displayXL.copy(fontSize = 40.sp) else type.headingH3, color = colors.textPrimary)
                    }
                    StepButton(up = true, onAction)
                }
                if (percent) {
                    Slider(
                        value = value.coerceIn(PERCENT_MIN, PERCENT_MAX).toFloat(),
                        onValueChange = { onAction(OfferAction.OnSlide(it.toInt())) },
                        valueRange = PERCENT_MIN.toFloat()..PERCENT_MAX.toFloat(),
                        thumb = { Box(Modifier.size(24.dp).background(colors.surfaceCard, CircleShape).border(2.5.dp, colors.borderSelected, CircleShape)) },
                        track = {
                            SliderDefaults.Track(
                                sliderState = it,
                                colors = SliderDefaults.colors(activeTrackColor = colors.blockEmber, inactiveTrackColor = colors.surfaceTile),
                                thumbTrackGapSize = 0.dp,
                                drawStopIndicator = null,
                            )
                        },
                    )
                    Row {
                        Text(stringResource(Res.string.offer_percent, PERCENT_MIN), style = type.monoTagS, color = colors.textSecondary)
                        Text(
                            stringResource(Res.string.custom_percent_range, PERCENT_MIN, PERCENT_MAX).uppercase(),
                            style = type.monoTagS,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                        Text(stringResource(Res.string.offer_percent, PERCENT_MAX), style = type.monoTagS, color = colors.textSecondary)
                    }
                } else {
                    Text(stringResource(Res.string.custom_amount_range), style = type.monoTagS, color = colors.textSecondary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            }
            val example = StoreOffer(kind, value, minimumBillIqd = if (percent) null else minimumBillFor(value))
            val off = if (state.canSetCustom) example.discountOn(EXAMPLE_BILL_IQD) else 0L
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(KhazenaSun).padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(colors.blockSun), contentAlignment = Alignment.Center) {
                    Icon(painterResource(KhazenaIcons.ReceiptBold), null, Modifier.size(16.dp), tint = colors.textPrimary)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(stringResource(Res.string.custom_example_title, formatGrouped(EXAMPLE_BILL_IQD)), style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                    Text(
                        stringResource(Res.string.custom_example_body, formatGrouped(EXAMPLE_BILL_IQD - off), formatGrouped(off)),
                        style = type.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp),
                        color = colors.textPrimary,
                    )
                }
            }
            KhazenaKeypad(
                onKey = { onAction(OfferAction.OnKey(it)) },
                onDelete = { onAction(OfferAction.OnDeleteKey) },
                deleteLabel = stringResource(Res.string.delete_digit),
                extraKey = if (percent) null else "000",
                keyHeight = 50.dp,
                gap = 8.dp,
            )
            KhazenaButton(
                stringResource(Res.string.custom_set, if (percent) stringResource(Res.string.offer_percent, value) else stringResource(Res.string.offer_iqd, formatGrouped(value.toLong()))),
                { this@KhazenaBottomSheet.hide { onAction(OfferAction.OnSetCustom) } },
                Modifier.fillMaxWidth(),
                enabled = state.canSetCustom,
            )
        }
    }
}

@Composable
private fun StepButton(up: Boolean, onAction: (OfferAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(interaction, 0.9f)
            .size(48.dp)
            .clip(CircleShape)
            .background(if (up) colors.blockSun else colors.surfaceTile)
            .clickable(interaction, null, role = Role.Button, onClickLabel = stringResource(if (up) Res.string.step_up else Res.string.step_down), onClick = rememberHapticClick { onAction(OfferAction.OnStep(up)) }),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(if (up) KhazenaIcons.PlusBold else KhazenaIcons.MinusBold), null, Modifier.size(18.dp), tint = colors.textPrimary) }
}

@Composable
private fun BlinkingCaret(modifier: Modifier) {
    val blink = rememberInfiniteTransition(label = "caret")
    val alpha by blink.animateFloat(1f, 0f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "caret-alpha")
    Box(modifier.width(2.dp).graphicsLayer { this.alpha = alpha }.background(KhazenaTheme.colors.blockEmber))
}
