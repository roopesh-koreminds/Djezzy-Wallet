package com.koreminds.djezzywallet.data.repository

import com.koreminds.djezzywallet.data.local.dao.TransactionDao
import com.koreminds.djezzywallet.data.local.dao.WalletDao
import com.koreminds.djezzywallet.data.local.entity.KycLevel
import com.koreminds.djezzywallet.data.local.entity.TransactionEntity
import com.koreminds.djezzywallet.data.local.entity.TxStatus
import com.koreminds.djezzywallet.data.local.entity.TxType
import com.koreminds.djezzywallet.data.local.entity.WalletEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletRepository @Inject constructor(
    private val walletDao: WalletDao,
    private val transactionDao: TransactionDao
) {
    fun observeWallet(): Flow<WalletEntity?> = walletDao.observe()
    fun observeRecentTransactions(limit: Int = 5): Flow<List<TransactionEntity>> = transactionDao.observeRecent(limit)
    fun observeAllTransactions(): Flow<List<TransactionEntity>> = transactionDao.observeAll()

    suspend fun debit(amount: Long, tx: TransactionEntity) {
        walletDao.adjustBalance(-amount)
        transactionDao.insert(tx)
    }

    suspend fun credit(amount: Long, tx: TransactionEntity) {
        walletDao.adjustBalance(amount)
        transactionDao.insert(tx)
    }

    suspend fun recordEscrow(tx: TransactionEntity) {
        // Funds held — debit the wallet so user sees balance reflect the hold
        walletDao.adjustBalance(tx.amount) // amount is negative
        transactionDao.insert(tx)
    }

    suspend fun upgradeKyc(level: KycLevel, cnibe: String? = null) {
        walletDao.upgradeKyc(level.ordinal, cnibe)
    }

    suspend fun sendP2P(recipientName: String, recipientPhone: String, isRegistered: Boolean, amount: Long): TransactionEntity {
        val tx = TransactionEntity(
            type = TxType.SEND.name,
            status = if (isRegistered) TxStatus.COMPLETED.name else TxStatus.PENDING_ESCROW.name,
            title = recipientName,
            subtitle = "P2P · $recipientPhone",
            amount = -amount,
            counterparty = recipientName,
            reference = "DJZ-${(100_000..999_999).random()}"
        )
        if (isRegistered) debit(amount, tx) else recordEscrow(tx)
        return tx
    }

    suspend fun rechargeFlexy(phone: String, amount: Long): TransactionEntity {
        val tx = TransactionEntity(
            type = TxType.RECHARGE.name,
            status = TxStatus.COMPLETED.name,
            title = "Flexy",
            subtitle = phone,
            amount = -amount,
            reference = "DJZ-RCH-${(10_000..99_999).random()}"
        )
        debit(amount, tx)
        return tx
    }

    suspend fun payBill(provider: String, ref: String, amount: Long): TransactionEntity {
        val tx = TransactionEntity(
            type = TxType.BILL.name,
            status = TxStatus.COMPLETED.name,
            title = provider,
            subtitle = "Facture · $ref",
            amount = -amount,
            reference = ref
        )
        debit(amount, tx)
        return tx
    }

    suspend fun payMerchant(merchantName: String, amount: Long): TransactionEntity {
        val tx = TransactionEntity(
            type = TxType.MERCHANT.name,
            status = TxStatus.COMPLETED.name,
            title = merchantName,
            subtitle = "QR Paiement",
            amount = -amount,
            reference = "DJZ-MCH-${(10_000..99_999).random()}"
        )
        debit(amount, tx)
        return tx
    }
}
