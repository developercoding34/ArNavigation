package com.dursunkatar.arnavigation.data.filter

/**
 * Low-pass filter for sensor noise reduction.
 * alpha = 0.1 → heavy smoothing (slow response, less noise)
 * alpha = 0.9 → light smoothing (fast response, more noise)
 */
class LowPassFilter(private val alpha: Float = 0.1f) {
    private var previous: FloatArray? = null

    fun filter(input: FloatArray): FloatArray {
        val prev = previous
        if (prev == null || prev.size != input.size) {
            previous = input.copyOf()
            return input.copyOf()
        }
        val output = FloatArray(input.size) { i ->
            prev[i] + alpha * (input[i] - prev[i])
        }
        previous = output.copyOf()
        return output
    }

    fun filter(input: Float): Float {
        val result = filter(floatArrayOf(input))
        return result[0]
    }

    fun reset() {
        previous = null
    }
}
