package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val txHash: String,
    val buyerAddress: String,
    val buyerUsername: String,
    val sellerAddress: String,
    val sellerUsername: String,
    val listingTitle: String,
    val totalUsdt: Double,
    val sellerCutUsdt: Double, // 90%
    val liquidityCutUsdt: Double, // 10%
    val mtkPriceBefore: Double,
    val mtkPriceAfter: Double,
    val timestamp: Long,
    val blockNumber: Long
)
