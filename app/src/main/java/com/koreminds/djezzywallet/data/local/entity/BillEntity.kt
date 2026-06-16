package com.koreminds.djezzywallet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey val id: String,
    val providerId: String,
    val providerName: String,
    val category: String,
    val emoji: String,
    val accentColor: Long,
    val customerRef: String,
    val period: String,
    val amount: Long,
    val dueDate: String,
    val isPaid: Boolean = false
)
