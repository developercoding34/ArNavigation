# AR Navigation 🧭

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin)
![ARCore](https://img.shields.io/badge/ARCore-1.40.0-blue?logo=google)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-orange)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-informational)

An Android AR navigation app that overlays a real-time directional arrow on the device camera feed, guiding users to any GPS target using compass + GPS sensor fusion.

---

## Table of Contents

1. [Overview](#1-overview)
2. [Screenshots / Demo](#2-screenshots--demo)
3. [Features](#3-features)
4. [Architecture](#4-architecture)
5. [Key Algorithms](#5-key-algorithms)
6. [Project Structure](#6-project-structure)
7. [Getting Started](#7-getting-started)
8. [Permissions](#8-permissions)
9. [Sensor Calibration](#9-sensor-calibration)
10. [Testing](#10-testing)
11. [Dependencies](#11-dependencies)
12. [Contributing](#12-contributing)
13. [License](#13-license)

---

## 1. Overview

AR Navigation opens the device camera as a live background and uses the GPS + magnetometer/rotation-vector sensors to compute the direction toward a user-defined target coordinate. A dynamic 3D arrow and distance label are drawn as a Canvas-based AR overlay directly on the camera preview — no ARCore scene tracking required.

**What the app does:**

- Opens the device camera as a live background using CameraX
- Uses GPS + magnetometer/rotation vector sensors to determine the bearing to the target
- Draws a directional 3D arrow and distance label as an AR overlay on the camera view
- Supports any GPS coordinates as the target destination

---

## 2. Screenshots / Demo

> 📸 Screenshots to be added after device testing

---

## 3. Features

- ✅ Live camera preview as AR background
- ✅ Real-time bearing calculation using forward azimuth formula
- ✅ Haversine distance calculation
- ✅ Sensor fusion with low-pass filter (α = 0.1) for smooth arrow rotation
- ✅ Dynamic AR arrow that rotates based on compass + GPS bearing
- ✅ Distance label: `"X m"` / `"X.X km"`
- ✅ Arrival detection at < 10 meters
- ✅ Calibration warning when magnetometer accuracy is low
- ✅ Runtime permission handling (Camera + Location)
- ✅ ARCore availability check

---

## 4. Architecture

```
Sensors/GPS → DataSource → Repository → UseCase → ViewModel → Renderer → Screen
```

The project follows **Clean Architecture** with three distinct layers:

| Layer | Location | Responsibility |
|-------|----------|---------------|
| **Domain** | `domain/` | Pure Kotlin: models, use cases, repository interfaces |
| **Data** | `data/` | Android SDK: sensor data sources, repository implementations, low-pass filter |
| **Presentation** | `presentation/` | ViewModel, Canvas AR renderer, UI Activities/Dialogs |
| **DI** | `di/` | Hilt: 5 modules wiring all dependencies |

For full architectural details, see [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

---

## 5. Key Algorithms

### Bearing (Forward Azimuth)

```
bearing = atan2(sin(Δlon)·cos(lat2), cos(lat1)·sin(lat2) - sin(lat1)·cos(lat2)·cos(Δlon))
```

Implemented in [`CalculateBearingUseCase.kt`](app/src/main/java/com/dursunkatar/arnavigation/domain/usecase/CalculateBearingUseCase.kt).

### Haversine Distance

```
a = sin²(Δlat/2) + cos(lat1)·cos(lat2)·sin²(Δlon/2)
distance = 2R · atan2(√a, √(1−a))   where R = 6,371,000 m
```

Implemented in [`CalculateDistanceUseCase.kt`](app/src/main/java/com/dursunkatar/arnavigation/domain/usecase/CalculateDistanceUseCase.kt).

### Sensor Fusion

```
[azimuth, pitch, roll] from TYPE_ROTATION_VECTOR
→ SensorManager.getRotationMatrixFromVector()
→ SensorManager.getOrientation()
→ Low-pass filter (α=0.1)
→ relativeAngle = bearing - azimuth (normalized to -180..180)
```

Implemented in [`SensorDataSource.kt`](app/src/main/java/com/dursunkatar/arnavigation/data/sensor/SensorDataSource.kt) and [`LowPassFilter.kt`](app/src/main/java/com/dursunkatar/arnavigation/data/filter/LowPassFilter.kt).

---

## 6. Project Structure

```
com.dursunkatar.arnavigation/
│
├── domain/                              # INNER LAYER — Zero Android imports
│   ├── model/
│   │   ├── Location.kt                  # lat, lon, altitude, accuracy, timestamp
│   │   ├── Bearing.kt                   # degrees (0..360), cardinalDirection
│   │   ├── SensorData.kt                # azimuth, pitch, roll, timestamp
│   │   ├── Distance.kt                  # meters, formattedString
│   │   ├── NavigationState.kt           # Sealed: Idle | Navigating | Arrived | Error
│   │   └── NavigationUiState.kt         # UI-specific state data class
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
│       └── LowPassFilter.kt             # Exponential moving average filter
│
├── presentation/                        # UI LAYER — Android SDK
│   ├── viewmodel/
│   │   └── NavigationViewModel.kt       # @HiltViewModel, StateFlow<NavigationUiState>
│   │
│   ├── renderer/
│   │   ├── AROverlayRenderer.kt         # Canvas-based AR overlay renderer
│   │   └── OverlaySurfaceCallback.kt    # Surface lifecycle callbacks
│   │
│   └── ui/
│       ├── MainActivity.kt              # @AndroidEntryPoint, permission handling
│       └── TargetInputDialogFragment.kt # DialogFragment for lat/lon input
│
├── di/module/                           # Hilt DI modules
│   ├── AppModule.kt                     # Application-scoped bindings + use cases
│   ├── SensorModule.kt                  # SensorManager, LowPassFilter bindings
│   ├── LocationModule.kt                # FusedLocationProviderClient bindings
│   ├── RendererModule.kt                # AROverlayRenderer bindings
│   └── UseCaseModule.kt                 # Use case bindings
│
├── util/
│   ├── MathUtils.kt                     # Deg↔rad, angle normalization, clamp, screenX
│   └── PermissionHelper.kt              # Runtime permission request utilities
│
└── ArNavigationApp.kt                   # @HiltAndroidApp application class
```

---

## 7. Getting Started

### Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or newer
- **Android device** with ARCore support — see [ARCore supported devices](https://developers.google.com/ar/devices)
- **Android 8.0+** (API level 26+)
- Device must have **GPS** and **Compass (magnetometer)** hardware

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/ArNavigasyon.git
   ```

2. Open in Android Studio:
   ```
   File → Open → select the cloned directory
   ```

3. Sync Gradle:
   ```
   File → Sync Project with Gradle Files
   ```

4. Connect an ARCore-supported Android device via USB (enable Developer Mode + USB Debugging).

5. Run the app:
   ```
   Run → Run 'app'   (or Shift+F10)
   ```

### First Use

1. Grant **Camera** and **Location** permissions when prompted.
2. Tap the **"Set Destination"** button (FAB at bottom-right).
3. Enter the target **latitude** and **longitude** in the dialog.
4. Point your phone toward the target — the AR arrow guides you.
5. When you are within **10 meters** of the target, an **"Arrived!"** confirmation appears.

---

## 8. Permissions

| Permission | Purpose |
|-----------|---------|
| `CAMERA` | AR camera background (live preview) |
| `ACCESS_FINE_LOCATION` | High-accuracy GPS for navigation |
| `ACCESS_COARSE_LOCATION` | Fallback location when fine GPS unavailable |

Permissions are requested at runtime in [`MainActivity.kt`](app/src/main/java/com/dursunkatar/arnavigation/presentation/ui/MainActivity.kt) via [`PermissionHelper.kt`](app/src/main/java/com/dursunkatar/arnavigation/util/PermissionHelper.kt).

---

## 9. Sensor Calibration

If you see a yellow calibration warning banner:

> Move your phone in a **figure-8 pattern** in the air to calibrate the magnetometer.

This warning appears when [`SensorRepository.isCalibrationNeeded()`](app/src/main/java/com/dursunkatar/arnavigation/domain/repository/SensorRepository.kt) returns `true` (sensor accuracy is `SENSOR_STATUS_UNRELIABLE`). It auto-dismisses once accuracy improves.

---

## 10. Testing

Run the full unit test suite:

```bash
./gradlew test
```

**58 unit tests** covering:

| Test Class | Coverage |
|-----------|---------|
| `CalculateBearingUseCaseTest` | Forward azimuth formula correctness |
| `CalculateDistanceUseCaseTest` | Haversine distance accuracy |
| `FormatDistanceUseCaseTest` | Distance formatting (`m` / `km`) |
| `BearingTest` | Domain model validation |
| `DistanceTest` | Domain model validation |
| `LocationTest` | Domain model validation |
| `LowPassFilterTest` | Sensor low-pass filter behavior |
| `MathUtilsTest` | Angle normalization, deg↔rad, clamp |

Test files are located in [`app/src/test/java/com/dursunkatar/arnavigation/`](app/src/test/java/com/dursunkatar/arnavigation/).

---

## 11. Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| [ARCore](https://developers.google.com/ar) | 1.40.0 | AR session management and availability check |
| [CameraX](https://developer.android.com/training/camerax) | 1.3.1 | Lifecycle-aware camera preview |
| [Hilt](https://dagger.dev/hilt/) | 2.50 | Dependency injection |
| [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) | 1.7.3 | Async operations and Flow |
| [Play Services Location](https://developers.google.com/android/reference/com/google/android/gms/location/package-summary) | 21.0.1 | FusedLocationProviderClient |
| [Lifecycle ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel) | 2.7.0 | MVVM ViewModel + StateFlow |
| [Material Components](https://m3.material.io/develop/android) | 1.11.0 | UI components |

See [`gradle/libs.versions.toml`](gradle/libs.versions.toml) for the full version catalog.

---

## 12. Contributing

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/my-feature`
3. Commit your changes with clear messages: `git commit -m "feat: add my feature"`
4. Push to the branch: `git push origin feature/my-feature`
5. Open a Pull Request describing the changes.

Please ensure all existing tests pass (`./gradlew test`) and add tests for new logic before submitting.

---

## 13. License

```
MIT License

Copyright (c) 2026 Dursun Katar

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
