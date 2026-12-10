package com.khazena.khazena.feature.business.services.presentation

import com.khazena.khazena.core.designsystem.rememberHapticClick
import khazena.core.presentation.generated.resources.close
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.clearFocusOnTap
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSheetHeader
import com.khazena.khazena.core.designsystem.component.KhazenaRadio
import com.khazena.khazena.core.designsystem.component.KhazenaSegmentedControl
import com.khazena.khazena.core.designsystem.component.KhazenaTextField
import com.khazena.khazena.core.designsystem.component.KhazenaToggle
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.KeyedPhoto
import com.khazena.khazena.core.presentation.system.PhotoSource
import com.khazena.khazena.core.presentation.system.rememberPhotoPicker
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsCard
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDivider
import com.khazena.khazena.core.designsystem.component.KhazenaSheetOption
import androidx.compose.animation.animateContentSize
import androidx.compose.runtime.key
import khazena.core.presentation.generated.resources.close
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.services.domain.MAX_SERVICE_PHOTOS
import com.khazena.khazena.feature.business.services.domain.Service
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.back
import khazena.feature.business.services.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ServiceEditorRoot(
    onClose: () -> Unit,
    onManageCategories: () -> Unit,
    viewModel: ServiceEditorViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            ServiceEditorEvent.Close -> onClose()
            is ServiceEditorEvent.ShowMessage -> toast.show(event.message)
        }
    }
    val pickPhoto = rememberPhotoPicker { viewModel.onAction(ServiceEditorAction.OnPhotoPicked(it)) }
    ServiceEditorScreen(state, toast) { action ->
        when (action) {
            ServiceEditorAction.OnBack -> onClose()
            ServiceEditorAction.OnManageCategoriesClick -> onManageCategories()
            // shortcut: photos stay on this device until uploads exist; swap the key for an uploaded URL with Supabase storage.
            is ServiceEditorAction.OnPickPhoto -> pickPhoto(action.source)
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun ServiceEditorScreen(state: ServiceEditorState, toastState: MessageToastState, onAction: (ServiceEditorAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val focus = LocalFocusManager.current
    val scroll = rememberScrollState()
    val menu = state.menu
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground).clearFocusOnTap()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
            KhazenaTopBar(
                title = stringResource(if (state.isNew) Res.string.editor_new_title else Res.string.editor_edit_title),
                backLabel = stringResource(CoreRes.string.back),
                onBack = { onAction(ServiceEditorAction.OnBack) },
                scrolled = scroll.value > 0,
                backStyle = IconButtonStyle.White,
            )
            if (menu != null) {
                Column(
                    Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 22.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) { EditorForm(state, menu, onAction) }
                HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
                KhazenaButton(
                    stringResource(if (state.isNew) Res.string.editor_save_new else Res.string.editor_save_changes),
                    {
                        focus.clearFocus()
                        onAction(ServiceEditorAction.OnSaveClick)
                    },
                    Modifier.fillMaxWidth().padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 16.dp, bottom = 12.dp).navigationBarsPadding(),
                    enabled = state.canSave,
                )
            }
        }
        MessageToastHost(toastState, Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp))
    }

    when (state.sheet) {
        EditorSheet.Category -> if (menu != null) ChooseCategorySheet(menu, state.categoryId, onAction)
        EditorSheet.NewCategory -> CategoryFormSheet(
            existing = null,
            serviceCount = 0,
            onSave = { name, _ -> name?.let { onAction(ServiceEditorAction.OnNewCategorySave(it)) } },
            onDelete = {},
            onDismiss = { onAction(ServiceEditorAction.OnSheetDismiss) },
        )
        EditorSheet.Delete -> state.original?.let { DeleteServiceSheet(it, onAction) }
        EditorSheet.AddPhoto -> AddPhotoSheet(onAction)
        null -> Unit
    }
}

@Composable
private fun EditorForm(state: ServiceEditorState, menu: ServiceMenu, onAction: (ServiceEditorAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val original = state.original
    val label = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold)
    Photos(
        state.photoKeys,
        Modifier.revealOnAppear(0),
        onRemove = { onAction(ServiceEditorAction.OnRemovePhoto(it)) },
        onAdd = { onAction(ServiceEditorAction.OnAddPhotoClick) },
    )
    if (original != null) ServiceStats(original, Modifier.revealOnAppear(1))
    KhazenaTextField(
        label = stringResource(Res.string.editor_name),
        value = state.name ?: original?.name?.localized().orEmpty(),
        onValueChange = { onAction(ServiceEditorAction.OnNameChange(it.take(MAX_NAME))) },
        modifier = Modifier.revealOnAppear(2),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        placeholder = stringResource(Res.string.editor_name_hint),
    )
    KhazenaTextField(
        label = stringResource(Res.string.editor_category),
        value = state.category?.name?.localized().orEmpty(),
        onValueChange = {},
        modifier = Modifier.revealOnAppear(3),
        onClick = { onAction(ServiceEditorAction.OnCategoryClick) },
        placeholder = stringResource(Res.string.editor_category_hint),
    )
    Column(Modifier.revealOnAppear(4), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        KhazenaTextField(
            label = stringResource(Res.string.editor_description),
            value = state.description ?: original?.description?.localized().orEmpty(),
            onValueChange = { onAction(ServiceEditorAction.OnDescriptionChange(it.take(MAX_DESCRIPTION))) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Default),
            multiLine = true,
            placeholder = stringResource(Res.string.editor_description_hint),
        )
        Text(stringResource(Res.string.editor_description_note), style = type.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp), color = colors.textSecondary)
    }
    Column(Modifier.revealOnAppear(5), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        KhazenaTextField(
            label = stringResource(Res.string.editor_price),
            value = state.price,
            onValueChange = { onAction(ServiceEditorAction.OnPriceChange(it)) },
            trailingText = stringResource(Res.string.editor_currency),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            visualTransformation = ThousandsTransformation,
        )
        // The member price appears once there's a price, and rolls to each new figure as it's typed.
        AnimatedVisibility(
            visible = state.priceIqd > 0,
            enter = fadeIn(tween(KhazenaMotion.MEDIUM)) + expandVertically(tween(KhazenaMotion.MEDIUM)),
            exit = fadeOut(tween(KhazenaMotion.SHORT)) + shrinkVertically(tween(KhazenaMotion.MEDIUM)),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(top = 2.dp).clip(RoundedCornerShape(16.dp)).background(colors.blockSun).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                AnimatedContent(
                    targetState = menu.memberPrice(state.priceIqd),
                    transitionSpec = {
                        val up = targetState > initialState
                        (slideInVertically(tween(KhazenaMotion.MEDIUM)) { if (up) it else -it } + fadeIn(tween(KhazenaMotion.MEDIUM))) togetherWith
                            (slideOutVertically(tween(KhazenaMotion.MEDIUM)) { if (up) -it else it } + fadeOut(tween(KhazenaMotion.SHORT)))
                    },
                    label = "member-price",
                ) { price ->
                    Text(
                        stringResource(Res.string.editor_member_pay, formatIqd(price)),
                        style = type.labelMSemiBold.copy(fontWeight = FontWeight.Bold, lineHeight = 17.sp),
                        color = colors.textPrimary,
                    )
                }
                Text(stringResource(Res.string.editor_member_offer, menu.offerPercent), style = type.bodyS.copy(lineHeight = 17.sp), color = colors.textPrimary)
            }
        }
    }
    Column(Modifier.revealOnAppear(6), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(Res.string.services_shown_to_members), style = label, color = colors.textPrimary)
        KhazenaSegmentedControl(
            options = listOf(stringResource(Res.string.editor_visible), stringResource(Res.string.editor_hidden)),
            selectedIndex = if (state.visible) 0 else 1,
            onSelect = { onAction(ServiceEditorAction.OnVisibleChange(it == 0)) },
        )
    }
    Row(
        Modifier.revealOnAppear(7).fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(Res.string.editor_popular_title), style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
            Text(stringResource(Res.string.editor_popular_body), style = type.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp), color = colors.textSecondary)
        }
        KhazenaToggle(state.popular, { onAction(ServiceEditorAction.OnPopularChange(it)) }, compact = true)
    }
    if (original != null) {
        val interaction = remember { MutableInteractionSource() }
        Row(
            Modifier
                .revealOnAppear(8)
                .pressScale(interaction, 0.98f)
                .fillMaxWidth()
                .clip(KhazenaRadius.card)
                .background(colors.surfaceCard)
                .clickable(interaction, null, role = Role.Button) { onAction(ServiceEditorAction.OnDeleteClick) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(36.dp).background(colors.statusDangerTint, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(painterResource(KhazenaIcons.Trash), null, Modifier.size(18.dp), tint = colors.statusDanger)
            }
            Text(stringResource(Res.string.editor_delete), style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.statusDanger)
        }
    }
}

@Composable
private fun Photos(photos: List<String>, modifier: Modifier = Modifier, onRemove: (String) -> Unit, onAdd: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.editor_photos), style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary, modifier = Modifier.weight(1f))
            Text(
                stringResource(Res.string.editor_photos_count, photos.size, MAX_SERVICE_PHOTOS).uppercase(),
                style = type.monoKicker.copy(lineHeight = TextUnit.Unspecified),
                color = colors.textSecondary,
            )
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).animateContentSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            photos.forEachIndexed { index, photo ->
                key(photo) { PhotoTile(photo, cover = index == 0 && photos.size > 1) { onRemove(photo) } }
            }
            if (photos.size < MAX_SERVICE_PHOTOS) AddPhotoTile(enabled = true, onAdd)
            // B03b fills the row to three, the spare slot dimmed.
            repeat((2 - photos.size).coerceAtLeast(0)) { AddPhotoTile(enabled = false, onAdd) }
        }
    }
}

@Composable
private fun PhotoTile(photo: String, cover: Boolean, onRemove: () -> Unit) = Box(Modifier.revealOnAppear(0).size(104.dp).clip(RoundedCornerShape(18.dp))) {
    KeyedPhoto(photo, Modifier.size(104.dp))
    // Not in Figma B03b, which has no way to take a photo back out.
    Box(
        Modifier
            .align(Alignment.TopEnd)
            .padding(6.dp)
            .size(28.dp)
            .clip(CircleShape)
            .background(KhazenaTheme.colors.blockInk.copy(alpha = 0.72f))
            .clickable(role = Role.Button, onClickLabel = stringResource(Res.string.editor_photo_remove), onClick = onRemove),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(KhazenaIcons.X), stringResource(Res.string.editor_photo_remove), Modifier.size(14.dp), tint = KhazenaTheme.colors.surfaceCard)
    }
    if (cover) {
        Pill(stringResource(Res.string.editor_cover), KhazenaTheme.colors.blockInk, KhazenaTheme.colors.surfaceCard, Modifier.padding(8.dp))
    }
}

@Composable
private fun AddPhotoTile(enabled: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val tint = if (enabled) colors.textPrimary else colors.textSecondary
    val stroke = if (enabled) colors.textSecondary else colors.borderStrong
    val interaction = remember { MutableInteractionSource() }
    Column(
        Modifier
            .pressScale(interaction)
            .size(104.dp)
            .clip(RoundedCornerShape(18.dp))
            .drawBehind {
                val inset = 1.dp.toPx()
                drawRoundRect(
                    color = stroke,
                    topLeft = androidx.compose.ui.geometry.Offset(inset / 2, inset / 2),
                    size = androidx.compose.ui.geometry.Size(size.width - inset, size.height - inset),
                    cornerRadius = CornerRadius(18.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
                )
            }
            .clickable(interaction, null, role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    ) {
        Icon(painterResource(KhazenaIcons.Camera), null, Modifier.size(24.dp), tint = tint)
        Text(stringResource(Res.string.editor_add_photo), style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = 16.sp), color = tint)
    }
}

@Composable
private fun ServiceStats(service: Service, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().clip(KhazenaRadius.card).background(KhazenaTheme.colors.surfaceCard).padding(horizontal = 16.dp, vertical = 14.dp)) {
        Stat(service.orderedThisMonth.toString(), stringResource(Res.string.editor_stat_ordered))
        Stat(
            service.rating?.let { "${(it * 10).toInt() / 10}.${(it * 10).toInt() % 10}" } ?: stringResource(Res.string.editor_stat_new),
            if (service.reviewCount > 0) pluralStringResource(Res.plurals.editor_stat_reviews, service.reviewCount, service.reviewCount) else stringResource(Res.string.editor_stat_no_reviews),
        )
        Stat(
            stringResource(
                when {
                    !service.isVisible -> Res.string.services_hidden
                    service.isPopular -> Res.string.editor_stat_popular
                    else -> Res.string.editor_stat_listed
                },
            ),
            stringResource(if (service.isVisible) Res.string.editor_stat_on_page else Res.string.editor_stat_off_page),
        )
    }
}

@Composable
private fun RowScope.Stat(value: String, label: String) = Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(value, style = KhazenaTheme.typography.headingH4.copy(lineHeight = 20.sp), color = KhazenaTheme.colors.textPrimary, maxLines = 1)
    Text(label, style = KhazenaTheme.typography.bodyS.copy(fontSize = 11.sp, lineHeight = 15.sp), color = KhazenaTheme.colors.textSecondary, maxLines = 2)
}

/** B03f: radio list in a white card, then Done; the pick only lands on Done. */
@Composable
private fun ChooseCategorySheet(menu: ServiceMenu, selectedId: String?, onAction: (ServiceEditorAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    var picked by rememberSaveable { mutableStateOf(selectedId) }
    val dismiss = { onAction(ServiceEditorAction.OnSheetDismiss) }
    KhazenaBottomSheet(onDismiss = dismiss) {
        val sheet = this
        Column {
            KhazenaSheetHeader(stringResource(Res.string.choose_category_kicker), stringResource(Res.string.choose_category_title), closeLabel = stringResource(CoreRes.string.close), onClose = { sheet.hide(dismiss) })
            Spacer(Modifier.height(18.dp))
            Column(Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(horizontal = 16.dp, vertical = 4.dp).selectableGroup()) {
                menu.categories.forEach { category ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .selectable(category.id == picked, role = Role.RadioButton, onClick = rememberHapticClick(haptic = category.id != picked) { picked = category.id }),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        KhazenaRadio(category.id == picked, { picked = category.id }, Modifier.size(24.dp))
                        Text(category.name.localized(), style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary, modifier = Modifier.weight(1f))
                        val count = menu.countIn(category.id)
                        Text(pluralStringResource(Res.plurals.services_count, count, count).uppercase(), style = type.monoKicker.copy(lineHeight = TextUnit.Unspecified), color = colors.textSecondary)
                    }
                    HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
                }
                Row(
                    Modifier.fillMaxWidth().height(52.dp).clickable(role = Role.Button) { sheet.hide { onAction(ServiceEditorAction.OnNewCategoryClick) } },
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(24.dp).background(colors.blockSun, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(painterResource(KhazenaIcons.PlusLine), null, Modifier.size(14.dp), tint = colors.textPrimary)
                    }
                    Text(stringResource(Res.string.choose_category_new), style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
                }
            }
            Spacer(Modifier.height(22.dp))
            KhazenaButton(
                stringResource(Res.string.choose_category_done),
                { picked?.let { id -> sheet.hide { onAction(ServiceEditorAction.OnCategoryPick(id)) } } },
                Modifier.fillMaxWidth(),
                enabled = picked != null,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                stringResource(Res.string.services_manage_categories),
                style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp, textDecoration = TextDecoration.Underline),
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.CenterHorizontally).textClickable { sheet.hide { onAction(ServiceEditorAction.OnManageCategoriesClick) } },
            )
        }
    }
}

@Composable
private fun AddPhotoSheet(onAction: (ServiceEditorAction) -> Unit) {
    val colors = KhazenaTheme.colors
    KhazenaBottomSheet(onDismiss = { onAction(ServiceEditorAction.OnSheetDismiss) }) {
        val sheet = this
        Column(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            KhazenaSheetHeader(
                kicker = stringResource(Res.string.editor_photo_kicker),
                title = stringResource(Res.string.editor_photo_title),
                closeLabel = stringResource(CoreRes.string.close),
                onClose = { sheet.hide { onAction(ServiceEditorAction.OnSheetDismiss) } },
                body = stringResource(Res.string.editor_photo_body),
            )
            KhazenaSettingsCard {
                KhazenaSheetOption(KhazenaIcons.Camera, colors.blockSun, colors.textPrimary, stringResource(Res.string.editor_photo_take), stringResource(Res.string.editor_photo_take_body)) {
                    sheet.hide { onAction(ServiceEditorAction.OnPickPhoto(PhotoSource.Camera)) }
                }
                KhazenaSettingsDivider()
                KhazenaSheetOption(KhazenaIcons.ImageBold, colors.blockViolet, colors.textOnViolet, stringResource(Res.string.editor_photo_gallery), stringResource(Res.string.editor_photo_gallery_body)) {
                    sheet.hide { onAction(ServiceEditorAction.OnPickPhoto(PhotoSource.Gallery)) }
                }
            }
        }
    }
}

/** B03e: delete for good, or the softer "hide it instead". */
@Composable
private fun DeleteServiceSheet(service: Service, onAction: (ServiceEditorAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val dismiss = { onAction(ServiceEditorAction.OnSheetDismiss) }
    KhazenaBottomSheet(onDismiss = dismiss) {
        val sheet = this
        Column {
            Box(Modifier.padding(top = 18.dp).size(80.dp)) {
                ServiceThumb(service, 72.dp, RoundedCornerShape(18.dp), Modifier.offset(y = 8.dp))
                Box(
                    Modifier.align(Alignment.TopEnd).size(32.dp).background(colors.statusDanger, CircleShape).border(3.dp, colors.surfaceBackground, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(KhazenaIcons.Trash), null, Modifier.size(15.dp), tint = colors.surfaceCard)
                }
            }
            Spacer(Modifier.height(20.dp))
            KhazenaSheetHeader(stringResource(Res.string.delete_kicker), stringResource(Res.string.delete_title, service.name.localized()), closeLabel = "", onClose = null, body = stringResource(Res.string.delete_body))
            Spacer(Modifier.height(22.dp))
            KhazenaButton(stringResource(Res.string.delete_confirm), { sheet.hide { onAction(ServiceEditorAction.OnDeleteConfirm) } }, Modifier.fillMaxWidth(), variant = ButtonVariant.Danger)
            Spacer(Modifier.height(10.dp))
            KhazenaButton(
                stringResource(Res.string.delete_hide_instead),
                { sheet.hide { onAction(ServiceEditorAction.OnHideInstead) } },
                Modifier.fillMaxWidth(),
                variant = ButtonVariant.Secondary,
                icon = KhazenaIcons.EyeSlash,
                iconLeading = true,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                stringResource(Res.string.delete_keep),
                style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp, textDecoration = TextDecoration.Underline),
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.CenterHorizontally).textClickable { sheet.hide(dismiss) },
            )
        }
    }
}

/** Shows typed digits as "12,000"; the field itself keeps plain digits. */
internal object ThousandsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val grouped = formatGrouped(digits.toLongOrNull() ?: return TransformedText(text, OffsetMapping.Identity))
        val n = digits.length
        fun commasBefore(offset: Int) = (1..minOf(offset, n - 1)).count { (n - it) % 3 == 0 }
        return TransformedText(
            AnnotatedString(grouped),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int) = offset + commasBefore(offset)
                override fun transformedToOriginal(offset: Int) = (0..n).last { it + commasBefore(it) <= offset }
            },
        )
    }
}

private const val MAX_NAME = 40
private const val MAX_DESCRIPTION = 120
