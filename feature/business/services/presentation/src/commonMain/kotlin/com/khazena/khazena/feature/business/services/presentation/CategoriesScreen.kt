package com.khazena.khazena.feature.business.services.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonSize
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaTopBar
import com.khazena.khazena.core.designsystem.revealOnAppear
import com.khazena.khazena.core.presentation.ObserveAsEvents
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.core.presentation.state.MessageToastHost
import com.khazena.khazena.core.presentation.state.rememberMessageToastState
import com.khazena.khazena.feature.business.services.domain.ServiceCategory
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.back
import khazena.feature.business.services.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CategoriesRoot(onBack: () -> Unit, viewModel: CategoriesViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toast = rememberMessageToastState()
    ObserveAsEvents(viewModel.events) { toast.show(it) }
    Box {
        CategoriesScreen(state) { action ->
            if (action == CategoriesAction.OnBack) onBack()
            viewModel.onAction(action)
        }
        MessageToastHost(toast, Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp))
    }
}

@Composable
fun CategoriesScreen(state: CategoriesState, onAction: (CategoriesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val list = rememberLazyListState()
    val menu = state.menu
    Column(Modifier.fillMaxSize().background(colors.surfaceBackground).statusBarsPadding()) {
        KhazenaTopBar(
            title = stringResource(Res.string.categories_title),
            backLabel = stringResource(CoreRes.string.back),
            onBack = { onAction(CategoriesAction.OnBack) },
            scrolled = list.canScrollBackward,
            backStyle = IconButtonStyle.White,
            action = {
                KhazenaButton(
                    stringResource(Res.string.categories_add),
                    { onAction(CategoriesAction.OnAddClick) },
                    size = ButtonSize.Inline,
                    icon = KhazenaIcons.PlusLine,
                    iconLeading = true,
                    paddingX = 14.dp,
                )
            },
        )
        if (menu != null) ReorderableCategories(menu, list, onAction)
    }

    val sheet = state.sheet
    if (sheet != null && menu != null) {
        val editing = (sheet as? CategorySheet.Edit)?.let { edit -> menu.categories.firstOrNull { it.id == edit.id } }
        CategoryFormSheet(
            existing = editing,
            serviceCount = editing?.let { menu.countIn(it.id) } ?: 0,
            onSave = { name, colour -> onAction(CategoriesAction.OnSave(name, colour)) },
            onDelete = { onAction(CategoriesAction.OnDelete) },
            onDismiss = { onAction(CategoriesAction.OnSheetDismiss) },
        )
    }
}

/**
 * B03g: drag a row by its grip and the others glide out of its way. The new order is kept locally while the finger
 * is down and saved once on release, so the repository sees a single move.
 */
@Composable
private fun ReorderableCategories(menu: ServiceMenu, list: androidx.compose.foundation.lazy.LazyListState, onAction: (CategoriesAction) -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val haptics = LocalHapticFeedback.current
    val step = with(LocalDensity.current) { (ROW_HEIGHT + ROW_GAP).toPx() }
    var order by remember(menu.categories) { mutableStateOf(menu.categories) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragStart by remember { mutableStateOf(0) }
    var offset by remember { mutableFloatStateOf(0f) }

    fun swapBy(direction: Int) {
        val from = order.indexOfFirst { it.id == draggingId }
        val to = from + direction
        if (from < 0 || to !in order.indices) return
        order = order.toMutableList().apply { add(to, removeAt(from)) }
        offset -= direction * step
        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    LazyColumn(
        state = list,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = KhazenaSpacing.screenMargin, end = KhazenaSpacing.screenMargin, top = 22.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(ROW_GAP),
    ) {
        item(key = "summary") {
            val services = pluralStringResource(Res.plurals.services_count, menu.services.size, menu.services.size)
            val categories = pluralStringResource(Res.plurals.categories_count, order.size, order.size)
            Text(
                stringResource(Res.string.categories_summary, categories, services).uppercase(),
                style = type.monoKicker.copy(fontSize = 12.sp, lineHeight = TextUnit.Unspecified),
                color = colors.textSecondary,
                modifier = Modifier.animateItem(),
            )
        }
        items(order, key = { it.id }) { category ->
            val index = order.indexOf(category)
            val dragged = category.id == draggingId
            val lift by animateFloatAsState(if (dragged) 1f else 0f, tween(KhazenaMotion.SHORT), label = "lift")
            val moveUp = stringResource(Res.string.categories_move_up)
            val moveDown = stringResource(Res.string.categories_move_down)
            CategoryRow(
                category = category,
                count = menu.countIn(category.id),
                onEdit = { onAction(CategoriesAction.OnEditClick(category.id)) },
                gripModifier = Modifier.pointerInput(category.id) {
                    detectDragGestures(
                        onDragStart = {
                            draggingId = category.id
                            dragStart = order.indexOfFirst { it.id == category.id }
                            offset = 0f
                            haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                        },
                        onDragEnd = {
                            onAction(CategoriesAction.OnMove(dragStart, order.indexOfFirst { it.id == draggingId }))
                            draggingId = null
                            offset = 0f
                        },
                        onDragCancel = {
                            order = menu.categories
                            draggingId = null
                            offset = 0f
                        },
                    ) { change, amount ->
                        change.consume()
                        offset += amount.y
                        if (offset > step / 2) swapBy(1) else if (offset < -step / 2) swapBy(-1)
                    }
                },
                modifier = (if (dragged) Modifier.zIndex(1f) else Modifier.animateItem())
                    .revealOnAppear(index)
                    .graphicsLayer {
                        translationY = if (dragged) offset else 0f
                        scaleX = 1f + 0.03f * lift
                        scaleY = scaleX
                    }
                    .shadow((12 * lift).dp, KhazenaRadius.card, clip = false)
                    .semantics {
                        customActions = listOfNotNull(
                            CustomAccessibilityAction(moveUp) { onAction(CategoriesAction.OnMove(index, index - 1)); true }.takeIf { index > 0 },
                            CustomAccessibilityAction(moveDown) { onAction(CategoriesAction.OnMove(index, index + 1)); true }.takeIf { index < order.lastIndex },
                        )
                    },
            )
        }
        item(key = "tip") {
            Row(
                Modifier.animateItem().padding(top = 4.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(colors.surfaceTile).padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(KhazenaIcons.Grip), null, Modifier.size(18.dp), tint = colors.textPrimary)
                Text(stringResource(Res.string.categories_tip), style = type.bodyS.copy(lineHeight = 18.sp), color = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun CategoryRow(category: ServiceCategory, count: Int, onEdit: () -> Unit, gripModifier: Modifier, modifier: Modifier) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val name = category.name.localized()
    Row(
        modifier.fillMaxWidth().height(ROW_HEIGHT).clip(KhazenaRadius.card).background(colors.surfaceCard).padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(gripModifier.padding(start = 12.dp, end = 12.dp).size(20.dp, ROW_HEIGHT), contentAlignment = Alignment.Center) {
            Icon(painterResource(KhazenaIcons.Grip), null, Modifier.size(20.dp), tint = colors.textSecondary)
        }
        CategoryTile(name, category.colour)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp), color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(pluralStringResource(Res.plurals.services_count, count, count).uppercase(), style = type.monoKicker.copy(lineHeight = TextUnit.Unspecified), color = colors.textSecondary)
        }
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(colors.surfaceTile).clickable(role = Role.Button, onClick = onEdit),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.Pencil), stringResource(Res.string.categories_edit, name), Modifier.size(16.dp), tint = colors.textPrimary)
        }
    }
}

private val ROW_HEIGHT = 64.dp
private val ROW_GAP = 10.dp
