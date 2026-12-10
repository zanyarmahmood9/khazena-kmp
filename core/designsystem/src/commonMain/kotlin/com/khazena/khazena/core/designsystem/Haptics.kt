package com.khazena.khazena.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

// For taps that change state (a pick, a step, a chart bar), not for plain navigation.
// Pass haptic = !selected so re-tapping the current pick stays quiet.
@Composable
fun rememberHapticClick(
    type: HapticFeedbackType = HapticFeedbackType.SegmentTick,
    haptic: Boolean = true,
    onClick: () -> Unit,
): () -> Unit {
    val haptics = LocalHapticFeedback.current
    val latest by rememberUpdatedState(onClick)
    val play by rememberUpdatedState(haptic)
    return remember(haptics, type) {
        {
            if (play) haptics.performHapticFeedback(type)
            latest()
        }
    }
}

@Composable
fun rememberHapticToggle(onValueChange: (Boolean) -> Unit): (Boolean) -> Unit {
    val haptics = LocalHapticFeedback.current
    val latest by rememberUpdatedState(onValueChange)
    return remember(haptics) {
        { on ->
            haptics.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
            latest(on)
        }
    }
}
