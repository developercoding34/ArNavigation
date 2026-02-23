package com.dursunkatar.arnavigation.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dursunkatar.arnavigation.domain.model.Location
import com.dursunkatar.arnavigation.domain.model.NavigationState
import com.dursunkatar.arnavigation.domain.model.NavigationUiState
import com.dursunkatar.arnavigation.domain.repository.LocationRepository
import com.dursunkatar.arnavigation.domain.repository.SensorRepository
import com.dursunkatar.arnavigation.domain.usecase.FormatDistanceUseCase
import com.dursunkatar.arnavigation.domain.usecase.GetNavigationStateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NavigationViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val sensorRepository: SensorRepository,
    private val getNavigationStateUseCase: GetNavigationStateUseCase,
    private val formatDistanceUseCase: FormatDistanceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NavigationUiState())
    val uiState: StateFlow<NavigationUiState> = _uiState.asStateFlow()

    private val _targetLocation = MutableStateFlow<Location?>(null)

    init {
        checkLocationEnabled()
        startNavigationUpdates()
    }

    private fun checkLocationEnabled() {
        _uiState.update { it.copy(isGpsEnabled = locationRepository.isLocationEnabled()) }
    }

    fun setTargetLocation(latitude: Double, longitude: Double) {
        val target = Location(latitude = latitude, longitude = longitude)
        if (!target.isValid()) {
            _uiState.update { it.copy(errorMessage = "Invalid coordinates: lat=$latitude, lon=$longitude") }
            return
        }
        _targetLocation.value = target
        _uiState.update { it.copy(targetLocation = target, errorMessage = null) }
    }

    fun setPermissionsGranted(granted: Boolean) {
        _uiState.update { it.copy(isPermissionGranted = granted) }
        if (granted) checkLocationEnabled()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun startNavigationUpdates() {
        viewModelScope.launch {
            combine(
                locationRepository.getLocationUpdates(),
                sensorRepository.getSensorUpdates(),
                _targetLocation
            ) { userLocation, sensorData, targetLocation ->
                Triple(userLocation, sensorData, targetLocation)
            }
            .catch { e ->
                _uiState.update {
                    it.copy(
                        navigationState = NavigationState.Error(
                            message = e.message ?: "Navigation error",
                            cause = e
                        ),
                        errorMessage = e.message
                    )
                }
            }
            .collect { (userLocation, sensorData, targetLocation) ->
                if (targetLocation == null) {
                    _uiState.update { it.copy(navigationState = NavigationState.Idle) }
                    return@collect
                }
                val navState = getNavigationStateUseCase(userLocation, targetLocation, sensorData)
                _uiState.update { it.copy(navigationState = navState, isGpsEnabled = true) }
            }
        }

        viewModelScope.launch {
            sensorRepository.getCalibrationStatus()
                .collect { calibration ->
                    _uiState.update { it.copy(sensorCalibrationLevel = calibration) }
                }
        }
    }

    fun getFormattedDistance(): String {
        val state = _uiState.value.navigationState
        return if (state is NavigationState.Navigating) {
            formatDistanceUseCase(state.distance)
        } else ""
    }
}
