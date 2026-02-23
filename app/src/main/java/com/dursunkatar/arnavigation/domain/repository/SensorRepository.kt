package com.dursunkatar.arnavigation.domain.repository

import com.dursunkatar.arnavigation.domain.model.SensorData
import kotlinx.coroutines.flow.Flow

interface SensorRepository {
    fun getSensorUpdates(): Flow<SensorData>
    fun getCalibrationStatus(): Flow<Int>  // 0-3
    fun isAvailable(): Boolean
}
