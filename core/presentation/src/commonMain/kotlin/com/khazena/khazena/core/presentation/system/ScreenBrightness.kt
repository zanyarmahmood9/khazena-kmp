package com.khazena.khazena.core.presentation.system

import androidx.compose.runtime.Composable

/** Full screen brightness while on screen (so a scanner can read a code); the user's level returns when it leaves. */
@Composable
expect fun MaxScreenBrightness()
