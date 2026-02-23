package com.dursunkatar.arnavigation.data.repository

import com.dursunkatar.arnavigation.data.sensor.SensorDataSource
import com.dursunkatar.arnavigation.domain.model.SensorData
import com.dursunkatar.arnavigation.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorRepositoryImpl @Inject constructor(
    private val sensorDataSource: SensorDataSource
) : SensorRepository {

    override fun getSensorUpdates(): Flow<SensorData> =
        sensorDataSource.getSensorUpdates()

    override fun getCalibrationStatus(): Flow<Int> =
        sensorDataSource.getCalibrationStatus()

    override fun isAvailable(): Boolean =
        sensorDataSource.isAvailable()
}
