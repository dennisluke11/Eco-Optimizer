# SDK Behavior When Device is Charging

## ✅ Yes, SDK Emits Latest Data When Charging

The SDK **continues to emit data** when the device is charging. Here's how it works:

---

## 📡 How It Works

### 1. **Android Broadcasts Battery Changes**

Android's `ACTION_BATTERY_CHANGED` broadcast fires whenever:
- ✅ Battery level changes
- ✅ **Charging state changes** (plugged/unplugged)
- ✅ Temperature changes
- ✅ Battery status changes

**This means:** When you plug in or unplug the charger, Android immediately sends a broadcast.

### 2. **SDK Receives All Updates**

The SDK's `BroadcastReceiver` listens to **all** battery changes:

```kotlin
override fun onReceive(context: Context?, intent: Intent?) {
    if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
        val batteryInfo = extractBatteryInfo(intent)
        if (isValidBatteryInfo(batteryInfo)) {
            trySend(batteryInfo)  // ✅ Emits data immediately
        }
    }
}
```

**Result:** SDK receives and emits data **immediately** when charging state changes.

---

## 📊 What Data is Emitted When Charging?

### ✅ Data That's Still Emitted:

1. **Temperature** ✅
   - Still valid and accurate
   - Battery temperature is monitored even when charging
   - Example: 28.5°C

2. **Battery Level** ✅
   - Still valid and accurate
   - Shows current battery percentage
   - Example: 75% (0.75)

3. **Charging State** ✅
   - `isCharging = true`
   - Indicates device is charging

4. **Timestamp** ✅
   - Current time when data was captured

### ⚠️ Data That Changes:

1. **Discharge Rate** → **0 mAh/h**
   - Set to 0 when charging (makes sense - battery is not discharging)
   - Prevents invalid calculations

---

## 🔄 Example Flow

### Scenario: User Plugs in Charger

**Before Charging:**
```
BatteryState(
    temperature = 28.5°C,
    level = 0.45 (45%),
    dischargeRate = 250 mAh/h,
    isCharging = false
)
```

**When Charger Plugged In:**
```
Android sends ACTION_BATTERY_CHANGED broadcast
    ↓
SDK BroadcastReceiver receives it immediately
    ↓
SDK extracts battery info (isCharging = true)
    ↓
SDK emits BatteryState:
    temperature = 28.5°C ✅
    level = 0.45 (45%) ✅
    dischargeRate = 0 mAh/h ✅ (set to 0 when charging)
    isCharging = true ✅
```

**While Charging:**
```
SDK continues to emit updates:
- Battery level increases: 45% → 50% → 55%...
- Temperature may change
- Discharge rate remains 0
- isCharging = true
```

**When Charger Unplugged:**
```
Android sends ACTION_BATTERY_CHANGED broadcast
    ↓
SDK immediately detects isCharging = false
    ↓
SDK emits BatteryState:
    temperature = 29.0°C ✅
    level = 0.60 (60%) ✅
    dischargeRate = 0 mAh/h (will calculate on next update)
    isCharging = false ✅
```

---

## ✅ Key Points

### 1. **Real-Time Updates**
- ✅ SDK emits data **immediately** when charging state changes
- ✅ No delay - uses Android's broadcast system
- ✅ Updates continue while charging

### 2. **All Metrics Available**
- ✅ Temperature: Still accurate
- ✅ Battery Level: Still accurate
- ✅ Charging State: Correctly detected
- ✅ Discharge Rate: Set to 0 (correct behavior)

### 3. **Power State Calculation**
- ✅ Temperature-based power state still works
- ✅ Discharge rate-based power state: Uses 0 mAh/h (won't trigger HIGH)
- ✅ Overall: Power state calculation still works correctly

---

## 💡 Usage Example

```kotlin
EcoOptimizer.initialize(this)
    .setBatteryTemperatureCallback { temperature ->
        // ✅ Still receives temperature updates when charging
        Log.d("SDK", "Temperature: ${temperature}°C")
    }
    .setDischargeRateCallback { dischargeRate ->
        // ✅ Receives 0 mAh/h when charging (correct behavior)
        if (dischargeRate == 0f) {
            Log.d("SDK", "Device is charging")
        } else {
            Log.d("SDK", "Discharge rate: ${dischargeRate} mAh/h")
        }
    }
    .setPowerCallback { powerState ->
        // ✅ Still receives power state updates
        // Based on temperature (discharge rate is 0 when charging)
        when (powerState) {
            PowerState.NORMAL -> Log.d("SDK", "Normal operation")
            PowerState.HIGH -> Log.d("SDK", "High power (temperature-based)")
            PowerState.LOW -> Log.d("SDK", "Critical (temperature-based)")
        }
    }
    .start()
```

---

## 🔍 Technical Details

### Broadcast Frequency

Android's `ACTION_BATTERY_CHANGED` broadcasts:
- ✅ **Immediately** when charger is plugged/unplugged
- ✅ **Continuously** while charging (when level changes)
- ✅ **Regularly** during normal operation

**Result:** SDK gets updates in **real-time**, not delayed.

### Charging Detection

The SDK detects charging from two sources:
```kotlin
val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)

val isCharging = plugged > 0 || 
    status == BatteryManager.BATTERY_STATUS_CHARGING
```

**Covers:**
- ✅ USB charging
- ✅ AC adapter charging
- ✅ Wireless charging
- ✅ All charging methods

---

## ✅ Summary

**Question:** Does the SDK emit latest data when charging?

**Answer:** ✅ **YES!**

**What Happens:**
1. ✅ Android broadcasts battery changes immediately when charger is plugged/unplugged
2. ✅ SDK receives and emits data immediately
3. ✅ All metrics are available (temperature, level, charging state)
4. ✅ Discharge rate is correctly set to 0 when charging
5. ✅ Updates continue while charging

**Bottom Line:**
The SDK **always emits the latest data**, whether charging or not. When charging, discharge rate is 0 (which is correct), but all other metrics (temperature, level, charging state) are still accurate and updated in real-time.

