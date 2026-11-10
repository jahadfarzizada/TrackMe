package com.example.trackme.presentation.map

import com.example.trackme.domain.model.LocationPoint

data class MapState(
    val hasLocationPermission: Boolean = false,
    val currentLocation: LocationPoint? = null,
    val isTracking: Boolean = false,
    val pathPoints: List<LocationPoint> = emptyList(),
    val distanceMeters: Double = 0.0,
    val elapsedMillis: Long = 0L
) {
    val averageSpeedKmh: Double
        get() = if (elapsedMillis > 0) {
            (distanceMeters / 1000.0) / (elapsedMillis / 3_600_000.0)
        } else 0.0

    val hasFinishedRoute: Boolean
        get() = !isTracking && pathPoints.size >= 2
}

sealed interface MapIntent {
    data class PermissionChecked(val granted: Boolean) : MapIntent
    data class PermissionResult(val granted: Boolean) : MapIntent
    data object RequestPermissionClicked : MapIntent
    data object StartTracking : MapIntent
    data object StopTracking : MapIntent
    data object HistoryClicked : MapIntent
}

sealed interface MapEffect {
    data object RequestLocationPermission : MapEffect
    data class MoveCamera(val point: LocationPoint) : MapEffect
    data class ShowWholeRoute(val points: List<LocationPoint>) : MapEffect
    data class ShowError(val message: String) : MapEffect
    data class ShowMessage(val message: String) : MapEffect
    data object NavigateToHistory : MapEffect
}