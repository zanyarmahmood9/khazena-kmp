package com.khazena.khazena.feature.profile.data

import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.profile.domain.FaqEntry
import com.khazena.khazena.feature.profile.domain.HelpCenter
import com.khazena.khazena.feature.profile.domain.SupportContacts
import com.khazena.khazena.feature.profile.domain.SupportRepository

// shortcut: placeholder support channels and a fixed FAQ until the real ones exist.
// Supabase: a faq table (ordered, per language) and support contacts from remote config.
class FakeSupportRepository(private val demo: DemoDataSettings) : SupportRepository {
    override suspend fun getHelpCenter(): Result<HelpCenter, DataError> =
        demo.demoResult(HelpCenter(Contacts, emptyList())) { HelpCenter(Contacts, Faqs) }
}

private val Contacts = SupportContacts(
    whatsapp = "+9647500000000",
    phone = "+9647500000000",
    phoneHours = "9 AM – 10 PM",
    email = "support@khazena.app",
)

private fun t(ckb: String, en: String, ar: String) = LocalizedText(ckb, en, ar)

private val Faqs = listOf(
    FaqEntry(
        "use",
        t("چۆن داشکاندنەکەم لە فرۆشگا بەکاربهێنم؟", "How do I use my discount at a store?", "كيف أستخدم خصمي في المتجر؟"),
        t(
            "Scan Me بکەرەوە و کۆدی QR ەکەت پیشانی کاشێر بدە. سکانی دەکەن، داشکاندنەکەت لە پسوولەکە دەکرێت و پسوولەکە لە جزدانەکەتدا دەردەکەوێت.",
            "Open Scan Me and show your QR to the cashier. They scan it, your discount is applied to the bill and the receipt appears in your Wallet.",
            "افتح Scan Me وأظهر رمز QR للكاشير. يمسحه، فيُطبَّق خصمك على الفاتورة ويظهر الإيصال في محفظتك.",
        ),
    ),
    FaqEntry(
        "qr",
        t("بۆچی کۆدی QR ەکەم وەرنەگیرا؟", "Why was my QR not accepted?", "لماذا لم يُقبل رمز QR الخاص بي؟"),
        t(
            "کۆدەکە هەر ٣٠ چرکە نوێ دەبێتەوە، بۆیە وێنەی شاشە کار ناکات. دڵنیابە کە ئەندامێتییەکەت چالاکە و ڕووناکیی شاشەکە بەرزە.",
            "The code refreshes every 30 seconds, so screenshots won’t work. Make sure your membership is active and your screen brightness is up.",
            "يتجدد الرمز كل 30 ثانية، لذا لا تعمل لقطات الشاشة. تأكد أن عضويتك نشطة وسطوع الشاشة مرتفع.",
        ),
    ),
    FaqEntry(
        "cities",
        t("دەتوانم ئەندامێتییەکەم لە شارەکانی تر بەکاربهێنم؟", "Can I use my membership in other cities?", "هل يمكنني استخدام عضويتي في مدن أخرى؟"),
        t(
            "بەڵێ. ئەندامێتییەکەت لە هەموو شوێنەکانی خەزێنە لە سەرانسەری عێراق کار دەکات.",
            "Yes. Your membership works at every Khazena place across Iraq.",
            "نعم. تعمل عضويتك في كل أماكن خزينة في أنحاء العراق.",
        ),
    ),
    FaqEntry(
        "renew",
        t("چۆن پلانەکەم نوێ بکەمەوە یان هەڵیبوەشێنمەوە؟", "How do I renew or cancel my plan?", "كيف أجدد خطتي أو ألغيها؟"),
        t(
            "بڕۆ بۆ پرۆفایل ← ئەندامێتی و پارەدان. نوێکردنەوەی خۆکار بە بنەڕەت کوژاوەتەوە، بۆیە ئەندامێتییەکەت تەنها کاتێک نوێ دەبێتەوە کە خۆت بیکەیت.",
            "Go to Profile → Membership & payments. Auto-renewal is off by default, so your plan only renews when you choose to.",
            "اذهب إلى الملف الشخصي ← العضوية والمدفوعات. التجديد التلقائي متوقف افتراضياً، فلا تتجدد خطتك إلا عندما تختار ذلك.",
        ),
    ),
    FaqEntry(
        "merchant",
        t("بازرگانێک داشکاندنەکەمی نەکرد", "A merchant didn’t apply my discount", "لم يطبق التاجر خصمي"),
        t(
            "لە پسوولەی سەردانەکەت \"کێشەیەک ڕاپۆرت بکە\" دابگرە. لە ماوەی ٢٤ کاتژمێردا پەیوەندیت پێوە دەکەین و بڕی پارەکە بۆت دەگەڕێنینەوە.",
            "Tap “Report a problem” on the visit receipt. We’ll get back to you within 24 hours and make it right.",
            "اضغط \"الإبلاغ عن مشكلة\" في إيصال الزيارة. سنعود إليك خلال 24 ساعة ونصلح الأمر.",
        ),
    ),
)
