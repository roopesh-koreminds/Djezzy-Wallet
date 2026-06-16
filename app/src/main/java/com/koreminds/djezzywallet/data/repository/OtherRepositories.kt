package com.koreminds.djezzywallet.data.repository

import com.koreminds.djezzywallet.data.local.dao.BillDao
import com.koreminds.djezzywallet.data.local.dao.CardDao
import com.koreminds.djezzywallet.data.local.dao.ContactDao
import com.koreminds.djezzywallet.data.local.dao.LoanDao
import com.koreminds.djezzywallet.data.local.entity.BillEntity
import com.koreminds.djezzywallet.data.local.entity.CardEntity
import com.koreminds.djezzywallet.data.local.entity.ContactEntity
import com.koreminds.djezzywallet.data.local.entity.LoanEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactRepository @Inject constructor(private val dao: ContactDao) {
    fun observe(): Flow<List<ContactEntity>> = dao.observeAll()
}

@Singleton
class CardRepository @Inject constructor(private val dao: CardDao) {
    fun observe(): Flow<List<CardEntity>> = dao.observeAll()
    suspend fun byId(id: Long) = dao.byId(id)
    suspend fun update(card: CardEntity) = dao.update(card)
}

@Singleton
class BillRepository @Inject constructor(private val dao: BillDao) {
    fun observePending(): Flow<List<BillEntity>> = dao.observePending()
    suspend fun byId(id: String) = dao.byId(id)
    suspend fun markPaid(id: String) = dao.markPaid(id)
}

@Singleton
class LoanRepository @Inject constructor(private val dao: LoanDao) {
    fun observe(): Flow<List<LoanEntity>> = dao.observeAll()
    suspend fun create(loan: LoanEntity) = dao.insert(loan)
}
