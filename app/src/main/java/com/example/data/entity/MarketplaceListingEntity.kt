package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "marketplace_listings")
data class MarketplaceListingEntity(
    @PrimaryKey val id: String,
    val sellerAddress: String,
    val sellerUsername: String,
    val title: String,
    val description: String,
    val category: String, // "CANVAS_MODULE", "AIR_FRAME", "ALU_POLES", "CAT_AIRLOCK", "TRIKE_PART", "NEC_BLUEPRINT"
    val priceUsdt: Double,
    val stock: Int,
    val isSoldOut: Boolean = false,
    val necTokenId: String? = null,
    val createdAt: Long
)
