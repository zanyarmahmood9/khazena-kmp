package com.khazena.khazena.feature.business.scan.presentation.di

import com.khazena.khazena.feature.business.scan.presentation.BillViewModel
import com.khazena.khazena.feature.business.scan.presentation.ReceiptViewModel
import com.khazena.khazena.feature.business.scan.presentation.ScanMemberViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val scanMemberPresentationModule = module {
    viewModelOf(::ScanMemberViewModel)
    viewModelOf(::BillViewModel)
    viewModelOf(::ReceiptViewModel)
}
