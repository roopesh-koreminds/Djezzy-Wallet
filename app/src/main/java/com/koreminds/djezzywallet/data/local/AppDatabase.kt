package com.koreminds.djezzywallet.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.koreminds.djezzywallet.data.local.dao.BillDao
import com.koreminds.djezzywallet.data.local.dao.CardDao
import com.koreminds.djezzywallet.data.local.dao.ContactDao
import com.koreminds.djezzywallet.data.local.dao.LoanDao
import com.koreminds.djezzywallet.data.local.dao.TransactionDao
import com.koreminds.djezzywallet.data.local.dao.WalletDao
import com.koreminds.djezzywallet.data.local.entity.BillEntity
import com.koreminds.djezzywallet.data.local.entity.CardEntity
import com.koreminds.djezzywallet.data.local.entity.ContactEntity
import com.koreminds.djezzywallet.data.local.entity.LoanEntity
import com.koreminds.djezzywallet.data.local.entity.TransactionEntity
import com.koreminds.djezzywallet.data.local.entity.WalletEntity

@Database(
    entities = [
        WalletEntity::class,
        TransactionEntity::class,
        ContactEntity::class,
        CardEntity::class,
        BillEntity::class,
        LoanEntity::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao
    abstract fun contactDao(): ContactDao
    abstract fun cardDao(): CardDao
    abstract fun billDao(): BillDao
    abstract fun loanDao(): LoanDao

    companion object {
        const val NAME = "djezzy_wallet.db"
    }
}
