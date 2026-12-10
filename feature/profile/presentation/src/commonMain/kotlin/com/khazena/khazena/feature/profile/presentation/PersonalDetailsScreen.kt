package com.khazena.khazena.feature.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.clearFocusOnTap
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSegmentedControl
import com.khazena.khazena.core.designsystem.component.KhazenaTextField
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.profile.domain.Gender
import com.khazena.khazena.feature.profile.domain.PersonalDetails
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.coming_soon
import khazena.feature.profile.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PersonalDetailsRoot(onBack: () -> Unit, onSaved: () -> Unit, viewModel: PersonalDetailsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.eventFlow) { event ->
        when (event) {
            PersonalDetailsEvent.Saved -> onSaved()
            is PersonalDetailsEvent.ShowMessage -> toast.show(event.message)
        }
    }
    PersonalDetailsScreen(state, toast) { action ->
        when (action) {
            PersonalDetailsAction.OnBack -> onBack()
            // shortcut: photo upload needs an image picker and storage; comes with the backend.
            PersonalDetailsAction.OnChangePhotoClick -> toast.show(UiText.Resource(CoreRes.string.coming_soon))
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun PersonalDetailsScreen(state: PersonalDetailsState, toastState: MessageToastState, onAction: (PersonalDetailsAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val focus = LocalFocusManager.current
    val scroll = rememberScrollState()
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground).clearFocusOnTap()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
            KhazenaTopBar(
                title = stringResource(Res.string.details_title),
                backLabel = stringResource(Res.string.back),
                onBack = { onAction(PersonalDetailsAction.OnBack) },
                scrolled = scroll.value > 0,
            )
            Column(
                Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 16.dp, bottom = 24.dp),
            ) {
                LoadStateContent(state.saved, onRetry = { onAction(PersonalDetailsAction.OnRetry) }, empty = {}, modifier = Modifier.fillMaxWidth()) { saved ->
                    Column { DetailsForm(state, saved, onAction) }
                }
            }
            if (state.saved is com.khazena.khazena.core.presentation.state.LoadState.Data) {
                KhazenaButton(
                    stringResource(Res.string.save_changes),
                    {
                        focus.clearFocus()
                        onAction(PersonalDetailsAction.OnSaveClick)
                    },
                    Modifier.fillMaxWidth().padding(horizontal = KhazenaSpacing.screenMargin).padding(bottom = 12.dp).navigationBarsPadding(),
                    enabled = state.canSave,
                )
            }
        }
        MessageToastHost(toastState, Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp))
    }
}

@Composable
private fun ColumnScope.DetailsForm(state: PersonalDetailsState, saved: PersonalDetails, onAction: (PersonalDetailsAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val initials = state.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")
    Column(Modifier.fillMaxWidth().revealOnAppear(0), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box {
            Box(Modifier.size(96.dp).background(colors.blockViolet, CircleShape), contentAlignment = Alignment.Center) {
                Text(
                    initials,
                    style = KhazenaTheme.typography.headingH1.copy(fontSize = 32.sp, lineHeight = 32.sp, letterSpacing = (-0.04).em),
                    color = colors.textOnViolet,
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.blockInk)
                    .border(3.dp, colors.surfaceBackground, CircleShape)
                    .clickable(role = Role.Button) { onAction(PersonalDetailsAction.OnChangePhotoClick) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.Camera), null, Modifier.size(16.dp), tint = colors.textOnDark)
            }
        }
        Text(
            stringResource(Res.string.change_photo),
            style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline),
            color = colors.textPrimary,
            modifier = Modifier.textClickable { onAction(PersonalDetailsAction.OnChangePhotoClick) },
        )
    }
    Column(Modifier.padding(top = 24.dp).revealOnAppear(1), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        KhazenaTextField(
            label = stringResource(Res.string.field_name),
            value = state.fullName,
            onValueChange = { onAction(PersonalDetailsAction.OnNameChange(it)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
        )
        KhazenaTextField(
            label = stringResource(Res.string.field_email),
            value = saved.email,
            onValueChange = {},
            readOnly = true,
            trailingText = saved.emailProvider,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KhazenaTextField(stringResource(Res.string.field_country), saved.country.localized(), {}, Modifier.weight(1f), readOnly = true)
            Box(Modifier.weight(1f)) {
                var picking by remember { mutableStateOf(false) }
                KhazenaTextField(
                    label = stringResource(Res.string.field_city),
                    value = (state.city ?: saved.city).localized(),
                    onValueChange = {},
                    onClick = { picking = true },
                )
                DropdownMenu(
                    expanded = picking,
                    onDismissRequest = { picking = false },
                    shape = KhazenaRadius.sm,
                    containerColor = colors.surfaceCard,
                ) {
                    state.cities.forEach { city ->
                        DropdownMenuItem(
                            text = { Text(city.localized(), style = KhazenaTheme.typography.bodyM, color = colors.textPrimary) },
                            onClick = {
                                picking = false
                                onAction(PersonalDetailsAction.OnCityPick(city))
                            },
                        )
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.field_gender), style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
            KhazenaSegmentedControl(
                options = listOf(stringResource(Res.string.gender_male), stringResource(Res.string.gender_female)),
                selectedIndex = (state.gender ?: Gender.Male).ordinal,
                onSelect = { onAction(PersonalDetailsAction.OnGenderPick(Gender.entries[it])) },
            )
        }
    }
}
