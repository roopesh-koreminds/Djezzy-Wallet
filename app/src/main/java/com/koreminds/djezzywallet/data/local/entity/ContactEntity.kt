package com.koreminds.djezzywallet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val isRegistered: Boolean,
    val avatarColor: Long,
    val lastSeen: String
)
