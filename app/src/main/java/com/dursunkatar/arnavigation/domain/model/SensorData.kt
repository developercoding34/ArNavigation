package com.dursunkatar.arnavigation.domain.model

data class SensorData(
    val azimuth: Float,      // 0-360 degrees, magnetic north
    val pitch: Float,        // -180 to 180 degrees
    val roll: Float,         // -90 to 90 degrees
    val accuracy: Int,       // SensorManager.SENSOR_STATUS_*
    val timestamp: Long = System.currentTimeMillis()
)
