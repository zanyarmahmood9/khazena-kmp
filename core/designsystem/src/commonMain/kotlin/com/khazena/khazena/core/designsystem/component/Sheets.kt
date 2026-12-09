package com.khazena.khazena.core.designsystem.component

import androidx.compose.foundation.background
import org.jetbrains.compose.resources.painterResource
import com.khazena.khazena.core.designsystem.textClickable
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Icon
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSpacing
import com.khazena.khazena.core.designsystem.KhazenaTheme
import kotlinx.coroutines.launch

private val SheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhazenaBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = KhazenaTheme.colors.surfaceBackground,
    content: @Composable KhazenaSheetScope.() -> Unit,
) {
    val colors = KhazenaTheme.colors
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()
    var hiding by remember { mutableStateOf(false) }
    val hide: (() -> Unit) -> Unit = { then ->
        if (!hiding) {
            hiding = true
            scope.launch { sheetState.hide() }.invokeOnCompletion { then() }
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = SheetShape,
        containerColor = containerColor,
        scrimColor = colors.blockInk.copy(alpha = 0.45f),
        dragHandle = { SheetHandle() },
    ) {
        SheetContent(hide, content)
    }
}

// Lets a sheet's buttons slide it down first, then act, instead of the sheet vanishing mid-frame.
interface KhazenaSheetScope : ColumnScope {
    fun hide(then: () -> Unit)
}

private class SheetScope(column: ColumnScope, private val onHide: (() -> Unit) -> Unit) : KhazenaSheetScope, ColumnScope by column {
    override fun hide(then: () -> Unit) = onHide(then)
}

@Composable
fun KhazenaSheetTitle(
    title: String,
    closeLabel: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = KhazenaTheme.typography.headingH4,
                color = KhazenaTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            if (subtitle != null) Text(subtitle, style = KhazenaTheme.typography.bodyS, color = KhazenaTheme.colors.textSecondary)
        }
        KhazenaIconButton(KhazenaIcons.X, closeLabel, onClose, style = IconButtonStyle.White)
    }
}

/** Kicker, title and body with a close button at the top end; [art] sits above the kicker (B02f–h). */
@Composable
fun KhazenaSheetHeader(
    kicker: String,
    title: String,
    closeLabel: String,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
    body: String? = null,
    art: (@Composable () -> Unit)? = null,
) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Box(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(top = if (art == null) 10.dp else 0.dp)) {
            if (art != null) {
                Box(Modifier.padding(end = 56.dp)) { art() }
                Spacer(Modifier.height(20.dp))
            }
            Text(kicker.uppercase(), style = type.monoKicker.copy(fontSize = 12.sp, lineHeight = 16.sp), color = colors.textSecondary)
            Spacer(Modifier.height(6.dp))
            Text(
                title,
                style = type.headingH2Tight.copy(lineHeight = 26.sp),
                color = colors.textPrimary,
                modifier = Modifier.padding(end = if (art == null) 56.dp else 0.dp).semantics { heading() },
            )
            if (body != null) {
                Spacer(Modifier.height(8.dp))
                Text(body, style = type.bodyM.copy(fontSize = 14.sp, lineHeight = 20.sp), color = colors.textSecondary)
            }
        }
        if (onClose != null) {
            Box(
                Modifier.align(Alignment.TopEnd).size(44.dp).clip(CircleShape).background(colors.surfaceCard).clickable(role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.XLine), closeLabel, Modifier.size(18.dp), tint = colors.textPrimary)
            }
        }
    }
}

/** The centred, underlined secondary action under a sheet's main button. */
@Composable
fun KhazenaTextLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = KhazenaTheme.colors.textPrimary) = Text(
    text,
    style = KhazenaTheme.typography.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp, textDecoration = TextDecoration.Underline),
    color = color,
    modifier = modifier.textClickable(onClick = onClick),
)

@Composable
private fun SheetHandle() = Box(
    Modifier.padding(top = 10.dp, bottom = 6.dp).size(width = 40.dp, height = 5.dp)
        .background(KhazenaTheme.colors.borderDefault, KhazenaRadius.pill),
)

@Composable
private fun SheetContent(hide: (() -> Unit) -> Unit, content: @Composable KhazenaSheetScope.() -> Unit) = Column(
    Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = KhazenaSpacing.screenMargin)
        .padding(top = 6.dp, bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
) { SheetScope(this, hide).content() }

@Composable
private fun SheetPreviewFrame(content: @Composable KhazenaSheetScope.() -> Unit) = Column(
    Modifier.background(KhazenaTheme.colors.surfaceBackground, SheetShape),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    SheetHandle()
    SheetContent({ it() }, content)
}

@Preview(name = "Sheet", widthDp = 390)
@Composable
private fun SheetPreview() = PreviewSurface {
    SheetPreviewFrame {
        KhazenaSheetTitle("App language", "Close", {}, subtitle = "Choose how Khazena speaks to you")
        KhazenaButton("Apply", {}, Modifier.fillMaxWidth())
    }
}

@Preview(name = "Sheet · RTL", widthDp = 390)
@Composable
private fun SheetRtlPreview() = RtlPreviewSurface {
    SheetPreviewFrame {
        KhazenaSheetTitle("زمانی ئەپ", "داخستن", {}, subtitle = "هەڵبژێرە خەزێنە بە چ زمانێک قسەت لەگەڵ بکات")
        KhazenaButton("جێبەجێکردن", {}, Modifier.fillMaxWidth())
    }
}
