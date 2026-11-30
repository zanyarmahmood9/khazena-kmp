package com.khazena.khazena.core.presentation.system

import androidx.compose.runtime.Composable

interface ShareLauncher {
    fun messages(text: String)
    fun mail(subject: String, text: String)
    fun more(text: String)
}

@Composable
expect fun rememberShareLauncher(): ShareLauncher
