# Eco-Optimizer SDK

A lightweight, single-purpose Android SDK that monitors battery temperature and discharge rates in real-time, helping developers optimize their app's energy consumption and improve Google Play rankings.

## 🎯 Why Eco-Optimizer?

With the rise of Sustainable Software Engineering, developers are under pressure to reduce their app's carbon footprint and battery drain. Google Play has begun prioritizing "Energy Efficient" apps in search rankings. Eco-Optimizer provides a simple "Plug-and-Play" solution to help your app become more energy-efficient.

## ✨ Features

- **Real-time Battery Monitoring**: Tracks battery temperature and discharge rates continuously
- **Power State Detection**: Automatically detects when your app is consuming too much power
- **Simple Callback API**: Easy-to-use callbacks (`onPowerHigh()`, etc.) to react to power states
- **Lightweight**: Minimal overhead, designed as a micro-SDK
- **Lifecycle Aware**: Automatically manages monitoring based on app lifecycle
- **Clean Architecture**: Built with Clean Architecture, MVVM, SOLID principles, and Kotlin Coroutines
- **Edge Case Handling**: Robust handling of charging states, invalid data, and edge cases
- **Android 5.0+ Support**: Works on ~99.5% of active Android devices

## 📦 Installation

### Requirements

- **Minimum SDK**: Android 5.0 (API Level 21) - Lollipop
- **Target SDK**: Android 14 (API Level 34) or higher
- **Kotlin**: 1.9.0 or higher
- **Java**: 17 or higher

### Gradle

**Step 1:** Add JitPack repository to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }  // Add JitPack
    }
}
```

**Step 2:** Add the SDK to your `build.gradle.kts`:

```kotlin
android {
    defaultConfig {
        minSdk = 21  // Required for Eco-Optimizer SDK
        targetSdk = 34
    }
}

dependencies {
    // Using from JitPack:
    implementation("com.github.dennisluke11:Eco-Optimizer:1.0.0")
    
    // Or if using from local module:
    // implementation(project(":eco-optimizer-sdk"))
}
```

**Note:** The SDK is published under `com.github.dennisluke11`. See [PUBLISHING_GUIDE.md](PUBLISHING_GUIDE.md) for publishing instructions.

### Android Version Compatibility

The SDK supports **Android 5.0 (API 21) and above**, covering **~99.5% of active Android devices**.

For detailed compatibility information, see [ARCHITECTURE.md](ARCHITECTURE.md).

## 🚀 Quick Start

### Basic Usage

```kotlin
import com.ecooptimizer.sdk.EcoOptimizer
import com.ecooptimizer.sdk.PowerState

class MainActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize and start monitoring
        EcoOptimizer.initialize(this)
            .setPowerCallback { powerState ->
                when (powerState) {
                    PowerState.NORMAL -> {
                        // Full operations allowed
                        resumeNormalOperations()
                    }
                    PowerState.HIGH -> {
                        // Reduce operations:
                        // - Lower frame rates
                        // - Pause background sync
                        // - Switch to dark mode assets
                        reduceOperations()
                    }
                    PowerState.LOW -> {
                        // Critical! Minimize all operations:
                        // - Stop non-essential operations
                        // - Disable animations
                        // - Reduce network calls
                        minimizeOperations()
                    }
                }
            }
            .setErrorCallback { error ->
                // Handle errors (e.g., logging, user notification)
                Log.e("EcoOptimizer", "Error: ${error.message}", error)
            }
            .start()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        EcoOptimizer.getInstance()?.stop()
    }
}
```

### Advanced Configuration

```kotlin
EcoOptimizer.initialize(this)
    .configureThresholds(
        highPowerThreshold = 0.15f,        // 15% discharge rate per hour
        highTemperatureThreshold = 35f,    // 35°C
        criticalTemperatureThreshold = 40f  // 40°C
    )
    .setPowerCallback { powerState ->
        // Handle power state changes
        handlePowerState(powerState)
    }
    .setBatteryTemperatureCallback { temperature ->
        // Monitor temperature in Celsius
        Log.d("EcoOptimizer", "Battery temp: ${temperature}°C")
        updateTemperatureUI(temperature)
    }
    .setDischargeRateCallback { dischargeRate ->
        // Monitor discharge rate in mAh/hour
        Log.d("EcoOptimizer", "Discharge rate: ${dischargeRate} mAh/h")
        updateDischargeRateUI(dischargeRate)
    }
    .setErrorCallback { error ->
        // Handle errors
        handleError(error)
    }
    .start()
```

### Synchronous Data Retrieval

```kotlin
val optimizer = EcoOptimizer.getInstance()

// Get current power state (synchronous, from cache)
val powerState = optimizer?.getCurrentPowerStateSync()

// Get current temperature
val temperature = optimizer?.getCurrentTemperature()

// Get current discharge rate
val dischargeRate = optimizer?.getCurrentDischargeRate()

// Get current power state (suspending, fetches fresh data)
lifecycleScope.launch {
    val currentState = optimizer?.getCurrentPowerState()
}
```

## 📊 Power States

The SDK provides three power states:

- **`NORMAL`**: Battery is operating normally. Your app can run at full capacity.
- **`HIGH`**: High power consumption detected (high temperature or discharge rate). Your app should reduce operations.
- **`LOW`**: Critical power state. Battery temperature is very high. Your app should minimize all operations.

### Power State Calculation

The SDK calculates power state based on:

1. **Temperature Thresholds**:
   - `highTemperatureThreshold` (default: 35°C) → `HIGH` state
   - `criticalTemperatureThreshold` (default: 40°C) → `LOW` state

2. **Discharge Rate Threshold**:
   - `highPowerThreshold` (default: 0.15 = 15%/hour) → `HIGH` state

### Understanding the Metrics

#### Battery Temperature (°C)
- **What it is**: Current battery temperature in Celsius
- **Normal range**: 20-35°C (optimal operating temperature)
- **When to act**: 
  - ≥ 35°C: High temperature, reduce operations
  - ≥ 40°C: Critical temperature, minimize all operations
- **Example**: 27.50°C = Normal, healthy temperature ✅

#### Discharge Rate (mAh/hour)
- **What it is**: How fast your battery is draining (milliampere-hours per hour)
- **What it means**:
  - **< 200 mAh/h**: Low drain (very efficient) ✅
  - **200-500 mAh/h**: Moderate drain (normal usage) ✅
  - **500-1000 mAh/h**: High drain (should optimize) ⚠️
  - **> 1000 mAh/h**: Very high drain (needs optimization) 🔴
- **Note**: Discharge rate is 0 when device is charging

**💡 Tip**: For detailed explanations and examples, see [METRICS_EXPLAINED.md](METRICS_EXPLAINED.md)

## 🔧 API Reference

### Initialization

#### `EcoOptimizer.initialize(context: Context): EcoOptimizer`

Initialize the SDK with your application context.

**Parameters:**
- `context`: Application context (will use `applicationContext` internally)

**Returns:** `EcoOptimizer` instance for method chaining

**Example:**
```kotlin
EcoOptimizer.initialize(this)
```

#### `EcoOptimizer.getInstance(): EcoOptimizer?`

Get the current SDK instance.

**Returns:** Current instance or `null` if not initialized

### Configuration

#### `configureThresholds(...): EcoOptimizer`

Configure custom thresholds for power state detection.

**Parameters:**
- `highPowerThreshold`: Discharge rate threshold for HIGH state (default: 0.15 = 15%/hour)
- `highTemperatureThreshold`: Temperature threshold for HIGH state (default: 35°C)
- `criticalTemperatureThreshold`: Critical temperature threshold (default: 40°C)

**Returns:** `EcoOptimizer` instance for method chaining

**Example:**
```kotlin
.configureThresholds(
    highPowerThreshold = 0.20f,
    highTemperatureThreshold = 38f,
    criticalTemperatureThreshold = 42f
)
```

### Callbacks

#### `setPowerCallback(callback: (PowerState) -> Unit): EcoOptimizer`

Set callback for power state changes.

**Parameters:**
- `callback`: Function that receives `PowerState` updates

**Returns:** `EcoOptimizer` instance for method chaining

#### `setBatteryTemperatureCallback(callback: (Float) -> Unit): EcoOptimizer`

Set callback for battery temperature updates (in Celsius).

**Parameters:**
- `callback`: Function that receives temperature in Celsius

**Returns:** `EcoOptimizer` instance for method chaining

#### `setDischargeRateCallback(callback: (Float) -> Unit): EcoOptimizer`

Set callback for discharge rate updates (in mAh/hour).

**Parameters:**
- `callback`: Function that receives discharge rate in mAh/hour

**Returns:** `EcoOptimizer` instance for method chaining

#### `setErrorCallback(callback: (Throwable) -> Unit): EcoOptimizer`

Set callback for error handling. Receives exceptions when errors occur during monitoring.

**Parameters:**
- `callback`: Function that receives `Throwable` when errors occur

**Returns:** `EcoOptimizer` instance for method chaining

### Control

#### `start(): EcoOptimizer`

Start monitoring battery state.

**Returns:** `EcoOptimizer` instance for method chaining

#### `stop()`

Stop monitoring battery state.

### Data Retrieval

#### `suspend fun getCurrentPowerState(): PowerState?`

Get the current power state (suspending function, fetches fresh data).

**Returns:** Current `PowerState` or `null` if unavailable

#### `fun getCurrentPowerStateSync(): PowerState?`

Get current power state synchronously (from cached state).

**Returns:** Current `PowerState` or `null` if unavailable

#### `fun getCurrentTemperature(): Float?`

Get current battery temperature in Celsius.

**Returns:** Temperature in Celsius, or `null` if unavailable

#### `fun getCurrentDischargeRate(): Float?`

Get current discharge rate in mAh/hour.

**Returns:** Discharge rate, or `null` if unavailable

## 💡 Best Practices

### 1. React to Power States

When `PowerState.HIGH` is detected:
- Lower frame rates (e.g., 30fps instead of 60fps)
- Pause background sync operations
- Switch to dark mode assets
- Reduce animation quality
- Disable unnecessary visual effects

When `PowerState.LOW` is detected:
- Stop all non-essential operations
- Disable animations
- Reduce network calls to minimum
- Consider showing a message to the user

### 2. Error Handling

Always set an error callback to handle exceptions:

```kotlin
.setErrorCallback { error ->
    Log.e("EcoOptimizer", "Error occurred", error)
    // Optionally notify user or analytics
}
```

### 3. Lifecycle Management

The SDK automatically handles app lifecycle, but make sure to call `stop()` when your app is destroyed if you're managing it manually:

```kotlin
override fun onDestroy() {
    super.onDestroy()
    EcoOptimizer.getInstance()?.stop()
}
```

### 4. Thread Safety

All callbacks are executed on the main thread. If you need to update UI, you can do so directly:

```kotlin
.setPowerCallback { powerState ->
    // Already on main thread
    updateUI(powerState)
}
```

### 5. Charging State

The SDK automatically detects charging state and doesn't calculate discharge rate when charging. No action needed.

## 🏗️ Architecture

The SDK is built following **Clean Architecture**, **MVVM**, and **SOLID principles**:

- **Domain Layer**: Pure business logic with no Android dependencies
- **Data Layer**: Handles Android-specific implementations using Kotlin Flow
- **Presentation Layer**: Public API and ViewModel for state management
- **Kotlin Coroutines**: All async operations use coroutines and Flow

For detailed architecture documentation, see [ARCHITECTURE.md](ARCHITECTURE.md).

## 🔒 Permissions

The SDK uses Android's battery monitoring APIs which don't require special permissions. The `BATTERY_STATS` permission is automatically declared in the SDK's manifest if needed.

## 📱 Sample App

The project includes a sample app demonstrating how to use the SDK. Run the `sample-app` module to see it in action.

## 🐛 Edge Cases Handled

The SDK handles various edge cases:

- ✅ Battery level jumps (device reboot, battery replacement)
- ✅ Time delta validation (too small or too large)
- ✅ Temperature validation (invalid readings)
- ✅ Charging state detection
- ✅ Invalid data filtering
- ✅ SDK initialization safety
- ✅ Null callback protection
- ✅ Receiver registration errors

## 🧪 Testing

The SDK is designed to be testable:

- Domain layer has no Android dependencies
- Interfaces allow easy mocking
- Use cases are pure functions

Example test structure:
```kotlin
// Test domain use cases without Android
@Test
fun `calculatePowerState returns HIGH when temperature exceeds threshold`() {
    val useCase = CalculatePowerStateUseCase(PowerThresholds(highTemperatureThreshold = 35f))
    val batteryState = BatteryState(temperature = 36f, ...)
    assertEquals(PowerState.HIGH, useCase.execute(batteryState))
}
```

## 📄 License

[Add your license here]

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Support

For issues and questions, please open an issue on GitHub.

## 🎓 Learning Resources

- [Clean Architecture Tutorial](ARCHITECTURE.md)
- [SOLID Principles](ARCHITECTURE.md#solid-principles-implementation)
- [Kotlin Coroutines Documentation](https://kotlinlang.org/docs/coroutines-overview.html)
- [Android Architecture Components](https://developer.android.com/topic/architecture)

---

**Built for 2026** - Lightweight, focused, and designed for modern Android development with Clean Architecture and best practices.
