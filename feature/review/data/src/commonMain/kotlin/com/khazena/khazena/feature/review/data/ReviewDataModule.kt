package com.khazena.khazena.feature.review.data

import com.khazena.khazena.feature.review.domain.ReviewRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val reviewDataModule = module {
    singleOf(::FakeReviewRepository) bind ReviewRepository::class
}
