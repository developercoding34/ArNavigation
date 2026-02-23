package com.dursunkatar.arnavigation.util

object MathUtils {
    const val EARTH_RADIUS_METERS = 6_371_000.0

    /**
     * Normalizes an angle in degrees to the range -180..180.
     */
    fun normalizeAngle(degrees: Double): Double {
        var result = degrees % 360.0
        if (result > 180.0) result -= 360.0
        if (result < -180.0) result += 360.0
        return result
    }

    fun normalizeAngle(degrees: Float): Float = normalizeAngle(degrees.toDouble()).toFloat()

    fun degreesToRadians(degrees: Double): Double = Math.toRadians(degrees)

    fun radiansToDegrees(radians: Double): Double = Math.toDegrees(radians)

    /**
     * Low-pass filter to reduce sensor noise.
     * @param alpha 0.1 for heavy smoothing, 0.9 for light smoothing
     */
    fun lowPassFilter(current: Float, previous: Float, alpha: Float = 0.1f): Float {
        return previous + alpha * (current - previous)
    }

    fun lowPassFilter(current: FloatArray, previous: FloatArray, alpha: Float = 0.1f): FloatArray {
        return FloatArray(current.size) { i -> lowPassFilter(current[i], previous[i], alpha) }
    }
}
