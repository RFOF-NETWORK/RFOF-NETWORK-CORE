package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val address: String,
    val username: String,
    val role: String, // "ADMIN" or "USER"
    val usdtBalance: Double,
    val mtkBalance: Double,
    val privateKey: String,
    val registeredAt: Long
)
