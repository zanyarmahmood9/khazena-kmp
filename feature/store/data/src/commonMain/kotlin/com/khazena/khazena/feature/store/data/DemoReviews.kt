package com.khazena.khazena.feature.store.data

import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.feature.store.domain.AvatarTone
import com.khazena.khazena.feature.store.domain.Review
import com.khazena.khazena.feature.store.domain.Store
import kotlin.random.Random

// shortcut: only a few hand-written reviews exist, so the rest of each store's count is generated to page through.
// Deterministic per store, and matches the store's star breakdown. Goes away with the Supabase reviews table.
internal fun Store.generatedReviews(): List<Review> {
    val random = Random(id.hashCode())
    val handWritten = reviews.groupingBy { it.rating }.eachCount()
    val ratings = ratingBreakdown.flatMapIndexed { index, count ->
        val stars = 5 - index
        List((count - (handWritten[stars] ?: 0)).coerceAtLeast(0)) { stars }
    }.shuffled(random).take((reviewCount - reviews.size).coerceAtLeast(0))
    var days = (reviews.maxOfOrNull { it.daysAgo } ?: 0) + 1
    return ratings.mapIndexed { index, stars ->
        val (name, tone) = Authors[random.nextInt(Authors.size)]
        val texts = when {
            stars >= 4 -> Praise
            stars == 3 -> Mixed
            else -> Complaints
        }
        Review(
            id = "${id}_g$index",
            author = name,
            initials = name.split(" ").joinToString("") { it.take(1) },
            tone = tone,
            age = ageText(days),
            daysAgo = days,
            rating = stars,
            text = texts[random.nextInt(texts.size)],
            savedIqd = (3 + random.nextInt(18)) * 600L,
            hasPhotos = index % 6 == 0,
        ).also { days += 1 + random.nextInt(3) }
    }
}

internal fun ageText(days: Int): LocalizedText {
    fun ckb(n: Int) = n.toString().map { if (it.isDigit()) '٠' + (it - '0') else it }.joinToString("")
    return when {
        days < 7 -> LocalizedText("${ckb(days)} ڕۆژ لەمەوبەر", if (days == 1) "1 day ago" else "$days days ago", if (days in 3..10) "قبل $days أيام" else "قبل $days يوماً")
        days < 30 -> (days / 7).let { w ->
            LocalizedText("${ckb(w)} هەفتە لەمەوبەر", if (w == 1) "1 week ago" else "$w weeks ago", when (w) { 1 -> "قبل أسبوع"; 2 -> "قبل أسبوعين"; else -> "قبل $w أسابيع" })
        }
        days < 365 -> (days / 30).let { m ->
            LocalizedText("${ckb(m)} مانگ لەمەوبەر", if (m == 1) "1 month ago" else "$m months ago", when (m) { 1 -> "قبل شهر"; 2 -> "قبل شهرين"; in 3..10 -> "قبل $m أشهر"; else -> "قبل $m شهراً" })
        }
        else -> (days / 365).let { y ->
            LocalizedText("${ckb(y)} ساڵ لەمەوبەر", if (y == 1) "1 year ago" else "$y years ago", when (y) { 1 -> "قبل سنة"; 2 -> "قبل سنتين"; else -> "قبل $y سنوات" })
        }
    }
}

private val Authors = listOf(
    "Aram S." to AvatarTone.Violet,
    "Shilan H." to AvatarTone.Sun,
    "Karwan O." to AvatarTone.Green,
    "Dilan R." to AvatarTone.Violet,
    "Rebin T." to AvatarTone.Sun,
    "Nask A." to AvatarTone.Green,
    "Hemin J." to AvatarTone.Violet,
    "Zhino M." to AvatarTone.Sun,
    "Bawan K." to AvatarTone.Green,
    "Lavin F." to AvatarTone.Violet,
    "Sozan B." to AvatarTone.Sun,
    "Ari N." to AvatarTone.Green,
)

private val Praise = listOf(
    LocalizedText("داشکاندنەکە یەکسەر جێبەجێ بوو، خزمەتگوزارییەکەش نایاب بوو.", "The discount went through instantly and the service was excellent.", "طُبّق الخصم فوراً وكانت الخدمة ممتازة."),
    LocalizedText("هەموو جارێک دەگەڕێمەوە. نرخەکان دروستن و کارمەندەکان دۆستانەن.", "I keep coming back. Prices are right and the staff are friendly.", "أعود دائماً. الأسعار صحيحة والموظفون ودودون."),
    LocalizedText("شوێنێکی پاک و خێرا. سکانی QR تەنها چەند چرکەیەکی خایاند.", "Clean and quick. Scanning the QR took seconds.", "مكان نظيف وسريع. استغرق مسح الرمز ثوانٍ."),
    LocalizedText("باشترین ئەزموون لەم ناوچەیە، بە داشکاندنەکەوە زۆر بەنرخە.", "Best spot in the area, and great value with the discount.", "أفضل مكان في المنطقة، وقيمة رائعة مع الخصم."),
)

private val Mixed = listOf(
    LocalizedText("باش بوو، بەڵام ئێوارە کەمێک قەرەباڵغ بوو.", "Good overall, but it got busy in the evening.", "جيد عموماً، لكنه كان مزدحماً في المساء."),
    LocalizedText("داشکاندنەکە کاری کرد، بەڵام چاوەڕوانی زۆر بوو.", "The discount worked, but the wait was long.", "نجح الخصم، لكن الانتظار كان طويلاً."),
)

private val Complaints = listOf(
    LocalizedText("کاشێرەکە سەرەتا داشکاندنەکەی نەدەزانی.", "The cashier didn’t know about the discount at first.", "لم يعرف الكاشير بالخصم في البداية."),
    LocalizedText("نرخەکە لەگەڵ ئەپەکە جیاواز بوو.", "The price didn’t match the app.", "لم يطابق السعر التطبيق."),
)
