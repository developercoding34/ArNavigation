# AR Navigation — Architecture Document

> Package: `com.dursunkatar.arnavigation`
> Architecture: MVVM + Clean Architecture | DI: Hilt | Async: Kotlin Coroutines + Flow
> Companion docs: [SPECIFICATION.md](./SPECIFICATION.md) · [PSEUDOCODE.md](./PSEUDOCODE.md)
> Last Updated: 2026-02-23

---

## Quick Reference

Most important source files organized by architectural layer for rapid navigation.

### Domain Layer — `domain/`

| File | Path |
|------|------|
| [`Location.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/model/Location.kt) | `domain/model/Location.kt` |
| [`Bearing.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/model/Bearing.kt) | `domain/model/Bearing.kt` |
| [`Distance.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/model/Distance.kt) | `domain/model/Distance.kt` |
| [`NavigationState.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/model/NavigationState.kt) | `domain/model/NavigationState.kt` |
| [`NavigationUiState.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/model/NavigationUiState.kt) | `domain/model/NavigationUiState.kt` |
| [`SensorData.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/model/SensorData.kt) | `domain/model/SensorData.kt` |
| [`CalculateBearingUseCase.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/usecase/CalculateBearingUseCase.kt) | `domain/usecase/CalculateBearingUseCase.kt` |
| [`CalculateDistanceUseCase.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/usecase/CalculateDistanceUseCase.kt) | `domain/usecase/CalculateDistanceUseCase.kt` |
| [`FormatDistanceUseCase.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/usecase/FormatDistanceUseCase.kt) | `domain/usecase/FormatDistanceUseCase.kt` |
| [`GetNavigationStateUseCase.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/usecase/GetNavigationStateUseCase.kt) | `domain/usecase/GetNavigationStateUseCase.kt` |
| [`LocationRepository.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/repository/LocationRepository.kt) | `domain/repository/LocationRepository.kt` |
| [`SensorRepository.kt`](../app/src/main/java/com/dursunkatar/arnavigation/domain/repository/SensorRepository.kt) | `domain/repository/SensorRepository.kt` |

### Data Layer — `data/`

| File | Path |
|------|------|
| [`LocationDataSource.kt`](../app/src/main/java/com/dursunkatar/arnavigation/data/sensor/LocationDataSource.kt) | `data/sensor/LocationDataSource.kt` |
| [`SensorDataSource.kt`](../app/src/main/java/com/dursunkatar/arnavigation/data/sensor/SensorDataSource.kt) | `data/sensor/SensorDataSource.kt` |
| [`LocationRepositoryImpl.kt`](../app/src/main/java/com/dursunkatar/arnavigation/data/repository/LocationRepositoryImpl.kt) | `data/repository/LocationRepositoryImpl.kt` |
| [`SensorRepositoryImpl.kt`](../app/src/main/java/com/dursunkatar/arnavigation/data/repository/SensorRepositoryImpl.kt) | `data/repository/SensorRepositoryImpl.kt` |
| [`LowPassFilter.kt`](../app/src/main/java/com/dursunkatar/arnavigation/data/filter/LowPassFilter.kt) | `data/filter/LowPassFilter.kt` |

### Presentation Layer — `presentation/`

| File | Path |
|------|------|
| [`MainActivity.kt`](../app/src/main/java/com/dursunkatar/arnavigation/presentation/ui/MainActivity.kt) | `presentation/ui/MainActivity.kt` |
| [`TargetInputDialogFragment.kt`](../app/src/main/java/com/dursunkatar/arnavigation/presentation/ui/TargetInputDialogFragment.kt) | `presentation/ui/TargetInputDialogFragment.kt` |
| [`NavigationViewModel.kt`](../app/src/main/java/com/dursunkatar/arnavigation/presentation/viewmodel/NavigationViewModel.kt) | `presentation/viewmodel/NavigationViewModel.kt` |
| [`AROverlayRenderer.kt`](../app/src/main/java/com/dursunkatar/arnavigation/presentation/renderer/AROverlayRenderer.kt) | `presentation/renderer/AROverlayRenderer.kt` |
| [`OverlaySurfaceCallback.kt`](../app/src/main/java/com/dursunkatar/arnavigation/presentation/renderer/OverlaySurfaceCallback.kt) | `presentation/renderer/OverlaySurfaceCallback.kt` |

### DI Layer — `di/module/`

| File | Path |
|------|------|
| [`AppModule.kt`](../app/src/main/java/com/dursunkatar/arnavigation/di/module/AppModule.kt) | `di/module/AppModule.kt` |
| [`LocationModule.kt`](../app/src/main/java/com/dursunkatar/arnavigation/di/module/LocationModule.kt) | `di/module/LocationModule.kt` |
| [`SensorModule.kt`](../app/src/main/java/com/dursunkatar/arnavigation/di/module/SensorModule.kt) | `di/module/SensorModule.kt` |
| [`RendererModule.kt`](../app/src/main/java/com/dursunkatar/arnavigation/di/module/RendererModule.kt) | `di/module/RendererModule.kt` |
| [`UseCaseModule.kt`](../app/src/main/java/com/dursunkatar/arnavigation/di/module/UseCaseModule.kt) | `di/module/UseCaseModule.kt` |

### Utilities & Entry Point

| File | Path |
|------|------|
| [`ArNavigationApp.kt`](../app/src/main/java/com/dursunkatar/arnavigation/ArNavigationApp.kt) | `ArNavigationApp.kt` |
| [`MathUtils.kt`](../app/src/main/java/com/dursunkatar/arnavigation/util/MathUtils.kt) | `util/MathUtils.kt` |
| [`PermissionHelper.kt`](../app/src/main/java/com/dursunkatar/arnavigation/util/PermissionHelper.kt) | `util/PermissionHelper.kt` |

---

## Table of Contents

1. [Package Structure](#1-package-structure)
2. [Component Diagram](#2-component-diagram)
3. [Data Flow Architecture](#3-data-flow-architecture)
4. [Interface Definitions](#4-interface-definitions)
5. [Threading Model](#5-threading-model)
6. [State Management](#6-state-management)
7. [OpenGL ES Rendering Pipeline](#7-opengl-es-rendering-pipeline)
8. [CameraX Integration](#8-camerax-integration)
9. [Dependency Graph (Hilt)](#9-dependency-graph-hilt)

---

## 1. Package Structure

All source files reside under `com.dursunkatar.arnavigation`. The tree follows **Clean Architecture** with three distinct layers: **domain** (innermost, pure Kotlin), **data** (Android-dependent adapters), and **presentation** (UI + rendering). Cross-cutting concerns live in **util** and **di**.

```
com.dursunkatar.arnavigation/
│
├── domain/                              # INNER LAYER — Zero Android imports
│   ├── model/
│   │   ├── Location.kt                  # lat, lon, altitude, accuracy, timestamp
│   │   ├── Bearing.kt                   # degrees (0..360), cardinalDirection
│   │   ├── SensorData.kt               # azimuth, pitch, roll, timestamp
│   │   ├── Distance.kt                  # meters, formattedString
│   │   ├── NavigationState.kt          # Sealed: Idle | Navigating | Arrived | Error
│   │   └── NavigationError.kt          # Sealed: GpsUnavailable | SensorCalibration | ...
│   │
│   ├── usecase/
│   │   ├── CalculateBearingUseCase.kt   # Forward azimuth formula → Bearing
│   │   ├── CalculateDistanceUseCase.kt  # Haversine formula → Double (meters)
│   │   ├── GetNavigationStateUseCase.kt # Orchestrates bearing+distance+state
│   │   └── FormatDistanceUseCase.kt     # meters → Distance (with formatted string)
│   │
│   └── repository/                      # Port interfaces (contracts)
│       ├── LocationRepository.kt        # Flow<Location>, start/stop
│       └── SensorRepository.kt          # Flow<SensorData>, calibration, declination
│
├── data/                                # ADAPTER LAYER — Android SDK dependent
│   ├── repository/
│   │   ├── LocationRepositoryImpl.kt    # Implements LocationRepository
│   │   └── SensorRepositoryImpl.kt      # Implements SensorRepository
│   │
│   ├── sensor/
│   │   ├── LocationDataSource.kt        # FusedLocationProviderClient wrapper
│   │   └── SensorDataSource.kt          # SensorManager event listener wrapper
│   │
│   └── filter/
│       └── LowPassFilter.kt            # Exponential moving average filter
│
├── presentation/                        # UI LAYER — Android SDK + OpenGL
│   ├── viewmodel/
│   │   └── NavigationViewModel.kt       # @HiltViewModel, StateFlow<NavigationUiState>
│   │
│   ├── model/
│   │   └── NavigationUiState.kt         # UI-specific state data class
│   │
│   ├── renderer/
│   │   ├── AROverlayRenderer.kt         # GLSurfaceView.Renderer implementation
│   │   ├── ArrowMesh.kt                 # 3D arrow vertex/index geometry
│   │   ├── ShaderProgram.kt             # Vertex + fragment shader management
│   │   └── TextRenderer.kt             # Distance label bitmap-to-texture
│   │
│   └── ui/
│       ├── MainActivity.kt              # @AndroidEntryPoint, permission handling
│       ├── ARFragment.kt                # Camera preview + GL overlay host
│       └── TargetInputDialog.kt         # DialogFragment for lat/lon input
│
├── di/                                  # Hilt DI modules
│   ├── AppModule.kt                     # Application-scoped bindings
│   ├── SensorModule.kt                  # SensorManager, LowPassFilter bindings
│   ├── LocationModule.kt               # FusedLocationProviderClient bindings
│   └── RendererModule.kt               # AROverlayRenderer bindings
│
└── util/                                # Cross-cutting utilities
    ├── MathUtils.kt                     # Deg↔rad, angle normalization, clamp, screenX
    └── PermissionHelper.kt             # Runtime permission request utilities
```

### Layer Dependency Rules

| Layer | May Depend On | Must NOT Depend On |
|-------|--------------|-------------------|
| `domain/` | Nothing (pure Kotlin) | `data/`, `presentation/`, Android SDK |
| `data/` | `domain/` interfaces + models | `presentation/` |
| `presentation/` | `domain/` use cases + models | `data/` (only via DI-injected interfaces) |
| `di/` | All layers (wiring only) | N/A |
| `util/` | Nothing (pure Kotlin) | `domain/`, `data/`, `presentation/` |

---

## 2. Component Diagram

### 2.1 Clean Architecture Layers

```mermaid
graph TB
    subgraph "Presentation Layer"
        MA["MainActivity<br/>@AndroidEntryPoint"]
        ARF["ARFragment"]
        TID["TargetInputDialog"]
        VM["NavigationViewModel<br/>@HiltViewModel"]
        RND["AROverlayRenderer<br/>GLSurfaceView.Renderer"]
        AM["ArrowMesh"]
        SP["ShaderProgram"]
        TR["TextRenderer"]
        UIS["NavigationUiState"]
    end

    subgraph "Domain Layer (Pure Kotlin)"
        CB["CalculateBearingUseCase"]
        CD["CalculateDistanceUseCase"]
        GNS["GetNavigationStateUseCase"]
        FD["FormatDistanceUseCase"]
        LR_IF["«interface»<br/>LocationRepository"]
        SR_IF["«interface»<br/>SensorRepository"]
        LOC["Location"]
        BRG["Bearing"]
        SD["SensorData"]
        DIST["Distance"]
        NS["NavigationState"]
    end

    subgraph "Data Layer"
        LRI["LocationRepositoryImpl"]
        SRI["SensorRepositoryImpl"]
        LDS["LocationDataSource"]
        SDS["SensorDataSource"]
        LPF["LowPassFilter"]
    end

    subgraph "DI Layer (Hilt)"
        AMOD["AppModule"]
        SMOD["SensorModule"]
        LMOD["LocationModule"]
        RMOD["RendererModule"]
    end

    subgraph "Android Platform"
        FLPC["FusedLocation<br/>ProviderClient"]
        SMGR["SensorManager"]
        CAMX["CameraX"]
        ARC["ARCore"]
    end

    %% Presentation → Domain
    VM -->|"uses"| CB
    VM -->|"uses"| CD
    VM -->|"uses"| GNS
    VM -->|"uses"| FD
    VM -->|"observes"| LR_IF
    VM -->|"observes"| SR_IF

    MA --> ARF
    MA --> TID
    ARF -->|"collects StateFlow"| VM
    ARF -->|"updates state"| RND
    RND --> AM
    RND --> SP
    RND --> TR

    %% Data → Domain (implements interfaces)
    LRI -.->|"implements"| LR_IF
    SRI -.->|"implements"| SR_IF
    LRI --> LDS
    SRI --> SDS
    SDS --> LPF

    %% Data → Platform
    LDS --> FLPC
    SDS --> SMGR
    ARF --> CAMX

    %% DI wiring
    AMOD -.->|"provides"| GNS
    LMOD -.->|"binds"| LR_IF
    SMOD -.->|"binds"| SR_IF
    RMOD -.->|"provides"| RND
```

### 2.2 Dependency Direction (Onion Model)

```
┌─────────────────────────────────────────────────────────────────┐
│                    Presentation Layer                            │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │  MainActivity  ARFragment  TargetInputDialog             │   │
│  │  NavigationViewModel  AROverlayRenderer                  │   │
│  └──────────────┬───────────────────────────────────────────┘   │
│                 │ depends on                                     │
│  ┌──────────────▼───────────────────────────────────────────┐   │
│  │                    Domain Layer                           │   │
│  │  UseCases   Models   Repository Interfaces               │   │
│  └──────────────▲───────────────────────────────────────────┘   │
│                 │ implements                                     │
│  ┌──────────────┴───────────────────────────────────────────┐   │
│  │                    Data Layer                             │   │
│  │  RepositoryImpls   DataSources   Filters                 │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘

Arrow direction: outer layers → inner layers (Dependency Rule)
```

---

## 3. Data Flow Architecture

### 3.1 End-to-End Pipeline

```mermaid
flowchart LR
    subgraph HW["Hardware"]
        GPS["GPS Radio"]
        MAG["Magnetometer"]
        ACC["Accelerometer"]
        ROT["Rotation Vector"]
        CAM["Camera Lens"]
    end

    subgraph DS["DataSource"]
        LDS["LocationDataSource<br/>callbackFlow"]
        SDS["SensorDataSource<br/>callbackFlow"]
    end

    subgraph REPO["Repository"]
        LRI["LocationRepositoryImpl<br/>Flow‹Location›"]
        SRI["SensorRepositoryImpl<br/>Flow‹SensorData›"]
    end

    subgraph UC["UseCase"]
        GNS["GetNavigationStateUseCase"]
    end

    subgraph VMUI["ViewModel → UI"]
        VM["NavigationViewModel<br/>StateFlow‹UiState›"]
        ARF["ARFragment<br/>collect()"]
        RND["AROverlayRenderer<br/>onDrawFrame()"]
    end

    GPS -->|"LocationResult"| LDS
    MAG -->|"SensorEvent"| SDS
    ACC -->|"SensorEvent"| SDS
    ROT -->|"SensorEvent"| SDS
    CAM -->|"CameraX Preview"| ARF

    LDS -->|"emit Location"| LRI
    SDS -->|"emit SensorData<br/>(filtered)"| SRI

    LRI -->|"Flow‹Location›"| VM
    SRI -->|"Flow‹SensorData›"| VM

    VM -->|"combine + map"| GNS
    GNS -->|"NavigationState"| VM
    VM -->|"StateFlow‹UiState›"| ARF
    ARF -->|"updateState()"| RND
    RND -->|"GL draw calls"| SCREEN["Screen<br/>📱"]
```

### 3.2 Data Transformation Chain

```
Step 1: HARDWARE → DATA SOURCE
  ├─ GPS radio fix (lat, lon, accuracy, time)
  │   → LocationDataSource.observeLocation()
  │   → Flow<Location(lat, lon, altitude, accuracy, timestamp)>
  │
  └─ Sensor events (float[])
      → SensorDataSource.observeSensorData()
      → getRotationMatrixFromVector() → getOrientation()
      → LowPassFilter.apply([azimuth, pitch, roll])
      → Flow<SensorData(azimuth, pitch, roll, timestamp)>

Step 2: DATA SOURCE → REPOSITORY
  ├─ LocationRepositoryImpl
  │   → distinctUntilChanged()
  │   → catch { log }
  │   → Flow<Location>
  │
  └─ SensorRepositoryImpl
      → map { apply magnetic declination }
      → catch { log }
      → Flow<SensorData>

Step 3: REPOSITORY → VIEWMODEL
  NavigationViewModel.init():
    combine(locationFlow, sensorFlow, targetLocationFlow)
      → throttle(33ms)
      → GetNavigationStateUseCase(location, target, sensorData)
        ├─ CalculateBearingUseCase(from, to) → Bearing
        ├─ CalculateDistanceUseCase(from, to) → Double
        ├─ FormatDistanceUseCase(meters) → Distance
        └─ relativeAngle = bearing.degrees − sensorData.azimuth
      → NavigationState (Idle | Navigating | Arrived | Error)
      → mapToUiState()
      → NavigationUiState

Step 4: VIEWMODEL → RENDERER
  ARFragment collects StateFlow<NavigationUiState>
    → renderer.updateState(uiState)
    → GLSurfaceView.requestRender()

Step 5: RENDERER → SCREEN
  AROverlayRenderer.onDrawFrame():
    ├─ Build model matrix (translate + rotate + scale)
    ├─ Compute MVP = projection × view × model
    ├─ Draw ArrowMesh with ShaderProgram
    └─ Draw distance label via TextRenderer
```

---

## 4. Interface Definitions

### 4.1 LocationRepository

```kotlin
// domain/repository/LocationRepository.kt
interface LocationRepository {

    /**
     * Observe continuous GPS location updates.
     * Emits at ~1 Hz. Each emission is a validated domain [Location].
     * Flow completes when cancelled (lifecycle-aware collection).
     *
     * @return Cold Flow of [Location] objects
     * @throws SecurityException if FINE_LOCATION permission revoked mid-stream
     */
    fun observeLocation(): Flow<Location>
}
```

### 4.2 SensorRepository

```kotlin
// domain/repository/SensorRepository.kt
interface SensorRepository {

    /**
     * Observe continuous sensor data (azimuth, pitch, roll).
     * Emits at ~30-50 Hz (SENSOR_DELAY_GAME).
     * Data is low-pass filtered and declination-compensated.
     *
     * @return Cold Flow of [SensorData] objects
     */
    fun observeSensorData(): Flow<SensorData>

    /**
     * Update the magnetic declination offset applied to azimuth.
     * Called when GPS location changes to keep declination accurate.
     *
     * @param location Current GPS location for GeomagneticField lookup
     */
    fun updateMagneticDeclination(location: Location)

    /**
     * Check if the device sensors require user calibration.
     *
     * @return true if sensor accuracy is SENSOR_STATUS_UNRELIABLE
     */
    fun isCalibrationNeeded(): Boolean
}
```

### 4.3 Use Case Signatures

```kotlin
// domain/usecase/CalculateBearingUseCase.kt
class CalculateBearingUseCase @Inject constructor() {
    /**
     * Compute forward azimuth from [from] to [to] on a great circle.
     * @return Bearing with degrees in [0, 360) and cardinal direction
     */
    operator fun invoke(from: Location, to: Location): Bearing
}

// domain/usecase/CalculateDistanceUseCase.kt
class CalculateDistanceUseCase @Inject constructor() {
    /**
     * Compute Haversine great-circle distance between two locations.
     * @return Distance in meters (always >= 0)
     */
    operator fun invoke(from: Location, to: Location): Double
}

// domain/usecase/FormatDistanceUseCase.kt
class FormatDistanceUseCase @Inject constructor() {
    /**
     * Format raw meters into a human-readable Distance.
     * <1000m → "X m", ≥1000m → "X.X km"
     * @return Distance with meters and formattedString
     */
    operator fun invoke(meters: Double): Distance
}

// domain/usecase/GetNavigationStateUseCase.kt
class GetNavigationStateUseCase @Inject constructor(
    private val calculateBearing: CalculateBearingUseCase,
    private val calculateDistance: CalculateDistanceUseCase,
    private val formatDistance: FormatDistanceUseCase
) {
    /**
     * Determine the current navigation state from inputs.
     * @return NavigationState: Idle | Navigating | Arrived | Error
     */
    operator fun invoke(
        currentLocation: Location?,
        targetLocation: Location?,
        sensorData: SensorData?,
        arrivalThreshold: Double = 10.0
    ): NavigationState
}
```

### 4.4 Renderer Interface

```kotlin
// presentation/renderer/AROverlayRenderer.kt
class AROverlayRenderer : GLSurfaceView.Renderer {

    /** Volatile state fields — written from UI thread, read from GL thread */
    @Volatile var arrowRotationDegrees: Float
    @Volatile var arrowScreenX: Float
    @Volatile var arrowScreenY: Float
    @Volatile var arrowVisible: Boolean
    @Volatile var distanceText: String

    /** GL lifecycle callbacks */
    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?)
    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int)
    override fun onDrawFrame(gl: GL10?)

    /** Update all volatile fields from a NavigationUiState snapshot */
    fun updateState(uiState: NavigationUiState)
}
```

### 4.5 Domain Models (Summary)

| Model | Key Fields | Invariants |
|-------|-----------|------------|
| `Location` | `latitude`, `longitude`, `altitude`, `accuracy`, `timestamp` | lat∈[-90,90], lon∈[-180,180], accuracy≥0 |
| `Bearing` | `degrees`, `cardinalDirection` | degrees∈[0,360), cardinal derived |
| `SensorData` | `azimuth`, `pitch`, `roll`, `timestamp` | azimuth∈[0,360) |
| `Distance` | `meters`, `formattedString` | meters≥0 |
| `NavigationState` | Sealed: `Idle`, `Navigating`, `Arrived`, `Error` | Exhaustive when-match required |
| `NavigationError` | Sealed: `GpsUnavailable`, `SensorCalibrationNeeded`, `ARCoreNotSupported`, `PermissionDenied`, `Unknown` | Each variant carries contextual data |

---

## 5. Threading Model

### 5.1 Dispatcher Assignment

```mermaid
flowchart TD
    subgraph "Main Thread (Dispatchers.Main)"
        UI["UI rendering<br/>Activity/Fragment lifecycle"]
        COLLECT["StateFlow collection<br/>viewLifecycleOwner.lifecycleScope"]
        RENDER_UPDATE["renderer.updateState()<br/>volatile field writes"]
    end

    subgraph "GL Thread (dedicated)"
        DRAW["onDrawFrame()<br/>OpenGL ES draw calls"]
        SURFACE["onSurfaceCreated()<br/>onSurfaceChanged()"]
    end

    subgraph "Default (Dispatchers.Default)"
        COMBINE["combine() + map()<br/>sensor fusion logic"]
        USECASE["UseCase invocations<br/>bearing, distance, state"]
        MATH["Math computations<br/>trig, haversine"]
    end

    subgraph "IO (Dispatchers.IO)"
        GPS["GPS callback processing"]
        SENSOR["SensorManager callbacks<br/>(bridge to Flow)"]
        DECL["GeomagneticField lookup"]
    end

    SENSOR -->|"emit via callbackFlow"| COMBINE
    GPS -->|"emit via callbackFlow"| COMBINE
    COMBINE -->|"map to UiState"| COLLECT
    COLLECT -->|"updateState()"| RENDER_UPDATE
    RENDER_UPDATE -->|"volatile read"| DRAW
    COMBINE --> USECASE
    USECASE --> MATH
    COLLECT -->|"flowOn(Main)"| UI
```

### 5.2 Detailed Dispatcher Map

| Operation | Dispatcher | Rationale |
|-----------|-----------|-----------|
| `LocationDataSource.observeLocation()` | Main (Looper callback) → `flowOn(IO)` | FusedLocation callbacks arrive on Main; bridged via `callbackFlow` |
| `SensorDataSource.observeSensorData()` | Handler thread → `flowOn(Default)` | Sensor events at 50 Hz need CPU-bound filtering |
| `LowPassFilter.apply()` | Default | Pure CPU computation |
| `combine(location, sensor, target)` | Default | Merge three hot flows |
| `GetNavigationStateUseCase` | Default | Trig math (bearing, haversine) |
| `mapToUiState()` | Default | Light mapping |
| `StateFlow.collect {}` | Main | UI observation must be on Main |
| `renderer.updateState()` | Main | Volatile writes from UI thread |
| `onDrawFrame()` | GL Thread | OpenGL context-bound; never Main |
| `GeomagneticField(...)` | IO | Potentially slow constructor |
| `PermissionHelper` methods | Main | Activity API requirement |

### 5.3 Flow Collection Strategy

```kotlin
// In ARFragment.onViewCreated()
viewLifecycleOwner.lifecycleScope.launch {
    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.uiState.collect { state ->
            renderer.updateState(state)
            glSurfaceView.requestRender()
            updateUiBanners(state)
        }
    }
}
```

**Key design decisions:**
- **`repeatOnLifecycle(STARTED)`** — Automatically cancels collection when Fragment goes below STARTED, preventing background sensor drain (NFR-03: zero background battery).
- **`flowOn(Dispatchers.Default)`** applied in ViewModel to offload combine/map from Main thread.
- **`sample(33L)` or `conflate()`** used on the combined flow to cap UI updates at ~30 FPS (NFR-01).
- **`distinctUntilChanged()`** on LocationRepository output to prevent redundant processing.

### 5.4 Lifecycle Awareness Matrix

| Component | Created | Started | Stopped | Destroyed |
|-----------|---------|---------|---------|-----------|
| `NavigationViewModel` | Init flows | — | — | Cancel viewModelScope |
| `LocationDataSource` | — | Flow collected | Flow cancelled (awaitClose) | — |
| `SensorDataSource` | — | Flow collected | Unregister listeners | — |
| `AROverlayRenderer` | — | `onSurfaceCreated` | GL context may be lost | Release buffers |
| `CameraX Preview` | — | Bind to lifecycle | Auto-unbound | — |

---

## 6. State Management

### 6.1 NavigationUiState Definition

```kotlin
// presentation/model/NavigationUiState.kt
data class NavigationUiState(
    // Arrow rendering
    val arrowRotationDegrees: Float = 0f,
    val arrowScreenX: Float = 0f,          // Normalized: -1.0 (left) to 1.0 (right)
    val arrowScreenY: Float = 0f,          // Normalized: -1.0 (bottom) to 1.0 (top)
    val arrowVisible: Boolean = false,

    // Labels
    val distanceText: String = "",
    val accuracyText: String = "",
    val stateLabel: String = "Idle",

    // State flags
    val isNavigating: Boolean = false,
    val showCalibrationWarning: Boolean = false,
    val errorMessage: String? = null
)
```

### 6.2 State Machine

```mermaid
stateDiagram-v2
    [*] --> Idle : App launch

    Idle --> Navigating : setTarget(lat, lon)
    Idle --> Error : Permission denied

    Navigating --> Arrived : distance ≤ 10m
    Navigating --> Error : GPS lost / Sensor error
    Navigating --> Idle : clearTarget()

    Arrived --> Navigating : setTarget(new)
    Arrived --> Idle : clearTarget()

    Error --> Navigating : Error recovered (auto-retry)
    Error --> Idle : clearTarget()
    Error --> Error : Different error

    note right of Idle
        arrowVisible = false
        isNavigating = false
        stateLabel = "Set a destination"
    end note

    note right of Navigating
        arrowVisible = true
        isNavigating = true
        bearing, distance, relativeAngle updated at 30Hz
    end note

    note right of Arrived
        arrowVisible = false
        isNavigating = false
        stateLabel = "Arrived!"
        Haptic feedback triggered
    end note

    note right of Error
        arrowVisible = false
        errorMessage != null
        Auto-retry with backoff (max 3)
    end note
```

### 6.3 ViewModel State Flow

```mermaid
flowchart LR
    subgraph Inputs
        LOC["Flow‹Location›"]
        SEN["Flow‹SensorData›"]
        TGT["MutableStateFlow‹Location?›"]
    end

    subgraph ViewModel
        COMBINE["combine()"]
        THROTTLE["sample(33ms)"]
        GNSU["GetNavigationStateUseCase"]
        MAP["mapToUiState()"]
        STATE["_uiState:<br/>MutableStateFlow‹NavigationUiState›"]
    end

    subgraph Outputs
        FRAG["ARFragment<br/>collect()"]
        RENDER["AROverlayRenderer"]
        BANNER["UI Banners/Dialogs"]
    end

    LOC --> COMBINE
    SEN --> COMBINE
    TGT --> COMBINE
    COMBINE --> THROTTLE
    THROTTLE --> GNSU
    GNSU --> MAP
    MAP --> STATE
    STATE --> FRAG
    FRAG --> RENDER
    FRAG --> BANNER
```

### 6.4 Error States and Recovery

| Error State | Trigger | User Feedback | Recovery Strategy |
|-------------|---------|---------------|-------------------|
| `GpsUnavailable` | `LocationAvailability.isLocationAvailable == false` | Banner: "GPS signal lost" | Auto-retry: 1s → 2s → 4s (max 3 retries, then persist banner) |
| `SensorCalibrationNeeded` | `SensorEvent.accuracy == UNRELIABLE` | Warning: "Move phone in figure-8" | Auto-recover when accuracy improves |
| `ARCoreNotSupported` | `ArCoreApk.checkAvailability()` | Dialog: "AR unavailable" | Non-recoverable; offer exit |
| `PermissionDenied(CAMERA)` | `ActivityResult` denied | Dialog: link to Settings | User must grant manually |
| `PermissionDenied(LOCATION)` | `ActivityResult` denied | Dialog: link to Settings | User must grant manually |
| `Unknown` | Uncaught exception in data layer | Snackbar with message | Auto-retry once, then persist |

**Retry Policy:**
```
maxRetries = 3
initialDelay = 1000ms
backoffMultiplier = 2.0
maxDelay = 10000ms
```

---

## 7. OpenGL ES Rendering Pipeline

### 7.1 GLSurfaceView Setup

```mermaid
sequenceDiagram
    participant F as ARFragment
    participant GS as GLSurfaceView
    participant R as AROverlayRenderer

    F->>GS: Create GLSurfaceView
    F->>GS: setEGLContextClientVersion(2)
    F->>GS: setEGLConfigChooser(8,8,8,8,16,0)
    Note over GS: 8-bit RGBA + 16-bit depth<br/>Alpha channel for transparency
    F->>GS: getHolder().setFormat(PixelFormat.TRANSLUCENT)
    F->>GS: setZOrderOnTop(true)
    Note over GS: GL surface renders above CameraX preview
    F->>GS: setRenderer(renderer)
    F->>GS: renderMode = RENDERMODE_WHEN_DIRTY
    Note over GS: Only render on requestRender()<br/>saves battery (NFR-03)

    F->>R: onSurfaceCreated()
    R->>R: Init shaders, mesh, text renderer
    F->>R: onSurfaceChanged(width, height)
    R->>R: Set viewport + projection matrix

    loop Every ~33ms (on state change)
        F->>GS: requestRender()
        GS->>R: onDrawFrame()
        R->>R: Clear → Transform → Draw Arrow → Draw Label
    end
```

### 7.2 Shader Programs

**Vertex Shader (`arrow_vertex.glsl`):**
```glsl
// Transforms arrow vertices by MVP matrix
uniform mat4 uMVPMatrix;
attribute vec4 aPosition;

void main() {
    gl_Position = uMVPMatrix * aPosition;
}
```

**Fragment Shader (`arrow_fragment.glsl`):**
```glsl
// Applies uniform color with alpha blending
precision mediump float;
uniform vec4 uColor;

void main() {
    gl_FragColor = uColor;
}
```

**Text Vertex Shader (`text_vertex.glsl`):**
```glsl
// 2D orthographic projection for text quads
uniform mat4 uOrthoMatrix;
attribute vec4 aPosition;
attribute vec2 aTexCoord;
varying vec2 vTexCoord;

void main() {
    gl_Position = uOrthoMatrix * aPosition;
    vTexCoord = aTexCoord;
}
```

**Text Fragment Shader (`text_fragment.glsl`):**
```glsl
// Samples text bitmap texture
precision mediump float;
uniform sampler2D uTexture;
uniform float uAlpha;
varying vec2 vTexCoord;

void main() {
    vec4 texColor = texture2D(uTexture, vTexCoord);
    gl_FragColor = vec4(texColor.rgb, texColor.a * uAlpha);
}
```

### 7.3 Arrow Geometry

```
Arrow shape (7 vertices, 3 triangles, XY plane):

         (0, 1.5)          ← Tip (vertex 0)
          /    \
         /      \
  (-0.5, 0.5)  (0.5, 0.5)  ← Wings (vertices 1, 2)
        |  |  |  |
  (-0.15,0.5) (0.15,0.5)   ← Shaft top (vertices 3, 4)
        |      |
        |      |
  (-0.15,-1) (0.15,-1)     ← Shaft bottom (vertices 5, 6)

Triangle indices: [0,1,2], [3,5,4], [4,5,6]
```

**Buffer setup:**
- Vertex Buffer Object (VBO): `FloatBuffer` with 7 × 3 = 21 floats
- Index Buffer Object (IBO): `ShortBuffer` with 3 × 3 = 9 indices
- Stride: 3 floats × 4 bytes = 12 bytes per vertex

### 7.4 Text Rendering Strategy

```mermaid
flowchart TD
    A["Distance text string<br/>'150 m'"] --> B["Create Android Bitmap<br/>(Canvas + Paint)"]
    B --> C["Draw text on Bitmap<br/>+ semi-transparent background"]
    C --> D["Upload Bitmap to GL texture<br/>glTexImage2D()"]
    D --> E["Render textured quad<br/>at arrow position - 0.15 Y offset"]
    E --> F["Apply orthographic projection<br/>for pixel-perfect 2D rendering"]

    style B fill:#e1f5fe
    style D fill:#fff3e0
```

**Key details:**
- `Paint.textSize` = 18sp (converted to px based on display density)
- Background: rounded rectangle with `alpha = 0.7f`
- Texture re-generated only when `distanceText` value changes (optimization)
- Bitmap recycled after `glTexImage2D` upload

### 7.5 Coordinate System Transformation

```
World (ENU)          Device Sensors          OpenGL NDC           Screen
X = East             X = Right               X = Right            X = Right
Y = North            Y = Up                  Y = Up               Y = Down
Z = Up               Z = Out of Screen       Z = Out of Screen    Origin = Top-Left

Pipeline:
1. Bearing (world) → relativeAngle (device-relative)
   relativeAngle = bearing - azimuth  (normalized to [-180, 180])

2. relativeAngle → screenX (NDC)
   screenX = clamp(relativeAngle / (FOV/2), -1.0, 1.0)

3. screenX → GL model translation
   translateX = screenX * 2.0  (GL clip space is [-1, 1])

4. Arrow rotation → GL model rotation
   rotateZ(-arrowRotationDegrees)  (negate for CCW convention)

5. Model × View × Projection → clip coordinates → screen pixels
```

### 7.6 Render Frame Sequence

```
onDrawFrame():
  │
  ├─ glClear(COLOR_BUFFER_BIT | DEPTH_BUFFER_BIT)
  │
  ├─ if (!arrowVisible) return    ← early exit: idle/arrived/error
  │
  ├─ BUILD MODEL MATRIX
  │   ├─ setIdentityM(model)
  │   ├─ translateM(model, screenX*2, screenY*2, 0)
  │   ├─ rotateM(model, -rotation, 0, 0, 1)
  │   └─ scaleM(model, 0.3, 0.3, 0.3)
  │
  ├─ COMPUTE MVP
  │   ├─ temp = view × model
  │   └─ mvp = projection × temp
  │
  ├─ DRAW ARROW
  │   ├─ shaderProgram.use()
  │   ├─ setUniformMatrix("uMVPMatrix", mvp)
  │   ├─ setUniform4f("uColor", 0.0, 0.8, 1.0, 1.0)
  │   └─ arrowMesh.draw()
  │
  └─ DRAW DISTANCE LABEL
      ├─ if (distanceText changed) regenerate texture
      └─ textRenderer.drawText(text, screenX, screenY-0.15, ...)
```

---

## 8. CameraX Integration

### 8.1 Architecture

```mermaid
flowchart TD
    subgraph ARFragment
        PV["PreviewView<br/>(SurfaceView mode)"]
        GL["GLSurfaceView<br/>(Transparent overlay)"]
        LC["Lifecycle Owner"]
    end

    subgraph CameraX
        PP["ProcessCameraProvider"]
        PUC["Preview UseCase"]
        LS["CameraSelector<br/>LENS_FACING_BACK"]
    end

    LC -->|"bindToLifecycle"| PP
    PP -->|"addUseCase"| PUC
    PUC -->|"setSurfaceProvider"| PV
    PP -->|"select"| LS

    PV -.->|"behind (z-order)"| GL
    GL -.->|"transparent pixels<br/>show camera through"| SCREEN["📱 Screen"]

    style PV fill:#c8e6c9
    style GL fill:#bbdefb
```

### 8.2 Preview Use Case Configuration

```kotlin
// In ARFragment.setupCamera()
val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
cameraProviderFuture.addListener({
    val cameraProvider = cameraProviderFuture.get()

    // Build Preview use case
    val preview = Preview.Builder()
        .setTargetAspectRatio(AspectRatio.RATIO_16_9)
        .setTargetRotation(Surface.ROTATION_0)
        .build()
        .also { it.surfaceProvider = previewView.surfaceProvider }

    // Select back camera
    val cameraSelector = CameraSelector.Builder()
        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
        .build()

    // Bind to Fragment lifecycle
    cameraProvider.unbindAll()
    cameraProvider.bindToLifecycle(
        viewLifecycleOwner,    // Fragment lifecycle
        cameraSelector,
        preview
    )
}, ContextCompat.getMainExecutor(requireContext()))
```

### 8.3 Layout Composition

```xml
<!-- fragment_ar.xml -->
<FrameLayout>
    <!-- Layer 0: Camera preview (background) -->
    <androidx.camera.view.PreviewView
        android:id="@+id/previewView"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        app:implementationMode="compatible" />

    <!-- Layer 1: OpenGL overlay (foreground, transparent) -->
    <android.opengl.GLSurfaceView
        android:id="@+id/glSurfaceView"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

    <!-- Layer 2: UI overlays (status banners, FAB) -->
    <LinearLayout
        android:id="@+id/statusOverlay"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_gravity="top" />

    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fabSetTarget"
        android:layout_gravity="bottom|end" />
</FrameLayout>
```

### 8.4 Lifecycle Binding

```mermaid
sequenceDiagram
    participant A as Activity
    participant F as ARFragment
    participant CX as CameraX
    participant GL as GLSurfaceView
    participant VM as ViewModel

    A->>F: attach (onCreateView)
    F->>F: Inflate layout (PreviewView + GLSurfaceView)
    F->>GL: setRenderer(arOverlayRenderer)

    A->>F: onViewCreated
    F->>F: Check camera permission
    F->>CX: ProcessCameraProvider.getInstance()
    CX->>F: Provider ready
    F->>CX: bindToLifecycle(viewLifecycleOwner, preview)
    Note over CX: Camera auto-starts on STARTED

    F->>VM: Collect uiState (repeatOnLifecycle STARTED)

    A->>F: onPause (STARTED → CREATED)
    Note over CX: Camera auto-stops
    Note over VM: Flow collection suspended
    Note over GL: Rendering paused

    A->>F: onResume (CREATED → STARTED)
    Note over CX: Camera auto-resumes
    Note over VM: Flow collection resumes
    Note over GL: Rendering resumes

    A->>F: onDestroyView
    Note over CX: Auto-unbound
    Note over GL: GL context released
```

---

## 9. Dependency Graph (Hilt)

### 9.1 Module Definitions

```mermaid
graph TD
    subgraph "@Module @InstallIn(SingletonComponent)"
        AM["AppModule"]
        LM["LocationModule"]
        SM["SensorModule"]
        RM["RendererModule"]
    end

    subgraph "Provided Instances"
        FLPC["FusedLocationProviderClient<br/>@Singleton"]
        SMGR["SensorManager<br/>@Singleton"]
        LPF["LowPassFilter<br/>@Singleton"]
        LDS["LocationDataSource<br/>@Singleton"]
        SDS["SensorDataSource<br/>@Singleton"]
        RND["AROverlayRenderer<br/>@ActivityScoped"]
    end

    subgraph "Bound Interfaces"
        LR["LocationRepository ←<br/>LocationRepositoryImpl"]
        SR["SensorRepository ←<br/>SensorRepositoryImpl"]
    end

    subgraph "Injection Targets"
        VM["NavigationViewModel<br/>@HiltViewModel"]
        MA["MainActivity<br/>@AndroidEntryPoint"]
        AF["ARFragment<br/>@AndroidEntryPoint"]
    end

    AM -->|"@Provides"| LPF
    LM -->|"@Provides"| FLPC
    LM -->|"@Provides"| LDS
    LM -->|"@Binds"| LR
    SM -->|"@Provides"| SMGR
    SM -->|"@Provides"| SDS
    SM -->|"@Binds"| SR
    RM -->|"@Provides"| RND

    LR -->|"@Inject"| VM
    SR -->|"@Inject"| VM
    VM -->|"by viewModels()"| AF
    RND -->|"@Inject"| AF
```

### 9.2 Module Detail

#### AppModule

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideLowPassFilter(): LowPassFilter =
        LowPassFilter(alpha = 0.1f)

    @Provides
    @Singleton
    fun provideCalculateBearingUseCase(): CalculateBearingUseCase =
        CalculateBearingUseCase()

    @Provides
    @Singleton
    fun provideCalculateDistanceUseCase(): CalculateDistanceUseCase =
        CalculateDistanceUseCase()

    @Provides
    @Singleton
    fun provideFormatDistanceUseCase(): FormatDistanceUseCase =
        FormatDistanceUseCase()

    @Provides
    @Singleton
    fun provideGetNavigationStateUseCase(
        calculateBearing: CalculateBearingUseCase,
        calculateDistance: CalculateDistanceUseCase,
        formatDistance: FormatDistanceUseCase
    ): GetNavigationStateUseCase =
        GetNavigationStateUseCase(calculateBearing, calculateDistance, formatDistance)
}
```

#### LocationModule

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: LocationRepositoryImpl
    ): LocationRepository

    companion object {
        @Provides
        @Singleton
        fun provideFusedLocationClient(
            @ApplicationContext context: Context
        ): FusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(context)

        @Provides
        @Singleton
        fun provideLocationDataSource(
            fusedClient: FusedLocationProviderClient
        ): LocationDataSource =
            LocationDataSource(fusedClient)
    }
}
```

#### SensorModule

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class SensorModule {

    @Binds
    @Singleton
    abstract fun bindSensorRepository(
        impl: SensorRepositoryImpl
    ): SensorRepository

    companion object {
        @Provides
        @Singleton
        fun provideSensorManager(
            @ApplicationContext context: Context
        ): SensorManager =
            context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

        @Provides
        @Singleton
        fun provideSensorDataSource(
            sensorManager: SensorManager,
            lowPassFilter: LowPassFilter
        ): SensorDataSource =
            SensorDataSource(sensorManager, lowPassFilter)
    }
}
```

#### RendererModule

```kotlin
@Module
@InstallIn(ActivityComponent::class)
object RendererModule {

    @Provides
    @ActivityScoped
    fun provideAROverlayRenderer(): AROverlayRenderer =
        AROverlayRenderer()
}
```

### 9.3 Full Injection Dependency Tree

```
@HiltAndroidApp ArNavigationApp
│
├── @AndroidEntryPoint MainActivity
│   └── @AndroidEntryPoint ARFragment
│       ├── NavigationViewModel (by viewModels())
│       │   ├── LocationRepository ← LocationRepositoryImpl
│       │   │   └── LocationDataSource
│       │   │       └── FusedLocationProviderClient
│       │   ├── SensorRepository ← SensorRepositoryImpl
│       │   │   └── SensorDataSource
│       │   │       ├── SensorManager
│       │   │       └── LowPassFilter
│       │   └── GetNavigationStateUseCase
│       │       ├── CalculateBearingUseCase
│       │       ├── CalculateDistanceUseCase
│       │       └── FormatDistanceUseCase
│       │
│       └── AROverlayRenderer (@ActivityScoped)
│           ├── ArrowMesh (created internally)
│           ├── ShaderProgram (created internally)
│           └── TextRenderer (created internally)
│
└── @AndroidEntryPoint TargetInputDialog
    └── (accesses NavigationViewModel via parent Fragment)
```

### 9.4 Scope Mapping

| Scope | Hilt Component | Lifetime | Instances |
|-------|---------------|----------|-----------|
| `@Singleton` | `SingletonComponent` | App process | `SensorManager`, `FusedLocationProviderClient`, `LowPassFilter`, Repositories, DataSources, UseCases |
| `@ActivityScoped` | `ActivityComponent` | Activity lifecycle | `AROverlayRenderer` |
| `@ViewModelScoped` | `ViewModelComponent` | ViewModel lifetime | `NavigationViewModel` (implicit) |

---

## Appendix A: Architecture Decision Records

### ADR-01: CameraX over Camera2
**Decision:** Use CameraX instead of Camera2 API directly.
**Rationale:** CameraX provides lifecycle-aware camera management, reducing boilerplate by ~60%. Preview use case integrates cleanly with `PreviewView`. Backward-compatible to API 21.
**Trade-off:** Slight abstraction overhead; less fine-grained control than Camera2.

### ADR-02: GLSurfaceView over TextureView for AR overlay
**Decision:** Use `GLSurfaceView` with `setZOrderOnTop(true)` and translucent pixel format.
**Rationale:** Direct OpenGL ES 2.0 context management. Better performance than Canvas-based drawing. Transparent background lets CameraX preview show through.
**Trade-off:** Cross-thread state management (volatile fields between UI and GL threads).

### ADR-03: callbackFlow for sensor bridging
**Decision:** Use `callbackFlow {}` to bridge Android callback APIs to Kotlin Flow.
**Rationale:** Clean resource management via `awaitClose {}`. Automatic listener unregistration on cancellation. Integrates with structured concurrency.
**Trade-off:** Requires careful buffer/backpressure handling for high-frequency sensors.

### ADR-04: RENDERMODE_WHEN_DIRTY
**Decision:** Use `RENDERMODE_WHEN_DIRTY` instead of `RENDERMODE_CONTINUOUSLY`.
**Rationale:** Only re-render when state changes (`requestRender()`). Saves significant battery (NFR-03: ≤15%/hr).
**Trade-off:** Must explicitly call `requestRender()` on every state update.

### ADR-05: Volatile fields for GL thread communication
**Decision:** Use `@Volatile` fields on `AROverlayRenderer` instead of synchronized blocks or message queues.
**Rationale:** Minimal latency for simple value updates. No lock contention. Acceptable for single-writer (UI) / single-reader (GL) pattern.
**Trade-off:** No atomicity guarantee for multi-field updates; mitigated by `updateState()` setting all fields together before `requestRender()`.

---

## Appendix B: Key Constants Reference

| Constant | Value | Module | Purpose |
|----------|-------|--------|---------|
| `EARTH_RADIUS_METERS` | `6_371_000.0` | `domain/usecase` | Haversine + bearing calc |
| `ARRIVAL_THRESHOLD_METERS` | `10.0` | `domain/usecase` | "Arrived" detection |
| `LOW_PASS_ALPHA` | `0.1f` | `data/filter` | Sensor smoothing coefficient |
| `CAMERA_HORIZONTAL_FOV` | `60.0f` | `presentation/viewmodel` | Screen position mapping |
| `MIN_GPS_ACCURACY_METERS` | `50.0f` | `presentation/viewmodel` | Low accuracy warning |
| `LOCATION_UPDATE_INTERVAL_MS` | `1000L` | `data/sensor` | GPS request interval |
| `LOCATION_FASTEST_INTERVAL_MS` | `500L` | `data/sensor` | Fastest GPS cap |
| `SENSOR_DELAY` | `SENSOR_DELAY_GAME` | `data/sensor` | ~20ms sensor period |
| `UI_UPDATE_THROTTLE_MS` | `33L` | `presentation/viewmodel` | ~30 FPS UI cap |
| `ARROW_SCALE` | `0.3f` | `presentation/renderer` | Arrow model scale |
| `ARROW_COLOR_RGBA` | `[0.0, 0.8, 1.0, 1.0]` | `presentation/renderer` | Cyan arrow |
| `LABEL_TEXT_SIZE_SP` | `18f` | `presentation/renderer` | Distance label size |
| `LABEL_BACKGROUND_ALPHA` | `0.7f` | `presentation/renderer` | Label bg opacity |
