package com.dursunkatar.arnavigation.data.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.dursunkatar.arnavigation.data.filter.LowPassFilter
import com.dursunkatar.arnavigation.domain.model.SensorData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lowPassFilter = LowPassFilter(alpha = 0.1f)

    fun getSensorUpdates(): Flow<SensorData> = callbackFlow {
        val rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        var currentAccuracy = SensorManager.SENSOR_STATUS_UNRELIABLE

        val listener = object : SensorEventListener {
            private val rotationMatrix = FloatArray(9)
            private val orientationAngles = FloatArray(3)

            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    // Get rotation matrix from rotation vector
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    // Get orientation (azimuth, pitch, roll) in radians
                    SensorManager.getOrientation(rotationMatrix, orientationAngles)

                    // Convert to degrees and apply low-pass filter
                    val rawAngles = floatArrayOf(
                        Math.toDegrees(orientationAngles[0].toDouble()).toFloat(), // azimuth
                        Math.toDegrees(orientationAngles[1].toDouble()).toFloat(), // pitch
                        Math.toDegrees(orientationAngles[2].toDouble()).toFloat()  // roll
                    )
                    val filtered = lowPassFilter.filter(rawAngles)

                    // Normalize azimuth to 0-360
                    val azimuth = ((filtered[0] + 360) % 360)

                    val sensorData = SensorData(
                        azimuth = azimuth,
                        pitch = filtered[1],
                        roll = filtered[2],
                        accuracy = currentAccuracy,
                        timestamp = event.timestamp
                    )
                    trySend(sensorData)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
                currentAccuracy = accuracy
            }
        }

        if (rotationVectorSensor != null) {
            sensorManager.registerListener(
                listener,
                rotationVectorSensor,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }.distinctUntilChanged()

    fun getCalibrationStatus(): Flow<Int> = callbackFlow {
        val magneticFieldSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {}
            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
                trySend(accuracy)
            }
        }

        if (magneticFieldSensor != null) {
            sensorManager.registerListener(
                listener,
                magneticFieldSensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        awaitClose { sensorManager.unregisterListener(listener) }
    }

    fun isAvailable(): Boolean =
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null
}
