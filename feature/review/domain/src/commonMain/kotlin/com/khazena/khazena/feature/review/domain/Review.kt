package com.khazena.khazena.feature.review.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result

const val REVIEW_MAX_LENGTH = 500

/** A confirmed (scanned) visit the member hasn't reviewed yet; only these can be reviewed (Figma 07a). */
data class ReviewableVisit(
    val storeId: String,
    val storeName: LocalizedText,
    val logoKey: String?,
    val visitedAt: LocalizedText,
    val paidIqd: Long,
    val savedIqd: Long,
    val discountPercent: Int,
    val memberName: String,
    val memberInitials: String,
    /** Only stores with a menu in the app get the price check; there is nothing to compare otherwise (Figma 07 note). */
    val hasMenu: Boolean = true,
)

enum class PriceCheck { Matched, Different }

/** [priceCheck] Different goes privately to the Khazena team, never into the public review (Figma 07d). */
data class ReviewDraft(
    val storeId: String,
    val rating: Int,
    val priceCheck: PriceCheck?,
    val text: String,
)

interface ReviewRepository {
    suspend fun getReviewableVisit(storeId: String): Result<ReviewableVisit, DataError>
    suspend fun submit(draft: ReviewDraft): EmptyResult<DataError>
}
