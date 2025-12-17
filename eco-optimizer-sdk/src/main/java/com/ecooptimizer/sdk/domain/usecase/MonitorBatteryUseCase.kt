package com.ecooptimizer.sdk.domain.usecase

import com.ecooptimizer.sdk.domain.model.BatteryState
import com.ecooptimizer.sdk.domain.model.PowerState
import com.ecooptimizer.sdk.domain.repository.BatteryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MonitorBatteryUseCase(
    private val batteryRepository: BatteryRepository,
    private val calculatePowerStateUseCase: CalculatePowerStateUseCase
) {
    fun observePowerState(): Flow<PowerState> {
        return batteryRepository.observeBatteryState()
            .map { batteryState ->
                calculatePowerStateUseCase.execute(batteryState)
            }
    }
    
    fun observeBatteryState(): Flow<BatteryState> {
        return batteryRepository.observeBatteryState()
    }
    
    suspend fun getCurrentPowerState(): PowerState? {
        val batteryState = batteryRepository.getCurrentBatteryState() ?: return null
        return calculatePowerStateUseCase.execute(batteryState)
    }
    
    suspend fun startMonitoring() {
        batteryRepository.startMonitoring()
    }
    
    suspend fun stopMonitoring() {
        batteryRepository.stopMonitoring()
    }
}

