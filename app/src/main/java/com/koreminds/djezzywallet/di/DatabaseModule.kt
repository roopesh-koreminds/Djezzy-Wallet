package com.koreminds.djezzywallet.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.koreminds.djezzywallet.data.local.AppDatabase
import com.koreminds.djezzywallet.data.local.dao.BillDao
import com.koreminds.djezzywallet.data.local.dao.CardDao
import com.koreminds.djezzywallet.data.local.dao.ContactDao
import com.koreminds.djezzywallet.data.local.dao.LoanDao
import com.koreminds.djezzywallet.data.local.dao.TransactionDao
import com.koreminds.djezzywallet.data.local.dao.WalletDao
import com.koreminds.djezzywallet.data.mock.MockDataSeeder
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        seederProvider: Lazy<MockDataSeeder>
    ): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .fallbackToDestructiveMigration()
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    // Seed asynchronously after the database is created.
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        seederProvider.get().seedIfEmpty()
                    }
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    // Belt-and-braces: also seed on open if empty (covers re-installs / data clears).
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        seederProvider.get().seedIfEmpty()
                    }
                }
            })
            .build()
    }

    @Provides fun provideWalletDao(db: AppDatabase): WalletDao = db.walletDao()
    @Provides fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()
    @Provides fun provideContactDao(db: AppDatabase): ContactDao = db.contactDao()
    @Provides fun provideCardDao(db: AppDatabase): CardDao = db.cardDao()
    @Provides fun provideBillDao(db: AppDatabase): BillDao = db.billDao()
    @Provides fun provideLoanDao(db: AppDatabase): LoanDao = db.loanDao()
}
