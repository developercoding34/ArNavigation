package com.dursunkatar.arnavigation.domain.usecase

import com.dursunkatar.arnavigation.domain.model.Bearing
import com.dursunkatar.arnavigation.domain.model.Location
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Calculates the forward azimuth (bearing) between two geographic coordinates.
 * Uses the spherical law of cosines formula.
 */
@Singleton
class CalculateBearingUseCase @Inject constructor() {

    /**
     * @param userLocation The observer's current location
     * @param targetLocation The destination location
     * @return Bearing in degrees (0-360, clockwise from north)
     */
    operator fun invoke(userLocation: Location, targetLocation: Location): Bearing {
        if (userLocation.latitude == targetLocation.latitude &&
            userLocation.longitude == targetLocation.longitude
        ) {
            return Bearing(0.0)
        }

        val lat1 = Math.toRadians(userLocation.latitude)
        val lat2 = Math.toRadians(targetLocation.latitude)
        val deltaLon = Math.toRadians(targetLocation.longitude - userLocation.longitude)

        val x = Math.sin(deltaLon) * Math.cos(lat2)
        val y = Math.cos(lat1) * Math.sin(lat2) -
                Math.sin(lat1) * Math.cos(lat2) * Math.cos(deltaLon)

        val bearingRadians = Math.atan2(x, y)
        val bearingDegrees = Math.toDegrees(bearingRadians)

        // Normalize to 0-360
        return Bearing((bearingDegrees + 360) % 360)
    }
}
