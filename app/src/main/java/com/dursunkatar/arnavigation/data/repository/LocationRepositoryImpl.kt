package com.dursunkatar.arnavigation.data.repository

import com.dursunkatar.arnavigation.data.sensor.LocationDataSource
import com.dursunkatar.arnavigation.domain.model.Location
import com.dursunkatar.arnavigation.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepositoryImpl @Inject constructor(
    private val locationDataSource: LocationDataSource
) : LocationRepository {

    override fun getLocationUpdates(): Flow<Location> =
        locationDataSource.getLocationUpdates()

    override fun isLocationEnabled(): Boolean =
        locationDataSource.isLocationEnabled()

    override suspend fun getLastKnownLocation(): Location? =
        locationDataSource.getLastKnownLocation()
}
