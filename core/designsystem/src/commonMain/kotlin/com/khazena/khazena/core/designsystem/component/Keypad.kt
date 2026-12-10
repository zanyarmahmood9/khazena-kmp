package com.khazena.khazena.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.pressScale
import org.jetbrains.compose.resources.painterResource

/** Number pad (B02c, B05e·4, B05e·5). [extraKey] fills the bottom-left key, e.g. "000"; null leaves it blank. */
@Composable
fun KhazenaKeypad(
    onKey: (String) -> Unit,
    onDelete: () -> Unit,
    deleteLabel: String,
    modifier: Modifier = Modifier,
    extraKey: String? = "000",
    keyHeight: Dp = 58.dp,
    gap: Dp = 10.dp,
) {
    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf(extraKey, "0"))
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { key ->
                    if (key == null) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        Key(Modifier.weight(1f), keyHeight, KhazenaTheme.colors.surfaceCard, { onKey(key) }) {
                            Text(key, style = KhazenaTheme.typography.headingH3.copy(fontSize = 24.sp), color = KhazenaTheme.colors.textPrimary)
                        }
                    }
                }
                if (row.size == 2) {
                    Key(Modifier.weight(1f).semantics { contentDescription = deleteLabel }, keyHeight, KhazenaTheme.colors.surfaceTile, onDelete) {
                        Icon(painterResource(KhazenaIcons.BackspaceBold), null, Modifier.size(22.dp), tint = KhazenaTheme.colors.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun Key(modifier: Modifier, height: Dp, background: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .pressScale(interaction, 0.94f)
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .clickable(interaction, null, role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) { content() }
}
