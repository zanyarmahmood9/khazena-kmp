package com.khazena.khazena.feature.business.profile.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaRowBadge
import com.khazena.khazena.core.designsystem.component.KhazenaRowIcon
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsCard
import com.khazena.khazena.core.designsystem.component.KhazenaSettingsDivider
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.business.profile.domain.DayHours
import com.khazena.khazena.feature.business.profile.domain.StoreProfile
import com.khazena.khazena.feature.business.profile.domain.StoreRepository
import khazena.feature.business.profile.presentation.generated.resources.*
import kotlin.time.Clock
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.coming_soon

data class HoursState(
    val profile: StoreProfile? = null,
    val hours: List<DayHours> = emptyList(),
    val today: DayOfWeek? = null,
    val saving: Boolean = false,
) {
    val canSave get() = profile != null && hours != profile.hours && !saving
}

sealed interface HoursAction {
    data object OnBack : HoursAction
    data object OnUnbuiltClick : HoursAction
    data class OnDayClick(val day: DayOfWeek) : HoursAction
    data object OnSaveClick : HoursAction
}

class HoursViewModel(private val repository: StoreRepository) : ViewModel() {
    private val _state = MutableStateFlow(HoursState(today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).dayOfWeek))
    val state = _state.asStateFlow()
    private val messages = Channel<UiText>()
    val events = messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            when (val result = repository.getProfile()) {
                is Result.Success -> result.data?.let { p -> _state.update { it.copy(profile = p, hours = p.hours) } }
                is Result.Error -> messages.send(result.error.toUiText())
            }
        }
    }

    fun onAction(action: HoursAction) {
        when (action) {
            // shortcut: no time picker in Figma yet, so a tap only opens or closes the day on the usual hours.
            is HoursAction.OnDayClick -> _state.update { s ->
                s.copy(hours = s.hours.map { if (it.day != action.day) it else if (it.opens == null) it.copy(opens = DEFAULT_OPEN, closes = DEFAULT_CLOSE) else it.copy(opens = null, closes = null) })
            }
            HoursAction.OnSaveClick -> save()
            else -> Unit
        }
    }

    private fun save() {
        val s = _state.value
        if (!s.canSave) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            when (val result = repository.saveHours(s.hours)) {
                is Result.Success -> {
                    _state.update { it.copy(profile = it.profile?.copy(hours = s.hours)) }
                    messages.send(UiText.Resource(Res.string.hours_saved))
                }
                is Result.Error -> messages.send(result.error.toUiText())
            }
            _state.update { it.copy(saving = false) }
        }
    }

    private companion object {
        val DEFAULT_OPEN = LocalTime(12, 0)
        val DEFAULT_CLOSE = LocalTime(23, 0)
    }
}

@Composable
fun HoursRoot(onBack: () -> Unit, viewModel: HoursViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { toast.show(it) }
    HoursScreen(state, toast) { action ->
        when (action) {
            HoursAction.OnBack -> onBack()
            // shortcut: moving the pin, editing the address and holiday hours have no Figma frames yet.
            HoursAction.OnUnbuiltClick -> toast.show(UiText.Resource(CoreRes.string.coming_soon))
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

// B05c
@Composable
fun HoursScreen(state: HoursState, toastState: MessageToastState, onAction: (HoursAction) -> Unit) {
    val colors = KhazenaTheme.colors
    StoreSubScreen(
        title = stringResource(Res.string.row_location_hours),
        onBack = { onAction(HoursAction.OnBack) },
        toastState = toastState,
        footer = { KhazenaButton(stringResource(Res.string.hours_save), { onAction(HoursAction.OnSaveClick) }, Modifier.fillMaxWidth(), enabled = state.canSave) },
    ) {
        val profile = state.profile ?: return@StoreSubScreen
        StoreMap(Modifier.revealOnAppear(0)) { onAction(HoursAction.OnUnbuiltClick) }
        Row(
            Modifier.revealOnAppear(1).fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).clickable(role = Role.Button) { onAction(HoursAction.OnUnbuiltClick) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(Res.string.field_address).uppercase(), style = KhazenaTheme.typography.monoKicker.copy(fontSize = 10.sp), color = colors.textSecondary)
                Text(profile.address.localized(), style = KhazenaTheme.typography.bodyM.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
            }
            Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.size(14.dp), tint = colors.textPrimary)
        }
        Row(Modifier.revealOnAppear(2).fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(stringResource(Res.string.hours_title), Modifier.weight(1f).padding(bottom = 6.dp))
            val open = state.today?.let { day -> state.hours.firstOrNull { it.day == day }?.opens != null } == true
            AnimatedContent(open, transitionSpec = { fadeIn(tween(KhazenaMotion.MEDIUM)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) }, label = "open-now") {
                if (it) {
                    Row(
                        Modifier.clip(KhazenaRadius.pill).background(colors.statusSuccessTint).padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(6.dp).background(colors.statusSuccess, CircleShape))
                        Text(stringResource(Res.string.hours_open_now).uppercase(), style = KhazenaTheme.typography.monoTagS, color = colors.statusSuccess)
                    }
                }
            }
        }
        KhazenaSettingsCard(Modifier.revealOnAppear(3)) {
            state.hours.forEachIndexed { index, day ->
                if (index > 0) KhazenaSettingsDivider()
                DayRow(day, today = day.day == state.today) { onAction(HoursAction.OnDayClick(day.day)) }
            }
        }
        Row(
            Modifier.revealOnAppear(4).fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).clickable(role = Role.Button) { onAction(HoursAction.OnUnbuiltClick) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KhazenaRowIcon(KhazenaIcons.CalendarBold, colors.surfaceTile, colors.textPrimary)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(Res.string.hours_holiday).uppercase(), style = KhazenaTheme.typography.monoKicker.copy(fontSize = 10.sp), color = colors.textSecondary)
                Text(stringResource(Res.string.hours_holiday_body), style = KhazenaTheme.typography.bodyM.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
            }
            Icon(painterResource(KhazenaIcons.CaretRightBold), null, Modifier.size(14.dp), tint = colors.textPrimary)
        }
    }
}

@Composable
private fun DayRow(day: DayHours, today: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.fillMaxWidth().height(58.dp).clip(KhazenaRadius.sm).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(day.day.label(), style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary)
        if (today) KhazenaRowBadge(stringResource(Res.string.hours_today).uppercase(), colors.blockInk, colors.blockSun)
        Box(Modifier.weight(1f))
        AnimatedContent(day.opens == null, transitionSpec = { (fadeIn(tween(KhazenaMotion.MEDIUM)) + scaleIn(initialScale = 0.9f)) togetherWith fadeOut(tween(KhazenaMotion.SHORT)) }, label = "day") { closed ->
            Text(
                day.label(),
                style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (closed) colors.statusDanger else colors.textPrimary,
                maxLines = 1,
                modifier = Modifier.clip(KhazenaRadius.pill).background(if (closed) colors.statusDangerTint else colors.surfaceTile).padding(horizontal = 12.dp, vertical = 7.dp),
            )
        }
    }
}

/** A drawn street map with the store's pin and a soft pulse around it (B05c). */
@Composable
private fun StoreMap(modifier: Modifier = Modifier, onMovePin: () -> Unit) {
    val colors = KhazenaTheme.colors
    val pulse = rememberInfiniteTransition(label = "pin")
    val ring by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "ring")
    val block = Color(0xFFF7EFE2)
    Box(modifier.fillMaxWidth().height(180.dp).clip(KhazenaRadius.card).background(Color(0xFFE9DFCF))) {
        Canvas(Modifier.fillMaxSize()) {
            val r = CornerRadius(8.dp.toPx())
            fun rect(x: Float, y: Float, w: Float, h: Float, c: Color = block) =
                drawRoundRect(c, Offset(x.dp.toPx(), y.dp.toPx()), Size(w.dp.toPx(), h.dp.toPx()), r)
            rect(12f, 12f, 76f, 34f); rect(96f, 12f, 52f, 46f); rect(230f, 12f, 30f, 28f); rect(268f, 12f, 70f, 46f)
            rect(12f, 54f, 66f, 56f); rect(176f, 48f, 50f, 56f); rect(194f, 70f, 54f, 30f, Color(0xFFCFE7C6))
            rect(256f, 66f, 82f, 44f); rect(70f, 126f, 70f, 42f); rect(262f, 122f, 76f, 46f)
            drawLine(Color.White, Offset(0f, 88.dp.toPx()), Offset(size.width, 160.dp.toPx()), 14.dp.toPx())
            drawLine(Color.White, Offset(156.dp.toPx(), 0f), Offset(156.dp.toPx(), size.height), 10.dp.toPx())
        }
        Box(Modifier.align(Alignment.Center).padding(bottom = 16.dp).size(88.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(88.dp).graphicsLayer { scaleX = 0.5f + ring * 0.5f; scaleY = scaleX; alpha = 1f - ring }.background(colors.blockEmber.copy(alpha = 0.35f), CircleShape))
            Box(Modifier.size(64.dp).background(colors.blockEmber.copy(alpha = 0.18f), CircleShape))
            Box(Modifier.size(40.dp).background(colors.blockEmber, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(KhazenaIcons.MapPinBold), null, Modifier.size(20.dp), tint = colors.textOnDark)
            }
        }
        Row(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .height(32.dp)
                .clip(KhazenaRadius.pill)
                .background(colors.surfaceCard)
                .clickable(role = Role.Button, onClick = onMovePin)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(KhazenaIcons.ArrowsOutCardinalBold), null, Modifier.size(15.dp), tint = colors.textPrimary)
            Text(stringResource(Res.string.hours_move_pin), style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        }
    }
}
