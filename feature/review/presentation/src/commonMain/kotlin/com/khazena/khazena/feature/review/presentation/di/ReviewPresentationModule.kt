package com.khazena.khazena.feature.review.presentation.di

import com.khazena.khazena.feature.review.presentation.WriteReviewViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val reviewPresentationModule = module {
    viewModelOf(::WriteReviewViewModel)
}
