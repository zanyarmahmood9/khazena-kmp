package com.khazena.khazena.core.presentation.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberShareLauncher(): ShareLauncher {
    val context = LocalContext.current
    return remember(context) { AndroidShareLauncher(context) }
}

private class AndroidShareLauncher(private val context: Context) : ShareLauncher {
    override fun messages(text: String) =
        start(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).putExtra("sms_body", text), fallback = text)

    override fun mail(subject: String, text: String) = start(
        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).putExtra(Intent.EXTRA_SUBJECT, subject).putExtra(Intent.EXTRA_TEXT, text),
        fallback = text,
    )

    override fun more(text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        runCatching { context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    // No SMS or mail app (tablets, emulators): hand the text to the system share sheet instead.
    private fun start(intent: Intent, fallback: String) {
        runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.onFailure { more(fallback) }
    }
}
