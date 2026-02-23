package com.dursunkatar.arnavigation.data.remote

data class NominatimResult(
    val place_id: Long = 0,
    val display_name: String = "",
    val lat: String = "",
    val lon: String = "",
    val type: String = "",
    val importance: Double = 0.0
)
