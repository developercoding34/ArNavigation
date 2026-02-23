# AR Navigation Android App — Specification

> Package: `com.dursunkatar.arnavigation`
> Version: 1.0 | Min SDK: 26 (Android 8.0) | Target SDK: 36
> Last Updated: 2026-02-23

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Functional Requirements](#2-functional-requirements)
3. [Non-Functional Requirements](#3-non-functional-requirements)
4. [Permission Model](#4-permission-model)
5. [Module Boundaries](#5-module-boundaries)
6. [Data Flow Diagram](#6-data-flow-diagram)
7. [Domain Models](#7-domain-models)
8. [Key Algorithms](#8-key-algorithms)
9. [Sensor Integration Plan](#9-sensor-integration-plan)
10. [Error Handling Strategy](#10-error-handling-strategy)
11. [Configuration & Constants](#11-configuration--constants)
12. [Glossary](#12-glossary)

---

## 1. Project Overview

### 1.1 Goal

Build an Android AR navigation app that opens the phone camera, uses GPS and magnetometer/accelerometer data to calculate the direction to a user-selected target location, and renders a 3D directional arrow plus a distance label on top of the live camera feed.

### 1.2 Target Users

- Pedestrian navigators who need intuitive "point and walk" directions
- Outdoor users navigating to POIs (points of interest)

### 1.3 Technical Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| Min SDK | 26 (Android 8.0) |
| AR Foundation | Google ARCore (`com.google.ar:core`) |
| Camera | CameraX |
| 3D Rendering | OpenGL ES 2.0 |
| Location | FusedLocationProviderClient (Google Play Services) |
| Sensors | Android SensorManager |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Async | Kotlin Coroutines + Flow |

### 1.4 Scope Boundaries

**In Scope:**
- Single-target navigation (one destination at a time)
- 3D arrow overlay on camera view
- Distance label overlay
- Sensor fusion (magnetometer + accelerometer + rotation vector)
- GPS-based location tracking

**Out of Scope:**
- Turn-by-turn routing / path finding
- Multiple waypoints
- Indoor navigation
- Map view (only AR camera view)
- Cloud anchors / multiplayer AR
- Offline map caching

---

## 2. Functional Requirements

### FR-01: Camera Preview

| Field | Value |
|-------|-------|
| Priority | Must-have |
| Description | App displays a live full-screen camera preview as background for the AR overlay |
| Acceptance Criteria | AC-01: Camera preview starts within 2 seconds of permission grant |
| | AC-02: Preview fills the entire screen without distortion |
| | AC-03: Preview pauses when app goes to background and resumes on foreground |

### FR-02: Target Location Input

| Field | Value |
|-------|-------|
| Priority | Must-have |
| Description | User can set a target destination by entering latitude/longitude coordinates |
| Acceptance Criteria | AC-04: User can input lat/lon via a dialog or input field |
| | AC-05: Input is validated (lat: -90..90, lon: -180..180) |
| | AC-06: Invalid input shows a clear error message |
| | AC-07: Target location persists across configuration changes (rotation) |

### FR-03: Current Location Tracking

| Field | Value |
|-------|-------|
| Priority | Must-have |
| Description | App continuously tracks the user's GPS location |
| Acceptance Criteria | AC-08: Location updates arrive at minimum every 1 second |
| | AC-09: Location accuracy is displayed to user |
| | AC-10: If GPS is unavailable, a warning banner is shown |
| | AC-11: Location tracking stops when app goes to background |

### FR-04: Bearing Calculation

| Field | Value |
|-------|-------|
| Priority | Must-have |
| Description | App calculates the compass bearing from current location to target |
| Acceptance Criteria | AC-12: Bearing is computed using the forward azimuth formula |
| | AC-13: Bearing updates in real-time as user moves |
| | AC-14: Bearing value is in range [0, 360) degrees |

### FR-05: Distance Calculation

| Field | Value |
|-------|-------|
| Priority | Must-have |
| Description | App calculates the straight-line distance to target using Haversine |
| Acceptance Criteria | AC-15: Distance is displayed in meters (< 1000m) or kilometers (≥ 1000m) |
| | AC-16: Distance updates as user moves |
| | AC-17: Distance accuracy is within 1% of true value for distances > 100m |

### FR-06: Sensor Fusion

| Field | Value |
|-------|-------|
| Priority | Must-have |
| Description | App fuses magnetometer, accelerometer, and rotation vector data to determine phone orientation (azimuth, pitch, roll) |
| Acceptance Criteria | AC-18: Azimuth (compass heading) is available within 500ms of sensor registration |
| | AC-19: Low-pass filter smooths noisy sensor data |
| | AC-20: Sensor data updates at ≥ 30 Hz |
| | AC-21: Azimuth compensates for magnetic declination if available |

### FR-07: AR Arrow Rendering

| Field | Value |
|-------|-------|
| Priority | Must-have |
| Description | A 3D arrow is rendered on screen pointing toward the target location |
| Acceptance Criteria | AC-22: Arrow rotates in real-time based on relative angle (bearing − azimuth) |
| | AC-23: Arrow is visible when target is within camera field of view |
| | AC-24: Arrow moves to screen edge when target is outside FOV, indicating direction |
| | AC-25: Arrow rendering achieves ≥ 30 FPS |

### FR-08: Distance Label Rendering

| Field | Value |
|-------|-------|
| Priority | Must-have |
| Description | A text label showing distance is rendered near the arrow |
| Acceptance Criteria | AC-26: Label shows distance with appropriate unit (m/km) |
| | AC-27: Label is readable (minimum font size, contrast against camera) |
| | AC-28: Label updates in sync with distance calculation |

### FR-09: Arrival Detection

| Field | Value |
|-------|-------|
| Priority | Should-have |
| Description | App detects when user arrives at the target location |
| Acceptance Criteria | AC-29: Arrival is triggered when distance < configurable threshold (default: 10m) |
| | AC-30: A visual/haptic feedback is provided on arrival |
| | AC-31: Navigation can be restarted or cleared after arrival |

### FR-10: ARCore Session Management

| Field | Value |
|-------|-------|
| Priority | Must-have |
| Description | App manages ARCore session lifecycle correctly |
| Acceptance Criteria | AC-32: ARCore session starts on activity resume |
| | AC-33: ARCore session pauses on activity pause |
| | AC-34: Graceful fallback if ARCore is not installed/supported |

---

## 3. Non-Functional Requirements

### NFR-01: Performance

| Metric | Target |
|--------|--------|
| Frame Rate | ≥ 30 FPS sustained during AR rendering |
| Location Update Latency | ≤ 1 second from GPS fix to UI update |
| Sensor Processing Latency | ≤ 33ms (one frame at 30 FPS) |
| App Cold Start | ≤ 3 seconds to camera preview |
| Memory Usage | ≤ 150 MB RAM |

### NFR-02: Accuracy

| Metric | Target |
|--------|--------|
| Bearing Accuracy | ≤ 5° error in open sky conditions |
| Distance Accuracy | ≤ 1% error for distances > 100m |
| Arrow Pointing Accuracy | ≤ 10° visual error from true direction |
| GPS Accuracy | Dependent on hardware, display accuracy to user |

### NFR-03: Battery

| Metric | Target |
|--------|--------|
| Active Usage Drain | ≤ 15% per hour of continuous use |
| Background Drain | Zero (all sensors/GPS stopped in background) |
| GPS Update Strategy | Use balanced accuracy mode to conserve battery |

### NFR-04: Reliability

| Metric | Target |
|--------|--------|
| Crash Rate | < 0.1% of sessions |
| ANR Rate | < 0.01% of sessions |
| Sensor Recovery | Auto-reconnect within 2 seconds of sensor loss |

### NFR-05: Compatibility

| Metric | Target |
|--------|--------|
| Android Versions | API 26 (Android 8.0) through API 36 |
| ARCore Devices | All ARCore-certified devices |
| Screen Sizes | Phone and tablet support |
| Orientations | Portrait only (AR navigation standard) |

---

## 4. Permission Model

### 4.1 Required Permissions

| Permission | Purpose | Request Timing |
|-----------|---------|---------------|
| `android.permission.CAMERA` | Camera preview and ARCore | On app launch, before AR view |
| `android.permission.ACCESS_FINE_LOCATION` | High-accuracy GPS | On navigation start |
| `android.permission.ACCESS_COARSE_LOCATION` | Fallback location | Declared alongside fine location |

### 4.2 Permission Flow

```
APP_START
  → Check CAMERA permission
    → IF denied → Show rationale → Request
      → IF permanently denied → Guide to Settings
    → IF granted → Initialize camera preview
  → Check LOCATION permissions
    → IF denied → Show rationale → Request
      → IF permanently denied → Guide to Settings
    → IF granted → Start location tracking
```

### 4.3 Permission Edge Cases

- **Revoked at runtime**: Register `ActivityResult` callback; re-request on next navigation start
- **"Don't ask again"**: Detect via `shouldShowRequestPermissionRationale()`, show dialog linking to app settings
- **Location services OFF**: Prompt user to enable location services via `ResolvableApiException`

---

## 5. Module Boundaries

### 5.1 Package Structure

```
com.dursunkatar.arnavigation/
├── di/                              # Hilt dependency injection modules
│   ├── AppModule.kt                 # Application-scoped bindings
│   ├── LocationModule.kt            # Location provider bindings
│   └── SensorModule.kt              # Sensor manager bindings
│
├── domain/                          # Pure Kotlin — no Android imports
│   ├── model/                       # Data classes / Value objects
│   │   ├── Location.kt              # lat, lon, altitude, accuracy
│   │   ├── Bearing.kt               # degrees, cardinal direction
│   │   ├── SensorData.kt            # azimuth, pitch, roll
│   │   ├── NavigationState.kt       # Sealed class: Idle, Navigating, Arrived, Error
│   │   └── Distance.kt              # meters, formatted display string
│   │
│   ├── usecase/                     # Business logic (stateless)
│   │   ├── CalculateBearingUseCase.kt
│   │   ├── CalculateDistanceUseCase.kt
│   │   ├── GetNavigationStateUseCase.kt
│   │   └── FormatDistanceUseCase.kt
│   │
│   └── repository/                  # Interfaces (ports)
│       ├── LocationRepository.kt    # Flow<Location>
│       └── SensorRepository.kt      # Flow<SensorData>
│
├── data/                            # Android-dependent implementations
│   ├── repository/                  # Interface implementations (adapters)
│   │   ├── LocationRepositoryImpl.kt
│   │   └── SensorRepositoryImpl.kt
│   │
│   └── sensor/                      # Raw data sources
│       ├── LocationDataSource.kt    # FusedLocationProviderClient wrapper
│       └── SensorDataSource.kt      # SensorManager wrapper
│
├── presentation/                    # UI layer
│   ├── viewmodel/
│   │   └── NavigationViewModel.kt   # StateFlow<NavigationUiState>
│   │
│   ├── renderer/
│   │   ├── AROverlayRenderer.kt     # GLSurfaceView.Renderer impl
│   │   ├── ArrowMesh.kt             # 3D arrow vertex/index data
│   │   ├── ShaderProgram.kt         # Vertex + fragment shader mgmt
│   │   └── TextRenderer.kt          # Distance label bitmap-to-texture
│   │
│   ├── ui/
│   │   ├── MainActivity.kt          # Host activity, permission handling
│   │   ├── ARFragment.kt            # Camera + GL overlay fragment
│   │   └── TargetInputDialog.kt     # Lat/Lon input dialog
│   │
│   └── model/
│       └── NavigationUiState.kt     # UI-specific state (arrow position, label text)
│
└── util/                            # Cross-cutting utilities
    ├── MathUtils.kt                 # Degree/radian conversion, angle normalization
    ├── LowPassFilter.kt             # Sensor smoothing filter
    └── PermissionHelper.kt          # Permission request utilities
```

### 5.2 Layer Dependencies

```
presentation  →  domain  ←  data
     ↓              ↑         ↓
  renderer      usecase    sensor/
  viewmodel     model      repository/
  ui            repository(interfaces)
```

- **domain** has ZERO Android dependencies (pure Kotlin)
- **data** depends on domain interfaces + Android SDK
- **presentation** depends on domain models/usecases + Android SDK
- **data** and **presentation** never depend on each other directly

### 5.3 Module Responsibility Matrix

| Module | Responsibility | Depends On | Tested Via |
|--------|---------------|------------|-----------|
| `domain/model` | Value objects, sealed states | Nothing | Unit tests |
| `domain/usecase` | Pure algorithms | `domain/model` | Unit tests |
| `domain/repository` | Interface contracts | `domain/model` | N/A (interfaces) |
| `data/repository` | Impl: transform raw data → domain models | `domain/repository`, `data/sensor` | Integration tests |
| `data/sensor` | Raw Android sensor/GPS access | Android SDK | Instrumented tests |
| `presentation/viewmodel` | Orchestrate flows, hold UI state | `domain/usecase`, `domain/repository` | Unit tests (Turbine) |
| `presentation/renderer` | OpenGL ES 2.0 arrow + label | `presentation/model` | Manual / screenshot tests |
| `presentation/ui` | Activity/Fragment lifecycle | `presentation/viewmodel` | Espresso UI tests |
| `di` | Hilt wiring | All modules | Compile-time verification |
| `util` | Math helpers, filters | Nothing | Unit tests |

---

## 6. Data Flow Diagram

### 6.1 Main Navigation Data Flow

```
┌─────────────────────────────────────────────────────────────────────┐
│                        SENSOR HARDWARE                              │
│  GPS Radio  │  Magnetometer  │  Accelerometer  │  Rotation Vector  │
└──────┬──────┴───────┬────────┴────────┬─────────┴────────┬──────────┘
       │              │                 │                  │
       ▼              ▼                 ▼                  ▼
┌──────────────┐  ┌──────────────────────────────────────────┐
│LocationData  │  │         SensorDataSource                 │
│Source        │  │  (SensorManager event listener)          │
│(FusedLoc.)   │  │  Applies low-pass filter                 │
└──────┬───────┘  └──────────────────┬───────────────────────┘
       │                             │
       ▼                             ▼
┌──────────────┐  ┌──────────────────────────────────────────┐
│LocationRepo  │  │       SensorRepositoryImpl               │
│Impl          │  │  Emits Flow<SensorData>                  │
│Flow<Location>│  │  (azimuth, pitch, roll)                  │
└──────┬───────┘  └──────────────────┬───────────────────────┘
       │                             │
       ▼                             ▼
┌─────────────────────────────────────────────────────────────┐
│              NavigationViewModel                             │
│                                                              │
│  combine(locationFlow, sensorFlow, targetLocation)           │
│    → CalculateBearingUseCase(currentLoc, targetLoc)          │
│    → CalculateDistanceUseCase(currentLoc, targetLoc)         │
│    → relativeAngle = bearing - sensorData.azimuth            │
│    → GetNavigationStateUseCase(distance, threshold)          │
│    → Emit NavigationUiState                                  │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                   ARFragment                                 │
│                                                              │
│  Observes NavigationUiState via StateFlow                    │
│    → Passes arrow rotation + distance to renderer            │
│                                                              │
│  ┌───────────────────────────────────────────────────────┐   │
│  │  CameraX Preview (background layer)                   │   │
│  ├───────────────────────────────────────────────────────┤   │
│  │  GLSurfaceView (transparent overlay)                  │   │
│  │    → AROverlayRenderer.onDrawFrame()                  │   │
│  │      → Draw 3D arrow at computed rotation             │   │
│  │      → Draw distance label texture                    │   │
│  └───────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### 6.2 Data Transformation Pipeline

```
Raw GPS Fix (lat, lon, accuracy, timestamp)
  → Location(lat, lon, altitude, accuracy, timestamp)

Raw Sensor Events (float[])
  → Low-pass filtered values
  → Rotation matrix computation
  → SensorData(azimuth, pitch, roll)

Location + Target
  → Bearing(degrees, cardinalDirection)
  → Distance(meters, formattedString)

Bearing + SensorData.azimuth
  → relativeAngle (where arrow should point on screen)

relativeAngle + Distance + NavigationState
  → NavigationUiState(arrowRotationDeg, arrowScreenX, arrowScreenY,
                       distanceText, state)

NavigationUiState
  → OpenGL draw calls (arrow mesh transform + label texture)
```

---

## 7. Domain Models

### 7.1 Location

```
Location {
    latitude:  Double    // -90.0 .. 90.0
    longitude: Double    // -180.0 .. 180.0
    altitude:  Double    // meters above sea level (0.0 if unavailable)
    accuracy:  Float     // meters (horizontal accuracy)
    timestamp: Long      // epoch millis
}
```

**Invariants:**
- `latitude` must be in range [-90, 90]
- `longitude` must be in range [-180, 180]
- `accuracy` must be ≥ 0

### 7.2 Bearing

```
Bearing {
    degrees: Double              // 0.0 .. 360.0 (clockwise from true north)
    cardinalDirection: String    // "N", "NE", "E", "SE", "S", "SW", "W", "NW"
}
```

**Invariants:**
- `degrees` must be in range [0, 360)
- `cardinalDirection` derived from degrees via 45° sectors

### 7.3 SensorData

```
SensorData {
    azimuth: Float   // 0..360, degrees from magnetic north
    pitch:   Float   // -180..180, degrees
    roll:    Float   // -90..90, degrees
    timestamp: Long  // epoch millis
}
```

### 7.4 Distance

```
Distance {
    meters:          Double   // raw distance in meters
    formattedString: String   // "150 m" or "2.3 km"
}
```

### 7.5 NavigationState (Sealed Class)

```
NavigationState
  ├── Idle                    // No target set
  ├── Navigating {            // Active navigation
  │     bearing: Bearing
  │     distance: Distance
  │     relativeAngle: Float  // bearing.degrees - azimuth, normalized
  │     currentLocation: Location
  │   }
  ├── Arrived {               // Within arrival threshold
  │     targetLocation: Location
  │   }
  └── Error {                 // Something went wrong
        errorType: NavigationError
      }

NavigationError
  ├── GpsUnavailable
  ├── SensorCalibrationNeeded
  ├── ARCoreNotSupported
  ├── PermissionDenied { permission: String }
  └── Unknown { message: String }
```

### 7.6 NavigationUiState (Presentation Layer)

```
NavigationUiState {
    arrowRotationDegrees: Float  // rotation to apply to 3D arrow
    arrowScreenX: Float          // normalized screen X (-1..1)
    arrowScreenY: Float          // normalized screen Y (-1..1)
    arrowVisible: Boolean        // whether arrow should render
    distanceText: String         // formatted distance label
    accuracyText: String         // GPS accuracy info
    stateLabel: String           // "Navigating", "Arrived", etc.
    isNavigating: Boolean
    showCalibrationWarning: Boolean
    errorMessage: String?
}
```

---

## 8. Key Algorithms

> Full pseudocode with TDD anchors in [PSEUDOCODE.md](./PSEUDOCODE.md)

### 8.1 Bearing Calculation (Forward Azimuth)

Formula: initial bearing from point A to point B on a sphere.

```
θ = atan2(
    sin(Δλ) * cos(φ₂),
    cos(φ₁) * sin(φ₂) - sin(φ₁) * cos(φ₂) * cos(Δλ)
)
bearingDegrees = (toDegrees(θ) + 360) % 360
```

Where:
- φ₁, φ₂ = latitudes in radians
- Δλ = longitude difference in radians

### 8.2 Haversine Distance

```
a = sin²(Δφ/2) + cos(φ₁) * cos(φ₂) * sin²(Δλ/2)
c = 2 * atan2(√a, √(1−a))
d = R * c
```

Where R = 6,371,000 meters (Earth's mean radius).

### 8.3 Low-Pass Filter (Sensor Smoothing)

```
filtered[i] = filtered[i] + α * (raw[i] - filtered[i])
```

Where α = 0.1 (configurable; lower = smoother, higher = more responsive).

### 8.4 Relative Angle Calculation

```
relativeAngle = normalizeAngle(bearingToTarget - phoneAzimuth)
```

Where `normalizeAngle` maps result to [-180, 180] range.

### 8.5 Screen Position Mapping

```
normalizedX = relativeAngle / (cameraHorizontalFOV / 2)
clampedX = clamp(normalizedX, -1.0, 1.0)
```

If `|relativeAngle| > FOV/2`, arrow is placed at screen edge with an indicator.

---

## 9. Sensor Integration Plan

### 9.1 Sensor Matrix

| Sensor | Android Constant | Purpose | Update Rate |
|--------|-----------------|---------|-------------|
| Rotation Vector | `TYPE_ROTATION_VECTOR` | Phone orientation (quaternion → euler) | `SENSOR_DELAY_GAME` (~50 Hz) |
| Magnetometer | `TYPE_MAGNETIC_FIELD` | Magnetic north reference | `SENSOR_DELAY_UI` (~16 Hz) |
| Accelerometer | `TYPE_ACCELEROMETER` | Gravity vector for tilt compensation | `SENSOR_DELAY_UI` (~16 Hz) |
| GPS | FusedLocationProvider | User coordinates | 1-second interval |
| Camera | CameraX | Live background view | 30 FPS |

### 9.2 Sensor Fusion Strategy

**Primary Path (preferred):** Use `TYPE_ROTATION_VECTOR` directly.
- Android fuses magnetometer + accelerometer + gyroscope internally
- Extract rotation matrix via `SensorManager.getRotationMatrixFromVector()`
- Extract orientation via `SensorManager.getOrientation()` → [azimuth, pitch, roll]

**Fallback Path:** Manual fusion if rotation vector unavailable.
- Get rotation matrix from accelerometer + magnetometer via `SensorManager.getRotationMatrix()`
- Extract orientation via `SensorManager.getOrientation()`

**Low-Pass Filtering:** Applied to final azimuth/pitch/roll values to reduce jitter.

### 9.3 Coordinate Systems

| Frame | Axes | Usage |
|-------|------|-------|
| World (ENU) | X=East, Y=North, Z=Up | Bearing calculations |
| Device | X=Right, Y=Up, Z=OutOfScreen | Sensor events |
| OpenGL | X=Right, Y=Up, Z=OutOfScreen | Arrow rendering |
| Screen | X=Right, Y=Down, origin=TopLeft | UI overlay |

### 9.4 Magnetic Declination Compensation

```
trueBearing = magneticBearing + magneticDeclination
```

- Obtain declination via `GeomagneticField(lat, lon, altitude, time)`
- Apply to final azimuth before relative angle computation

---

## 10. Error Handling Strategy

### 10.1 Error Classification

| Error | Detection | User Feedback | Recovery |
|-------|-----------|---------------|----------|
| GPS unavailable | `LocationAvailability` callback returns false | Banner: "GPS signal lost" | Retry with exponential backoff; show last known location |
| Low GPS accuracy | `Location.accuracy > 50m` | Banner: "Low GPS accuracy (±Xm)" | Continue with warning |
| Sensor calibration needed | `SensorEvent.accuracy == SENSOR_STATUS_UNRELIABLE` | Dialog: "Calibrate compass by moving phone in figure-8" | Dismiss after calibration detected |
| ARCore not installed | `ArCoreApk.checkAvailability()` returns UNSUPPORTED | Dialog: "AR features unavailable" | Offer 2D fallback or exit |
| ARCore needs update | `ArCoreApk.requestInstall()` | System install prompt | Retry after install |
| Camera permission denied | `ActivityResult` denied | Explain requirement, link to Settings | Cannot proceed without camera |
| Location permission denied | `ActivityResult` denied | Explain requirement, link to Settings | Can show camera but no navigation |
| Sensor unavailable | `SensorManager.getDefaultSensor()` returns null | Toast: "Required sensor not available" | Graceful degradation |

### 10.2 Error State Flow

```
ANY_ERROR_DETECTED
  → Emit NavigationState.Error(errorType)
  → ViewModel maps to NavigationUiState with errorMessage
  → UI shows appropriate error banner/dialog
  → If recoverable: auto-retry with backoff
  → If permanent: show clear message with action (Settings/Exit)
```

### 10.3 Retry Strategy

```
RetryPolicy {
    maxRetries:       3
    initialDelayMs:   1000
    backoffMultiplier: 2.0
    maxDelayMs:       10000
}
```

---

## 11. Configuration & Constants

All values are centralized. **No hard-coded secrets or magic numbers in business logic.**

### 11.1 Navigation Constants

| Constant | Value | Description |
|----------|-------|-------------|
| `EARTH_RADIUS_METERS` | 6_371_000.0 | Mean Earth radius |
| `ARRIVAL_THRESHOLD_METERS` | 10.0 | Distance to consider "arrived" |
| `LOW_PASS_ALPHA` | 0.1f | Sensor smoothing coefficient |
| `CAMERA_HORIZONTAL_FOV` | 60.0f | Default camera FOV in degrees |
| `MIN_GPS_ACCURACY_METERS` | 50.0f | Threshold for "low accuracy" warning |

### 11.2 Timing Constants

| Constant | Value | Description |
|----------|-------|-------------|
| `LOCATION_UPDATE_INTERVAL_MS` | 1000L | GPS request interval |
| `LOCATION_FASTEST_INTERVAL_MS` | 500L | Fastest GPS update cap |
| `SENSOR_DELAY` | `SENSOR_DELAY_GAME` | ~20ms between sensor events |
| `UI_UPDATE_THROTTLE_MS` | 33L | Cap UI updates at ~30 FPS |

### 11.3 Rendering Constants

| Constant | Value | Description |
|----------|-------|-------------|
| `ARROW_SCALE` | 0.3f | Base arrow model scale |
| `ARROW_COLOR_RGBA` | [0.0, 0.8, 1.0, 1.0] | Cyan arrow color |
| `LABEL_TEXT_SIZE_SP` | 18f | Distance label text size |
| `LABEL_BACKGROUND_ALPHA` | 0.7f | Semi-transparent label background |

---

## 12. Glossary

| Term | Definition |
|------|-----------|
| **Azimuth** | Horizontal angle from magnetic/true north (0°–360°) |
| **Bearing** | Direction from current position to target (0°–360°) |
| **Relative Angle** | Difference between bearing and phone azimuth |
| **Pitch** | Phone tilt forward/backward (−180°–180°) |
| **Roll** | Phone tilt left/right (−90°–90°) |
| **Haversine** | Formula for great-circle distance between two GPS points |
| **Forward Azimuth** | Initial bearing on a great-circle path between two points |
| **Magnetic Declination** | Angle between magnetic north and true north |
| **FOV** | Field of View — angular extent visible through the camera |
| **FusedLocationProvider** | Google Play Services API combining GPS, Wi-Fi, and cell data |
| **Low-Pass Filter** | Signal filter that attenuates high-frequency noise |
| **ENU** | East-North-Up coordinate frame |
| **ARCore** | Google's AR platform for Android |
| **Clean Architecture** | Software design separating domain, data, and presentation |
| **MVVM** | Model-View-ViewModel UI architecture pattern |
