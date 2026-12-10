package com.khazena.khazena.feature.business.scan.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import com.khazena.khazena.core.designsystem.pressScale
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.popIn
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSheetHeader
import com.khazena.khazena.core.designsystem.component.KhazenaSheetScope
import com.khazena.khazena.core.designsystem.component.KhazenaTextLink
import com.khazena.khazena.core.designsystem.rememberHapticToggle
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.system.LightStatusBarIcons
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.scan.domain.ScannedMember
import khazena.core.presentation.generated.resources.close
import khazena.feature.business.scan.presentation.generated.resources.*
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

@Composable
fun ScanMemberRoot(
    onClose: () -> Unit,
    onOpenBill: (String) -> Unit,
    onBackHome: () -> Unit,
    viewModel: ScanMemberViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is ScanMemberEvent.ShowMessage -> toast.show(event.message)
            is ScanMemberEvent.OpenBill -> onOpenBill(event.memberId)
        }
    }
    ScanMemberScreen(state, toast) { action ->
        when (action) {
            ScanMemberAction.OnCloseClick -> onClose()
            ScanMemberAction.OnBackHomeClick -> onBackHome()
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun ScanMemberScreen(state: ScanMemberState, toastState: MessageToastState, onAction: (ScanMemberAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val haptics = LocalHapticFeedback.current
    LightStatusBarIcons(enabled = true)
    LaunchedEffect(state.phase, state.isError) {
        when {
            state.phase == ScanPhase.Verified -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            state.isError -> haptics.performHapticFeedback(HapticFeedbackType.Reject)
        }
    }
    Box(Modifier.fillMaxSize().background(colors.blockInk)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp).height(44.dp)) {
                KhazenaIconButton(
                    KhazenaIcons.X,
                    stringResource(CoreRes.string.close),
                    { onAction(ScanMemberAction.OnCloseClick) },
                    Modifier.align(Alignment.CenterStart),
                    style = IconButtonStyle.Paper,
                )
                Text(
                    stringResource(Res.string.scan_member_title),
                    style = type.headingH4.copy(fontSize = 18.sp),
                    color = colors.textOnDark,
                    modifier = Modifier.align(Alignment.Center).semantics { heading() },
                )
                if (rememberHasTorch()) {
                    TorchButton(state.torchOn, { onAction(ScanMemberAction.OnTorchClick) }, Modifier.align(Alignment.CenterEnd))
                }
            }
            CameraView(state, onAction, Modifier.fillMaxWidth().weight(1f))
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 40.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                KhazenaButton(
                    stringResource(Res.string.scan_enter_code),
                    { onAction(ScanMemberAction.OnEnterCodeClick) },
                    Modifier.fillMaxWidth(),
                    variant = ButtonVariant.Paper,
                    icon = KhazenaIcons.KeyboardBold,
                    iconLeading = true,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(Res.string.scan_screenshot_note),
                    style = type.bodyS.copy(fontSize = 13.sp, lineHeight = 18.sp),
                    color = colors.textOnDark.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }
        MessageToastHost(toastState, Modifier.align(Alignment.BottomCenter).padding(bottom = 140.dp))
    }
    when (val sheet = state.sheet) {
        ScanSheet.EnterCode -> EnterCodeSheet(state, onAction)
        is ScanSheet.MembershipExpired -> ExpiredSheet(sheet, onAction)
        ScanSheet.CodeExpired -> ProblemSheet(
            Res.string.code_expired_kicker, Res.string.code_expired_title, Res.string.code_expired_body, Res.string.scan_again, onAction,
        ) { RefreshArt() }
        ScanSheet.NotRecognised -> ProblemSheet(
            Res.string.not_ours_kicker, Res.string.not_ours_title, Res.string.not_ours_body, Res.string.try_again, onAction,
        ) { NotOursArt() }
        null -> Unit
    }
}

// The dim violet the camera sits on before its first frame (Figma "Camera view").
private val CameraTint = Color(0xFF2B2535)

@Composable
private fun CameraView(state: ScanMemberState, onAction: (ScanMemberAction) -> Unit, modifier: Modifier) {
    Box(modifier.background(CameraTint).clipToBounds(), contentAlignment = Alignment.Center) {
        QrScanner(
            onScanned = { onAction(ScanMemberAction.OnCodeScanned(it)) },
            fallback = { CameraFallback() },
            modifier = Modifier.matchParentSize(),
            torchOn = state.torchOn,
        )
        Viewfinder(state.phase, state.isError)
        HintPill(state.phase, Modifier.align(Alignment.Center).offset(y = 193.dp))
    }
}

// Figma B02f–h "Torch": a dark violet disc; lit, it turns sun with an ink icon.
@Composable
private fun TorchButton(on: Boolean, onToggle: () -> Unit, modifier: Modifier) {
    val colors = KhazenaTheme.colors
    val fill by animateColorAsState(if (on) colors.blockSun else TorchFill, tween(KhazenaMotion.MEDIUM), label = "torch-fill")
    val tint by animateColorAsState(if (on) colors.blockInk else colors.textOnDark, tween(KhazenaMotion.MEDIUM), label = "torch-tint")
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .pressScale(interaction)
            .size(44.dp)
            .clip(CircleShape)
            .background(fill)
            .toggleable(on, interaction, null, role = Role.Switch, onValueChange = rememberHapticToggle { onToggle() }),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(Res.drawable.ic_torch), stringResource(Res.string.scan_torch), Modifier.size(20.dp), tint = tint)
    }
}

private val TorchFill = Color(0xFF2A2436)

@Composable
private fun CameraFallback() = Text(
    stringResource(Res.string.scan_member_camera_hint),
    style = KhazenaTheme.typography.bodyS,
    color = KhazenaTheme.colors.textOnDark.copy(alpha = 0.7f),
    textAlign = TextAlign.Center,
    modifier = Modifier.width(200.dp),
)

/** Corner brackets plus a sweeping line; sun while looking, green once verified, ember behind a problem sheet. */
@Composable
private fun Viewfinder(phase: ScanPhase, isError: Boolean) {
    val colors = KhazenaTheme.colors
    val tint by animateColorAsState(
        when {
            phase == ScanPhase.Verified -> colors.statusLive
            isError -> colors.blockEmber
            else -> colors.blockSun
        },
        tween(KhazenaMotion.MEDIUM),
        label = "viewfinder-tint",
    )
    val scale by animateFloatAsState(
        if (phase == ScanPhase.Verified) 0.9f else 1f,
        spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        label = "viewfinder-scale",
    )
    val lineAlpha by animateFloatAsState(if (phase == ScanPhase.Scanning && !isError) 1f else 0f, tween(KhazenaMotion.MEDIUM), label = "scan-line")
    val loop = rememberInfiniteTransition(label = "viewfinder")
    val sweep by loop.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sweep")
    val breathe by loop.animateFloat(1f, 0.45f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "breathe")
    val ember = colors.blockEmber
    Canvas(Modifier.size(280.dp).graphicsLayer { scaleX = scale; scaleY = scale }) {
        val stroke = 6.dp.toPx()
        val half = stroke / 2
        val arm = 50.dp.toPx()
        val radius = 22.dp.toPx()
        val corner = Path().apply {
            moveTo(half, arm)
            lineTo(half, half + radius)
            arcTo(Rect(half, half, half + 2 * radius, half + 2 * radius), 180f, 90f, false)
            lineTo(arm, half)
        }
        val alpha = if (phase == ScanPhase.Checking) breathe else 1f
        listOf(1f to 1f, -1f to 1f, 1f to -1f, -1f to -1f).forEach { (x, y) ->
            scale(x, y) { drawPath(corner, tint.copy(alpha = alpha), style = Stroke(stroke, cap = StrokeCap.Round)) }
        }
        if (lineAlpha > 0f) {
            val inset = 20.dp.toPx()
            val y = inset * 2 + (size.height - inset * 4) * sweep
            drawLine(
                Brush.horizontalGradient(listOf(Color.Transparent, ember, ember, Color.Transparent)),
                Offset(inset, y),
                Offset(size.width - inset, y),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                alpha = lineAlpha,
            )
        }
    }
}

@Composable
private fun HintPill(phase: ScanPhase, modifier: Modifier) {
    val colors = KhazenaTheme.colors
    val background by animateColorAsState(
        if (phase == ScanPhase.Verified) colors.statusLive else colors.blockInk.copy(alpha = 0.85f),
        tween(KhazenaMotion.MEDIUM),
        label = "hint-bg",
    )
    AnimatedContent(
        targetState = phase,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        transitionSpec = {
            (fadeIn(tween(KhazenaMotion.MEDIUM)) + slideInVertically(tween(KhazenaMotion.MEDIUM)) { it / 2 }) togetherWith
                (fadeOut(tween(KhazenaMotion.SHORT)) + slideOutVertically(tween(KhazenaMotion.SHORT)) { -it / 2 }) using SizeTransform(clip = false)
        },
        label = "hint",
    ) { shown ->
        val text = when (shown) {
            ScanPhase.Scanning -> Res.string.scan_hint_point
            ScanPhase.Checking -> Res.string.scan_hint_checking
            ScanPhase.Verified -> Res.string.scan_hint_verified
        }
        Text(
            stringResource(text).uppercase(),
            style = KhazenaTheme.typography.monoTagS,
            color = colors.textOnDark,
            modifier = Modifier.clip(KhazenaRadius.pill).background(background).padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

// B02b
@Composable
private fun EnterCodeSheet(state: ScanMemberState, onAction: (ScanMemberAction) -> Unit) {
    val dismiss = { onAction(ScanMemberAction.OnSheetDismiss) }
    KhazenaBottomSheet(onDismiss = dismiss) {
        LaunchedEffect(state.phase) { if (state.phase == ScanPhase.Verified) hide {} }
        KhazenaSheetHeader(
            stringResource(Res.string.code_kicker),
            stringResource(Res.string.code_title),
            closeLabel = stringResource(CoreRes.string.close),
            onClose = { hide(dismiss) },
            body = stringResource(Res.string.code_body),
        )
        CodeInput(state.typedCode, { onAction(ScanMemberAction.OnTypedCodeChange(it)) }, onDone = { onAction(ScanMemberAction.OnVerifyClick) })
        Spacer(Modifier.height(4.dp))
        KhazenaButton(
            stringResource(if (state.phase == ScanPhase.Checking) Res.string.code_checking else Res.string.code_verify),
            { onAction(ScanMemberAction.OnVerifyClick) },
            Modifier.fillMaxWidth(),
            enabled = state.canVerify,
        )
        KhazenaTextLink(stringResource(Res.string.code_back_to_scanner), { hide(dismiss) }, Modifier.align(Alignment.CenterHorizontally))
    }
}

// The code reads "4821 0937 7Q": three boxes, typed into one hidden field. The grey sample doubles as the demo code.
private val CodeGroups = listOf(0 until 4, 4 until 8, 8 until 10)
private val CodeSamples = listOf("4821", "0937", "7Q")

@Composable
private fun CodeInput(value: String, onValueChange: (String) -> Unit, onDone: () -> Unit) {
    val focus = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(250.milliseconds)
        focus.requestFocus()
    }
    val label = stringResource(Res.string.code_field)
    val active = when {
        value.length < 4 -> 0
        value.length < 8 -> 1
        else -> 2
    }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().focusRequester(focus).onFocusChanged { focused = it.isFocused }.semantics { contentDescription = label },
        singleLine = true,
        textStyle = TextStyle(color = Color.Transparent),
        cursorBrush = SolidColor(Color.Transparent),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        decorationBox = { field ->
            Box {
                Box(Modifier.size(1.dp).alpha(0f)) { field() }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CodeGroups.forEachIndexed { index, range ->
                        val part = value.substring(range.first.coerceAtMost(value.length), (range.last + 1).coerceAtMost(value.length))
                        CodeBox(part, CodeSamples[index], focused && index == active, Modifier.weight(1f))
                    }
                }
            }
        },
    )
}

@Composable
private fun CodeBox(part: String, sample: String, active: Boolean, modifier: Modifier) {
    val colors = KhazenaTheme.colors
    val border by animateColorAsState(if (active) colors.borderSelected else Color.Transparent, tween(KhazenaMotion.SHORT), label = "code-border")
    val style = KhazenaTheme.typography.headingH3.copy(fontSize = 24.sp, letterSpacing = 1.sp)
    Box(
        modifier.height(64.dp).clip(RoundedCornerShape(16.dp)).background(colors.surfaceCard).border(2.dp, border, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when {
                part.isNotEmpty() -> Text(part, style = style, color = colors.textPrimary)
                !active -> Text(sample, style = style, color = colors.textPlaceholder.copy(alpha = 0.45f))
            }
            if (active) Caret()
        }
    }
}

@Composable
private fun Caret() {
    val blink by rememberInfiniteTransition(label = "caret").animateFloat(
        1f, 1f,
        infiniteRepeatable(keyframes { durationMillis = 1000; 1f at 0; 1f at 499; 0f at 500; 0f at 999 }),
        label = "caret-blink",
    )
    Box(Modifier.padding(start = 2.dp).size(width = 2.dp, height = 26.dp).alpha(blink).background(KhazenaTheme.colors.blockEmber))
}

// B02f
@Composable
private fun ExpiredSheet(sheet: ScanSheet.MembershipExpired, onAction: (ScanMemberAction) -> Unit) {
    val dismiss = { onAction(ScanMemberAction.OnSheetDismiss) }
    KhazenaBottomSheet(onDismiss = dismiss) {
        KhazenaSheetHeader(
            stringResource(Res.string.expired_kicker),
            stringResource(Res.string.expired_title),
            closeLabel = stringResource(CoreRes.string.close),
            onClose = { hide(dismiss) },
            body = stringResource(Res.string.expired_body, sheet.member.name.substringBefore(' '), formatDate(sheet.endedOn)),
            art = { ExpiredMemberStrip(sheet.member) },
        )
        SheetActions(Res.string.scan_next, { hide(dismiss) }, Res.string.back_home) { hide { onAction(ScanMemberAction.OnBackHomeClick) } }
    }
}

@Composable
private fun ExpiredMemberStrip(member: ScannedMember) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        Modifier.fillMaxWidth().popIn().clip(RoundedCornerShape(22.dp)).background(colors.blockInk).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MemberAvatar(member.initials, 48.dp, colors.surfaceBackground, colors.textPrimary, 17.sp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(member.name, style = type.labelLBold.copy(fontSize = 17.sp), color = colors.textOnDark, maxLines = 1)
            Text(
                stringResource(Res.string.expired_plan, member.plan.localized()),
                style = type.bodyS.copy(fontSize = 13.sp),
                color = colors.blockEmber,
                maxLines = 1,
            )
        }
        Box(Modifier.size(36.dp).clip(CircleShape).background(colors.blockEmber), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.Lock), null, Modifier.size(18.dp), tint = colors.textPrimary)
        }
    }
}

// B02g, B02h
@Composable
private fun ProblemSheet(
    kicker: StringResource,
    title: StringResource,
    body: StringResource,
    primary: StringResource,
    onAction: (ScanMemberAction) -> Unit,
    art: @Composable () -> Unit,
) {
    val dismiss = { onAction(ScanMemberAction.OnSheetDismiss) }
    KhazenaBottomSheet(onDismiss = dismiss) {
        KhazenaSheetHeader(
            stringResource(kicker),
            stringResource(title),
            closeLabel = stringResource(CoreRes.string.close),
            onClose = { hide(dismiss) },
            body = stringResource(body),
            art = art,
        )
        SheetActions(primary, { hide(dismiss) }, Res.string.scan_enter_code) { hide { onAction(ScanMemberAction.OnEnterCodeClick) } }
    }
}

@Composable
private fun KhazenaSheetScope.SheetActions(primary: StringResource, onPrimary: () -> Unit, link: StringResource, onLink: () -> Unit) {
    Spacer(Modifier.height(4.dp))
    KhazenaButton(stringResource(primary), onPrimary, Modifier.fillMaxWidth())
    KhazenaTextLink(stringResource(link), onLink, Modifier.align(Alignment.CenterHorizontally))
}

@Composable
private fun RefreshArt() {
    val colors = KhazenaTheme.colors
    val spin = remember { Animatable(-180f) }
    LaunchedEffect(Unit) { spin.animateTo(0f, tween(KhazenaMotion.LONG + 150, easing = FastOutSlowInEasing)) }
    Box(
        Modifier.padding(4.dp).popIn().rotate(-8f).size(72.dp).clip(RoundedCornerShape(20.dp)).background(colors.blockSun),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(KhazenaIcons.ArrowsClockwise), null, Modifier.size(32.dp).rotate(spin.value), tint = colors.textPrimary)
    }
}

@Composable
private fun NotOursArt() {
    val colors = KhazenaTheme.colors
    val badge = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(KhazenaMotion.MEDIUM.milliseconds)
        badge.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium))
    }
    Box(Modifier.size(width = 84.dp, height = 78.dp).popIn()) {
        Box(
            Modifier.align(Alignment.BottomStart).size(72.dp).clip(RoundedCornerShape(20.dp)).background(colors.blockInk),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.ScanLine), null, Modifier.size(30.dp), tint = colors.textOnDark)
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .graphicsLayer { scaleX = badge.value; scaleY = badge.value }
                .size(28.dp)
                .clip(CircleShape)
                .background(colors.surfaceBackground)
                .padding(2.5.dp)
                .clip(CircleShape)
                .background(colors.blockEmber),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.XLine), null, Modifier.size(12.dp), tint = Color.White)
        }
    }
}

@Preview(name = "Scanner", widthDp = 390, heightDp = 844)
@Composable
private fun ScanMemberPreview() = KhazenaTheme {
    ScanMemberScreen(ScanMemberState(), rememberMessageToastState()) {}
}
