package com.ecooptimizer.sdk

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.ecooptimizer.sdk.di.SDKModule
import com.ecooptimizer.sdk.domain.model.PowerThresholds
import com.ecooptimizer.sdk.presentation.viewmodel.EcoOptimizerViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

typealias PowerState = com.ecooptimizer.sdk.domain.model.PowerState

/**
 * Eco-Optimizer SDK - A lightweight battery monitoring SDK for Android apps.
 * 
 * Monitors battery temperature and discharge rates in real-time, providing
 * callbacks to help developers optimize their app's energy consumption.
 * 
 * Usage:
 * ```
 * EcoOptimizer.initialize(context)
 *     .configureThresholds(
 *         highPowerThreshold = 0.15f,
 *         highTemperatureThreshold = 35f,
 *         criticalTemperatureThreshold = 40f
 *     )
 *     .setPowerCallback { powerState ->
 *         when (powerState) {
 *             PowerState.HIGH -> { /* Reduce operations */ }
 *             PowerState.NORMAL -> { /* Resume normal operations */ }
 *             PowerState.LOW -> { /* Minimize all operations */ }
 *         }
 *     }
 *     .start()
 * ```
 */
class EcoOptimizer private constructor() : DefaultLifecycleObserver {
    
    private var context: Context? = null
    private var viewModel: EcoOptimizerViewModel? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var customThresholds: PowerThresholds? = null
    
    companion object {
        @Volatile
        private var INSTANCE: EcoOptimizer? = null
        
        @JvmStatic
        fun initialize(context: Context): EcoOptimizer {
            require(context != null) { "Context cannot be null" }
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: EcoOptimizer().apply {
                    this.context = context.applicationContext
                    initializeViewModel(context.applicationContext)
                    ProcessLifecycleOwner.get().lifecycle.addObserver(this)
                    INSTANCE = this
                }
            }
        }
        
        @JvmStatic
        fun getInstance(): EcoOptimizer? = INSTANCE
    }
    
    private fun initializeViewModel(context: Context) {
        val thresholds = customThresholds ?: PowerThresholds()
        val dataSource = SDKModule.createBatteryDataSource(context)
        val repository = SDKModule.createBatteryRepository(dataSource)
        val calculatePowerStateUseCase = SDKModule.createCalculatePowerStateUseCase(thresholds)
        val monitorBatteryUseCase = SDKModule.createMonitorBatteryUseCase(
            repository,
            calculatePowerStateUseCase
        )
        viewModel = SDKModule.createViewModel(monitorBatteryUseCase, calculatePowerStateUseCase)
    }
    
    fun setPowerCallback(callback: (PowerState) -> Unit): EcoOptimizer {
        require(callback != null) { "Callback cannot be null" }
        viewModel?.setPowerCallback(callback)
        return this
    }
    
    fun setBatteryTemperatureCallback(callback: (Float) -> Unit): EcoOptimizer {
        require(callback != null) { "Callback cannot be null" }
        viewModel?.setBatteryTemperatureCallback(callback)
        return this
    }
    
    fun setDischargeRateCallback(callback: (Float) -> Unit): EcoOptimizer {
        require(callback != null) { "Callback cannot be null" }
        viewModel?.setDischargeRateCallback(callback)
        return this
    }
    
    fun setErrorCallback(callback: (Throwable) -> Unit): EcoOptimizer {
        require(callback != null) { "Callback cannot be null" }
        viewModel?.setErrorCallback(callback)
        return this
    }
    
    fun configureThresholds(
        highPowerThreshold: Float = 0.15f,
        highTemperatureThreshold: Float = 35f,
        criticalTemperatureThreshold: Float = 40f
    ): EcoOptimizer {
        require(highPowerThreshold > 0f) { 
            "High power threshold must be positive, got: $highPowerThreshold" 
        }
        require(highTemperatureThreshold > 0f) { 
            "High temperature threshold must be positive, got: $highTemperatureThreshold" 
        }
        require(criticalTemperatureThreshold > highTemperatureThreshold) { 
            "Critical temperature threshold ($criticalTemperatureThreshold) must be greater than high threshold ($highTemperatureThreshold)" 
        }
        require(highTemperatureThreshold < 100f) { 
            "Temperature thresholds must be reasonable (< 100°C), got: $highTemperatureThreshold" 
        }
        require(criticalTemperatureThreshold < 100f) { 
            "Critical temperature threshold must be reasonable (< 100°C), got: $criticalTemperatureThreshold" 
        }
        
        customThresholds = PowerThresholds(
            highPowerThreshold = highPowerThreshold,
            highTemperatureThreshold = highTemperatureThreshold,
            criticalTemperatureThreshold = criticalTemperatureThreshold
        )
        val ctx = context
        if (ctx != null && viewModel == null) {
            initializeViewModel(ctx)
        }
        return this
    }
    
    fun start(): EcoOptimizer {
        if (viewModel == null) {
            val ctx = context
            if (ctx != null) {
                initializeViewModel(ctx)
            }
        }
        viewModel?.startMonitoring()
        return this
    }
    
    fun stop() {
        viewModel?.stopMonitoring()
    }
    
    suspend fun getCurrentPowerState(): PowerState? {
        if (viewModel == null) return null
        return viewModel?.getCurrentPowerState()
    }
    
    fun getCurrentPowerStateSync(): PowerState? {
        if (viewModel == null) return null
        return viewModel?.powerState?.value
    }
    
    fun getCurrentTemperature(): Float? {
        if (viewModel == null) return null
        return viewModel?.batteryState?.value?.temperature
    }
    
    fun getCurrentDischargeRate(): Float? {
        if (viewModel == null) return null
        return viewModel?.batteryState?.value?.dischargeRate
    }
    
    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
    }
    
    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        stop()
        viewModel = null
        context = null
        INSTANCE = null
    }
}
