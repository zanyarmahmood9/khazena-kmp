package com.khazena.khazena.core.presentation.system

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

internal expect fun plainTextClipEntry(text: String): ClipEntry

internal expect fun ClipEntry.plainText(): String?

class TextClipboard internal constructor(private val clipboard: Clipboard, private val scope: CoroutineScope) {
    // Undispatched so a copy still lands when the caller leaves composition right after (e.g. a sheet dismissing).
    fun copy(text: String) {
        scope.launch(start = CoroutineStart.UNDISPATCHED) { clipboard.setClipEntry(plainTextClipEntry(text)) }
    }

    fun paste(onText: (String) -> Unit) {
        scope.launch { clipboard.getClipEntry()?.plainText()?.let(onText) }
    }
}

@Composable
fun rememberTextClipboard(): TextClipboard {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return remember(clipboard, scope) { TextClipboard(clipboard, scope) }
}
