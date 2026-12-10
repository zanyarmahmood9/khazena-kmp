package com.khazena.khazena.feature.store.data

import com.khazena.khazena.core.data.demo.DemoReviewLedger
import com.khazena.khazena.core.data.demo.InMemoryDemoDataSettings
import com.khazena.khazena.core.data.demo.SubmittedReview
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.feature.store.domain.ReviewSort
import com.khazena.khazena.feature.store.domain.Store
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FakeStoreRepositoryTest {

    private val ledger = DemoReviewLedger()
    private val repository = FakeStoreRepository(InMemoryDemoDataSettings(), ledger)

    private suspend fun azmar(): Store = (repository.getStore("azmar") as Result.Success).data

    @Test
    fun submittedReviewGoesOnTopAndCounts() = runTest {
        val before = azmar()
        assertTrue(before.hasReviewableVisit)

        ledger.add(SubmittedReview("azmar", "Bandy K.", "BK", 3, "Good food", 9_000))
        val after = azmar()

        assertEquals("Bandy K.", after.reviews.first().author)
        assertEquals(before.reviews.size + 1, after.reviews.size)
        assertEquals(before.reviewCount + 1, after.reviewCount)
        assertEquals(before.ratingBreakdown[2] + 1, after.ratingBreakdown[2])
        assertEquals(4.8, after.rating)
        assertFalse(after.hasReviewableVisit)
    }

    @Test
    fun otherStoresAreUntouched() = runTest {
        ledger.add(SubmittedReview("azmar", "Bandy K.", "BK", 5, "", 9_000))
        val shirin = (repository.getStore("shirin") as Result.Success).data
        assertEquals(203, shirin.reviewCount)
    }

    @Test
    fun pagesCoverEveryReviewOnceThenStop() = runTest {
        val seen = mutableListOf<String>()
        var cursor: String? = null
        var pages = 0
        do {
            val page = (repository.getReviews("azmar", ReviewSort.Recent, cursor) as Result.Success).data
            seen += page.reviews.map { it.id }
            cursor = page.nextCursor
            pages++
        } while (cursor != null)

        assertEquals(126, seen.size)
        assertEquals(seen.size, seen.toSet().size)
        assertEquals(7, pages)
    }

    @Test
    fun generatedReviewsMatchTheStarBreakdown() = runTest {
        val all = mutableListOf<Int>()
        var cursor: String? = null
        do {
            val page = (repository.getReviews("azmar", ReviewSort.Highest, cursor, limit = 50) as Result.Success).data
            all += page.reviews.map { it.rating }
            cursor = page.nextCursor
        } while (cursor != null)

        assertEquals(listOf(98, 19, 5, 3, 1), (5 downTo 1).map { stars -> all.count { it == stars } })
        assertEquals(all.sortedDescending(), all)
    }

    @Test
    fun withPhotosOnlyReturnsReviewsWithPhotos() = runTest {
        val page = (repository.getReviews("azmar", ReviewSort.WithPhotos, null) as Result.Success).data
        assertTrue(page.reviews.isNotEmpty())
        assertTrue(page.reviews.all { it.hasPhotos })
    }
}
