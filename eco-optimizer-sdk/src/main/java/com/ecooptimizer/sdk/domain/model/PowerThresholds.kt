package com.ecooptimizer.sdk.domain.model

data class PowerThresholds(
    val highPowerThreshold: Float = 0.15f,
    val highTemperatureThreshold: Float = 35f,
    val criticalTemperatureThreshold: Float = 40f,
    val estimatedBatteryCapacity: Float = 3000f
)

