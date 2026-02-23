package com.dursunkatar.arnavigation.domain.model

data class Bearing(
    val degrees: Double  // 0-360, clockwise from north
) {
    init { require(degrees in 0.0..360.0) { "Bearing must be 0-360, got $degrees" } }

    companion object {
        fun fromRadians(radians: Double): Bearing {
            val degrees = Math.toDegrees(radians)
            return Bearing((degrees + 360) % 360)
        }
    }
}
