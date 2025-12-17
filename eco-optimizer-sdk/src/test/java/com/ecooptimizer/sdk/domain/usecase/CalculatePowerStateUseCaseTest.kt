package com.ecooptimizer.sdk.domain.usecase

import com.ecooptimizer.sdk.domain.model.BatteryState
import com.ecooptimizer.sdk.domain.model.PowerState
import com.ecooptimizer.sdk.domain.model.PowerThresholds
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatePowerStateUseCaseTest {

    private val defaultThresholds = PowerThresholds(
        highPowerThreshold = 0.15f,
        highTemperatureThreshold = 35f,
        criticalTemperatureThreshold = 40f,
        estimatedBatteryCapacity = 3000f
    )

    @Test
    fun `execute returns LOW when temperature exceeds critical threshold`() {
        val useCase = CalculatePowerStateUseCase(defaultThresholds)
        val batteryState = BatteryState(
            temperature = 41f,
            level = 0.5f,
            dischargeRate = 100f,
            timestamp = System.currentTimeMillis(),
            isCharging = false
        )

        val result = useCase.execute(batteryState)

        assertEquals(PowerState.LOW, result)
    }

    @Test
    fun `execute returns HIGH when temperature exceeds high threshold`() {
        val useCase = CalculatePowerStateUseCase(defaultThresholds)
        val batteryState = BatteryState(
            temperature = 36f,
            level = 0.5f,
            dischargeRate = 100f,
            timestamp = System.currentTimeMillis(),
            isCharging = false
        )

        val result = useCase.execute(batteryState)

        assertEquals(PowerState.HIGH, result)
    }

    @Test
    fun `execute returns HIGH when discharge rate exceeds threshold`() {
        val useCase = CalculatePowerStateUseCase(defaultThresholds)
        val batteryState = BatteryState(
            temperature = 30f,
            level = 0.5f,
            dischargeRate = 500f,
            timestamp = System.currentTimeMillis(),
            isCharging = false
        )

        val result = useCase.execute(batteryState)

        assertEquals(PowerState.HIGH, result)
    }

    @Test
    fun `execute returns NORMAL when all values are below thresholds`() {
        val useCase = CalculatePowerStateUseCase(defaultThresholds)
        val batteryState = BatteryState(
            temperature = 28f,
            level = 0.5f,
            dischargeRate = 200f,
            timestamp = System.currentTimeMillis(),
            isCharging = false
        )

        val result = useCase.execute(batteryState)

        assertEquals(PowerState.NORMAL, result)
    }

    @Test
    fun `execute returns HIGH when temperature at high threshold boundary`() {
        val useCase = CalculatePowerStateUseCase(defaultThresholds)
        val batteryState = BatteryState(
            temperature = 35f,
            level = 0.5f,
            dischargeRate = 100f,
            timestamp = System.currentTimeMillis(),
            isCharging = false
        )

        val result = useCase.execute(batteryState)

        assertEquals(PowerState.HIGH, result)
    }

    @Test
    fun `execute returns LOW when temperature at critical threshold boundary`() {
        val useCase = CalculatePowerStateUseCase(defaultThresholds)
        val batteryState = BatteryState(
            temperature = 40f,
            level = 0.5f,
            dischargeRate = 100f,
            timestamp = System.currentTimeMillis(),
            isCharging = false
        )

        val result = useCase.execute(batteryState)

        assertEquals(PowerState.LOW, result)
    }

    @Test
    fun `execute uses custom thresholds when provided`() {
        val customThresholds = PowerThresholds(
            highPowerThreshold = 0.20f,
            highTemperatureThreshold = 38f,
            criticalTemperatureThreshold = 42f,
            estimatedBatteryCapacity = 3000f
        )
        val useCase = CalculatePowerStateUseCase(customThresholds)

        val batteryState1 = BatteryState(
            temperature = 37f,
            level = 0.5f,
            dischargeRate = 100f,
            timestamp = System.currentTimeMillis(),
            isCharging = false
        )
        assertEquals(PowerState.NORMAL, useCase.execute(batteryState1))

        val batteryState2 = BatteryState(
            temperature = 39f,
            level = 0.5f,
            dischargeRate = 100f,
            timestamp = System.currentTimeMillis(),
            isCharging = false
        )
        assertEquals(PowerState.HIGH, useCase.execute(batteryState2))
    }

    @Test
    fun `execute calculates discharge rate threshold correctly`() {
        val useCase = CalculatePowerStateUseCase(defaultThresholds)
        val thresholdDischargeRate = 0.15f * 3000f

        val batteryState = BatteryState(
            temperature = 30f,
            level = 0.5f,
            dischargeRate = thresholdDischargeRate,
            timestamp = System.currentTimeMillis(),
            isCharging = false
        )

        val result = useCase.execute(batteryState)

        assertEquals(PowerState.HIGH, result)
    }
}

