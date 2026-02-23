# AR Navigation — Pseudocode with TDD Anchors

> Companion to [SPECIFICATION.md](./SPECIFICATION.md)
> Each module stays under 500 lines. TDD anchors follow the format `// TEST: [description]`
> All pseudocode is implementation-agnostic — pure logic, no Android imports.

---

## Table of Contents

1. [Domain Models](#1-domain-models)
2. [CalculateBearingUseCase](#2-calculatebearingusecase)
3. [CalculateDistanceUseCase](#3-calculatedistanceusecase)
4. [FormatDistanceUseCase](#4-formatdistanceusecase)
5. [GetNavigationStateUseCase](#5-getnavigationstateusecase)
6. [LowPassFilter](#6-lowpassfilter)
7. [MathUtils](#7-mathutils)
8. [SensorDataSource](#8-sensordatasource)
9. [LocationDataSource](#9-locationdatasource)
10. [SensorRepositoryImpl](#10-sensorrepositoryimpl)
11. [LocationRepositoryImpl](#11-locationrepositoryimpl)
12. [NavigationViewModel](#12-navigationviewmodel)
13. [AROverlayRenderer](#13-aroverlayrenderer)
14. [PermissionHelper](#14-permissionhelper)

---

## 1. Domain Models

```pseudo
// ─── Location ───────────────────────────────────────────────
// TEST: Location with valid coords (45.0, 90.0) creates successfully
// TEST: Location with lat=91.0 throws IllegalArgumentException
// TEST: Location with lat=-91.0 throws IllegalArgumentException
// TEST: Location with lon=181.0 throws IllegalArgumentException
// TEST: Location with lon=-181.0 throws IllegalArgumentException
// TEST: Location with negative accuracy throws IllegalArgumentException
// TEST: Location equality based on lat/lon/altitude

data class Location(
    latitude:  Double,      // VALIDATED: -90.0 .. 90.0
    longitude: Double,      // VALIDATED: -180.0 .. 180.0
    altitude:  Double = 0.0,
    accuracy:  Float  = 0.0f,  // VALIDATED: >= 0
    timestamp: Long   = currentTimeMillis()
) {
    init {
        REQUIRE latitude IN [-90.0, 90.0]
            ELSE THROW "Latitude must be between -90 and 90"
        REQUIRE longitude IN [-180.0, 180.0]
            ELSE THROW "Longitude must be between -180 and 180"
        REQUIRE accuracy >= 0
            ELSE THROW "Accuracy must be non-negative"
    }
}

// ─── Bearing ────────────────────────────────────────────────
// TEST: Bearing(0.0) → cardinalDirection = "N"
// TEST: Bearing(45.0) → cardinalDirection = "NE"
// TEST: Bearing(90.0) → cardinalDirection = "E"
// TEST: Bearing(135.0) → cardinalDirection = "SE"
// TEST: Bearing(180.0) → cardinalDirection = "S"
// TEST: Bearing(225.0) → cardinalDirection = "SW"
// TEST: Bearing(270.0) → cardinalDirection = "W"
// TEST: Bearing(315.0) → cardinalDirection = "NW"
// TEST: Bearing(359.9) → cardinalDirection = "N"
// TEST: Bearing(360.0) throws IllegalArgumentException
// TEST: Bearing(-1.0) throws IllegalArgumentException

data class Bearing(
    degrees: Double   // VALIDATED: 0.0 ..< 360.0
) {
    init {
        REQUIRE degrees IN [0.0, 360.0)
            ELSE THROW "Bearing must be in [0, 360)"
    }

    cardinalDirection: String = WHEN {
        degrees < 22.5 OR degrees >= 337.5 → "N"
        degrees < 67.5   → "NE"
        degrees < 112.5  → "E"
        degrees < 157.5  → "SE"
        degrees < 202.5  → "S"
        degrees < 247.5  → "SW"
        degrees < 292.5  → "W"
        degrees < 337.5  → "NW"
    }
}

// ─── SensorData ─────────────────────────────────────────────
// TEST: SensorData with valid azimuth/pitch/roll stores correctly
// TEST: SensorData default timestamp is current time

data class SensorData(
    azimuth:   Float,    // 0..360 degrees from magnetic north
    pitch:     Float,    // -180..180 degrees
    roll:      Float,    // -90..90 degrees
    timestamp: Long = currentTimeMillis()
)

// ─── Distance ───────────────────────────────────────────────
// TEST: Distance(500.0) → formattedString = "500 m"
// TEST: Distance(1500.0) → formattedString = "1.5 km"
// TEST: Distance(0.0) → formattedString = "0 m"
// TEST: Distance with negative meters throws IllegalArgumentException

data class Distance(
    meters:          Double,   // VALIDATED: >= 0
    formattedString: String
) {
    init {
        REQUIRE meters >= 0
            ELSE THROW "Distance cannot be negative"
    }
}

// ─── NavigationState (Sealed) ───────────────────────────────
// TEST: Idle state has no navigation data
// TEST: Navigating state contains bearing, distance, relativeAngle, currentLocation
// TEST: Arrived state contains target location
// TEST: Error state contains errorType

sealed class NavigationState {
    object Idle : NavigationState()

    data class Navigating(
        bearing:         Bearing,
        distance:        Distance,
        relativeAngle:   Float,     // -180..180
        currentLocation: Location
    ) : NavigationState()

    data class Arrived(
        targetLocation: Location
    ) : NavigationState()

    data class Error(
        errorType: NavigationError
    ) : NavigationState()
}

// ─── NavigationError (Sealed) ───────────────────────────────
// TEST: Each error type is distinct and identifiable

sealed class NavigationError {
    object GpsUnavailable : NavigationError()
    object SensorCalibrationNeeded : NavigationError()
    object ARCoreNotSupported : NavigationError()
    data class PermissionDenied(permission: String) : NavigationError()
    data class Unknown(message: String) : NavigationError()
}

// ─── NavigationUiState ──────────────────────────────────────
// TEST: Default state has arrowVisible=false and isNavigating=false

data class NavigationUiState(
    arrowRotationDegrees:    Float   = 0f,
    arrowScreenX:            Float   = 0f,
    arrowScreenY:            Float   = 0f,
    arrowVisible:            Boolean = false,
    distanceText:            String  = "",
    accuracyText:            String  = "",
    stateLabel:              String  = "Idle",
    isNavigating:            Boolean = false,
    showCalibrationWarning:  Boolean = false,
    errorMessage:            String? = null
)
```

---

## 2. CalculateBearingUseCase

```pseudo
// Module: domain/usecase/CalculateBearingUseCase
// Pure function — no side effects, no Android dependencies
// Formula: Forward azimuth on a great circle

CONSTANT EARTH_RADIUS_METERS = 6_371_000.0

class CalculateBearingUseCase {

    // ─── Main Entry Point ───────────────────────────────────
    // TEST: Bearing from (0,0) to (0,1) should be ~90° (due East)
    // TEST: Bearing from (0,0) to (1,0) should be ~0° (due North)
    // TEST: Bearing from (0,0) to (0,-1) should be ~270° (due West)
    // TEST: Bearing from (0,0) to (-1,0) should be ~180° (due South)
    // TEST: Bearing from same point to same point should be 0°
    // TEST: Bearing from London (51.5074, -0.1278) to Paris (48.8566, 2.3522) should be ~148°
    // TEST: Bearing from NYC (40.7128, -74.0060) to LA (34.0522, -118.2437) should be ~274°
    // TEST: Bearing is always in range [0, 360)
    // TEST: Bearing handles anti-meridian crossing (179° to -179°)
    // TEST: Bearing from North Pole (90,0) to any point should be ~180°
    // TEST: Bearing handles very close points (< 1 meter apart) without NaN

    FUNCTION invoke(from: Location, to: Location) → Bearing:
        // Step 1: Convert degrees to radians
        SET lat1 = toRadians(from.latitude)
        SET lon1 = toRadians(from.longitude)
        SET lat2 = toRadians(to.latitude)
        SET lon2 = toRadians(to.longitude)

        // Step 2: Calculate longitude difference
        SET deltaLon = lon2 - lon1

        // Step 3: Apply forward azimuth formula
        SET x = sin(deltaLon) * cos(lat2)
        SET y = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(deltaLon)

        // Step 4: Compute angle using atan2
        SET thetaRadians = atan2(x, y)

        // Step 5: Convert to degrees and normalize to [0, 360)
        SET thetaDegrees = toDegrees(thetaRadians)
        SET normalizedDegrees = (thetaDegrees + 360.0) % 360.0

        // Step 6: Handle edge case — same point
        IF from.latitude == to.latitude AND from.longitude == to.longitude THEN
            RETURN Bearing(degrees = 0.0)

        RETURN Bearing(degrees = normalizedDegrees)
    END FUNCTION
}
```

---

## 3. CalculateDistanceUseCase

```pseudo
// Module: domain/usecase/CalculateDistanceUseCase
// Pure function — Haversine formula for great-circle distance
// Reference: https://en.wikipedia.org/wiki/Haversine_formula

CONSTANT EARTH_RADIUS_METERS = 6_371_000.0

class CalculateDistanceUseCase {

    // ─── Main Entry Point ───────────────────────────────────
    // TEST: Distance from same point to same point should be 0.0
    // TEST: Distance from (0,0) to (0,1) should be ~111,195 meters (1° longitude at equator)
    // TEST: Distance from (0,0) to (1,0) should be ~111,195 meters (1° latitude)
    // TEST: Distance from North Pole to South Pole should be ~20,015 km (half circumference)
    // TEST: Distance is always >= 0
    // TEST: Distance is symmetric: d(A,B) == d(B,A)
    // TEST: Distance from London to Paris should be ~343 km (±5 km)
    // TEST: Distance from NYC to LA should be ~3,944 km (±10 km)
    // TEST: Distance handles anti-meridian crossing correctly
    // TEST: Distance for very close points (< 1m) returns small positive value, not 0
    // TEST: Distance from equator across anti-meridian (0,179) to (0,-179) should be ~222 km

    FUNCTION invoke(from: Location, to: Location) → Double:
        // Step 1: Convert degrees to radians
        SET lat1 = toRadians(from.latitude)
        SET lon1 = toRadians(from.longitude)
        SET lat2 = toRadians(to.latitude)
        SET lon2 = toRadians(to.longitude)

        // Step 2: Calculate differences
        SET deltaLat = lat2 - lat1
        SET deltaLon = lon2 - lon1

        // Step 3: Haversine formula
        SET a = sin(deltaLat / 2)^2 +
                cos(lat1) * cos(lat2) * sin(deltaLon / 2)^2

        // Step 4: Angular distance in radians
        SET c = 2 * atan2(sqrt(a), sqrt(1 - a))

        // Step 5: Convert to meters
        SET distanceMeters = EARTH_RADIUS_METERS * c

        RETURN distanceMeters
    END FUNCTION
}
```

---

## 4. FormatDistanceUseCase

```pseudo
// Module: domain/usecase/FormatDistanceUseCase
// Pure function — formats raw meters to human-readable string

class FormatDistanceUseCase {

    // TEST: 0.0 meters → "0 m"
    // TEST: 5.0 meters → "5 m"
    // TEST: 50.7 meters → "51 m" (rounded)
    // TEST: 999.0 meters → "999 m"
    // TEST: 999.5 meters → "1000 m" (stays in meters at boundary)
    // TEST: 1000.0 meters → "1.0 km"
    // TEST: 1500.0 meters → "1.5 km"
    // TEST: 10000.0 meters → "10.0 km"
    // TEST: 123456.0 meters → "123.5 km"
    // TEST: Negative meters throws IllegalArgumentException

    FUNCTION invoke(meters: Double) → Distance:
        REQUIRE meters >= 0
            ELSE THROW "Distance cannot be negative"

        SET formattedString = ""

        IF meters < 1000.0 THEN
            SET rounded = round(meters).toInt()
            SET formattedString = "$rounded m"
        ELSE
            SET km = meters / 1000.0
            SET roundedKm = round(km * 10) / 10.0   // 1 decimal place
            SET formattedString = "$roundedKm km"
        END IF

        RETURN Distance(
            meters = meters,
            formattedString = formattedString
        )
    END FUNCTION
}
```

---

## 5. GetNavigationStateUseCase

```pseudo
// Module: domain/usecase/GetNavigationStateUseCase
// Orchestrates bearing, distance, and state determination

class GetNavigationStateUseCase(
    PRIVATE calculateBearing:  CalculateBearingUseCase,
    PRIVATE calculateDistance:  CalculateDistanceUseCase,
    PRIVATE formatDistance:     FormatDistanceUseCase
) {

    // TEST: With no target set, returns NavigationState.Idle
    // TEST: With target and distance > threshold, returns Navigating
    // TEST: With target and distance <= threshold (10m), returns Arrived
    // TEST: Navigating state includes correct bearing, distance, and relativeAngle
    // TEST: relativeAngle is bearing.degrees - azimuth, normalized to [-180, 180]
    // TEST: relativeAngle of 350° bearing and 10° azimuth gives -20° (target is left)
    // TEST: relativeAngle of 10° bearing and 350° azimuth gives +20° (target is right)
    // TEST: When distance transitions from > threshold to <= threshold, state changes to Arrived
    // TEST: When distance transitions from <= threshold to > threshold, state changes back to Navigating
    // TEST: With invalid location data (null), returns Error(GpsUnavailable)

    CONSTANT ARRIVAL_THRESHOLD_METERS = 10.0

    FUNCTION invoke(
        currentLocation:  Location?,
        targetLocation:   Location?,
        sensorData:       SensorData?,
        arrivalThreshold: Double = ARRIVAL_THRESHOLD_METERS
    ) → NavigationState:

        // ─── Guard: No target ───────────────────────────────
        IF targetLocation IS NULL THEN
            RETURN NavigationState.Idle

        // ─── Guard: No GPS ──────────────────────────────────
        IF currentLocation IS NULL THEN
            RETURN NavigationState.Error(NavigationError.GpsUnavailable)

        // ─── Guard: No sensors ──────────────────────────────
        IF sensorData IS NULL THEN
            RETURN NavigationState.Error(NavigationError.SensorCalibrationNeeded)

        // ─── Calculate bearing ──────────────────────────────
        SET bearing = calculateBearing.invoke(currentLocation, targetLocation)

        // ─── Calculate distance ─────────────────────────────
        SET distanceMeters = calculateDistance.invoke(currentLocation, targetLocation)
        SET distance = formatDistance.invoke(distanceMeters)

        // ─── Check arrival ──────────────────────────────────
        IF distanceMeters <= arrivalThreshold THEN
            RETURN NavigationState.Arrived(targetLocation = targetLocation)

        // ─── Calculate relative angle ───────────────────────
        SET rawAngle = bearing.degrees - sensorData.azimuth
        SET relativeAngle = normalizeAngle(rawAngle)

        RETURN NavigationState.Navigating(
            bearing         = bearing,
            distance        = distance,
            relativeAngle   = relativeAngle,
            currentLocation = currentLocation
        )
    END FUNCTION

    // ─── Helper: Normalize to [-180, 180] ───────────────────
    // TEST: normalizeAngle(0) → 0
    // TEST: normalizeAngle(180) → 180
    // TEST: normalizeAngle(-180) → -180
    // TEST: normalizeAngle(181) → -179
    // TEST: normalizeAngle(-181) → 179
    // TEST: normalizeAngle(360) → 0
    // TEST: normalizeAngle(540) → 180
    // TEST: normalizeAngle(-540) → -180

    PRIVATE FUNCTION normalizeAngle(degrees: Double) → Float:
        SET result = degrees % 360.0
        IF result > 180.0 THEN
            SET result = result - 360.0
        ELSE IF result < -180.0 THEN
            SET result = result + 360.0
        END IF
        RETURN result.toFloat()
    END FUNCTION
}
```

---

## 6. LowPassFilter

```pseudo
// Module: util/LowPassFilter
// Exponential moving average to smooth sensor noise
// Formula: filtered[i] = filtered[i] + alpha * (raw[i] - filtered[i])

class LowPassFilter(
    PRIVATE alpha: Float = 0.1f   // CONFIGURABLE: lower = smoother, higher = responsive
) {

    PRIVATE lastValues: FloatArray? = null

    // TEST: First call returns the raw input (no previous data to filter)
    // TEST: With alpha=0.1, input=[10,10,10] then input=[20,20,20] → output ≈ [11,11,11]
    // TEST: With alpha=1.0, output always equals raw input (no smoothing)
    // TEST: With alpha=0.0, output always equals first input (frozen)
    // TEST: Filter handles arrays of different lengths gracefully
    // TEST: Multiple sequential calls converge toward constant input
    // TEST: Reset clears filter state, next call returns raw input
    // TEST: Filter with alpha=0.1 and 100 iterations of constant input converges within 1% of input

    FUNCTION apply(rawValues: FloatArray) → FloatArray:
        IF lastValues IS NULL OR lastValues.size != rawValues.size THEN
            // First call — initialize with raw values
            SET lastValues = rawValues.copyOf()
            RETURN rawValues.copyOf()
        END IF

        // Apply exponential moving average element-wise
        FOR i IN 0 UNTIL rawValues.size DO
            lastValues[i] = lastValues[i] + alpha * (rawValues[i] - lastValues[i])
        END FOR

        RETURN lastValues.copyOf()
    END FUNCTION

    // TEST: After reset, lastValues is null
    FUNCTION reset():
        SET lastValues = null
    END FUNCTION
}
```

---

## 7. MathUtils

```pseudo
// Module: util/MathUtils
// Pure mathematical utility functions

object MathUtils {

    // ─── Degree ↔ Radian ────────────────────────────────────
    // TEST: toRadians(0) → 0.0
    // TEST: toRadians(90) → π/2
    // TEST: toRadians(180) → π
    // TEST: toRadians(360) → 2π
    // TEST: toDegrees(0) → 0.0
    // TEST: toDegrees(π/2) → 90.0
    // TEST: toDegrees(π) → 180.0
    // TEST: toDegrees(2π) → 360.0

    FUNCTION toRadians(degrees: Double) → Double:
        RETURN degrees * (PI / 180.0)
    END FUNCTION

    FUNCTION toDegrees(radians: Double) → Double:
        RETURN radians * (180.0 / PI)
    END FUNCTION

    // ─── Angle Normalization ────────────────────────────────
    // TEST: normalize360(0) → 0.0
    // TEST: normalize360(359.9) → 359.9
    // TEST: normalize360(360) → 0.0
    // TEST: normalize360(-1) → 359.0
    // TEST: normalize360(720) → 0.0
    // TEST: normalize360(-360) → 0.0

    FUNCTION normalize360(degrees: Double) → Double:
        SET result = degrees % 360.0
        IF result < 0 THEN
            SET result = result + 360.0
        END IF
        RETURN result
    END FUNCTION

    // TEST: normalizeSignedAngle(0) → 0.0
    // TEST: normalizeSignedAngle(179) → 179.0
    // TEST: normalizeSignedAngle(181) → -179.0
    // TEST: normalizeSignedAngle(-179) → -179.0
    // TEST: normalizeSignedAngle(-181) → 179.0

    FUNCTION normalizeSignedAngle(degrees: Double) → Double:
        SET result = normalize360(degrees)
        IF result > 180.0 THEN
            SET result = result - 360.0
        END IF
        RETURN result
    END FUNCTION

    // ─── Clamp ──────────────────────────────────────────────
    // TEST: clamp(5.0, 0.0, 10.0) → 5.0
    // TEST: clamp(-1.0, 0.0, 10.0) → 0.0
    // TEST: clamp(11.0, 0.0, 10.0) → 10.0
    // TEST: clamp(0.0, 0.0, 0.0) → 0.0

    FUNCTION clamp(value: Double, min: Double, max: Double) → Double:
        RETURN max(min, min(max, value))
    END FUNCTION

    // ─── Screen Position from Relative Angle ────────────────
    // TEST: relativeAngle=0, fov=60 → screenX=0.0 (center)
    // TEST: relativeAngle=30, fov=60 → screenX=1.0 (right edge)
    // TEST: relativeAngle=-30, fov=60 → screenX=-1.0 (left edge)
    // TEST: relativeAngle=45, fov=60 → screenX=1.0 (clamped to right edge)
    // TEST: relativeAngle=-45, fov=60 → screenX=-1.0 (clamped to left edge)
    // TEST: relativeAngle=15, fov=60 → screenX=0.5

    FUNCTION relativeAngleToScreenX(
        relativeAngleDegrees: Float,
        cameraHorizontalFOV:  Float = 60.0f
    ) → Float:
        SET halfFOV = cameraHorizontalFOV / 2.0f
        SET normalized = relativeAngleDegrees / halfFOV
        RETURN clamp(normalized, -1.0f, 1.0f)
    END FUNCTION

    // ─── Check if target is within camera FOV ───────────────
    // TEST: relativeAngle=0, fov=60 → true
    // TEST: relativeAngle=29, fov=60 → true
    // TEST: relativeAngle=31, fov=60 → false
    // TEST: relativeAngle=-31, fov=60 → false

    FUNCTION isInFieldOfView(
        relativeAngleDegrees: Float,
        cameraHorizontalFOV:  Float = 60.0f
    ) → Boolean:
        RETURN abs(relativeAngleDegrees) <= (cameraHorizontalFOV / 2.0f)
    END FUNCTION
}
```

---

## 8. SensorDataSource

```pseudo
// Module: data/sensor/SensorDataSource
// Wraps Android SensorManager, emits raw sensor events as Flow
// This module HAS Android dependencies

class SensorDataSource(
    PRIVATE sensorManager: SensorManager,
    PRIVATE lowPassFilter: LowPassFilter
) {

    // TEST: Emits SensorData when rotation vector event received
    // TEST: Applies low-pass filter to raw orientation values
    // TEST: Handles missing rotation vector sensor gracefully (fallback to accel+mag)
    // TEST: Unregisters listeners on flow cancellation
    // TEST: Converts rotation matrix to azimuth/pitch/roll correctly
    // TEST: Azimuth output is in [0, 360) range
    // TEST: Detects poor sensor accuracy and marks calibration needed

    PRIVATE rotationSensor    = sensorManager.getDefaultSensor(TYPE_ROTATION_VECTOR)
    PRIVATE accelerometer     = sensorManager.getDefaultSensor(TYPE_ACCELEROMETER)
    PRIVATE magnetometer      = sensorManager.getDefaultSensor(TYPE_MAGNETIC_FIELD)

    PRIVATE accelValues:  FloatArray = FloatArray(3)
    PRIVATE magnetValues: FloatArray = FloatArray(3)
    PRIVATE calibrationNeeded: Boolean = false

    FUNCTION observeSensorData() → Flow<SensorData>:
        RETURN callbackFlow {

            SET listener = SensorEventListener {

                onSensorChanged(event):
                    WHEN event.sensor.type IS

                        TYPE_ROTATION_VECTOR →
                            // Primary path: use rotation vector directly
                            SET rotationMatrix = FloatArray(9)
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            SET orientation = FloatArray(3)
                            SensorManager.getOrientation(rotationMatrix, orientation)

                            // orientation[0]=azimuth, [1]=pitch, [2]=roll (radians)
                            SET rawAzimuth = toDegrees(orientation[0])
                            SET rawPitch   = toDegrees(orientation[1])
                            SET rawRoll    = toDegrees(orientation[2])

                            // Normalize azimuth to [0, 360)
                            SET normalizedAzimuth = (rawAzimuth + 360) % 360

                            // Apply low-pass filter
                            SET filtered = lowPassFilter.apply(
                                [normalizedAzimuth, rawPitch, rawRoll]
                            )

                            EMIT SensorData(
                                azimuth   = filtered[0],
                                pitch     = filtered[1],
                                roll      = filtered[2],
                                timestamp = event.timestamp
                            )

                        TYPE_ACCELEROMETER →
                            // Fallback path component
                            SET accelValues = event.values.copyOf()
                            tryEmitFallbackOrientation()

                        TYPE_MAGNETIC_FIELD →
                            // Fallback path component
                            SET magnetValues = event.values.copyOf()
                            tryEmitFallbackOrientation()

                onAccuracyChanged(sensor, accuracy):
                    IF accuracy == SENSOR_STATUS_UNRELIABLE THEN
                        SET calibrationNeeded = true
                    ELSE
                        SET calibrationNeeded = false
                    END IF
            }

            // Register sensors
            IF rotationSensor IS NOT NULL THEN
                sensorManager.registerListener(listener, rotationSensor, SENSOR_DELAY_GAME)
            ELSE
                // Fallback: register accelerometer + magnetometer
                sensorManager.registerListener(listener, accelerometer, SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magnetometer, SENSOR_DELAY_UI)
            END IF

            // Cleanup on flow cancellation
            awaitClose {
                sensorManager.unregisterListener(listener)
                lowPassFilter.reset()
            }
        }
    END FUNCTION

    // ─── Fallback: Manual Sensor Fusion ─────────────────────
    // TEST: With valid accel + magnet data, computes orientation
    // TEST: With zeroed accel data, getRotationMatrix returns false — no emit

    PRIVATE FUNCTION tryEmitFallbackOrientation():
        SET rotationMatrix = FloatArray(9)
        SET inclinationMatrix = FloatArray(9)

        SET success = SensorManager.getRotationMatrix(
            rotationMatrix, inclinationMatrix, accelValues, magnetValues
        )

        IF NOT success THEN RETURN

        SET orientation = FloatArray(3)
        SensorManager.getOrientation(rotationMatrix, orientation)

        SET azimuth = (toDegrees(orientation[0]) + 360) % 360
        SET pitch   = toDegrees(orientation[1])
        SET roll    = toDegrees(orientation[2])

        SET filtered = lowPassFilter.apply([azimuth, pitch, roll])

        EMIT SensorData(
            azimuth   = filtered[0],
            pitch     = filtered[1],
            roll      = filtered[2],
            timestamp = currentTimeMillis()
        )
    END FUNCTION

    FUNCTION isCalibrationNeeded() → Boolean:
        RETURN calibrationNeeded
    END FUNCTION
}
```

---

## 9. LocationDataSource

```pseudo
// Module: data/sensor/LocationDataSource
// Wraps FusedLocationProviderClient, emits GPS location as Flow

class LocationDataSource(
    PRIVATE fusedClient: FusedLocationProviderClient
) {

    // TEST: Emits Location when GPS fix arrives
    // TEST: Converts Android Location to domain Location correctly
    // TEST: Stops location updates on flow cancellation
    // TEST: Handles location availability changes (available → unavailable)
    // TEST: Emits error when permission not granted
    // TEST: Location updates respect configured interval (1 second)

    CONSTANT LOCATION_UPDATE_INTERVAL_MS = 1000L
    CONSTANT LOCATION_FASTEST_INTERVAL_MS = 500L

    FUNCTION observeLocation() → Flow<Location>:
        RETURN callbackFlow {

            SET locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                LOCATION_UPDATE_INTERVAL_MS
            )
            .setMinUpdateIntervalMillis(LOCATION_FASTEST_INTERVAL_MS)
            .build()

            SET locationCallback = LocationCallback {
                onLocationResult(result):
                    SET androidLocation = result.lastLocation
                    IF androidLocation IS NOT NULL THEN
                        EMIT Location(
                            latitude  = androidLocation.latitude,
                            longitude = androidLocation.longitude,
                            altitude  = androidLocation.altitude,
                            accuracy  = androidLocation.accuracy,
                            timestamp = androidLocation.time
                        )
                    END IF

                onLocationAvailability(availability):
                    IF NOT availability.isLocationAvailable THEN
                        // Signal GPS unavailable to upstream
                        LOG "GPS unavailable"
                    END IF
            }

            TRY
                fusedClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    Looper.getMainLooper()
                )
            CATCH SecurityException →
                CLOSE channel with NavigationError.PermissionDenied("LOCATION")

            awaitClose {
                fusedClient.removeLocationUpdates(locationCallback)
            }
        }
    END FUNCTION
}
```

---

## 10. SensorRepositoryImpl

```pseudo
// Module: data/repository/SensorRepositoryImpl
// Implements domain SensorRepository interface

class SensorRepositoryImpl(
    PRIVATE sensorDataSource: SensorDataSource
) : SensorRepository {

    // TEST: sensorDataFlow emits values from SensorDataSource
    // TEST: Applies magnetic declination compensation when available
    // TEST: Flow completes gracefully on error

    PRIVATE magneticDeclination: Float = 0.0f

    OVERRIDE FUNCTION observeSensorData() → Flow<SensorData>:
        RETURN sensorDataSource.observeSensorData()
            .map { sensorData →
                // Apply magnetic declination if known
                IF magneticDeclination != 0.0f THEN
                    SET correctedAzimuth = (sensorData.azimuth + magneticDeclination + 360) % 360
                    RETURN sensorData.copy(azimuth = correctedAzimuth)
                END IF
                RETURN sensorData
            }
            .catch { error →
                LOG "Sensor error: ${error.message}"
                // Do not re-emit; let upstream handle absence
            }
    END FUNCTION

    // ─── Magnetic Declination ───────────────────────────────
    // TEST: updateDeclination(5.0) sets declination to 5.0
    // TEST: Subsequent sensor data has azimuth shifted by declination
    // TEST: Declination of 0 means no change to azimuth

    FUNCTION updateMagneticDeclination(location: Location):
        SET geoField = GeomagneticField(
            location.latitude.toFloat(),
            location.longitude.toFloat(),
            location.altitude.toFloat(),
            location.timestamp
        )
        SET magneticDeclination = geoField.declination
    END FUNCTION

    OVERRIDE FUNCTION isCalibrationNeeded() → Boolean:
        RETURN sensorDataSource.isCalibrationNeeded()
    END FUNCTION
}
```

---

## 11. LocationRepositoryImpl

```pseudo
// Module: data/repository/LocationRepositoryImpl
// Implements domain LocationRepository interface

class LocationRepositoryImpl(
    PRIVATE locationDataSource: LocationDataSource
) : LocationRepository {

    // TEST: observeLocation emits transformed domain Location objects
    // TEST: distinctUntilChanged filters duplicate locations (same lat/lon/timestamp)
    // TEST: Flow catches and logs errors without crashing

    OVERRIDE FUNCTION observeLocation() → Flow<Location>:
        RETURN locationDataSource.observeLocation()
            .distinctUntilChanged()
            .catch { error →
                LOG "Location error: ${error.message}"
            }
    END FUNCTION
}
```

---

## 12. NavigationViewModel

```pseudo
// Module: presentation/viewmodel/NavigationViewModel
// Orchestrates all flows and produces NavigationUiState

@HiltViewModel
class NavigationViewModel(
    PRIVATE locationRepository: LocationRepository,
    PRIVATE sensorRepository:   SensorRepository,
    PRIVATE getNavigationState: GetNavigationStateUseCase
) : ViewModel {

    // ─── State ──────────────────────────────────────────────
    PRIVATE _targetLocation = MutableStateFlow<Location?>(null)
    PRIVATE _uiState = MutableStateFlow(NavigationUiState())
    PUBLIC  uiState: StateFlow<NavigationUiState> = _uiState.asStateFlow()

    // TEST: Initial uiState is default (idle, no arrow, no distance)
    // TEST: Setting target triggers navigation state calculation
    // TEST: Location updates cause uiState to recalculate
    // TEST: Sensor updates cause arrow rotation to update
    // TEST: Arrival triggers stateLabel = "Arrived" and arrowVisible = false
    // TEST: GPS error sets errorMessage and isNavigating = false
    // TEST: Sensor calibration sets showCalibrationWarning = true
    // TEST: Clearing target resets to Idle state
    // TEST: Configuration change preserves target location
    // TEST: UI state updates are throttled to ~30 FPS

    CONSTANT CAMERA_HORIZONTAL_FOV = 60.0f
    CONSTANT UI_UPDATE_THROTTLE_MS = 33L

    FUNCTION init():
        // Combine location, sensor, and target into navigation state
        viewModelScope.launch {
            combine(
                locationRepository.observeLocation(),
                sensorRepository.observeSensorData(),
                _targetLocation
            ) { location, sensorData, target →
                Triple(location, sensorData, target)
            }
            .throttle(UI_UPDATE_THROTTLE_MS)     // Limit UI updates
            .map { (location, sensorData, target) →
                getNavigationState.invoke(
                    currentLocation = location,
                    targetLocation  = target,
                    sensorData      = sensorData
                )
            }
            .map { navState → mapToUiState(navState) }
            .collect { uiState →
                _uiState.value = uiState
            }
        }

        // Update magnetic declination when location changes
        viewModelScope.launch {
            locationRepository.observeLocation()
                .distinctUntilChanged()
                .collect { location →
                    sensorRepository.updateMagneticDeclination(location)
                }
        }
    END FUNCTION

    // ─── Map NavigationState → NavigationUiState ────────────
    // TEST: Idle → arrowVisible=false, stateLabel="Idle"
    // TEST: Navigating → arrowVisible=true, correct rotation, distance text
    // TEST: Arrived → arrowVisible=false, stateLabel="Arrived!"
    // TEST: Error(GpsUnavailable) → errorMessage="GPS signal lost"
    // TEST: Error(SensorCalibration) → showCalibrationWarning=true
    // TEST: relativeAngle maps to correct screenX via FOV

    PRIVATE FUNCTION mapToUiState(state: NavigationState) → NavigationUiState:
        RETURN WHEN state IS

            Idle →
                NavigationUiState(
                    stateLabel = "Set a destination to start",
                    isNavigating = false
                )

            Navigating →
                SET screenX = MathUtils.relativeAngleToScreenX(
                    state.relativeAngle,
                    CAMERA_HORIZONTAL_FOV
                )
                SET inFOV = MathUtils.isInFieldOfView(
                    state.relativeAngle,
                    CAMERA_HORIZONTAL_FOV
                )

                NavigationUiState(
                    arrowRotationDegrees   = state.relativeAngle,
                    arrowScreenX           = screenX,
                    arrowScreenY           = 0.0f,
                    arrowVisible           = true,
                    distanceText           = state.distance.formattedString,
                    accuracyText           = "±${state.currentLocation.accuracy.toInt()}m",
                    stateLabel             = "Navigating ${state.bearing.cardinalDirection}",
                    isNavigating           = true,
                    showCalibrationWarning = sensorRepository.isCalibrationNeeded(),
                    errorMessage           = null
                )

            Arrived →
                NavigationUiState(
                    arrowVisible = false,
                    stateLabel   = "Arrived!",
                    isNavigating = false
                )

            Error →
                SET (message, showCalibration) = WHEN state.errorType IS
                    GpsUnavailable          → ("GPS signal lost", false)
                    SensorCalibrationNeeded → ("Calibrate compass", true)
                    ARCoreNotSupported      → ("AR not supported on this device", false)
                    PermissionDenied        → ("Permission required: ${state.errorType.permission}", false)
                    Unknown                 → (state.errorType.message, false)

                NavigationUiState(
                    arrowVisible           = false,
                    stateLabel             = "Error",
                    isNavigating           = false,
                    showCalibrationWarning = showCalibration,
                    errorMessage           = message
                )
    END FUNCTION

    // ─── Public Actions ─────────────────────────────────────
    // TEST: setTarget with valid lat/lon updates _targetLocation
    // TEST: setTarget with invalid lat/lon does not update (validation in Location)
    // TEST: clearTarget sets _targetLocation to null

    FUNCTION setTarget(latitude: Double, longitude: Double):
        TRY
            SET target = Location(latitude = latitude, longitude = longitude)
            _targetLocation.value = target
        CATCH IllegalArgumentException →
            _uiState.value = _uiState.value.copy(
                errorMessage = "Invalid coordinates"
            )
    END FUNCTION

    FUNCTION clearTarget():
        _targetLocation.value = null
    END FUNCTION
}
```

---

## 13. AROverlayRenderer

```pseudo
// Module: presentation/renderer/AROverlayRenderer
// OpenGL ES 2.0 renderer for transparent GLSurfaceView overlay

class AROverlayRenderer : GLSurfaceView.Renderer {

    // ─── State (set from ViewModel via UI thread) ───────────
    VOLATILE arrowRotationDegrees: Float = 0f
    VOLATILE arrowScreenX:         Float = 0f
    VOLATILE arrowScreenY:         Float = 0f
    VOLATILE arrowVisible:         Boolean = false
    VOLATILE distanceText:         String = ""

    PRIVATE arrowMesh:    ArrowMesh?    = null
    PRIVATE shaderProgram: ShaderProgram? = null
    PRIVATE textRenderer:  TextRenderer?  = null
    PRIVATE projectionMatrix = FloatArray(16)
    PRIVATE viewMatrix       = FloatArray(16)
    PRIVATE modelMatrix      = FloatArray(16)
    PRIVATE mvpMatrix        = FloatArray(16)

    // TEST: onSurfaceCreated initializes shaders without error
    // TEST: onSurfaceChanged sets correct viewport and projection
    // TEST: onDrawFrame with arrowVisible=false draws nothing
    // TEST: onDrawFrame with arrowVisible=true draws arrow at correct rotation
    // TEST: Arrow position updates when arrowScreenX changes
    // TEST: Distance label renders readable text

    // ─── Lifecycle ──────────────────────────────────────────

    FUNCTION onSurfaceCreated(gl, config):
        // Transparent background (camera shows through)
        glClearColor(0.0f, 0.0f, 0.0f, 0.0f)
        glEnable(GL_DEPTH_TEST)
        glEnable(GL_BLEND)
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA)

        // Initialize shader program
        SET shaderProgram = ShaderProgram(
            vertexShaderSource   = ARROW_VERTEX_SHADER,
            fragmentShaderSource = ARROW_FRAGMENT_SHADER
        )

        // Initialize 3D arrow mesh
        SET arrowMesh = ArrowMesh()

        // Initialize text renderer for distance label
        SET textRenderer = TextRenderer()
    END FUNCTION

    FUNCTION onSurfaceChanged(gl, width, height):
        glViewport(0, 0, width, height)

        SET aspectRatio = width.toFloat() / height.toFloat()

        // Perspective projection: 45° FOV
        Matrix.perspectiveM(projectionMatrix, 0, 45.0f, aspectRatio, 0.1f, 100.0f)

        // Camera looking at origin from Z=5
        Matrix.setLookAtM(viewMatrix, 0,
            0f, 0f, 5f,   // eye
            0f, 0f, 0f,   // center
            0f, 1f, 0f    // up
        )

        textRenderer.setScreenSize(width, height)
    END FUNCTION

    FUNCTION onDrawFrame(gl):
        glClear(GL_COLOR_BUFFER_BIT OR GL_DEPTH_BUFFER_BIT)

        IF NOT arrowVisible THEN RETURN

        // ─── Draw 3D Arrow ──────────────────────────────────
        // Reset model matrix
        Matrix.setIdentityM(modelMatrix, 0)

        // Translate arrow based on screen position
        Matrix.translateM(modelMatrix, 0,
            arrowScreenX * 2.0f,   // scale to GL coordinates
            arrowScreenY * 2.0f,
            0.0f
        )

        // Rotate arrow to point at target
        Matrix.rotateM(modelMatrix, 0,
            -arrowRotationDegrees,   // negate: GL rotation is CCW
            0.0f, 0.0f, 1.0f        // rotate around Z axis
        )

        // Scale arrow
        CONSTANT ARROW_SCALE = 0.3f
        Matrix.scaleM(modelMatrix, 0, ARROW_SCALE, ARROW_SCALE, ARROW_SCALE)

        // Compute MVP = Projection × View × Model
        SET tempMatrix = FloatArray(16)
        Matrix.multiplyMM(tempMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, tempMatrix, 0)

        // Draw arrow
        shaderProgram.use()
        shaderProgram.setUniformMatrix("uMVPMatrix", mvpMatrix)
        shaderProgram.setUniform4f("uColor", 0.0f, 0.8f, 1.0f, 1.0f)  // Cyan
        arrowMesh.draw()

        // ─── Draw Distance Label ────────────────────────────
        IF distanceText.isNotEmpty() THEN
            textRenderer.drawText(
                text     = distanceText,
                screenX  = arrowScreenX,
                screenY  = arrowScreenY - 0.15f,  // below arrow
                textSize = 18f,
                color    = Color.WHITE,
                bgAlpha  = 0.7f
            )
        END IF
    END FUNCTION

    // ─── Update State (called from UI thread) ───────────────
    // TEST: updateState correctly sets all volatile fields

    FUNCTION updateState(uiState: NavigationUiState):
        arrowRotationDegrees = uiState.arrowRotationDegrees
        arrowScreenX         = uiState.arrowScreenX
        arrowScreenY         = uiState.arrowScreenY
        arrowVisible         = uiState.arrowVisible
        distanceText         = uiState.distanceText
    END FUNCTION
}

// ─── Arrow Mesh Definition ──────────────────────────────────
// TEST: ArrowMesh generates valid vertex and index buffers
// TEST: Vertex count matches expected triangle count

class ArrowMesh {
    // 3D arrow pointing up (+Y direction)
    // 7 vertices forming an arrow shape
    PRIVATE vertices = floatArrayOf(
        // Arrow tip
         0.0f,  1.5f,  0.0f,     // 0: tip
        // Arrow head (wide part)
        -0.5f,  0.5f,  0.0f,     // 1: left wing
         0.5f,  0.5f,  0.0f,     // 2: right wing
        // Arrow shaft
        -0.15f, 0.5f,  0.0f,     // 3: shaft top-left
         0.15f, 0.5f,  0.0f,     // 4: shaft top-right
        -0.15f,-1.0f,  0.0f,     // 5: shaft bottom-left
         0.15f,-1.0f,  0.0f      // 6: shaft bottom-right
    )

    PRIVATE indices = shortArrayOf(
        0, 1, 2,      // arrow head triangle
        3, 5, 4,      // shaft quad triangle 1
        4, 5, 6       // shaft quad triangle 2
    )

    FUNCTION draw():
        // Bind vertex buffer, set vertex attrib pointers, draw elements
        glVertexAttribPointer(...)
        glDrawElements(GL_TRIANGLES, indices.size, GL_UNSIGNED_SHORT, indexBuffer)
    END FUNCTION
}
```

---

## 14. PermissionHelper

```pseudo
// Module: util/PermissionHelper
// Utility for runtime permission requests

object PermissionHelper {

    CONSTANT REQUIRED_PERMISSIONS = [
        "android.permission.CAMERA",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_COARSE_LOCATION"
    ]

    // TEST: hasCameraPermission returns true when CAMERA granted
    // TEST: hasCameraPermission returns false when CAMERA denied
    // TEST: hasLocationPermission returns true when FINE_LOCATION granted
    // TEST: hasLocationPermission returns false when FINE_LOCATION denied
    // TEST: allPermissionsGranted returns true only when ALL permissions granted
    // TEST: shouldShowRationale returns correct value per permission

    FUNCTION hasCameraPermission(context: Context) → Boolean:
        RETURN checkSelfPermission(context, CAMERA) == GRANTED
    END FUNCTION

    FUNCTION hasLocationPermission(context: Context) → Boolean:
        RETURN checkSelfPermission(context, ACCESS_FINE_LOCATION) == GRANTED
    END FUNCTION

    FUNCTION allPermissionsGranted(context: Context) → Boolean:
        RETURN REQUIRED_PERMISSIONS.all { permission →
            checkSelfPermission(context, permission) == GRANTED
        }
    END FUNCTION

    FUNCTION shouldShowRationale(activity: Activity, permission: String) → Boolean:
        RETURN activity.shouldShowRequestPermissionRationale(permission)
    END FUNCTION

    // ─── Permission Request Flow ────────────────────────────
    // TEST: requestPermissions launches system permission dialog
    // TEST: handlePermissionResult correctly maps grant results

    FUNCTION requestPermissions(launcher: ActivityResultLauncher):
        launcher.launch(REQUIRED_PERMISSIONS)
    END FUNCTION

    FUNCTION handlePermissionResult(
        permissions: Map<String, Boolean>,
        onAllGranted: () → Unit,
        onCameraDenied: () → Unit,
        onLocationDenied: () → Unit
    ):
        IF permissions.all { it.value } THEN
            onAllGranted()
        ELSE
            IF permissions[CAMERA] == false THEN
                onCameraDenied()
            END IF
            IF permissions[ACCESS_FINE_LOCATION] == false THEN
                onLocationDenied()
            END IF
        END IF
    END FUNCTION
}
```

---

## Appendix A: TDD Test Summary Matrix

| Module | Unit Tests | Integration Tests | Total TDD Anchors |
|--------|-----------|-------------------|-------------------|
| Domain Models | 25 | 0 | 25 |
| CalculateBearingUseCase | 11 | 0 | 11 |
| CalculateDistanceUseCase | 11 | 0 | 11 |
| FormatDistanceUseCase | 10 | 0 | 10 |
| GetNavigationStateUseCase | 18 | 0 | 18 |
| LowPassFilter | 8 | 0 | 8 |
| MathUtils | 22 | 0 | 22 |
| SensorDataSource | 7 | 3 | 10 |
| LocationDataSource | 6 | 2 | 8 |
| SensorRepositoryImpl | 5 | 2 | 7 |
| LocationRepositoryImpl | 3 | 1 | 4 |
| NavigationViewModel | 14 | 3 | 17 |
| AROverlayRenderer | 6 | 2 | 8 |
| PermissionHelper | 8 | 2 | 10 |
| **TOTAL** | **154** | **15** | **169** |

---

## Appendix B: Test Priority Groups

### P0 — Must pass before any build (core algorithms)
- `CalculateBearingUseCase` — all 11 tests
- `CalculateDistanceUseCase` — all 11 tests
- `MathUtils` — all 22 tests
- `LowPassFilter` — all 8 tests
- Domain model validation — all 25 tests

### P1 — Must pass before feature integration
- `GetNavigationStateUseCase` — all 18 tests
- `FormatDistanceUseCase` — all 10 tests
- `NavigationViewModel` — all 17 tests

### P2 — Must pass before release
- `SensorDataSource` — all 10 tests
- `LocationDataSource` — all 8 tests
- Repository implementations — all 11 tests
- `AROverlayRenderer` — all 8 tests
- `PermissionHelper` — all 10 tests

---

## Appendix C: Dependency Graph for Testing

```
Unit Tests (no Android, no mocks needed):
  MathUtils
  LowPassFilter
  Location, Bearing, Distance, SensorData (models)
  CalculateBearingUseCase
  CalculateDistanceUseCase
  FormatDistanceUseCase

Unit Tests (with mocks):
  GetNavigationStateUseCase       ← mock: CalculateBearing, CalculateDistance, FormatDistance
  NavigationViewModel             ← mock: LocationRepository, SensorRepository, GetNavigationState

Integration Tests (Android test):
  SensorDataSource                ← real: SensorManager (or Robolectric shadow)
  LocationDataSource              ← real: FusedLocationClient (or mock)
  SensorRepositoryImpl            ← real: SensorDataSource
  LocationRepositoryImpl          ← real: LocationDataSource

UI Tests (Espresso / Compose):
  ARFragment                      ← real: ViewModel (injected)
  MainActivity                    ← permission flow testing
  TargetInputDialog               ← input validation testing
```
