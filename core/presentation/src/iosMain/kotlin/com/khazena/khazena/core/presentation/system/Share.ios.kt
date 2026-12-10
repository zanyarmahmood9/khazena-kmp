package com.khazena.khazena.core.presentation.system

import androidx.compose.runtime.Composable
import kotlinx.cinterop.BetaInteropApi
import platform.Foundation.NSCharacterSet
import platform.Foundation.NSMutableCharacterSet
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.URLQueryAllowedCharacterSet
import platform.Foundation.create
import platform.Foundation.stringByAddingPercentEncodingWithAllowedCharacters
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

@Composable
actual fun rememberShareLauncher(): ShareLauncher = IosShareLauncher

private object IosShareLauncher : ShareLauncher {
    override fun messages(text: String) = open("sms:&body=${text.queryEncoded()}", fallback = text)

    override fun mail(subject: String, text: String) =
        open("mailto:?subject=${subject.queryEncoded()}&body=${text.queryEncoded()}", fallback = text)

    override fun more(text: String) {
        topController()?.presentViewController(UIActivityViewController(listOf(text), null), animated = true, completion = null)
    }

    private fun open(link: String, fallback: String) {
        val url = NSURL.URLWithString(link) ?: return more(fallback)
        UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any?>()) { opened -> if (!opened) more(fallback) }
    }
}

@OptIn(BetaInteropApi::class)
private fun String.queryEncoded(): String {
    val allowed = NSCharacterSet.URLQueryAllowedCharacterSet.mutableCopy() as NSMutableCharacterSet
    allowed.removeCharactersInString("&=+?#")
    return NSString.create(string = this).stringByAddingPercentEncodingWithAllowedCharacters(allowed) ?: this
}

@Suppress("DEPRECATION") // keyWindow: the app has a single window scene.
internal fun topController(): UIViewController? {
    var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (controller?.presentedViewController != null) controller = controller.presentedViewController
    return controller
}
