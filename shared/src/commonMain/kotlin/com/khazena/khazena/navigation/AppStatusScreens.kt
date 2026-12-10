package com.khazena.khazena.navigation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaLogo
import com.khazena.khazena.core.designsystem.revealOnAppear
import khazena.core.presentation.generated.resources.close
import khazena.shared.generated.resources.Res
import khazena.shared.generated.resources.error_body
import khazena.shared.generated.resources.error_go_home
import khazena.shared.generated.resources.error_kicker
import khazena.shared.generated.resources.error_title
import khazena.shared.generated.resources.maintenance_back_at
import khazena.shared.generated.resources.maintenance_kicker
import khazena.shared.generated.resources.maintenance_membership
import khazena.shared.generated.resources.maintenance_receipts
import khazena.shared.generated.resources.maintenance_safe
import khazena.shared.generated.resources.maintenance_savings
import khazena.shared.generated.resources.maintenance_soon
import khazena.shared.generated.resources.maintenance_title
import khazena.shared.generated.resources.maintenance_try_again
import khazena.shared.generated.resources.maintenance_updates
import khazena.shared.generated.resources.update_benefit_offers
import khazena.shared.generated.resources.update_benefit_offers_body
import khazena.shared.generated.resources.update_benefit_safer
import khazena.shared.generated.resources.update_benefit_safer_body
import khazena.shared.generated.resources.update_benefit_scan
import khazena.shared.generated.resources.update_benefit_scan_body
import khazena.shared.generated.resources.update_later
import khazena.shared.generated.resources.update_now
import khazena.shared.generated.resources.update_optional_kicker
import khazena.shared.generated.resources.update_optional_title
import khazena.shared.generated.resources.update_required_body
import khazena.shared.generated.resources.update_required_kicker
import khazena.shared.generated.resources.update_required_note
import khazena.shared.generated.resources.update_required_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import khazena.core.presentation.generated.resources.Res as CoreRes

/** Figma 08a: this version is no longer supported. Blocks the app until the member updates. */
@Composable
internal fun UpdateRequiredScreen(currentVersion: String, latestVersion: String, onUpdate: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    StatusScaffold(
        art = { UpdateArt(currentVersion, latestVersion, it) },
        kicker = stringResource(Res.string.update_required_kicker),
        kickerColor = colors.blockEmber,
        title = stringResource(Res.string.update_required_title),
        body = stringResource(Res.string.update_required_body),
        extra = { Benefits(it) },
    ) {
        KhazenaButton(stringResource(Res.string.update_now), onUpdate, Modifier.fillMaxWidth(), icon = KhazenaIcons.ArrowUpBold)
        Text(stringResource(Res.string.update_required_note), style = type.labelXSMedium, color = colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

/** Figma 08b: a newer version is out; Later keeps using this one. */
@Composable
internal fun UpdateAvailableSheet(currentVersion: String, latestVersion: String, onUpdate: () -> Unit, onLater: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    KhazenaBottomSheet(onDismiss = onLater) {
        val sheet = this
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(Res.string.update_optional_kicker, latestVersion).uppercase(), style = type.monoKicker, color = colors.textSecondary)
                Text(stringResource(Res.string.update_optional_title), style = type.headingH2Tight, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            }
            KhazenaIconButton(KhazenaIcons.X, stringResource(CoreRes.string.close), { sheet.hide(onLater) }, style = IconButtonStyle.White)
        }
        UpdateArt(currentVersion, latestVersion, Modifier.height(150.dp))
        Benefits()
        KhazenaButton(stringResource(Res.string.update_now), { sheet.hide(onUpdate) }, Modifier.fillMaxWidth(), icon = KhazenaIcons.ArrowUpBold)
        KhazenaButton(stringResource(Res.string.update_later), { sheet.hide(onLater) }, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary)
    }
}

/** Figma 08c: a planned outage. Try again re-checks the status. */
@Composable
internal fun MaintenanceScreen(backAt: String, onTryAgain: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    StatusScaffold(
        art = { MaintenanceArt(it) },
        kicker = stringResource(Res.string.maintenance_kicker),
        kickerColor = colors.blockEmber,
        title = stringResource(Res.string.maintenance_title),
        body = stringResource(Res.string.maintenance_back_at, backAt),
        extra = { modifier ->
            Column(
                modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(Res.string.maintenance_safe), style = type.labelLBold, color = colors.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SafeChip(KhazenaIcons.CreditCardBold, stringResource(Res.string.maintenance_membership))
                    SafeChip(KhazenaIcons.ReceiptBold, stringResource(Res.string.maintenance_receipts))
                    SafeChip(KhazenaIcons.ShieldCheck, stringResource(Res.string.maintenance_savings))
                }
            }
        },
    ) {
        KhazenaButton(stringResource(Res.string.maintenance_try_again), onTryAgain, Modifier.fillMaxWidth(), variant = ButtonVariant.Dark, icon = KhazenaIcons.ArrowsClockwise)
        Text(stringResource(Res.string.maintenance_updates), style = type.labelXSMedium, color = colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

/** Figma 08d: something failed on our side; Go to Home or close to carry on. */
@Composable
internal fun SomethingWentWrongScreen(onClose: () -> Unit, onGoHome: () -> Unit) {
    val colors = KhazenaTheme.colors
    StatusScaffold(
        art = { ErrorArt(it) },
        kicker = stringResource(Res.string.error_kicker),
        kickerColor = colors.blockEmber,
        title = stringResource(Res.string.error_title),
        body = stringResource(Res.string.error_body),
        onClose = onClose,
    ) {
        KhazenaButton(stringResource(Res.string.error_go_home), onGoHome, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary, icon = KhazenaIcons.House)
    }
}

@Composable
private fun StatusScaffold(
    art: @Composable (Modifier) -> Unit,
    kicker: String,
    kickerColor: Color,
    title: String,
    body: String,
    onClose: (() -> Unit)? = null,
    extra: @Composable (Modifier) -> Unit = {},
    actions: @Composable () -> Unit,
) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    // Drawn over the nav host, so back and taps must stop here: back closes the dismissible error and is ignored otherwise.
    NavigationBackHandler(state = rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = { onClose?.invoke() })
    Column(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {}
            .background(colors.surfaceBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = KhazenaSpacing.screenMargin),
    ) {
        if (onClose != null) {
            KhazenaIconButton(KhazenaIcons.X, stringResource(CoreRes.string.close), onClose, Modifier.padding(vertical = 8.dp), style = IconButtonStyle.White)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = if (onClose == null) 24.dp else 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            art(Modifier.revealOnAppear(0).height(190.dp))
            Column(Modifier.revealOnAppear(1), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(kicker.uppercase(), style = type.monoKicker, color = kickerColor)
                Text(title, style = type.headingH1, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                Text(body, style = type.bodyM, color = colors.textSecondary)
            }
            extra(Modifier.revealOnAppear(2))
        }
        Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { actions() }
    }
}

@Composable
private fun Benefits(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val rows = listOf(
        Triple(KhazenaIcons.ScanBold, Res.string.update_benefit_scan to Res.string.update_benefit_scan_body, colors.blockSun),
        Triple(KhazenaIcons.TagBold, Res.string.update_benefit_offers to Res.string.update_benefit_offers_body, colors.blockEmber),
        Triple(KhazenaIcons.ShieldCheck, Res.string.update_benefit_safer to Res.string.update_benefit_safer_body, colors.blockViolet),
    )
    Column(modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(horizontal = 14.dp)) {
        rows.forEachIndexed { index, (icon, texts, tint) ->
            if (index > 0) HorizontalDivider(thickness = 1.dp, color = colors.borderDefault)
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(tint), contentAlignment = Alignment.Center) {
                    Icon(painterResource(icon), null, Modifier.size(16.dp), tint = if (tint == colors.blockSun) colors.textPrimary else colors.textOnDark)
                }
                Column {
                    Text(stringResource(texts.first), style = KhazenaTheme.typography.labelMSemiBold, color = colors.textPrimary)
                    Text(stringResource(texts.second), style = KhazenaTheme.typography.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun SafeChip(icon: DrawableResource, label: String) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.clip(KhazenaRadius.pill).background(colors.statusSuccessTint).padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(12.dp), tint = colors.statusSuccess)
        Text(label, style = KhazenaTheme.typography.labelXSMedium, color = colors.statusSuccess)
    }
}

// Figma 08a/08b: a violet panel with an ember sun, the K app on a phone, a sun upgrade arrow and a "v1.0 → v1.2" tag.
@Composable
private fun UpdateArt(current: String, latest: String, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.fillMaxWidth().clip(KhazenaRadius.hero).background(colors.blockViolet)) {
        Box(Modifier.align(Alignment.TopEnd).offset(x = 40.dp, y = (-40).dp).size(170.dp).background(colors.blockEmber, CircleShape))
        Box(Modifier.align(Alignment.BottomStart).offset(22.dp, (-24).dp).size(18.dp, 8.dp).background(colors.blockSun, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.CenterStart).offset(30.dp, 10.dp).size(10.dp, 6.dp).background(colors.surfaceCard, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.BottomEnd).offset((-22).dp, (-24).dp).size(14.dp, 7.dp).background(colors.blockInk, KhazenaRadius.pill))
        Box(
            Modifier.align(Alignment.Center).rotate(-12f).size(width = 86.dp, height = 150.dp).clip(RoundedCornerShape(20.dp)).background(colors.blockInk).padding(6.dp),
        ) {
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(15.dp)).background(colors.blockEmber), contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Image(painterResource(KhazenaLogo.MarkOnEmber), null, Modifier.size(width = 34.dp, height = 38.dp))
            }
        }
        Box(
            Modifier.align(Alignment.Center).offset(x = 52.dp, y = 22.dp).size(56.dp).background(colors.blockSun, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.ArrowUpBold), null, Modifier.size(24.dp), tint = colors.textPrimary)
        }
        Text(
            "v$current → v$latest",
            style = KhazenaTheme.typography.monoTagS,
            color = colors.textPrimary,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(16.dp, 18.dp)
                .rotate(-6f)
                .clip(KhazenaRadius.pill)
                .background(colors.surfaceCard)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

// Figma 08c: a sun panel with a striped roadblock, the K app tile and a wrench badge, plus a "Be back soon" tag.
@Composable
private fun MaintenanceArt(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.fillMaxWidth().clip(KhazenaRadius.hero).background(colors.blockSun)) {
        Box(Modifier.align(Alignment.BottomStart).offset(x = (-30).dp, y = 50.dp).size(150.dp).background(colors.blockEmber, CircleShape))
        Box(Modifier.align(Alignment.TopStart).offset(22.dp, 22.dp).size(18.dp, 7.dp).background(colors.blockInk, KhazenaRadius.pill))
        Box(Modifier.align(Alignment.TopEnd).offset((-60).dp, 18.dp).size(56.dp).clip(RoundedCornerShape(16.dp)).background(colors.blockEmber), contentAlignment = Alignment.Center) {
            androidx.compose.foundation.Image(painterResource(KhazenaLogo.MarkOnEmber), null, Modifier.size(width = 24.dp, height = 27.dp))
        }
        Box(Modifier.align(Alignment.TopEnd).offset((-14).dp, 34.dp).size(40.dp).background(colors.blockViolet, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.WrenchBold), null, Modifier.size(18.dp), tint = colors.textOnViolet)
        }
        Row(
            Modifier.align(Alignment.Center).offset(y = 16.dp).rotate(-14f).size(width = 180.dp, height = 42.dp).clip(RoundedCornerShape(10.dp)).background(colors.surfaceCard),
        ) {
            repeat(7) { Box(Modifier.weight(1f).fillMaxSize().background(if (it % 2 == 0) colors.blockInk else colors.surfaceCard)) }
        }
        Text(
            stringResource(Res.string.maintenance_soon).uppercase(),
            style = KhazenaTheme.typography.monoTagS,
            color = colors.textOnDark,
            modifier = Modifier.align(Alignment.BottomEnd).offset((-18).dp, (-18).dp).clip(KhazenaRadius.pill).background(colors.blockInk).padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

// Figma 08d: an ink panel with an ember sun, two torn receipts and a sun warning badge.
@Composable
private fun ErrorArt(modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(modifier.fillMaxWidth().clip(KhazenaRadius.hero).background(colors.blockInk)) {
        Box(Modifier.align(Alignment.TopEnd).offset(x = 40.dp, y = (-50).dp).size(160.dp).background(colors.blockEmber, CircleShape))
        Box(Modifier.align(Alignment.BottomStart).offset(x = (-40).dp, y = 40.dp).size(110.dp).background(colors.blockEmber, CircleShape))
        Box(Modifier.align(Alignment.TopStart).offset(22.dp, 22.dp).size(18.dp, 7.dp).background(colors.blockSun, KhazenaRadius.pill))
        listOf(-14f to (-42).dp, 10f to 42.dp).forEach { (angle, x) ->
            Column(
                Modifier.align(Alignment.Center).offset(x = x).rotate(angle).size(width = 84.dp, height = 110.dp).clip(RoundedCornerShape(10.dp)).background(colors.surfaceBackground).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.fillMaxWidth(0.8f).height(6.dp).background(colors.blockEmber, KhazenaRadius.pill))
                Box(Modifier.fillMaxWidth().height(6.dp).background(colors.borderStrong, KhazenaRadius.pill))
                Box(Modifier.fillMaxWidth(0.6f).height(6.dp).background(colors.borderStrong, KhazenaRadius.pill))
                Spacer(Modifier.weight(1f))
                Box(Modifier.fillMaxWidth(0.7f).height(6.dp).background(colors.blockEmber, KhazenaRadius.pill))
            }
        }
        Box(Modifier.align(Alignment.Center).offset(x = 62.dp, y = 40.dp).size(48.dp).background(colors.blockSun, CircleShape), contentAlignment = Alignment.Center) {
            Text("!", style = KhazenaTheme.typography.headingH2, color = colors.textPrimary)
        }
    }
}
