package com.koreminds.djezzywallet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "loans")
data class LoanEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val merchantName: String,
    val totalAmount: Long,
    val installmentCount: Int,
    val installmentAmount: Long,
    val nextDueDate: String,
    val paidInstallments: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progress: Float get() = paidInstallments.toFloat() / installmentCount
    val remainingAmount: Long get() = installmentAmount * (installmentCount - paidInstallments)
}
