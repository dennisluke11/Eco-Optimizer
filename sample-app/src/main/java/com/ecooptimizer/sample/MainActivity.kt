package com.ecooptimizer.sample

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ecooptimizer.sdk.EcoOptimizer
import com.ecooptimizer.sdk.PowerState

class MainActivity : AppCompatActivity() {
    
    private lateinit var powerStateText: TextView
    private lateinit var temperatureText: TextView
    private lateinit var dischargeRateText: TextView
    private lateinit var statusText: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        powerStateText = findViewById(R.id.powerStateText)
        temperatureText = findViewById(R.id.temperatureText)
        dischargeRateText = findViewById(R.id.dischargeRateText)
        statusText = findViewById(R.id.statusText)
        
        EcoOptimizer.initialize(this)
            .configureThresholds(
                highPowerThreshold = 0.15f,
                highTemperatureThreshold = 35f,
                criticalTemperatureThreshold = 40f
            )
            .setPowerCallback { powerState ->
                updatePowerState(powerState)
            }
            .setBatteryTemperatureCallback { temperature ->
                runOnUiThread {
                    temperatureText.text = "Temperature: ${String.format("%.1f", temperature)}°C"
                }
            }
            .setDischargeRateCallback { dischargeRate ->
                runOnUiThread {
                    dischargeRateText.text = "Discharge Rate: ${String.format("%.1f", dischargeRate)} mAh/h"
                }
            }
            .setErrorCallback { error ->
                runOnUiThread {
                    statusText.text = "Error: ${error.message}"
                }
            }
            .start()
        
        statusText.text = "Eco-Optimizer SDK is monitoring..."
        
        updateUIWithCurrentState()
    }
    
    private fun updateUIWithCurrentState() {
        val optimizer = EcoOptimizer.getInstance() ?: return
        
        val powerState = optimizer.getCurrentPowerStateSync()
        powerState?.let { updatePowerState(it) }
        
        val temperature = optimizer.getCurrentTemperature()
        temperature?.let {
            temperatureText.text = "Temperature: ${String.format("%.1f", it)}°C"
        }
        
        val dischargeRate = optimizer.getCurrentDischargeRate()
        dischargeRate?.let {
            dischargeRateText.text = "Discharge Rate: ${String.format("%.1f", it)} mAh/h"
        }
    }
    
    private fun updatePowerState(powerState: PowerState) {
        runOnUiThread {
            val (text, color) = when (powerState) {
                PowerState.NORMAL -> {
                    "NORMAL - Full operations allowed" to android.R.color.holo_green_dark
                }
                PowerState.HIGH -> {
                    "HIGH - Reduce operations (lower frame rates, pause sync, dark mode)" to android.R.color.holo_orange_dark
                }
                PowerState.LOW -> {
                    "LOW - Critical! Minimize all operations" to android.R.color.holo_red_dark
                }
            }
            
            powerStateText.text = "Power State: $text"
            powerStateText.setTextColor(ContextCompat.getColor(this, color))
            
            when (powerState) {
                PowerState.HIGH -> {}
                PowerState.LOW -> {}
                PowerState.NORMAL -> {}
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        EcoOptimizer.getInstance()?.stop()
    }
}

