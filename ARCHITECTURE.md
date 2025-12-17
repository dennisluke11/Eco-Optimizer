# Eco-Optimizer SDK - Architecture Tutorial

## 📐 Architecture Overview

The Eco-Optimizer SDK is built using **Clean Architecture**, **MVVM pattern**, and **SOLID principles**. This tutorial explains how the architecture is structured and how data flows through the system.

---

## 🏗️ Architecture Layers

The SDK follows a **3-layer Clean Architecture** pattern:

```
┌─────────────────────────────────────────────────┐
│           PRESENTATION LAYER                     │
│  (EcoOptimizer, EcoOptimizerViewModel)          │
└─────────────────────────────────────────────────┘
                    ↕
┌─────────────────────────────────────────────────┐
│            DOMAIN LAYER                          │
│  (Use Cases, Models, Repository Interface)       │
└─────────────────────────────────────────────────┘
                    ↕
┌─────────────────────────────────────────────────┐
│             DATA LAYER                          │
│  (Repository Implementation, DataSource, Mapper)│
└─────────────────────────────────────────────────┘
```

---

## 📦 Layer 1: Domain Layer (Business Logic)

**Location:** `com.ecooptimizer.sdk.domain.*`

The Domain layer contains **pure business logic** with **no Android dependencies**. This makes it:
- ✅ Testable without Android framework
- ✅ Reusable across platforms
- ✅ Independent of data sources

### Domain Models

#### `BatteryState.kt`
```kotlin
data class BatteryState(
    val temperature: Float,      // Celsius
    val level: Float,             // 0.0 to 1.0
    val dischargeRate: Float,    // mAh/hour
    val timestamp: Long,
    val isCharging: Boolean
)
```
**Purpose:** Represents the current battery state in the domain.

#### `PowerState.kt`
```kotlin
enum class PowerState {
    NORMAL,  // Normal operation
    HIGH,    // High power consumption
    LOW      // Critical state
}
```
**Purpose:** Represents the calculated power state based on thresholds.

#### `PowerThresholds.kt`
```kotlin
data class PowerThresholds(
    val highPowerThreshold: Float = 0.15f,
    val highTemperatureThreshold: Float = 35f,
    val criticalTemperatureThreshold: Float = 40f,
    val estimatedBatteryCapacity: Float = 3000f
)
```
**Purpose:** Configuration thresholds for power state calculation.

### Domain Repository Interface

#### `BatteryRepository.kt`
```kotlin
interface BatteryRepository {
    fun observeBatteryState(): Flow<BatteryState>
    suspend fun getCurrentBatteryState(): BatteryState?
    suspend fun startMonitoring()
    suspend fun stopMonitoring()
    fun isMonitoring(): Boolean
}
```
**Purpose:** Defines the contract for battery data access. The domain layer depends on this **interface**, not the implementation (Dependency Inversion Principle).

### Domain Use Cases

#### `MonitorBatteryUseCase.kt`
```kotlin
class MonitorBatteryUseCase(
    private val batteryRepository: BatteryRepository,
    private val calculatePowerStateUseCase: CalculatePowerStateUseCase
) {
    fun observePowerState(): Flow<PowerState>
    fun observeBatteryState(): Flow<BatteryState>
    suspend fun getCurrentPowerState(): PowerState?
    suspend fun startMonitoring()
    suspend fun stopMonitoring()
}
```
**Purpose:** Orchestrates battery monitoring and power state calculation.

**Responsibilities:**
- Observes battery state from repository
- Transforms battery state to power state using `CalculatePowerStateUseCase`
- Manages monitoring lifecycle

#### `CalculatePowerStateUseCase.kt`
```kotlin
class CalculatePowerStateUseCase(
    private val thresholds: PowerThresholds = PowerThresholds()
) {
    fun execute(batteryState: BatteryState): PowerState {
        return when {
            batteryState.temperature >= thresholds.criticalTemperatureThreshold -> PowerState.LOW
            batteryState.temperature >= thresholds.highTemperatureThreshold || 
            batteryState.dischargeRate >= (thresholds.highPowerThreshold * thresholds.estimatedBatteryCapacity) -> PowerState.HIGH
            else -> PowerState.NORMAL
        }
    }
}
```
**Purpose:** Calculates power state based on battery state and thresholds.

**Single Responsibility:** Only calculates power state - nothing else.

---

## 💾 Layer 2: Data Layer (Data Sources & Implementation)

**Location:** `com.ecooptimizer.sdk.data.*`

The Data layer implements the domain interfaces and handles Android-specific operations.

### Data Source

#### `BatteryDataSource.kt`
```kotlin
interface BatteryDataSource {
    fun observeBatteryState(): Flow<BatteryInfo>
    suspend fun getCurrentBatteryInfo(): BatteryInfo?
}

data class BatteryInfo(
    val temperature: Float,  // Raw temperature (tenths of degrees)
    val level: Int,           // Battery level
    val scale: Int,           // Battery scale
    val isCharging: Boolean
)
```

#### `AndroidBatteryDataSource.kt`
```kotlin
class AndroidBatteryDataSource(
    private val context: Context
) : BatteryDataSource {
    
    override fun observeBatteryState(): Flow<BatteryInfo> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                    val batteryInfo = extractBatteryInfo(intent)
                    if (isValidBatteryInfo(batteryInfo)) {
                        trySend(batteryInfo)
                    }
                }
            }
        }
        
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        
        awaitClose {
            context.unregisterReceiver(receiver)
        }
    }
}
```
**Purpose:** 
- Listens to Android `ACTION_BATTERY_CHANGED` broadcasts
- Converts Android `Intent` to `BatteryInfo`
- Provides reactive `Flow` of battery updates

**Key Features:**
- Uses `callbackFlow` for reactive streams
- Automatically unregisters receiver on flow cancellation
- Validates battery data before emitting

### Data Mapper

#### `BatteryStateMapper.kt`
```kotlin
object BatteryStateMapper {
    fun toBatteryState(
        batteryInfo: BatteryInfo,
        previousState: BatteryState? = null
    ): BatteryState? {
        // Validates and converts BatteryInfo to BatteryState
        // Calculates discharge rate from previous state
        // Handles edge cases (charging, level jumps, etc.)
    }
}
```
**Purpose:**
- Maps `BatteryInfo` (data layer) to `BatteryState` (domain layer)
- Calculates discharge rate by comparing with previous state
- Handles data transformation and validation

**Key Logic:**
- Temperature conversion: `rawTemperature / 10f` (Android provides tenths of degrees)
- Level normalization: `level / scale` (converts to 0.0-1.0)
- Discharge rate calculation: `(levelDelta * capacity) / timeDelta`

### Repository Implementation

#### `BatteryRepositoryImpl.kt`
```kotlin
class BatteryRepositoryImpl(
    private val batteryDataSource: BatteryDataSource
) : BatteryRepository {
    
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
}
```
**Purpose:**
- Implements `BatteryRepository` interface
- Coordinates between data source and mapper
- Maintains previous state for discharge rate calculation

**Data Flow:**
```
BatteryDataSource → BatteryInfo → BatteryStateMapper → BatteryState → Domain Layer
```

---

## 🎨 Layer 3: Presentation Layer (Public API)

**Location:** `com.ecooptimizer.sdk.presentation.*` and `EcoOptimizer.kt`

The Presentation layer provides the public API and manages UI-related state.

### ViewModel

#### `EcoOptimizerViewModel.kt`
```kotlin
class EcoOptimizerViewModel(
    private val monitorBatteryUseCase: MonitorBatteryUseCase,
    private val calculatePowerStateUseCase: CalculatePowerStateUseCase
) : ViewModel() {
    
    private val _powerState = MutableStateFlow<PowerState?>(null)
    val powerState: StateFlow<PowerState?> = _powerState.asStateFlow()
    
    private val _batteryState = MutableStateFlow<BatteryState?>(null)
    val batteryState: StateFlow<BatteryState?> = _batteryState.asStateFlow()
    
    private var powerCallback: ((PowerState) -> Unit)? = null
    
    init {
        observePowerState()
        observeBatteryState()
    }
    
    private fun observePowerState() {
        monitorBatteryUseCase.observePowerState()
            .catch { e -> errorCallback?.invoke(e) }
            .onEach { state ->
                _powerState.value = state
                powerCallback?.invoke(state)
            }
            .launchIn(viewModelScope)
    }
}
```
**Purpose:**
- Manages state using `StateFlow`
- Observes use case flows
- Invokes callbacks when state changes
- Handles errors gracefully

**MVVM Pattern:**
- **Model:** Domain models (`BatteryState`, `PowerState`)
- **View:** Public API (`EcoOptimizer`)
- **ViewModel:** `EcoOptimizerViewModel` (manages state and business logic)

### Public API

#### `EcoOptimizer.kt`
```kotlin
class EcoOptimizer private constructor() : DefaultLifecycleObserver {
    
    companion object {
        @JvmStatic
        fun initialize(context: Context): EcoOptimizer {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: EcoOptimizer().apply {
                    this.context = context.applicationContext
                    initializeViewModel(context.applicationContext)
                    ProcessLifecycleOwner.get().lifecycle.addObserver(this)
                    INSTANCE = this
                }
            }
        }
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
}
```
**Purpose:**
- Provides simple, fluent API for developers
- Manages SDK lifecycle
- Handles dependency injection
- Singleton pattern for single instance

**Design Patterns:**
- **Singleton:** Single instance per app
- **Builder/Fluent Interface:** Method chaining (`initialize().configureThresholds().start()`)
- **Observer:** Lifecycle-aware via `DefaultLifecycleObserver`

---

## 🔄 Data Flow

### Complete Flow Example

```
1. Developer calls:
   EcoOptimizer.initialize(context).start()

2. AndroidBatteryDataSource:
   - Registers BroadcastReceiver for ACTION_BATTERY_CHANGED
   - Receives battery updates from Android system
   - Emits BatteryInfo via Flow

3. BatteryRepositoryImpl:
   - Receives BatteryInfo from data source
   - Maps to BatteryState using BatteryStateMapper
   - Calculates discharge rate
   - Emits BatteryState via Flow

4. MonitorBatteryUseCase:
   - Receives BatteryState from repository
   - Calculates PowerState using CalculatePowerStateUseCase
   - Emits PowerState via Flow

5. EcoOptimizerViewModel:
   - Observes PowerState flow
   - Updates StateFlow
   - Invokes developer's callback

6. Developer receives:
   - PowerState callback with current state
```

### Flow Diagram

```
Android System
    ↓ (ACTION_BATTERY_CHANGED)
AndroidBatteryDataSource
    ↓ (Flow<BatteryInfo>)
BatteryStateMapper
    ↓ (BatteryState)
BatteryRepositoryImpl
    ↓ (Flow<BatteryState>)
MonitorBatteryUseCase
    ↓ (Flow<PowerState>)
EcoOptimizerViewModel
    ↓ (StateFlow + Callback)
EcoOptimizer (Public API)
    ↓ (Callback)
Developer's App
```

---

## 🎯 SOLID Principles Implementation

### 1. Single Responsibility Principle (SRP)

Each class has one reason to change:

- **`CalculatePowerStateUseCase`**: Only calculates power state
- **`BatteryStateMapper`**: Only maps data between layers
- **`AndroidBatteryDataSource`**: Only retrieves battery data from Android
- **`EcoOptimizerViewModel`**: Only manages state and callbacks

### 2. Open/Closed Principle (OCP)

Classes are open for extension, closed for modification:

- **`BatteryDataSource`**: Interface allows different implementations
- **`BatteryRepository`**: Interface allows different data sources
- **`PowerThresholds`**: Data class can be extended with new fields

### 3. Liskov Substitution Principle (LSP)

Subtypes must be substitutable for their base types:

- **`BatteryRepositoryImpl`**: Can replace `BatteryRepository` interface
- **`AndroidBatteryDataSource`**: Can replace `BatteryDataSource` interface

### 4. Interface Segregation Principle (ISP)

Clients shouldn't depend on interfaces they don't use:

- **`BatteryRepository`**: Only contains battery-related methods
- **`BatteryDataSource`**: Only contains data source methods
- Separate interfaces for different concerns

### 5. Dependency Inversion Principle (DIP)

High-level modules don't depend on low-level modules:

- **Domain layer** depends on `BatteryRepository` **interface**, not implementation
- **Use cases** depend on abstractions, not concrete classes
- **Dependency Injection** via `SDKModule` provides implementations

---

## 🔌 Dependency Injection

### `SDKModule.kt`
```kotlin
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
```

**Purpose:**
- Centralized dependency creation
- Easy to replace implementations (e.g., for testing)
- Manual DI (no external library needed)

---

## 🧵 Concurrency & Threading

### Kotlin Coroutines & Flow

The SDK uses **Kotlin Coroutines** and **Flow** for asynchronous operations:

- **`callbackFlow`**: Converts Android BroadcastReceiver to Flow
- **`StateFlow`**: Reactive state management
- **`viewModelScope`**: Lifecycle-aware coroutine scope
- **`launchIn`**: Launches flows in coroutine scope

### Thread Safety

- **Singleton**: Thread-safe via `@Volatile` and `synchronized`
- **StateFlow**: Thread-safe by design
- **Callbacks**: Executed on main thread via `viewModelScope`

---

## 🎨 Design Patterns Used

### 1. Singleton Pattern
- `EcoOptimizer` is a singleton (one instance per app)

### 2. Observer Pattern
- `DefaultLifecycleObserver` for lifecycle events
- `Flow` for reactive data streams
- Callbacks for state changes

### 3. Repository Pattern
- `BatteryRepository` abstracts data access
- Implementation details hidden from domain layer

### 4. Use Case Pattern
- Business logic encapsulated in use cases
- Single responsibility per use case

### 5. Mapper Pattern
- `BatteryStateMapper` transforms data between layers

### 6. Builder/Fluent Interface
- Method chaining: `initialize().configureThresholds().start()`

---

## 📊 Architecture Benefits

### ✅ Testability
- Domain layer has no Android dependencies → easy unit testing
- Interfaces allow mocking
- Use cases are pure functions

### ✅ Maintainability
- Clear separation of concerns
- Easy to locate and fix bugs
- Changes isolated to specific layers

### ✅ Scalability
- Easy to add new features
- New data sources can be added
- New use cases can be added

### ✅ Reusability
- Domain layer can be reused
- Use cases are independent
- Components are loosely coupled

---

## 🔍 Key Architectural Decisions

### 1. Why Clean Architecture?
- **Testability**: Domain logic testable without Android
- **Independence**: Business logic independent of frameworks
- **Flexibility**: Easy to change data sources or UI

### 2. Why MVVM?
- **State Management**: ViewModel manages state lifecycle
- **Separation**: UI logic separated from business logic
- **Android Best Practice**: Recommended by Google

### 3. Why Flow instead of LiveData?
- **Coroutines**: Better integration with coroutines
- **Reactive**: More powerful operators
- **Type Safety**: Better type inference

### 4. Why Manual DI instead of Dagger/Hilt?
- **Simplicity**: No external dependencies
- **Lightweight**: Smaller SDK size
- **Sufficient**: Simple dependency graph

---

## 📚 Summary

The Eco-Optimizer SDK architecture:

1. **Clean Architecture**: 3 layers (Domain, Data, Presentation)
2. **MVVM Pattern**: ViewModel manages state
3. **SOLID Principles**: All principles followed
4. **Kotlin Coroutines & Flow**: Modern async programming
5. **Manual Dependency Injection**: Simple and lightweight
6. **Reactive Programming**: Flow-based data streams

This architecture ensures the SDK is:
- ✅ **Testable**
- ✅ **Maintainable**
- ✅ **Scalable**
- ✅ **Production-ready**
