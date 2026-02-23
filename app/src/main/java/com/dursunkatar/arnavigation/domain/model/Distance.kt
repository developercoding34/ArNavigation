package com.dursunkatar.arnavigation.domain.model

data class Distance(
    val meters: Double
) {
    init { require(meters >= 0) { "Distance cannot be negative" } }

    val kilometers: Double get() = meters / 1000.0
    val isArrived: Boolean get() = meters < ARRIVAL_THRESHOLD_METERS

    companion object {
        const val ARRIVAL_THRESHOLD_METERS = 10.0
    }
}
