package com.khazena.khazena.feature.notifications.data

import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataMode
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.notifications.domain.AppNotification
import com.khazena.khazena.feature.notifications.domain.NotificationFeed
import com.khazena.khazena.feature.notifications.domain.NotificationGroup
import com.khazena.khazena.feature.notifications.domain.NotificationKind
import com.khazena.khazena.feature.notifications.domain.NotificationTarget
import com.khazena.khazena.feature.notifications.domain.NotificationsRepository
import com.khazena.khazena.feature.notifications.domain.WeeklySavings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

// shortcut: fixed demo inbox, read state kept in memory for the session.
// Supabase: a notifications table per member, read_at set by markRead, pushed via FCM/APNs once push exists.
class FakeNotificationsRepository(private val demo: DemoDataSettings) : NotificationsRepository {

    private val readIds = MutableStateFlow(emptySet<String>())

    override val unreadCount: Flow<Int> = combine(readIds, demo.mode) { read, mode ->
        if (mode == DemoDataMode.Normal) Items.count { it.unread && it.id !in read } else 0
    }

    override suspend fun getFeed(): Result<NotificationFeed, DataError> {
        val read = readIds.value
        return demo.demoResult(NotificationFeed(null, emptyList())) {
            NotificationFeed(WeeklySavings(21_000, visits = 4, stores = 3), Items.map { it.copy(unread = it.unread && it.id !in read) })
        }
    }

    override suspend fun markRead(id: String) = readIds.update { it + id }

    override suspend fun markAllRead() = readIds.update { it + Items.map(AppNotification::id) }
}

private fun t(ckb: String, en: String, ar: String) = LocalizedText(ckb, en, ar)

private val Items = listOf(
    AppNotification(
        "n_saved", NotificationKind.Saving, NotificationGroup.Today,
        t("٩,٠٠٠ دینارت لە ئازمەڕ گریل پاشەکەوت کرد", "You saved 9,000 IQD at Azmar Grill", "وفّرت 9,000 دينار في أزمر غريل"),
        t("داشکاندنی %٣٠ ی ئەندامێتییەکەت جێبەجێ کرا. سەردانەکەت هەڵبسەنگێنە.", "Your 30% member discount was applied. Tap to rate your visit.", "تم تطبيق خصم العضوية 30%. اضغط لتقييم زيارتك."),
        t("ئێستا", "Now", "الآن"), unread = true, NotificationTarget.RateVisit("azmar"),
    ),
    AppNotification(
        "n_verified", NotificationKind.Visit, NotificationGroup.Today,
        t("سەردانەکە پشتڕاست کرایەوە", "Visit verified", "تم تأكيد الزيارة"),
        t("ئازمەڕ گریل پسوولەکەتی پشتڕاست کردەوە. پسوولەکە لە جزدانەکەت پاشەکەوت کرا.", "Azmar Grill confirmed your bill. Receipt saved to your Wallet.", "أكّد أزمر غريل فاتورتك. حُفظ الإيصال في محفظتك."),
        t("٢ خولەک", "2m ago", "قبل 2 د"), unread = true, NotificationTarget.VisitReceipt("v_azmar"),
    ),
    AppNotification(
        "n_deal", NotificationKind.Deal, NotificationGroup.Today,
        t("ئۆفەرێکی نوێ لە شوێنێکی پاشەکەوتکراو", "New deal at a saved place", "عرض جديد في مكان محفوظ"),
        t("لاڤێندەر بیوتی ئەم هەفتەیە %٣٠ داشکاندنی بۆ قژ و نینۆک زیاد کرد.", "Lavender Beauty added 30% off hair & nails for members this week.", "أضاف لافندر بيوتي خصم 30% على الشعر والأظافر للأعضاء هذا الأسبوع."),
        t("٣ کاتژمێر", "3h ago", "قبل 3 س"), unread = true, NotificationTarget.Store("lavender"),
        dealPercent = 30,
    ),
    AppNotification(
        "n_premium", NotificationKind.Membership, NotificationGroup.ThisWeek,
        t("پریمیۆم چالاکە", "Premium is active", "بريميوم مفعّل"),
        t("ئەندامێتی پریمیۆمی ساڵانەکەت تا ١٢ی تشرینی یەکەمی ٢٠٢٧ چالاکە.", "Your 1-Year Premium membership is active until 12 Oct 2027.", "عضويتك بريميوم السنوية مفعّلة حتى 12 تشرين الأول 2027."),
        t("دووشەممە", "Mon", "الإثنين"), unread = false, NotificationTarget.PaymentReceipt("p_year"),
    ),
    AppNotification(
        "n_review", NotificationKind.Review, NotificationGroup.ThisWeek,
        t("هەڵسەنگاندنەکەت بڵاو کرایەوە", "Your review is live", "تقييمك منشور الآن"),
        t("سوپاس! هەڵسەنگاندنەکەت بۆ ناز کافێ ئێستا بۆ ئەندامانی تر دیارە.", "Thanks! Your review of Naz Café is now visible to other members.", "شكراً! تقييمك لناز كافيه ظاهر الآن للأعضاء الآخرين."),
        t("یەکشەممە", "Sun", "الأحد"), unread = false, NotificationTarget.Store("naz"),
    ),
    AppNotification(
        "n_tip", NotificationKind.Tip, NotificationGroup.ThisWeek,
        t("ئامۆژگاری: هەمیشە کۆدە زیندووەکەت بەکاربهێنە", "Tip: always use your live code", "نصيحة: استخدم رمزك المباشر دائماً"),
        t("وێنەی شاشە کار ناکات — کاشێر ئەو کۆدە دەخوێنێتەوە کە هەر ٣٠ چرکە نوێ دەبێتەوە.", "Screenshots won’t work — the cashier scans the code that refreshes every 30 seconds.", "لقطات الشاشة لا تعمل — يمسح الكاشير الرمز الذي يتجدد كل 30 ثانية."),
        t("شەممە", "Sat", "السبت"), unread = false, null,
    ),
    AppNotification(
        "n_receipt", NotificationKind.Receipt, NotificationGroup.Earlier,
        t("پسوولەی پارەدان ئامادەیە", "Payment receipt ready", "إيصال الدفع جاهز"),
        t("پسوولەی FIB ی ٧٥,٠٠٠ دینار لە جزدانەکەتدایە.", "Your FIB receipt for 75,000 IQD is in your Wallet.", "إيصال FIB بقيمة 75,000 دينار في محفظتك."),
        t("١٢ی تشرینی یەکەم", "Oct 12", "12 تشرين الأول"), unread = false, NotificationTarget.PaymentReceipt("p_year"),
    ),
)
