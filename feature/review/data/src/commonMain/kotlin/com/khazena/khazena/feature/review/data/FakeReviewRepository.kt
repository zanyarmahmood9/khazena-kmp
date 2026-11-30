package com.khazena.khazena.feature.review.data

import com.khazena.khazena.core.data.demo.DemoReviewLedger
import com.khazena.khazena.core.data.demo.SubmittedReview
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.review.domain.ReviewDraft
import com.khazena.khazena.feature.review.domain.ReviewRepository
import com.khazena.khazena.feature.review.domain.ReviewableVisit

// shortcut: one demo visit at Azmar Grill, matching FakeStoreRepository's hasReviewableVisit. Submitted reviews go
// into the in-memory DemoReviewLedger, which the store reads. Replace with the visits/reviews API.
class FakeReviewRepository(
    private val demo: DemoDataSettings,
    private val ledger: DemoReviewLedger,
) : ReviewRepository {
    override suspend fun getReviewableVisit(storeId: String): Result<ReviewableVisit, DataError> {
        val visit = DemoVisits[storeId]?.takeIf { ledger.forStore(storeId).isEmpty() }
            ?: return Result.Error(DataError.Network.NOT_FOUND)
        return demo.demoResult(visit) { visit }
    }

    override suspend fun submit(draft: ReviewDraft): EmptyResult<DataError> {
        val visit = DemoVisits[draft.storeId] ?: return Result.Error(DataError.Network.NOT_FOUND)
        return demo.demoResult(Unit) {
            ledger.add(SubmittedReview(draft.storeId, visit.memberName, visit.memberInitials, draft.rating, draft.text, visit.savedIqd))
        }
    }
}

private val DemoVisits = listOf(
    ReviewableVisit(
        storeId = "azmar",
        storeName = LocalizedText("ئازمەڕ گریل", "Azmar Grill", "أزمر غريل"),
        logoKey = "logo_azmar",
        visitedAt = LocalizedText("ئەمڕۆ · ٢:١٤ی دوانیوەڕۆ", "Today · 2:14 PM", "اليوم · 2:14 م"),
        paidIqd = 21_000,
        savedIqd = 9_000,
        discountPercent = 30,
        memberName = "Bandy K.",
        memberInitials = "BK",
    ),
).associateBy { it.storeId }
