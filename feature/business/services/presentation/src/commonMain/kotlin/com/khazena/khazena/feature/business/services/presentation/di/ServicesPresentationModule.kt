package com.khazena.khazena.feature.business.services.presentation.di

import com.khazena.khazena.feature.business.services.presentation.CategoriesViewModel
import com.khazena.khazena.feature.business.services.presentation.ServiceEditorViewModel
import com.khazena.khazena.feature.business.services.presentation.ServicesViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val servicesPresentationModule = module {
    viewModelOf(::ServicesViewModel)
    viewModelOf(::ServiceEditorViewModel)
    viewModelOf(::CategoriesViewModel)
}
