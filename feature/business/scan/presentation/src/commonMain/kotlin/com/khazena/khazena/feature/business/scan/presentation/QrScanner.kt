package com.khazena.khazena.feature.business.scan.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Live camera QR scanner; asks for camera access itself and shows [fallback] until it is granted. Fires on every frame with a code. */
@Composable
expect fun QrScanner(onScanned: (String) -> Unit, fallback: @Composable () -> Unit, modifier: Modifier = Modifier, torchOn: Boolean = false)

/** Whether the back camera has a light to turn on. */
@Composable
expect fun rememberHasTorch(): Boolean
