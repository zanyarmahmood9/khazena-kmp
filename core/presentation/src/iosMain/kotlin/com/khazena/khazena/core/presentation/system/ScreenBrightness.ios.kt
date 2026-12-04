package com.khazena.khazena.core.presentation.system

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import platform.UIKit.UIScreen

@Composable
actual fun MaxScreenBrightness() {
    DisposableEffect(Unit) {
        val screen = UIScreen.mainScreen
        val previous = screen.brightness
        screen.brightness = 1.0
        onDispose { screen.brightness = previous }
    }
}
