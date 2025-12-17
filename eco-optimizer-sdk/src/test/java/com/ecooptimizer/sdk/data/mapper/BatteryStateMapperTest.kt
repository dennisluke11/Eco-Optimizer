package com.ecooptimizer.sdk.data.mapper

import com.ecooptimizer.sdk.data.datasource.BatteryInfo
import com.ecooptimizer.sdk.domain.model.BatteryState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BatteryStateMapperTest {

    @Test
    fun `toBatteryState converts temperature from tenths of degrees`() {
        val batteryInfo = BatteryInfo(
            temperature = 275f,
            level = 50,
            scale = 100,
            isCharging = false
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo)

        assertNotNull(result)
        assertEquals(27.5f, result!!.temperature, 0.01f)
    }

    @Test
    fun `toBatteryState normalizes battery level to 0-1 range`() {
        val batteryInfo = BatteryInfo(
            temperature = 250f,
            level = 75,
            scale = 100,
            isCharging = false
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo)

        assertNotNull(result)
        assertEquals(0.75f, result!!.level, 0.01f)
    }

    @Test
    fun `toBatteryState returns null for invalid battery level`() {
        val batteryInfo = BatteryInfo(
            temperature = 250f,
            level = 150,
            scale = 100,
            isCharging = false
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo)

        assertNull(result)
    }

    @Test
    fun `toBatteryState returns null for invalid temperature`() {
        val batteryInfo = BatteryInfo(
            temperature = 1200f,
            level = 50,
            scale = 100,
            isCharging = false
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo)

        assertNull(result)
    }

    @Test
    fun `toBatteryState returns null for negative level`() {
        val batteryInfo = BatteryInfo(
            temperature = 250f,
            level = -10,
            scale = 100,
            isCharging = false
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo)

        assertNull(result)
    }

    @Test
    fun `toBatteryState returns null for zero scale`() {
        val batteryInfo = BatteryInfo(
            temperature = 250f,
            level = 50,
            scale = 0,
            isCharging = false
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo)

        assertNull(result)
    }

    @Test
    fun `toBatteryState calculates discharge rate when previous state exists`() {
        val previousState = BatteryState(
            temperature = 25f,
            level = 0.80f,
            dischargeRate = 0f,
            timestamp = System.currentTimeMillis() - 3600000,
            isCharging = false
        )

        val batteryInfo = BatteryInfo(
            temperature = 250f,
            level = 75,
            scale = 100,
            isCharging = false
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo, previousState)

        assertNotNull(result)
        assertNotNull(result!!.dischargeRate)
    }

    @Test
    fun `toBatteryState returns zero discharge rate when charging`() {
        val previousState = BatteryState(
            temperature = 25f,
            level = 0.80f,
            dischargeRate = 0f,
            timestamp = System.currentTimeMillis() - 3600000,
            isCharging = false
        )

        val batteryInfo = BatteryInfo(
            temperature = 250f,
            level = 75,
            scale = 100,
            isCharging = true
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo, previousState)

        assertNotNull(result)
        assertEquals(0f, result!!.dischargeRate, 0.01f)
    }

    @Test
    fun `toBatteryState returns zero discharge rate when no previous state`() {
        val batteryInfo = BatteryInfo(
            temperature = 250f,
            level = 50,
            scale = 100,
            isCharging = false
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo, null)

        assertNotNull(result)
        assertEquals(0f, result!!.dischargeRate, 0.01f)
    }

    @Test
    fun `toBatteryState preserves charging state`() {
        val batteryInfo = BatteryInfo(
            temperature = 250f,
            level = 50,
            scale = 100,
            isCharging = true
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo)

        assertNotNull(result)
        assertEquals(true, result!!.isCharging)
    }

    @Test
    fun `toBatteryState handles valid low temperature`() {
        val batteryInfo = BatteryInfo(
            temperature = 50f,
            level = 50,
            scale = 100,
            isCharging = false
        )

        val result = BatteryStateMapper.toBatteryState(batteryInfo)

        assertNotNull(result)
        assertEquals(5.0f, result!!.temperature, 0.01f)
    }
}

