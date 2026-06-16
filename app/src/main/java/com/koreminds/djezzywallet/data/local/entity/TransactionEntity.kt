package com.koreminds.djezzywallet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class TxType { SEND, RECEIVE, RECHARGE, BILL, MERCHANT, REMITTANCE, BNPL }
enum class TxStatus { COMPLETED, PENDING_ESCROW, FAILED, SCHEDULED }

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val type: String, // TxType.name
    val status: String, // TxStatus.name
    val title: String,
    val subtitle: String,
    val amount: Long, // signed: negative = outflow
    val counterparty: String? = null,
    val reference: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    val txType: TxType get() = runCatching { TxType.valueOf(type) }.getOrDefault(TxType.SEND)
    val txStatus: TxStatus get() = runCatching { TxStatus.valueOf(status) }.getOrDefault(TxStatus.COMPLETED)
}
