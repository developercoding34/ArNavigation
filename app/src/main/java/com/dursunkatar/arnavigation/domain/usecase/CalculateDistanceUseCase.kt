package com.dursunkatar.arnavigation.domain.usecase

import com.dursunkatar.arnavigation.domain.model.Distance
import com.dursunkatar.arnavigation.domain.model.Location
import com.dursunkatar.arnavigation.util.MathUtils
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Calculates the great-circle distance between two geographic coordinates
 * using the Haversine formula.
 */
@Singleton
class CalculateDistanceUseCase @Inject constructor() {

    /**
     * @param userLocation The observer's current location
     * @param targetLocation The destination location
     * @return Distance in meters
     */
    operator fun invoke(userLocation: Location, targetLocation: Location): Distance {
        if (userLocation.latitude == targetLocation.latitude &&
            userLocation.longitude == targetLocation.longitude
        ) {
            return Distance(0.0)
        }

        val lat1 = Math.toRadians(userLocation.latitude)
        val lat2 = Math.toRadians(targetLocation.latitude)
        val deltaLat = Math.toRadians(targetLocation.latitude - userLocation.latitude)
        val deltaLon = Math.toRadians(targetLocation.longitude - userLocation.longitude)

        val sinHalfDeltaLat = Math.sin(deltaLat / 2)
        val sinHalfDeltaLon = Math.sin(deltaLon / 2)

        val a = sinHalfDeltaLat * sinHalfDeltaLat +
                Math.cos(lat1) * Math.cos(lat2) *
                sinHalfDeltaLon * sinHalfDeltaLon

        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

        return Distance(MathUtils.EARTH_RADIUS_METERS * c)
    }
}
