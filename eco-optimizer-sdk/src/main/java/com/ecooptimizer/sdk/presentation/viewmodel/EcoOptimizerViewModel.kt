package com.ecooptimizer.sdk.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecooptimizer.sdk.domain.model.BatteryState
import com.ecooptimizer.sdk.domain.model.PowerState
import com.ecooptimizer.sdk.domain.model.PowerThresholds
import com.ecooptimizer.sdk.domain.usecase.CalculatePowerStateUseCase
import com.ecooptimizer.sdk.domain.usecase.MonitorBatteryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class EcoOptimizerViewModel(
    private val monitorBatteryUseCase: MonitorBatteryUseCase,
    private val calculatePowerStateUseCase: CalculatePowerStateUseCase
) : ViewModel() {
    
    private val _powerState = MutableStateFlow<PowerState?>(null)
    val powerState: StateFlow<PowerState?> = _powerState.asStateFlow()
    
    private val _batteryState = MutableStateFlow<BatteryState?>(null)
    val batteryState: StateFlow<BatteryState?> = _batteryState.asStateFlow()
    
    private var powerCallback: ((PowerState) -> Unit)? = null
    private var batteryTemperatureCallback: ((Float) -> Unit)? = null
    private var dischargeRateCallback: ((Float) -> Unit)? = null
    private var errorCallback: ((Throwable) -> Unit)? = null
    
    init {
        observePowerState()
        observeBatteryState()
    }
    
    fun setPowerCallback(callback: (PowerState) -> Unit) {
        powerCallback = callback
        _powerState.value?.let { 
            try {
                callback(it)
            } catch (e: Exception) {
                errorCallback?.invoke(e)
            }
        }
    }
    
    fun setBatteryTemperatureCallback(callback: (Float) -> Unit) {
        batteryTemperatureCallback = callback
        _batteryState.value?.let { 
            try {
                callback(it.temperature)
            } catch (e: Exception) {
                errorCallback?.invoke(e)
            }
        }
    }
    
    fun setDischargeRateCallback(callback: (Float) -> Unit) {
        dischargeRateCallback = callback
        _batteryState.value?.let { 
            try {
                callback(it.dischargeRate)
            } catch (e: Exception) {
                errorCallback?.invoke(e)
            }
        }
    }
    
    fun setErrorCallback(callback: (Throwable) -> Unit) {
        errorCallback = callback
    }
    
    fun updateThresholds(thresholds: PowerThresholds) {
    }
    
    fun startMonitoring() {
        viewModelScope.launch {
            monitorBatteryUseCase.startMonitoring()
        }
    }
    
    fun stopMonitoring() {
        viewModelScope.launch {
            monitorBatteryUseCase.stopMonitoring()
        }
    }
    
    suspend fun getCurrentPowerState(): PowerState? {
        return monitorBatteryUseCase.getCurrentPowerState()
    }
    
    private fun observePowerState() {
        monitorBatteryUseCase.observePowerState()
            .catch { e ->
                errorCallback?.invoke(e)
            }
            .onEach { state ->
                _powerState.value = state
                powerCallback?.let { callback ->
                    try {
                        callback(state)
                    } catch (e: Exception) {
                        errorCallback?.invoke(e)
                    }
                }
            }
            .launchIn(viewModelScope)
    }
    
    private fun observeBatteryState() {
        monitorBatteryUseCase.observeBatteryState()
            .catch { e ->
                errorCallback?.invoke(e)
            }
            .onEach { state ->
                _batteryState.value = state
                batteryTemperatureCallback?.let { callback ->
                    try {
                        callback(state.temperature)
                    } catch (e: Exception) {
                        errorCallback?.invoke(e)
                    }
                }
                dischargeRateCallback?.let { callback ->
                    try {
                        callback(state.dischargeRate)
                    } catch (e: Exception) {
                        errorCallback?.invoke(e)
                    }
                }
            }
            .launchIn(viewModelScope)
    }
    
    override fun onCleared() {
        super.onCleared()
        stopMonitoring()
    }
}

