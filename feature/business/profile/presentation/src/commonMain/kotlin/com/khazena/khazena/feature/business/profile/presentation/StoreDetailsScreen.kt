package com.khazena.khazena.feature.business.profile.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaRadio
import com.khazena.khazena.core.designsystem.component.KhazenaRowIcon
import com.khazena.khazena.core.designsystem.component.KhazenaSearchField
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsCard
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDivider
import com.khazena.khazena.core.designsystem.component.KhazenaSheetHeader
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.KeyedPhoto
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.profile.domain.ABOUT_MAX
import com.khazena.khazena.feature.business.profile.domain.CategoryGroup
import com.khazena.khazena.feature.business.profile.domain.StoreCategory
import com.khazena.khazena.feature.business.profile.domain.StoreProfile
import khazena.feature.business.profile.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.close

@Composable
fun StoreDetailsRoot(onBack: () -> Unit, onOpenPhotos: () -> Unit, viewModel: StoreDetailsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is StoreDetailsEvent.ShowMessage -> toast.show(event.message)
        }
    }
    StoreDetailsScreen(state, toast) { action ->
        when (action) {
            StoreDetailsAction.OnBack -> onBack()
            StoreDetailsAction.OnPhotosClick -> onOpenPhotos()
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

// B05b
@Composable
fun StoreDetailsScreen(state: StoreDetailsState, toastState: MessageToastState, onAction: (StoreDetailsAction) -> Unit) {
    StoreSubScreen(
        title = stringResource(Res.string.row_store_details),
        onBack = { onAction(StoreDetailsAction.OnBack) },
        toastState = toastState,
        footer = {
            KhazenaButton(stringResource(Res.string.save_changes), { onAction(StoreDetailsAction.OnSaveClick) }, Modifier.fillMaxWidth(), enabled = state.canSave)
        },
    ) {
        val profile = state.profile
        val details = state.details
        if (profile != null && details != null) {
            CoverHeader(profile, Modifier.revealOnAppear(0)) { onAction(StoreDetailsAction.OnPhotosClick) }
            val change: (com.khazena.khazena.feature.business.profile.domain.StoreDetails) -> Unit = { onAction(StoreDetailsAction.OnChange(it)) }
            StoreField(
                stringResource(Res.string.field_store_name),
                details.name,
                { change(details.copy(name = it)) },
                Modifier.padding(top = 34.dp).revealOnAppear(1),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            )
            StoreField(
                stringResource(Res.string.field_category),
                details.category.label(),
                {},
                Modifier.revealOnAppear(2),
                onClick = { onAction(StoreDetailsAction.OnCategoryClick) },
            )
            StoreField(
                stringResource(Res.string.field_about),
                details.about,
                { change(details.copy(about = it)) },
                Modifier.revealOnAppear(3),
                multiLine = true,
                counter = "${details.about.length} / $ABOUT_MAX",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Default),
            )
            Row(Modifier.revealOnAppear(4), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StoreField(
                    stringResource(Res.string.field_phone),
                    details.phone,
                    { change(details.copy(phone = it)) },
                    Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                )
                StoreField(stringResource(Res.string.field_instagram), details.instagram, { change(details.copy(instagram = it)) }, Modifier.weight(1f))
            }
            Row(Modifier.revealOnAppear(5), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StoreField(stringResource(Res.string.field_facebook), details.facebook, { change(details.copy(facebook = it)) }, Modifier.weight(1f))
                StoreField(
                    stringResource(Res.string.field_tiktok),
                    details.tiktok,
                    { change(details.copy(tiktok = it)) },
                    Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )
            }
            InfoNote(stringResource(Res.string.details_note), Modifier.revealOnAppear(6))
        }
    }
    if (state.isCategorySheetOpen) CategorySheet(state, onAction)
}

/** Cover with a "Change cover" pill and the logo overlapping its bottom edge (B05b). */
@Composable
private fun CoverHeader(profile: StoreProfile, modifier: Modifier = Modifier, onPhotos: () -> Unit) {
    val colors = KhazenaTheme.colors
    val cover = profile.coverPhotoKey
    Box(modifier.fillMaxWidth().height(170.dp)) {
        Box(Modifier.fillMaxSize().clip(KhazenaRadius.card).background(colors.blockViolet).clickable(role = Role.Button, onClick = onPhotos)) {
            if (cover != null) KeyedPhoto(cover, Modifier.fillMaxSize())
        }
        val interaction = remember { MutableInteractionSource() }
        Row(
            Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .pressScale(interaction)
                .height(32.dp)
                .clip(KhazenaRadius.pill)
                .background(colors.surfaceCard)
                .clickable(interaction, null, role = Role.Button, onClick = onPhotos)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(KhazenaIcons.Camera), null, Modifier.size(15.dp), tint = colors.textPrimary)
            Text(stringResource(Res.string.change_cover), style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        }
        Box(Modifier.align(Alignment.BottomStart).offset(x = 14.dp, y = 30.dp).clickable(role = Role.Button, onClick = onPhotos)) {
            StoreLogo(profile, Modifier.size(64.dp).border(3.dp, colors.surfaceBackground, RoundedCornerShape(18.dp)), RoundedCornerShape(18.dp), 22.sp)
            Box(
                Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 4.dp).size(22.dp).background(colors.blockEmber, CircleShape).border(2.dp, colors.surfaceBackground, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(KhazenaIcons.Camera), null, Modifier.size(11.dp), tint = colors.textOnDark) }
        }
    }
}

// B05b·1
@Composable
private fun CategorySheet(state: StoreDetailsState, onAction: (StoreDetailsAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val current = state.details?.category
    val picked = state.pickedCategory ?: current
    KhazenaBottomSheet(onDismiss = { onAction(StoreDetailsAction.OnSheetDismiss) }) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            KhazenaSheetHeader(
                kicker = stringResource(Res.string.category_kicker),
                title = stringResource(Res.string.category_title),
                closeLabel = stringResource(CoreRes.string.close),
                onClose = { this@KhazenaBottomSheet.hide { onAction(StoreDetailsAction.OnSheetDismiss) } },
            )
            KhazenaSearchField(
                value = state.categoryQuery,
                onValueChange = { onAction(StoreDetailsAction.OnCategoryQuery(it)) },
                placeholder = stringResource(Res.string.category_search),
                clearContentDescription = stringResource(Res.string.clear_search),
                height = 47.dp,
            )
            val names = StoreCategory.entries.associateWith { it.label() }
            CategoryGroup.entries.forEach { group ->
                val shown = StoreCategory.entries.filter { it.group == group && names.getValue(it).contains(state.categoryQuery.trim(), ignoreCase = true) }
                if (shown.isNotEmpty()) {
                    Text(
                        stringResource(if (group == CategoryGroup.FoodAndDrink) Res.string.group_food else Res.string.group_other).uppercase(),
                        style = KhazenaTheme.typography.monoKicker,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    KhazenaSettingsCard {
                        shown.forEachIndexed { index, category ->
                            if (index > 0) KhazenaSettingsDivider()
                            CategoryRow(category, names.getValue(category), category == current, category == picked) { onAction(StoreDetailsAction.OnPickCategory(category)) }
                        }
                    }
                }
            }
            KhazenaButton(
                stringResource(Res.string.category_choose, picked?.let { names.getValue(it) }.orEmpty()),
                { this@KhazenaBottomSheet.hide { onAction(StoreDetailsAction.OnChooseCategory) } },
                Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun CategoryRow(category: StoreCategory, name: String, current: Boolean, picked: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(KhazenaRadius.sm)
            .selectable(selected = picked, role = Role.RadioButton, onClick = rememberHapticClick(haptic = !picked, onClick = onClick))
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KhazenaRowIcon(category.icon, if (picked) colors.blockSun else colors.surfaceTile, colors.textPrimary)
        Column(Modifier.weight(1f)) {
            Text(name, style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
            if (current) Text(stringResource(Res.string.category_current), style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 16.sp), color = colors.textSecondary)
        }
        KhazenaRadio(picked, onClick)
    }
}
