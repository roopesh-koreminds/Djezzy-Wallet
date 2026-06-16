package com.koreminds.djezzywallet.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.koreminds.djezzywallet.data.local.entity.BillEntity
import com.koreminds.djezzywallet.data.local.entity.CardEntity
import com.koreminds.djezzywallet.data.local.entity.ContactEntity
import com.koreminds.djezzywallet.data.local.entity.LoanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY name")
    fun observeAll(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contacts: List<ContactEntity>)

    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun count(): Int
}

@Dao
interface CardDao {
    @Query("SELECT * FROM cards")
    fun observeAll(): Flow<List<CardEntity>>

    @Query("SELECT * FROM cards WHERE id = :id")
    suspend fun byId(id: Long): CardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<CardEntity>)

    @Update
    suspend fun update(card: CardEntity)

    @Query("SELECT COUNT(*) FROM cards")
    suspend fun count(): Int
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills WHERE isPaid = 0 ORDER BY dueDate")
    fun observePending(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE id = :id")
    suspend fun byId(id: String): BillEntity?

    @Query("UPDATE bills SET isPaid = 1 WHERE id = :id")
    suspend fun markPaid(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bills: List<BillEntity>)

    @Query("SELECT COUNT(*) FROM bills")
    suspend fun count(): Int
}

@Dao
interface LoanDao {
    @Query("SELECT * FROM loans ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<LoanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(loan: LoanEntity)

    @Query("UPDATE loans SET paidInstallments = paidInstallments + 1 WHERE id = :id")
    suspend fun payInstallment(id: String)
}
