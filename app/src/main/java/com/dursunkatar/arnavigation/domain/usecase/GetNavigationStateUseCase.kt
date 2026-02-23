package com.dursunkatar.arnavigation.domain.usecase

import com.dursunkatar.arnavigation.domain.model.Location
import com.dursunkatar.arnavigation.domain.model.NavigationState
import com.dursunkatar.arnavigation.domain.model.SensorData
import com.dursunkatar.arnavigation.util.MathUtils
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Computes the current NavigationState from user location, target location, and sensor data.
 * Pure computation — no side effects.
 */
@Singleton
class GetNavigationStateUseCase @Inject constructor(
    private val calculateBearing: CalculateBearingUseCase,
    private val calculateDistance: CalculateDistanceUseCase
) {

    /**
     * @param userLocation Current GPS location of the user
     * @param targetLocation Destination GPS location
     * @param sensorData Latest orientation sensor reading
     * @return NavigationState.Arrived if within arrival threshold, NavigationState.Navigating otherwise
     */
    operator fun invoke(
        userLocation: Location,
        targetLocation: Location,
        sensorData: SensorData
    ): NavigationState {
        val bearing = calculateBearing(userLocation, targetLocation)
        val distance = calculateDistance(userLocation, targetLocation)

        if (distance.isArrived) {
            return NavigationState.Arrived(targetLocation)
        }

        val rawRelative = (bearing.degrees - sensorData.azimuth).toFloat()
        val relativeAngle = MathUtils.normalizeAngle(rawRelative)

        return NavigationState.Navigating(
            userLocation = userLocation,
            targetLocation = targetLocation,
            bearing = bearing,
            distance = distance,
            sensorData = sensorData,
            relativeAngle = relativeAngle
        )
    }
}
