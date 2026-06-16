package com.koreminds.djezzywallet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CardScheme { VISA, MASTERCARD }
enum class CardType { VIRTUAL, PHYSICAL }

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheme: String,
    val type: String,
    val holder: String,
    val last4: String,
    val pan: String,
    val expiry: String,
    val cvv: String,
    val isFrozen: Boolean = false,
    val onlineEnabled: Boolean = true,
    val monthlyLimit: Long = 100_000,
    val monthlySpent: Long = 50_000,
    val geoRestriction: String = "Algérie uniquement"
)
