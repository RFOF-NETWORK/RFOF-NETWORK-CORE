package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "network_state")
data class NetworkStateEntity(
    @PrimaryKey val id: Int = 1,
    val adminAddress: String?,
    val totalMtkSupply: Double = 1_000_000.0,
    val usdtLiquidityPool: Double = 50_000.0,
    val totalP2PVolume: Double = 0.0,
    val protocolFeeAccumulated: Double = 0.0,
    val catBoxTargetTemp: Float = 21.5f,
    val catBoxCurrentTemp: Float = 22.1f,
    val catBoxCoolingMode: Boolean = true, // true = Peltier Cooling, false = PTC Heating
    val catBoxFanSpeed: Int = 2, // 0, 1, 2, 3
    val catBoxVibrationMode: String = "Eco-Glide", // "Soft Purr", "Eco-Glide", "Gravel", "Off-Road"
    val catBoxSafetyLock: Boolean = true,
    val catBoxWhiteNoise: Boolean = true
)
