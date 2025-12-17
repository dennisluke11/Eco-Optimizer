package com.ecooptimizer.sdk.di

import android.content.Context
import com.ecooptimizer.sdk.data.datasource.AndroidBatteryDataSource
import com.ecooptimizer.sdk.data.datasource.BatteryDataSource
import com.ecooptimizer.sdk.data.repository.BatteryRepositoryImpl
import com.ecooptimizer.sdk.domain.model.PowerThresholds
import com.ecooptimizer.sdk.domain.repository.BatteryRepository
import com.ecooptimizer.sdk.domain.usecase.CalculatePowerStateUseCase
import com.ecooptimizer.sdk.domain.usecase.MonitorBatteryUseCase
import com.ecooptimizer.sdk.presentation.viewmodel.EcoOptimizerViewModel

object SDKModule {
    fun createBatteryDataSource(context: Context): BatteryDataSource {
        return AndroidBatteryDataSource(context.applicationContext)
    }
    
    fun createBatteryRepository(dataSource: BatteryDataSource): BatteryRepository {
        return BatteryRepositoryImpl(dataSource)
    }
    
    fun createCalculatePowerStateUseCase(thresholds: PowerThresholds): CalculatePowerStateUseCase {
        return CalculatePowerStateUseCase(thresholds)
    }
    
    fun createMonitorBatteryUseCase(
        repository: BatteryRepository,
        calculatePowerStateUseCase: CalculatePowerStateUseCase
    ): MonitorBatteryUseCase {
        return MonitorBatteryUseCase(repository, calculatePowerStateUseCase)
    }
    
    fun createViewModel(
        monitorBatteryUseCase: MonitorBatteryUseCase,
        calculatePowerStateUseCase: CalculatePowerStateUseCase
    ): EcoOptimizerViewModel {
        return EcoOptimizerViewModel(monitorBatteryUseCase, calculatePowerStateUseCase)
    }
}

