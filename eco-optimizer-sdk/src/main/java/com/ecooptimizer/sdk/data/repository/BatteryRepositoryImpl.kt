package com.ecooptimizer.sdk.data.repository

import com.ecooptimizer.sdk.data.datasource.BatteryDataSource
import com.ecooptimizer.sdk.data.mapper.BatteryStateMapper
import com.ecooptimizer.sdk.domain.model.BatteryState
import com.ecooptimizer.sdk.domain.repository.BatteryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan

class BatteryRepositoryImpl(
    private val batteryDataSource: BatteryDataSource
) : BatteryRepository {
    
    private val _isMonitoring = MutableStateFlow(false)
    private val previousState = MutableStateFlow<BatteryState?>(null)
    
    override fun observeBatteryState(): Flow<BatteryState> {
        return batteryDataSource.observeBatteryState()
            .map { batteryInfo ->
                BatteryStateMapper.toBatteryState(batteryInfo, previousState.value)
            }
            .filter { it != null }
            .map { state ->
                previousState.value = state
                state!!
            }
    }
    
    override suspend fun getCurrentBatteryState(): BatteryState? {
        val batteryInfo = batteryDataSource.getCurrentBatteryInfo() ?: return null
        val state = BatteryStateMapper.toBatteryState(batteryInfo, previousState.value)
        previousState.value = state
        return state
    }
    
    override suspend fun startMonitoring() {
        _isMonitoring.value = true
    }
    
    override suspend fun stopMonitoring() {
        _isMonitoring.value = false
    }
    
    override fun isMonitoring(): Boolean = _isMonitoring.value
}

