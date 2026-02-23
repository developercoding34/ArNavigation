package com.dursunkatar.arnavigation.domain.model

data class NavigationUiState(
    val isLoading: Boolean = false,
    val navigationState: NavigationState = NavigationState.Idle,
    val targetLocation: Location? = null,
    val errorMessage: String? = null,
    val isPermissionGranted: Boolean = false,
    val isGpsEnabled: Boolean = false,
    val sensorCalibrationLevel: Int = 0  // 0-3 accuracy
)
