package com.ecooptimizer.sdk.data.mapper

import com.ecooptimizer.sdk.data.datasource.BatteryInfo
import com.ecooptimizer.sdk.domain.model.BatteryState
import kotlin.math.abs

object BatteryStateMapper {
    fun toBatteryState(
        batteryInfo: BatteryInfo,
        previousState: BatteryState? = null
    ): BatteryState? {
        if (!isValidBatteryInfo(batteryInfo)) return null
        
        val rawTemperature = batteryInfo.temperature / 10f
        val level = batteryInfo.level.toFloat() / batteryInfo.scale.toFloat()
        val timestamp = System.currentTimeMillis()
        
        if (level < 0f || level > 1f) return null
        if (rawTemperature <= 0f || rawTemperature > 100f) return null
        if (rawTemperature < 10f && !isValidLowTemperature(rawTemperature)) return null
        
        val temperature = rawTemperature
        
        val isCharging = batteryInfo.isCharging
        val dischargeRate = calculateDischargeRate(
            currentLevel = level,
            previousState = previousState,
            currentTime = timestamp,
            isCharging = isCharging
        )
        
        return BatteryState(
            temperature = temperature,
            level = level,
            dischargeRate = dischargeRate,
            timestamp = timestamp,
            isCharging = isCharging
        )
    }
    
    private fun calculateDischargeRate(
        currentLevel: Float,
        previousState: BatteryState?,
        currentTime: Long,
        isCharging: Boolean
    ): Float {
        if (previousState == null) return 0f
        if (isCharging || previousState.isCharging) return 0f
        
        val timeDelta = (currentTime - previousState.timestamp) / 1000f / 3600f
        if (timeDelta <= 0) return 0f
        if (timeDelta > 24f) return 0f
        
        val levelDelta = previousState.level - currentLevel
        if (levelDelta <= 0) return 0f
        if (levelDelta > 0.1f && timeDelta < 0.001f) return 0f
        
        if (currentLevel > previousState.level + 0.05f) return 0f
        
        val estimatedCapacity = 3000f
        val dischargeRate = abs(levelDelta * estimatedCapacity / timeDelta)
        return if (dischargeRate > 10000f) 0f else dischargeRate
    }
    
    private fun isValidBatteryInfo(batteryInfo: BatteryInfo): Boolean {
        return batteryInfo.level >= 0 && 
               batteryInfo.level <= batteryInfo.scale &&
               batteryInfo.scale > 0 &&
               batteryInfo.temperature >= 0 &&
               batteryInfo.temperature <= 1000f
    }
    
    private fun isValidLowTemperature(temperature: Float): Boolean {
        return temperature >= -10f && temperature < 10f
    }
}

