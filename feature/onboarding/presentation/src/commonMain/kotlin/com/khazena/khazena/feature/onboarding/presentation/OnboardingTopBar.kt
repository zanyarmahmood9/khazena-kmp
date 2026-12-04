package com.khazena.khazena.feature.onboarding.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.domain.language.AppLanguage
import com.khazena.khazena.core.presentation.language.badge
import com.khazena.khazena.core.presentation.language.nativeName
import khazena.core.presentation.generated.resources.app_language
import khazena.core.presentation.generated.resources.Res as CoreRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.khazena.khazena.core.designsystem.CapFontScale
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.designsystem.TOP_BAR_MAX_FONT_SCALE
import com.khazena.khazena.core.designsystem.component.KhazenaLogo
import com.khazena.khazena.core.designsystem.component.KhazenaWordmark
import khazena.feature.onboarding.presentation.generated.resources.Res
import khazena.feature.onboarding.presentation.generated.resources.skip
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal const val ONBOARDING_STEPS = 3

@Composable
internal fun OnboardingTopBar(
    step: Int,
    onSkip: (() -> Unit)?,
    skipLabel: StringResource = Res.string.skip,
    language: AppLanguage? = null,
    onLanguageClick: (() -> Unit)? = null,
) {
    val colors = KhazenaTheme.colors
    CapFontScale(TOP_BAR_MAX_FONT_SCALE) {
        Box(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = KhazenaSpacing.screenMargin)) {
            Row(
                Modifier.align(Alignment.CenterStart).clearAndSetSemantics {},
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                repeat(ONBOARDING_STEPS) { index ->
                    val width by animateDpAsState(if (index == step) 28.dp else 8.dp, tween(durationMillis = 450, easing = FastOutSlowInEasing))
                    val color by animateColorAsState(if (index == step) colors.textPrimary else colors.borderStrong, tween(durationMillis = 450))
                    Box(Modifier.size(width, 8.dp).background(color, KhazenaRadius.pill))
                }
            }
            Row(
                Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painterResource(KhazenaLogo.MarkOnPaper), null, Modifier.width(16.dp).height(18.dp))
                KhazenaWordmark(KhazenaTheme.typography.wordmarkS, colors.textPrimary)
            }
            Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
                if (language != null && onLanguageClick != null) LanguagePill(language, onLanguageClick)
                if (onSkip != null) {
                    Text(
                        stringResource(skipLabel),
                        style = KhazenaTheme.typography.labelMSemiBold.copy(textDecoration = TextDecoration.Underline),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(8.dp).textClickable(onClick = onSkip),
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguagePill(language: AppLanguage, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val label = stringResource(CoreRes.string.app_language)
    Row(
        Modifier
            .clip(KhazenaRadius.pill)
            .background(colors.surfaceCard)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = "$label: ${language.nativeName}" }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(KhazenaIcons.GlobeBold), null, Modifier.size(14.dp), tint = colors.textPrimary)
        AnimatedContent(language.badge, transitionSpec = { fadeIn() togetherWith fadeOut() }) {
            Text(it, style = KhazenaTheme.typography.monoTag, color = colors.textPrimary)
        }
    }
}
