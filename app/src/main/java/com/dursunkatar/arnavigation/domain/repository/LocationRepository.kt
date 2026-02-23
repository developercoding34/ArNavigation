package com.dursunkatar.arnavigation.domain.repository

import com.dursunkatar.arnavigation.domain.model.Location
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun getLocationUpdates(): Flow<Location>
    fun isLocationEnabled(): Boolean
    suspend fun getLastKnownLocation(): Location?
}
