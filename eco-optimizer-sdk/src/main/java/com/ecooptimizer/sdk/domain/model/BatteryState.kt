package com.ecooptimizer.sdk.domain.model

data class BatteryState(
    val temperature: Float,
    val level: Float,
    val dischargeRate: Float,
    val timestamp: Long,
    val isCharging: Boolean
)

