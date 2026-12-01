package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nec_certificates")
data class NecCertificateEntity(
    @PrimaryKey val id: String, // e.g. "NEC-001" or UUID
    val ownerAddress: String, // Soulbound: bound permanently to this address
    val creatorUsername: String,
    val title: String,
    val category: String, // "CANVAS_TENT", "TRIKE_MODULE", "CAT_AIRLOCK"
    val canvasSpec: String,
    val frameSpec: String,
    val airlockSpec: String,
    val extras: String,
    val ipfsHash: String,
    val sha256Proof: String,
    val mintedAt: Long,
    val isSoulbound: Boolean = true
)
