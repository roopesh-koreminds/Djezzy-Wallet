package com.koreminds.djezzywallet.ui.send

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.koreminds.djezzywallet.data.local.entity.ContactEntity
import com.koreminds.djezzywallet.data.repository.ContactRepository
import com.koreminds.djezzywallet.data.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SendResult(val txRef: String, val isEscrow: Boolean)

@HiltViewModel
class SendViewModel @Inject constructor(
    contactRepository: ContactRepository,
    private val walletRepository: WalletRepository
) : ViewModel() {
    val contacts: StateFlow<List<ContactEntity>> = contactRepository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun contactById(id: Long): ContactEntity? = contacts.value.firstOrNull { it.id == id }

    suspend fun submit(contactId: Long, amount: Long): SendResult {
        val c = contactById(contactId) ?: error("Contact not found")
        val tx = walletRepository.sendP2P(c.name, c.phone, c.isRegistered, amount)
        return SendResult(tx.reference.orEmpty(), !c.isRegistered)
    }
}
