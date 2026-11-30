package com.khazena.khazena.core.presentation.share

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSize
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.rememberThrottledClick
import com.khazena.khazena.core.presentation.system.rememberShareLauncher
import khazena.core.presentation.generated.resources.Res
import khazena.core.presentation.generated.resources.cancel
import khazena.core.presentation.generated.resources.share_copy_link
import khazena.core.presentation.generated.resources.share_kicker
import khazena.core.presentation.generated.resources.share_mail
import khazena.core.presentation.generated.resources.share_messages
import khazena.core.presentation.generated.resources.share_more
import khazena.core.presentation.generated.resources.share_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Figma "Overlay · Share sheet": Messages and Mail send [text], Copy link copies [link] alone, More opens the system sheet.
@Composable
fun ShareSheet(subject: String, text: String, link: String, onLinkCopied: () -> Unit, onDismiss: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val launcher = rememberShareLauncher()
    @Suppress("DEPRECATION") // LocalClipboard needs a platform ClipEntry; the text manager is the common path for now.
    val clipboard = LocalClipboardManager.current
    KhazenaBottomSheet(onDismiss = onDismiss) {
        // Slide the sheet away first so a system screen (Messages, Mail, the share menu) opens over the page, not over this sheet.
        fun then(action: () -> Unit) = hide {
            onDismiss()
            action()
        }
        Column(Modifier.padding(top = 3.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                stringResource(Res.string.share_kicker).uppercase(),
                style = type.monoKicker.copy(fontSize = 12.sp, letterSpacing = 0.06.em),
                color = colors.textSecondary,
            )
            Text(
                stringResource(Res.string.share_title),
                style = type.headingH3.copy(fontSize = 24.sp, letterSpacing = 0.sp),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Target(KhazenaIcons.ChatLine, stringResource(Res.string.share_messages), colors.actionPrimary, colors.textOnDark) {
                then { launcher.messages(text) }
            }
            Target(KhazenaIcons.EnvelopeLine, stringResource(Res.string.share_mail), colors.blockViolet, colors.textOnDark) {
                then { launcher.mail(subject, text) }
            }
            Target(KhazenaIcons.LinkLine, stringResource(Res.string.share_copy_link), colors.blockSun, colors.textPrimary) {
                then {
                    clipboard.setText(AnnotatedString(link))
                    onLinkCopied()
                }
            }
            Target(KhazenaIcons.DotsLine, stringResource(Res.string.share_more), colors.surfaceCard, colors.textPrimary) {
                then { launcher.more(text) }
            }
        }
        val interaction = remember { MutableInteractionSource() }
        Box(
            Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .height(KhazenaSize.button)
                .pressScale(interaction)
                .clip(KhazenaRadius.pill)
                .background(colors.surfaceCard)
                .clickable(interaction, LocalIndication.current, role = Role.Button, onClick = rememberThrottledClick(onClick = { hide(onDismiss) })),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(Res.string.cancel), style = type.buttonL, color = colors.textPrimary)
        }
    }
}

@Composable
private fun Target(icon: DrawableResource, label: String, tile: Color, tint: Color, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        Modifier
            .width(76.dp)
            .pressScale(interaction)
            .clickable(interaction, null, role = Role.Button, onClick = rememberThrottledClick(onClick)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(64.dp).clip(KhazenaRadius.tile).background(tile), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(26.dp), tint = tint)
        }
        Text(label, style = KhazenaTheme.typography.labelXSMedium.copy(fontWeight = FontWeight.SemiBold), color = KhazenaTheme.colors.textPrimary, maxLines = 1)
    }
}
