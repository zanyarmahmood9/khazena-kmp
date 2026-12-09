package com.khazena.khazena.feature.business.profile.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaRowIcon
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsCard
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDefaults
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDivider
import com.khazena.khazena.core.designsystem.component.KhazenaSheetHeader
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.core.presentation.toUiText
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
import khazena.core.presentation.generated.resources.close
import khazena.core.presentation.generated.resources.coming_soon

enum class PhotoSlot { Cover, Logo }

data class StorePhotosState(
    val profile: StoreProfile? = null,
    val coverKey: String? = null,
    val logoKey: String? = null,
    val sheet: PhotoSlot? = null,
    val saving: Boolean = false,
) {
    val canSave get() = profile != null && (coverKey != profile.coverPhotoKey || logoKey != profile.logoPhotoKey) && !saving
}

sealed interface StorePhotosAction {
    data object OnBack : StorePhotosAction
    data class OnChangeClick(val slot: PhotoSlot) : StorePhotosAction
    data class OnRemove(val slot: PhotoSlot) : StorePhotosAction
    data object OnNewPhotoClick : StorePhotosAction
    data object OnSheetDismiss : StorePhotosAction
    data object OnSaveClick : StorePhotosAction
}

class StorePhotosViewModel(private val repository: StoreRepository) : ViewModel() {
    private val _state = MutableStateFlow(StorePhotosState())
    val state = _state.asStateFlow()
    private val messages = Channel<UiText>()
    val events = messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            when (val result = repository.getProfile()) {
                is Result.Success -> result.data?.let { p -> _state.update { it.copy(profile = p, coverKey = p.coverPhotoKey, logoKey = p.logoPhotoKey) } }
                is Result.Error -> messages.send(result.error.toUiText())
            }
        }
    }

    fun onAction(action: StorePhotosAction) {
        when (action) {
            is StorePhotosAction.OnChangeClick -> _state.update { it.copy(sheet = action.slot) }
            is StorePhotosAction.OnRemove -> _state.update {
                if (action.slot == PhotoSlot.Cover) it.copy(coverKey = null, sheet = null) else it.copy(logoKey = null, sheet = null)
            }
            StorePhotosAction.OnSheetDismiss -> _state.update { it.copy(sheet = null) }
            StorePhotosAction.OnSaveClick -> save()
            else -> Unit
        }
    }

    private fun save() {
        val s = _state.value
        if (!s.canSave) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            when (val result = repository.savePhotos(s.coverKey, s.logoKey)) {
                is Result.Success -> {
                    _state.update { it.copy(profile = it.profile?.copy(coverPhotoKey = s.coverKey, logoPhotoKey = s.logoKey)) }
                    messages.send(UiText.Resource(Res.string.photos_saved))
                }
                is Result.Error -> messages.send(result.error.toUiText())
            }
            _state.update { it.copy(saving = false) }
        }
    }
}

@Composable
fun StorePhotosRoot(onBack: () -> Unit, viewModel: StorePhotosViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { toast.show(it) }
    StorePhotosScreen(state, toast) { action ->
        when (action) {
            StorePhotosAction.OnBack -> onBack()
            // shortcut: no camera or gallery picker yet; photos stay the demo ones until uploads exist.
            StorePhotosAction.OnNewPhotoClick -> toast.show(UiText.Resource(CoreRes.string.coming_soon))
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

// B05b·3 and B05b·4
@Composable
fun StorePhotosScreen(state: StorePhotosState, toastState: MessageToastState, onAction: (StorePhotosAction) -> Unit) {
    val colors = KhazenaTheme.colors
    StoreSubScreen(
        title = stringResource(Res.string.photos_title),
        onBack = { onAction(StorePhotosAction.OnBack) },
        toastState = toastState,
        footer = { KhazenaButton(stringResource(Res.string.photos_save), { onAction(StorePhotosAction.OnSaveClick) }, Modifier.fillMaxWidth(), enabled = state.canSave) },
    ) {
        val profile = state.profile ?: return@StoreSubScreen
        val shown = profile.copy(coverPhotoKey = state.coverKey, logoPhotoKey = state.logoKey)
        PhotoHeading(stringResource(Res.string.photos_cover_title), stringResource(Res.string.photos_cover_body), Modifier.revealOnAppear(0))
        Column(Modifier.revealOnAppear(1).fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.fillMaxWidth().height(165.dp).clip(RoundedCornerShape(14.dp))) {
                CoverImage(state.coverKey)
                if (state.coverKey != null) {
                    Text(
                        stringResource(Res.string.photos_current).uppercase(),
                        style = KhazenaTheme.typography.monoTagS,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(10.dp).clip(KhazenaRadius.pill).background(colors.surfaceBackground).padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PhotoAction(KhazenaIcons.ArrowsClockwise, stringResource(Res.string.photos_replace_cover)) { onAction(StorePhotosAction.OnChangeClick(PhotoSlot.Cover)) }
                PhotoAction(KhazenaIcons.ArrowsOutCardinalBold, stringResource(Res.string.photos_adjust), enabled = state.coverKey != null) {
                    onAction(StorePhotosAction.OnNewPhotoClick)
                }
                Box(Modifier.width(1.dp).height(20.dp).background(colors.borderDefault))
                PhotoAction(KhazenaIcons.Trash, stringResource(Res.string.photos_remove), danger = true, enabled = state.coverKey != null) {
                    onAction(StorePhotosAction.OnRemove(PhotoSlot.Cover))
                }
            }
        }
        PhotoHeading(stringResource(Res.string.photos_logo_title), stringResource(Res.string.photos_logo_body), Modifier.padding(top = 6.dp).revealOnAppear(2))
        Row(
            Modifier.revealOnAppear(3).fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(state.logoKey, transitionSpec = { fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) }, label = "logo") {
                StoreLogo(shown.copy(logoPhotoKey = it), Modifier.size(96.dp), RoundedCornerShape(22.dp), 34.sp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PhotoAction(KhazenaIcons.ArrowsClockwise, stringResource(Res.string.photos_replace_logo)) { onAction(StorePhotosAction.OnChangeClick(PhotoSlot.Logo)) }
                PhotoAction(KhazenaIcons.Trash, stringResource(Res.string.photos_remove), danger = true, enabled = state.logoKey != null) {
                    onAction(StorePhotosAction.OnRemove(PhotoSlot.Logo))
                }
            }
        }
        Text(
            stringResource(Res.string.photos_preview).uppercase(),
            style = KhazenaTheme.typography.monoKicker,
            color = colors.textSecondary,
            modifier = Modifier.padding(top = 6.dp).revealOnAppear(4),
        )
        MemberPreview(shown, Modifier.revealOnAppear(5))
    }
    state.sheet?.let { slot -> PhotoSheet(slot, hasPhoto = if (slot == PhotoSlot.Cover) state.coverKey != null else state.logoKey != null, onAction) }
}

@Composable
private fun CoverImage(key: String?) {
    AnimatedContent(key, transitionSpec = { fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) }, label = "cover") { photoKey ->
        val photo = photoKey?.let(::demoPhoto)
        Box(Modifier.fillMaxSize().background(KhazenaTheme.colors.blockViolet)) {
            if (photo != null) Image(painterResource(photo), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@Composable
private fun PhotoHeading(title: String, body: String, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = KhazenaTheme.typography.headingH4.copy(fontSize = 20.sp, lineHeight = 22.sp), color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            Text(
                stringResource(Res.string.photos_one).uppercase(),
                style = KhazenaTheme.typography.monoTagS,
                color = colors.blockSun,
                modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockInk).padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Text(body, style = KhazenaTheme.typography.bodyS.copy(lineHeight = 18.sp), color = colors.textSecondary)
    }
}

@Composable
private fun PhotoAction(icon: DrawableResource, label: String, danger: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val tint = if (danger) colors.statusDanger else colors.textPrimary
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .alpha(if (enabled) 1f else 0.4f)
            .pressScale(interaction)
            .height(36.dp)
            .clip(KhazenaRadius.pill)
            .background(if (danger) colors.statusDangerTint else colors.surfaceTile)
            .clickable(interaction, null, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(start = 12.dp, end = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(16.dp), tint = tint)
        Text(label, style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = tint, maxLines = 1)
    }
}

/** The top of the store page as members see it, so a new cover or logo can be judged in place. */
@Composable
private fun MemberPreview(profile: StoreProfile, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.fillMaxWidth().height(190.dp).clip(KhazenaRadius.card).background(colors.surfaceCard)) {
        Box(Modifier.fillMaxWidth().height(112.dp)) { CoverImage(profile.coverPhotoKey) }
        StoreLogo(
            profile,
            Modifier.offset(x = 16.dp, y = 80.dp).size(64.dp).border(3.dp, colors.surfaceCard, RoundedCornerShape(18.dp)),
            RoundedCornerShape(18.dp),
            22.sp,
        )
        Column(Modifier.padding(start = 94.dp, top = 120.dp, end = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(profile.details.name, style = KhazenaTheme.typography.labelXLBold.copy(fontSize = 17.sp, lineHeight = 20.sp), color = colors.textPrimary, maxLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(KhazenaIcons.StarFill), null, Modifier.size(13.dp), tint = colors.iconStar)
                Text(
                    stringResource(Res.string.photos_preview_meta, profile.rating.toString(), profile.details.category.label(), profile.offer.amountLabel()),
                    style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = colors.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PhotoSheet(slot: PhotoSlot, hasPhoto: Boolean, onAction: (StorePhotosAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val cover = slot == PhotoSlot.Cover
    KhazenaBottomSheet(onDismiss = { onAction(StorePhotosAction.OnSheetDismiss) }) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            KhazenaSheetHeader(
                kicker = stringResource(if (cover) Res.string.photos_sheet_cover_kicker else Res.string.photos_sheet_logo_kicker),
                title = stringResource(if (cover) Res.string.photos_sheet_cover_title else Res.string.photos_sheet_logo_title),
                closeLabel = stringResource(CoreRes.string.close),
                onClose = { this@KhazenaBottomSheet.hide { onAction(StorePhotosAction.OnSheetDismiss) } },
                body = stringResource(if (cover) Res.string.photos_sheet_cover_body else Res.string.photos_sheet_logo_body),
            )
            KhazenaSettingsCard {
                SheetOption(KhazenaIcons.Camera, colors.blockSun, colors.textPrimary, stringResource(Res.string.photos_take), stringResource(Res.string.photos_take_body)) {
                    this@KhazenaBottomSheet.hide { onAction(StorePhotosAction.OnNewPhotoClick) }
                }
                KhazenaSettingsDivider()
                SheetOption(KhazenaIcons.ImageBold, colors.blockViolet, colors.textOnViolet, stringResource(Res.string.photos_gallery), stringResource(Res.string.photos_gallery_body)) {
                    this@KhazenaBottomSheet.hide { onAction(StorePhotosAction.OnNewPhotoClick) }
                }
                if (hasPhoto) {
                    KhazenaSettingsDivider()
                    SheetOption(
                        KhazenaIcons.Trash,
                        KhazenaSettingsDefaults.DangerTile,
                        colors.statusDanger,
                        stringResource(if (cover) Res.string.photos_remove_cover else Res.string.photos_remove_logo),
                        stringResource(if (cover) Res.string.photos_remove_cover_body else Res.string.photos_remove_logo_body),
                        titleColor = colors.statusDanger,
                    ) { this@KhazenaBottomSheet.hide { onAction(StorePhotosAction.OnRemove(slot)) } }
                }
            }
            InfoNote(stringResource(if (cover) Res.string.photos_cover_tip else Res.string.photos_logo_tip))
            KhazenaButton(stringResource(Res.string.cancel), { this@KhazenaBottomSheet.hide { onAction(StorePhotosAction.OnSheetDismiss) } }, Modifier.fillMaxWidth(), variant = ButtonVariant.Paper)
        }
    }
}

@Composable
internal fun SheetOption(
    icon: DrawableResource,
    tile: Color,
    tint: Color,
    title: String,
    body: String,
    titleColor: Color = KhazenaTheme.colors.textPrimary,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(68.dp).clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(tile), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(20.dp), tint = tint)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = titleColor)
            Text(body, style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp), color = KhazenaTheme.colors.textSecondary)
        }
    }
}
