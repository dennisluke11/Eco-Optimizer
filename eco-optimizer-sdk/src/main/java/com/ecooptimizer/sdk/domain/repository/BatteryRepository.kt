package com.ecooptimizer.sdk.domain.repository

import com.ecooptimizer.sdk.domain.model.BatteryState
import kotlinx.coroutines.flow.Flow

interface BatteryRepository {
    fun observeBatteryState(): Flow<BatteryState>
    suspend fun getCurrentBatteryState(): BatteryState?
    suspend fun startMonitoring()
    suspend fun stopMonitoring()
    fun isMonitoring(): Boolean
}

