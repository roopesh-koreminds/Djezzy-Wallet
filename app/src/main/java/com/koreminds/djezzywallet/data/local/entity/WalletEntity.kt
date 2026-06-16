package com.koreminds.djezzywallet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class KycLevel(val limit: Long, val label: String) {
    LEVEL_1(100_000, "Niveau 1 · SIM"),
    LEVEL_2(500_000, "Niveau 2 · CNIBE"),
    LEVEL_3(1_000_000, "Niveau 3 · Vidéo");

    companion object {
        fun fromOrdinal(o: Int): KycLevel = entries.getOrNull(o) ?: LEVEL_1
    }
}

@Entity(tableName = "wallet")
data class WalletEntity(
    @PrimaryKey val id: Int = 1,
    val userName: String,
    val phoneNumber: String,
    val balance: Long,
    val kycLevel: Int = 0,
    val cnibeId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val kyc: KycLevel get() = KycLevel.fromOrdinal(kycLevel)
    val limit: Long get() = kyc.limit
}
