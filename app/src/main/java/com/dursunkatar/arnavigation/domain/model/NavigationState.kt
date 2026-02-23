package com.dursunkatar.arnavigation.domain.model

sealed class NavigationState {
    object Idle : NavigationState()

    data class Navigating(
        val userLocation: Location,
        val targetLocation: Location,
        val bearing: Bearing,
        val distance: Distance,
        val sensorData: SensorData,
        val relativeAngle: Float  // bearing - azimuth, normalized -180..180
    ) : NavigationState()

    data class Arrived(val targetLocation: Location) : NavigationState()

    data class Error(val message: String, val cause: Throwable? = null) : NavigationState()
}
