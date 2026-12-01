package com.khazena.khazena.feature.scanme.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaInfoBanner
import com.khazena.khazena.core.designsystem.component.KhazenaLogo
import com.khazena.khazena.core.designsystem.component.KhazenaShimmer
import com.khazena.khazena.core.designsystem.component.KhazenaSkeleton
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.softReveal
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.formatDate
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.core.presentation.system.MaxScreenBrightness
import com.khazena.khazena.feature.scanme.domain.Membership
import io.github.alexzhirkevich.qrose.Neighbors
import io.github.alexzhirkevich.qrose.options.QrBallShape
import io.github.alexzhirkevich.qrose.options.QrBrush
import io.github.alexzhirkevich.qrose.options.QrFrameShape
import io.github.alexzhirkevich.qrose.options.QrLogoPadding
import io.github.alexzhirkevich.qrose.options.QrLogoShape
import io.github.alexzhirkevich.qrose.options.QrPixelShape
import io.github.alexzhirkevich.qrose.options.roundCorners
import io.github.alexzhirkevich.qrose.options.solid
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import khazena.core.presentation.generated.resources.back
import khazena.core.presentation.generated.resources.coming_soon
import khazena.core.presentation.generated.resources.loading
import khazena.feature.scanme.presentation.generated.resources.Res
import khazena.feature.scanme.presentation.generated.resources.scanme_brightness
import khazena.feature.scanme.presentation.generated.resources.scanme_code
import khazena.feature.scanme.presentation.generated.resources.scanme_days
import khazena.feature.scanme.presentation.generated.resources.scanme_discount_verified
import khazena.feature.scanme.presentation.generated.resources.scanme_expired
import khazena.feature.scanme.presentation.generated.resources.scanme_expired_body
import khazena.feature.scanme.presentation.generated.resources.scanme_expired_title
import khazena.feature.scanme.presentation.generated.resources.scanme_expires_in
import khazena.feature.scanme.presentation.generated.resources.scanme_generating
import khazena.feature.scanme.presentation.generated.resources.scanme_inactive
import khazena.feature.scanme.presentation.generated.resources.scanme_plan_expired
import khazena.feature.scanme.presentation.generated.resources.scanme_qr_description
import khazena.feature.scanme.presentation.generated.resources.scanme_qr_locked
import khazena.feature.scanme.presentation.generated.resources.scanme_renew
import khazena.feature.scanme.presentation.generated.resources.scanme_renew_offer
import khazena.feature.scanme.presentation.generated.resources.scanme_scanned_body
import khazena.feature.scanme.presentation.generated.resources.scanme_scanned_by
import khazena.feature.scanme.presentation.generated.resources.scanme_tip_live
import khazena.feature.scanme.presentation.generated.resources.scanme_tip_scanned
import khazena.feature.scanme.presentation.generated.resources.scanme_title
import khazena.feature.scanme.presentation.generated.resources.scanme_verified
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

private enum class CardMode { Live, Scanned, Expired }

private val ScanMeState.mode: CardMode
    get() = when {
        isExpired -> CardMode.Expired
        scan != null -> CardMode.Scanned
        else -> CardMode.Live
    }

@Composable
fun ScanMeRoot(
    onBack: () -> Unit,
    onReviewVisit: (storeId: String, rating: Int) -> Unit,
    viewModel: ScanMeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ScanMeScreen(state, toast) { action ->
        when (action) {
            ScanMeAction.OnBackClick -> onBack()
            // shortcut: the membership flow (Figma 06a–06g) isn't built yet.
            ScanMeAction.OnRenewClick -> toast.show(UiText.Resource(CoreRes.string.coming_soon))
            is ScanMeAction.OnReviewVisitClick -> state.confirmedVisit?.let { onReviewVisit(it.storeId, action.rating) }
            ScanMeAction.OnRetry, ScanMeAction.OnVisitSheetDismiss -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun ScanMeScreen(state: ScanMeState, toastState: MessageToastState, onAction: (ScanMeAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val membership = (state.membership.content as? LoadState.Data)?.value
    val live = membership != null && !state.isExpired
    if (live) MaxScreenBrightness()
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = KhazenaSpacing.screenMargin)
                .padding(top = 8.dp, bottom = 24.dp),
        ) {
            Header(showBrightness = live, onBack = { onAction(ScanMeAction.OnBackClick) })
            Spacer(Modifier.height(12.dp))
            LoadStateContent(
                state = state.membership.content,
                onRetry = { onAction(ScanMeAction.OnRetry) },
                empty = {},
                loading = { Skeleton() },
            ) { member -> Content(member, state, onAction) }
        }
        MessageToastHost(toastState, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 24.dp))
    }
    val visit = state.confirmedVisit
    if (state.isVisitSheetOpen && visit != null) {
        VisitConfirmedSheet(
            visit = visit,
            onReview = { onAction(ScanMeAction.OnReviewVisitClick(it)) },
            onDismiss = { onAction(ScanMeAction.OnVisitSheetDismiss) },
        )
    }
}

@Composable
private fun Header(showBrightness: Boolean, onBack: () -> Unit) {
    val colors = KhazenaTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KhazenaIconButton(KhazenaIcons.ArrowLeftRegular, stringResource(CoreRes.string.back), onBack, style = IconButtonStyle.White)
        Text(
            stringResource(Res.string.scanme_title),
            style = KhazenaTheme.typography.headingH2.copy(fontSize = 30.sp),
            color = colors.textPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (showBrightness) {
            Row(
                Modifier.height(32.dp).clip(KhazenaRadius.pill).background(colors.surfaceCard).padding(start = 10.dp, end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painterResource(KhazenaIcons.Sun), null, Modifier.size(14.dp))
                Text(stringResource(Res.string.scanme_brightness).uppercase(), style = KhazenaTheme.typography.monoTagS, color = colors.textPrimary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun Content(member: Membership, state: ScanMeState, onAction: (ScanMeAction) -> Unit) {
    val mode = state.mode
    Column {
        MemberCard(member, state.daysLeft, mode == CardMode.Expired, Modifier.revealOnAppear(0))
        Spacer(Modifier.height(12.dp))
        QrCard(state, mode, Modifier.revealOnAppear(1))
        Spacer(Modifier.height(14.dp))
        AnimatedContent(targetState = mode, transitionSpec = { softReveal() }, label = "scanme-below") { shown ->
            when (shown) {
                CardMode.Live -> KhazenaInfoBanner(stringResource(Res.string.scanme_tip_live), icon = KhazenaIcons.CameraSlash)
                CardMode.Scanned -> KhazenaInfoBanner(stringResource(Res.string.scanme_tip_scanned), icon = KhazenaIcons.Info)
                CardMode.Expired -> RenewSection(member) { onAction(ScanMeAction.OnRenewClick) }
            }
        }
    }
}

// Figma "Member": violet while active, ink once expired.
@Composable
private fun MemberCard(member: Membership, daysLeft: Int, expired: Boolean, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val accent = if (expired) colors.blockEmber else colors.textOnDark
    Row(
        modifier.fillMaxWidth().clip(KhazenaRadius.card).background(if (expired) colors.blockInk else colors.blockViolet).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(52.dp).background(if (expired) colors.surfaceBackground else colors.surfaceCard, CircleShape).border(3.dp, colors.surfaceCard, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(member.initials, style = type.labelXLBold, color = if (expired) colors.textPrimary else colors.blockViolet, maxLines = 1)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(member.memberName, style = type.labelLBold, color = colors.textOnDark, maxLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(KhazenaIcons.Crown), null, Modifier.size(13.dp), tint = accent)
                val plan = member.plan.localized()
                Text(
                    if (expired) stringResource(Res.string.scanme_plan_expired, plan) else plan,
                    style = type.labelXSMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                    maxLines = 1,
                )
            }
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                stringResource(if (expired) Res.string.scanme_expired else Res.string.scanme_expires_in).uppercase(),
                style = type.monoTagS,
                color = colors.textOnDark,
                maxLines = 1,
            )
            if (expired) {
                Text(formatDate(member.expiresOn), style = type.labelSMedium.copy(fontWeight = FontWeight.Bold), color = colors.blockEmber, maxLines = 1)
            } else {
                Text(pluralStringResource(Res.plurals.scanme_days, daysLeft, daysLeft), style = type.headingH4.copy(fontSize = 16.sp), color = colors.textOnDark, maxLines = 1)
            }
        }
    }
}

// Figma "QR card": white while live, violet once scanned, ink when the membership has expired.
@Composable
private fun QrCard(state: ScanMeState, mode: CardMode, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val container by animateColorAsState(
        when (mode) {
            CardMode.Live -> colors.surfaceCard
            CardMode.Scanned -> colors.blockViolet
            CardMode.Expired -> colors.blockInk
        },
        tween(450),
        label = "qr-card",
    )
    val faded = mode != CardMode.Live || state.isGeneratingCode || state.code == null
    val qrAlpha by animateFloatAsState(if (faded) 0.18f else 1f, tween(300), label = "qr-alpha")
    Box(modifier.fillMaxWidth().height(420.dp).clip(KhazenaRadius.block).background(container), contentAlignment = Alignment.TopCenter) {
        Box(
            Modifier
                .padding(top = 28.dp)
                .size(278.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surfaceCard)
                .then(if (mode == CardMode.Live) Modifier.securityBorder() else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            MemberQr(
                data = state.code?.code ?: "khazena",
                modifier = Modifier
                    .size(232.dp)
                    .then(if (mode == CardMode.Expired) Modifier.blur(7.5.dp) else Modifier)
                    .alpha(qrAlpha),
            )
            AnimatedContent(
                targetState = when {
                    mode != CardMode.Live -> mode
                    faded -> null
                    else -> CardMode.Live
                },
                transitionSpec = { softReveal() },
                label = "qr-overlay",
            ) { overlay ->
                when (overlay) {
                    null -> Generating()
                    CardMode.Scanned -> ScannedBadge(state.scan?.storeName?.localized().orEmpty())
                    CardMode.Expired -> LockedBadge()
                    CardMode.Live -> Box(Modifier.size(1.dp))
                }
            }
        }
        if (mode != CardMode.Live) {
            StatusChip(
                label = stringResource(if (mode == CardMode.Scanned) Res.string.scanme_verified else Res.string.scanme_inactive),
                dot = if (mode == CardMode.Scanned) colors.statusVerified else colors.statusExpired,
                modifier = Modifier.padding(top = 17.dp),
            )
        }
        AnimatedContent(
            targetState = mode,
            transitionSpec = { softReveal() },
            label = "qr-below",
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 30.dp).padding(bottom = if (mode == CardMode.Live) 38.dp else 34.dp),
        ) { shown ->
            when (shown) {
                CardMode.Live -> BackupCode(state.code?.code)
                CardMode.Scanned -> CardMessage(
                    stringResource(Res.string.scanme_discount_verified, state.scan?.discountPercent ?: 0),
                    stringResource(Res.string.scanme_scanned_body),
                )
                CardMode.Expired -> CardMessage(stringResource(Res.string.scanme_expired_title), stringResource(Res.string.scanme_expired_body))
            }
        }
    }
}

// The QR the cashier scans: rounded dots and finder eyes with the Khazena mark in the middle (Figma "Member QR").
@Composable
private fun MemberQr(data: String, modifier: Modifier = Modifier) {
    val ink = KhazenaTheme.colors.blockInk
    val description = stringResource(Res.string.scanme_qr_description)
    val painter = rememberQrCodePainter(data, ink) {
        shapes {
            darkPixel = SeparateDots
            ball = QrBallShape.roundCorners(0.29f)
            frame = QrFrameShape.roundCorners(0.25f)
        }
        colors { dark = QrBrush.solid(ink) }
        // Clears the middle; the mark is drawn over it so it keeps the design's ink tile.
        logo {
            painter = ColorPainter(Color.Transparent)
            size = 0.26f
            padding = QrLogoPadding.Natural(0.05f)
            shape = QrLogoShape.roundCorners(0.3f)
        }
    }
    Box(modifier.semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Image(painter, null, Modifier.fillMaxSize())
        Box(Modifier.size(61.dp).background(ink, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
            Image(painterResource(KhazenaLogo.MarkOnInk), null, Modifier.size(30.dp, 34.dp))
        }
    }
}

// Figma's modules are separate rounded squares (9.2 of every 12.2dp) instead of qrose's joined blobs.
private object SeparateDots : QrPixelShape {
    override fun Path.path(size: Float, neighbors: Neighbors): Path = apply {
        val dot = size * 0.75f
        val inset = (size - dot) / 2
        addRoundRect(RoundRect(Rect(Offset(inset, inset), Size(dot, dot)), CornerRadius(dot / 3)))
    }
}

// "Security border (animated)": a colour sweep running round the code, so a screenshot is easy to tell apart.
private fun Modifier.securityBorder(): Modifier = composed {
    val colors = KhazenaTheme.colors
    val angle by rememberInfiniteTransition(label = "security-border").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3_000, easing = LinearEasing), RepeatMode.Restart),
        label = "security-border-angle",
    )
    val sweep = listOf(colors.blockViolet, colors.blockSun, colors.blockEmber, colors.blockViolet)
    drawWithContent {
        drawContent()
        val stroke = 4.dp.toPx()
        val radius = 20.dp.toPx()
        val ring = Path().apply {
            fillType = PathFillType.EvenOdd
            addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(radius)))
            addRoundRect(RoundRect(Rect(Offset(stroke, stroke), Size(size.width - stroke * 2, size.height - stroke * 2)), CornerRadius(radius - stroke)))
        }
        // Rotating a sweep gradient inside the ring moves the colours without turning the frame itself.
        clipPath(ring) { rotate(angle) { drawCircle(Brush.sweepGradient(sweep, center), radius = size.maxDimension) } }
    }
}

@Composable
private fun Generating() = Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Spinner()
    Text(stringResource(Res.string.scanme_generating), style = KhazenaTheme.typography.labelMSemiBold, color = KhazenaTheme.colors.textPrimary)
}

@Composable
private fun Spinner() {
    val colors = KhazenaTheme.colors
    val angle by rememberInfiniteTransition(label = "spinner").animateFloat(
        0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "spinner-angle",
    )
    Canvas(Modifier.size(44.dp).rotate(angle)) {
        val stroke = 5.dp.toPx()
        drawCircle(colors.surfaceBackground, style = Stroke(stroke))
        drawArc(colors.blockInk, -90f, 100f, useCenter = false, style = Stroke(stroke, cap = StrokeCap.Round))
    }
}

@Composable
private fun ScannedBadge(storeName: String) = Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
    val colors = KhazenaTheme.colors
    Box(Modifier.size(84.dp).background(colors.blockSun, CircleShape).border(5.dp, colors.surfaceCard, CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(KhazenaIcons.Check), null, Modifier.size(36.dp), tint = colors.textPrimary)
    }
    Text(stringResource(Res.string.scanme_scanned_by, storeName), style = KhazenaTheme.typography.labelPrice, color = colors.textPrimary)
}

@Composable
private fun LockedBadge() = Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
    val colors = KhazenaTheme.colors
    Box(Modifier.size(96.dp).background(colors.blockInk, CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(KhazenaIcons.Lock), null, Modifier.size(40.dp), tint = colors.textOnDark)
    }
    Text(
        stringResource(Res.string.scanme_qr_locked).uppercase(),
        style = KhazenaTheme.typography.monoTag.copy(letterSpacing = 0.72.sp),
        color = colors.textOnDark,
        maxLines = 1,
        modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockInk).padding(horizontal = 14.dp, vertical = 7.dp),
    )
}

@Composable
private fun StatusChip(label: String, dot: Color, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Row(
        modifier.height(24.dp).clip(KhazenaRadius.pill).background(colors.surfaceCard).padding(start = 9.dp, end = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(dot, CircleShape))
        Text(label.uppercase(), style = KhazenaTheme.typography.monoTagS, color = colors.textPrimary, maxLines = 1)
    }
}

// Typed by the cashier when the camera can't read the QR.
@Composable
private fun BackupCode(code: String?) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        Modifier.height(34.dp).clip(KhazenaRadius.pill).background(colors.blockSun).padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(Res.string.scanme_code).uppercase(), style = type.monoTagS.copy(letterSpacing = 0.66.sp), color = colors.textPrimary)
        AnimatedContent(targetState = code ?: "•••• · •••• · ••", transitionSpec = { softReveal() }, label = "backup-code") { shown ->
            Text(shown, style = type.monoTag.copy(fontSize = 15.sp, letterSpacing = 0.3.sp), color = colors.textPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun CardMessage(title: String, body: String) = Column(
    Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
) {
    val colors = KhazenaTheme.colors
    Text(title, style = KhazenaTheme.typography.headingH4, color = colors.textOnDark, textAlign = TextAlign.Center)
    Text(body, style = KhazenaTheme.typography.bodyS, color = colors.textOnDark, textAlign = TextAlign.Center)
}

@Composable
private fun RenewSection(member: Membership, onRenew: () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    KhazenaButton(stringResource(Res.string.scanme_renew), onRenew, Modifier.fillMaxWidth(), icon = KhazenaIcons.ArrowsClockwise)
    member.renewal?.let { offer ->
        Text(
            stringResource(Res.string.scanme_renew_offer, offer.plan.localized(), formatIqd(offer.priceIqd), offer.discountPercent).uppercase(),
            style = KhazenaTheme.typography.monoTagS.copy(letterSpacing = 0.22.sp),
            color = KhazenaTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Skeleton() = KhazenaShimmer(stringResource(CoreRes.string.loading)) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        KhazenaSkeleton(Modifier.fillMaxWidth().height(76.dp), KhazenaRadius.card)
        KhazenaSkeleton(Modifier.fillMaxWidth().height(420.dp), KhazenaRadius.block)
        KhazenaSkeleton(Modifier.fillMaxWidth().height(64.dp), KhazenaRadius.card)
    }
}
