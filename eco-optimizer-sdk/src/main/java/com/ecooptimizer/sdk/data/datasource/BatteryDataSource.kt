package com.ecooptimizer.sdk.data.datasource

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

interface BatteryDataSource {
    fun observeBatteryState(): Flow<BatteryInfo>
    suspend fun getCurrentBatteryInfo(): BatteryInfo?
}

data class BatteryInfo(
    val temperature: Float,
    val level: Int,
    val scale: Int,
    val isCharging: Boolean
)

class AndroidBatteryDataSource(
    private val context: Context
) : BatteryDataSource {
    
    override fun observeBatteryState(): Flow<BatteryInfo> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                try {
                    if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                        val batteryInfo = extractBatteryInfo(intent)
                        if (isValidBatteryInfo(batteryInfo)) {
                            trySend(batteryInfo)
                        }
                    }
                } catch (e: Exception) {
                    close(e)
                }
            }
        }
        
        try {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            context.registerReceiver(receiver, filter)
            
            val initialIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            initialIntent?.let {
                val batteryInfo = extractBatteryInfo(it)
                if (isValidBatteryInfo(batteryInfo)) {
                    trySend(batteryInfo)
                }
            }
        } catch (e: Exception) {
            close(e)
        }
        
        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (e: IllegalArgumentException) {
            } catch (e: Exception) {
            }
        }
    }
    
    private fun isValidBatteryInfo(batteryInfo: BatteryInfo): Boolean {
        return batteryInfo.level >= 0 && 
               batteryInfo.level <= batteryInfo.scale &&
               batteryInfo.scale > 0 &&
               batteryInfo.temperature >= 0
    }
    
    override suspend fun getCurrentBatteryInfo(): BatteryInfo? {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return intent?.let { extractBatteryInfo(it) }
    }
    
    private fun extractBatteryInfo(intent: Intent): BatteryInfo {
        val temperature = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
        val isCharging = plugged > 0 || 
            intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1) == BatteryManager.BATTERY_STATUS_CHARGING
        
        return BatteryInfo(
            temperature = temperature.toFloat(),
            level = level,
            scale = scale,
            isCharging = isCharging
        )
    }
}

