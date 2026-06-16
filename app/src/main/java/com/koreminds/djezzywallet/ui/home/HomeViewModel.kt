package com.koreminds.djezzywallet.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.koreminds.djezzywallet.data.local.entity.TransactionEntity
import com.koreminds.djezzywallet.data.local.entity.WalletEntity
import com.koreminds.djezzywallet.data.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val wallet: WalletEntity? = null,
    val recent: List<TransactionEntity> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    walletRepository: WalletRepository
) : ViewModel() {
    val wallet: StateFlow<WalletEntity?> = walletRepository.observeWallet()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val recent: StateFlow<List<TransactionEntity>> = walletRepository.observeRecentTransactions(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
