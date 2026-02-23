package com.dursunkatar.arnavigation.domain.model

data class Location(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double = 0.0,
    val accuracy: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun isValid(): Boolean = latitude in -90.0..90.0 && longitude in -180.0..180.0
}
