package com.khazena.khazena.feature.business.scan.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.khazena.khazena.feature.business.scan.domain.Receipt
import com.khazena.khazena.feature.business.scan.domain.ScanMemberRepository

class ReceiptViewModel(savedStateHandle: SavedStateHandle, repository: ScanMemberRepository) : ViewModel() {
    val receipt: Receipt? = repository.receipt(savedStateHandle[ReceiptRoute::receiptId.name] ?: "")
}
