package com.khazena.khazena.feature.review.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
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
import com.khazena.khazena.core.designsystem.clearFocusOnTap
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaInfoBanner
import com.khazena.khazena.core.designsystem.component.KhazenaReviewArt
import com.khazena.khazena.core.designsystem.component.KhazenaSkeletonList
import com.khazena.khazena.core.designsystem.component.KhazenaStarTile
import com.khazena.khazena.core.designsystem.component.KhazenaStars
import com.khazena.khazena.core.designsystem.rememberHapticClick
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.designsystem.softReveal
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.demoPhoto
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.LoadStateContent
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.MessageToastState
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.review.domain.PriceCheck
import com.khazena.khazena.feature.review.domain.REVIEW_MAX_LENGTH
import com.khazena.khazena.feature.review.domain.ReviewableVisit
import khazena.core.presentation.generated.resources.close
import khazena.core.presentation.generated.resources.loading
import khazena.feature.review.presentation.generated.resources.Res
import khazena.feature.review.presentation.generated.resources.review_back_home
import khazena.feature.review.presentation.generated.resources.review_how_was_it
import khazena.feature.review.presentation.generated.resources.review_just_now
import khazena.feature.review.presentation.generated.resources.review_optional
import khazena.feature.review.presentation.generated.resources.review_posted_as
import khazena.feature.review.presentation.generated.resources.review_price_different
import khazena.feature.review.presentation.generated.resources.review_price_matched
import khazena.feature.review.presentation.generated.resources.review_price_private
import khazena.feature.review.presentation.generated.resources.review_price_question
import khazena.feature.review.presentation.generated.resources.review_price_sub
import khazena.feature.review.presentation.generated.resources.review_price_title
import khazena.feature.review.presentation.generated.resources.review_prices_matched_badge
import khazena.feature.review.presentation.generated.resources.review_rating_1
import khazena.feature.review.presentation.generated.resources.review_rating_2
import khazena.feature.review.presentation.generated.resources.review_rating_3
import khazena.feature.review.presentation.generated.resources.review_rating_4
import khazena.feature.review.presentation.generated.resources.review_rating_5
import khazena.feature.review.presentation.generated.resources.review_rating_label
import khazena.feature.review.presentation.generated.resources.review_rating_of_five
import khazena.feature.review.presentation.generated.resources.review_saved_percent
import khazena.feature.review.presentation.generated.resources.review_see_all
import khazena.feature.review.presentation.generated.resources.review_submit
import khazena.feature.review.presentation.generated.resources.review_submit_report
import khazena.feature.review.presentation.generated.resources.review_submitting
import khazena.feature.review.presentation.generated.resources.review_tap_to_rate
import khazena.feature.review.presentation.generated.resources.review_text_count
import khazena.feature.review.presentation.generated.resources.review_text_hint
import khazena.feature.review.presentation.generated.resources.review_text_title
import khazena.feature.review.presentation.generated.resources.review_thanks_body
import khazena.feature.review.presentation.generated.resources.review_thanks_price_info
import khazena.feature.review.presentation.generated.resources.review_thanks_report_info
import khazena.feature.review.presentation.generated.resources.review_thanks_title
import khazena.feature.review.presentation.generated.resources.review_title
import khazena.feature.review.presentation.generated.resources.review_verified_visit
import khazena.feature.review.presentation.generated.resources.review_visit_line
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import khazena.core.presentation.generated.resources.Res as CoreRes

private val RatingLabels = listOf(
    Res.string.review_rating_1,
    Res.string.review_rating_2,
    Res.string.review_rating_3,
    Res.string.review_rating_4,
    Res.string.review_rating_5,
)

@Composable
fun WriteReviewRoot(
    onClose: () -> Unit,
    onSeeAllReviews: () -> Unit,
    onBackToHome: () -> Unit,
    viewModel: WriteReviewViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is WriteReviewEvent.ShowMessage -> toast.show(event.message)
        }
    }
    WriteReviewScreen(state, toast) { action ->
        when (action) {
            WriteReviewAction.OnCloseClick -> onClose()
            WriteReviewAction.OnSeeAllReviewsClick -> onSeeAllReviews()
            WriteReviewAction.OnBackToHomeClick -> onBackToHome()
            else -> Unit
        }
        viewModel.onAction(action)
    }
}

@Composable
fun WriteReviewScreen(state: WriteReviewState, toastState: MessageToastState, onAction: (WriteReviewAction) -> Unit) {
    val colors = KhazenaTheme.colors
    Box(Modifier.fillMaxSize().background(colors.surfaceBackground).clearFocusOnTap()) {
        Column(Modifier.fillMaxSize().imePadding()) {
            AnimatedVisibility(!state.isSubmitted, enter = fadeIn(), exit = fadeOut() + shrinkVertically()) {
                TopBar(onClose = { onAction(WriteReviewAction.OnCloseClick) })
            }
            LoadStateContent(
                state = state.visit.content,
                onRetry = { onAction(WriteReviewAction.OnRetry) },
                empty = {},
                modifier = Modifier.weight(1f),
                loading = { Box(Modifier.padding(KhazenaSpacing.screenMargin)) { KhazenaSkeletonList(stringResource(CoreRes.string.loading)) } },
            ) { visit ->
                AnimatedContent(
                    targetState = state.isSubmitted,
                    transitionSpec = { softReveal() },
                    contentAlignment = Alignment.TopCenter,
                    label = "review-step",
                ) { submitted ->
                    if (submitted) ThanksContent(visit, state, onAction) else FormContent(visit, state, onAction)
                }
            }
        }
        MessageToastHost(toastState, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 120.dp))
    }
}

// Figma 07c: a round close on the start side and the title centred on the screen.
@Composable
private fun TopBar(onClose: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = KhazenaSpacing.screenMargin).padding(top = 14.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        KhazenaIconButton(
            KhazenaIcons.X,
            stringResource(CoreRes.string.close),
            onClose,
            Modifier.align(Alignment.CenterStart),
            style = IconButtonStyle.Outlined,
        )
        Text(
            stringResource(Res.string.review_title),
            style = KhazenaTheme.typography.headingH4.copy(fontSize = 20.sp),
            color = KhazenaTheme.colors.textPrimary,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 56.dp).semantics { heading() },
        )
    }
}

// ---------- Write (Figma 07c, 07d) ----------

@Composable
private fun FormContent(visit: ReviewableVisit, state: WriteReviewState, onAction: (WriteReviewAction) -> Unit) {
    val colors = KhazenaTheme.colors
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = KhazenaSpacing.screenMargin).padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            VisitCard(visit, Modifier.revealOnAppear(0))
            RatingCard(state.rating, { onAction(WriteReviewAction.OnRatingClick(it)) }, Modifier.revealOnAppear(1))
            if (visit.hasMenu) PriceCheckCard(state.priceCheck, { onAction(WriteReviewAction.OnPriceCheckClick(it)) }, Modifier.revealOnAppear(2))
            CommentCard(state.text, { onAction(WriteReviewAction.OnTextChange(it)) }, Modifier.revealOnAppear(3))
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.surfaceCard.copy(alpha = 0.94f))
                .navigationBarsPadding()
                .padding(start = KhazenaSpacing.screenMargin, end = KhazenaSpacing.screenMargin, top = 14.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val label = when {
                state.isSubmitting -> Res.string.review_submitting
                state.priceCheck == PriceCheck.Different -> Res.string.review_submit_report
                else -> Res.string.review_submit
            }
            KhazenaButton(
                text = stringResource(label),
                onClick = { onAction(WriteReviewAction.OnSubmitClick) },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canSubmit,
            )
            Text(
                stringResource(Res.string.review_posted_as, visit.memberName),
                style = KhazenaTheme.typography.labelXSMedium.copy(fontSize = 11.sp),
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, padding: Int = 18, content: @Composable () -> Unit) = Box(
    modifier.fillMaxWidth().clip(KhazenaRadius.card).background(KhazenaTheme.colors.surfaceCard).padding(padding.dp),
) { content() }

@Composable
private fun VisitCard(visit: ReviewableVisit, modifier: Modifier = Modifier) = Card(modifier, padding = 14) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        StoreLogo(visit)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(visit.storeName.localized(), style = type.labelLBold, color = colors.textPrimary, maxLines = 1)
            Text(
                stringResource(Res.string.review_visit_line, visit.visitedAt.localized(), formatIqd(visit.paidIqd)),
                style = type.bodyS.copy(fontSize = 12.sp),
                color = colors.textSecondary,
            )
            Badge(stringResource(Res.string.review_verified_visit), KhazenaIcons.ShieldCheck, tinted = true)
        }
    }
}

@Composable
private fun StoreLogo(visit: ReviewableVisit) {
    val colors = KhazenaTheme.colors
    val shape = RoundedCornerShape(14.6.dp)
    val logo = visit.logoKey?.let(::demoPhoto)
    Box(Modifier.size(52.dp).clip(shape).background(colors.blockInk), contentAlignment = Alignment.Center) {
        if (logo != null) {
            Image(painterResource(logo), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Text(visit.storeName.localized().take(1), style = KhazenaTheme.typography.headingH4, color = colors.textOnDark)
        }
    }
}

// The cream mono badge from 07c/07e: a coloured icon and an uppercase label.
@Composable
private fun Badge(label: String, icon: DrawableResource, tinted: Boolean = false) {
    val colors = KhazenaTheme.colors
    Row(
        Modifier.height(24.dp).clip(KhazenaRadius.pill).background(colors.surfaceBackground).padding(start = 9.dp, end = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (tinted) {
            Icon(painterResource(icon), null, Modifier.size(12.dp), tint = colors.statusVerified)
        } else {
            Image(painterResource(icon), null, Modifier.size(12.dp))
        }
        Text(label.uppercase(), style = KhazenaTheme.typography.monoTagS, color = colors.textPrimary, maxLines = 1)
    }
}

@Composable
private fun RatingCard(rating: Int, onRate: (Int) -> Unit, modifier: Modifier = Modifier) = Card(modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(Res.string.review_how_was_it), style = type.labelLBold.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { value ->
                KhazenaStarTile(
                    selected = value <= rating,
                    contentDescription = stringResource(Res.string.review_rating_of_five, value),
                    onClick = { onRate(value) },
                )
            }
        }
        AnimatedContent(targetState = rating, transitionSpec = { softReveal() }, label = "rating-label") { shown ->
            if (shown == 0) {
                Text(stringResource(Res.string.review_tap_to_rate), style = type.labelXSMedium, color = colors.textSecondary)
            } else {
                Text(
                    stringResource(Res.string.review_rating_label, stringResource(RatingLabels[shown - 1]).uppercase(), shown),
                    style = type.monoTagS.copy(fontSize = 12.sp),
                    color = colors.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun PriceCheckCard(answer: PriceCheck?, onAnswer: (PriceCheck) -> Unit, modifier: Modifier = Modifier) = Card(modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(colors.blockSun, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(painterResource(KhazenaIcons.Receipt), null, Modifier.size(19.dp), tint = colors.textPrimary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(Res.string.review_price_title), style = type.labelLBold.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                Text(stringResource(Res.string.review_price_sub), style = type.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary)
            }
        }
        Text(stringResource(Res.string.review_price_question), style = type.labelMSemiBold.copy(fontWeight = FontWeight.Medium), color = colors.textPrimary)
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PriceOption(stringResource(Res.string.review_price_matched), KhazenaIcons.Check, answer == PriceCheck.Matched) { onAnswer(PriceCheck.Matched) }
            PriceOption(stringResource(Res.string.review_price_different), KhazenaIcons.X, answer == PriceCheck.Different) { onAnswer(PriceCheck.Different) }
        }
        AnimatedVisibility(answer == PriceCheck.Different, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            Row(
                Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.statusPendingTint).padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(painterResource(KhazenaIcons.Lock), null, Modifier.padding(top = 1.dp).size(15.dp), tint = colors.textPrimary)
                Text(stringResource(Res.string.review_price_private), style = type.bodyS.copy(fontSize = 12.sp, lineHeight = 17.sp), color = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun RowScope.PriceOption(label: String, icon: DrawableResource, selected: Boolean, onClick: () -> Unit) {
    val colors = KhazenaTheme.colors
    val container by animateColorAsState(if (selected) colors.actionSelected else colors.actionSecondary, label = "price-option")
    val content by animateColorAsState(if (selected) colors.actionOnSelected else colors.textPrimary, label = "price-option-content")
    Row(
        Modifier
            .weight(1f)
            .height(44.dp)
            .clip(KhazenaRadius.pill)
            .background(container)
            .selectable(selected = selected, role = Role.RadioButton, onClick = rememberHapticClick(haptic = !selected, onClick = onClick)),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, Modifier.size(16.dp), tint = content)
        Text(label, style = KhazenaTheme.typography.labelMSemiBold, color = content, maxLines = 1)
    }
}

@Composable
private fun CommentCard(text: String, onTextChange: (String) -> Unit, modifier: Modifier = Modifier) = Card(modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val textStyle = type.bodyM.copy(fontSize = 14.sp, lineHeight = 20.sp, color = colors.textPrimary)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.review_text_title), style = type.labelLBold.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
            Text(stringResource(Res.string.review_optional), style = type.labelXSMedium, color = colors.textPlaceholder)
        }
        Column(
            Modifier.fillMaxWidth().height(120.dp).clip(KhazenaRadius.card).background(colors.surfaceBackground)
                .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 10.dp),
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                textStyle = textStyle,
                cursorBrush = SolidColor(colors.actionPrimary),
                modifier = Modifier.fillMaxWidth().weight(1f),
                decorationBox = { field ->
                    Box {
                        if (text.isEmpty()) Text(stringResource(Res.string.review_text_hint), style = textStyle, color = colors.textPlaceholder)
                        field()
                    }
                },
            )
            Text(
                stringResource(Res.string.review_text_count, text.length, REVIEW_MAX_LENGTH),
                style = type.labelXSMedium.copy(fontSize = 11.sp),
                color = colors.textPlaceholder,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

// ---------- Submitted (Figma 07e) ----------

@Composable
private fun ThanksContent(visit: ReviewableVisit, state: WriteReviewState, onAction: (WriteReviewAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(KhazenaSpacing.screenMargin)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 48.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KhazenaReviewArt(
                cardColor = colors.blockViolet,
                starColor = colors.blockSun,
                barColor = colors.surfaceCard.copy(alpha = 0.8f),
                badgeColor = colors.blockSun,
                badgeIcon = KhazenaIcons.Check,
                badgeIconTint = colors.textPrimary,
                scale = 1.2f,
                modifier = Modifier.revealOnAppear(0),
            )
            Text(
                stringResource(Res.string.review_thanks_title),
                style = type.headingH3.copy(fontSize = 24.sp),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(Res.string.review_thanks_body, visit.storeName.localized()),
                style = type.bodyM.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            ReviewPreview(visit, state, Modifier.revealOnAppear(1))
            if (state.priceCheck != null) {
                val info = if (state.priceCheck == PriceCheck.Different) Res.string.review_thanks_report_info else Res.string.review_thanks_price_info
                KhazenaInfoBanner(stringResource(info), Modifier.revealOnAppear(2))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KhazenaButton(stringResource(Res.string.review_see_all), { onAction(WriteReviewAction.OnSeeAllReviewsClick) }, Modifier.fillMaxWidth())
            KhazenaButton(
                stringResource(Res.string.review_back_home),
                { onAction(WriteReviewAction.OnBackToHomeClick) },
                Modifier.fillMaxWidth(),
                variant = ButtonVariant.Secondary,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewPreview(visit: ReviewableVisit, state: WriteReviewState, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Column(
        modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(colors.blockViolet, CircleShape), contentAlignment = Alignment.Center) {
                Text(visit.memberInitials, style = type.labelMSemiBold.copy(fontWeight = FontWeight.Bold), color = colors.textOnViolet, maxLines = 1)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(visit.memberName, style = type.labelMSemiBold, color = colors.textPrimary, maxLines = 1)
                Text(stringResource(Res.string.review_just_now), style = type.bodyS.copy(fontSize = 12.sp), color = colors.textSecondary)
            }
            KhazenaStars(state.rating, stringResource(Res.string.review_rating_of_five, state.rating), size = 14.dp)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Badge(stringResource(Res.string.review_verified_visit), KhazenaIcons.ShieldCheck, tinted = true)
            if (state.priceCheck == PriceCheck.Matched) Badge(stringResource(Res.string.review_prices_matched_badge), KhazenaIcons.CheckLine, tinted = true)
            Box(
                Modifier.height(24.dp).clip(KhazenaRadius.pill).background(colors.statusPendingTint).padding(start = 8.dp, end = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(Res.string.review_saved_percent, visit.discountPercent),
                    style = type.labelXSMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                )
            }
        }
        if (state.text.isNotBlank()) {
            Text(state.text.trim(), style = type.bodyM.copy(fontSize = 14.sp, lineHeight = 20.sp), color = colors.textPrimary)
        }
    }
}
