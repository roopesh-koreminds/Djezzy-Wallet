package com.koreminds.djezzywallet.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.koreminds.djezzywallet.data.local.entity.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet WHERE id = 1")
    fun observe(): Flow<WalletEntity?>

    @Query("SELECT * FROM wallet WHERE id = 1")
    suspend fun get(): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(wallet: WalletEntity)

    @Update
    suspend fun update(wallet: WalletEntity)

    @Query("UPDATE wallet SET balance = balance + :delta WHERE id = 1")
    suspend fun adjustBalance(delta: Long)

    @Query("UPDATE wallet SET kycLevel = :level, cnibeId = :cnibe WHERE id = 1")
    suspend fun upgradeKyc(level: Int, cnibe: String?)
}
