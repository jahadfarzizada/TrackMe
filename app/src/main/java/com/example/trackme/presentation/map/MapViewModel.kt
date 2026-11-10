package com.example.trackme.presentation.map

import androidx.lifecycle.viewModelScope
import com.example.trackme.core.mvi.MviViewModel
import com.example.trackme.domain.location.LocationClient
import com.example.trackme.domain.tracking.RunTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val locationClient: LocationClient,
    private val runTracker: RunTracker
) : MviViewModel<MapState, MapIntent, MapEffect>(MapState()) {

    private var permissionAskedOnce = false
    private var hasCenteredCamera = false
    private var locationJob: Job? = null

    init {
        observeTracking()
    }

    override fun onIntent(intent: MapIntent) {
        when (intent) {
            is MapIntent.PermissionChecked -> {
                onPermissionChanged(intent.granted)
                if (!intent.granted && !permissionAskedOnce) {
                    permissionAskedOnce = true
                    sendEffect(MapEffect.RequestLocationPermission)
                }
            }
            is MapIntent.PermissionResult -> onPermissionChanged(intent.granted)
            MapIntent.RequestPermissionClicked -> sendEffect(MapEffect.RequestLocationPermission)
            MapIntent.StartTracking -> startTracking()
            MapIntent.StopTracking -> stopTracking()
            MapIntent.HistoryClicked -> sendEffect(MapEffect.NavigateToHistory)
        }
    }


    private fun observeTracking() {
        runTracker.state
            .onEach { tracking ->
                setState {
                    copy(
                        isTracking = tracking.isTracking,
                        pathPoints = tracking.pathPoints,
                        distanceMeters = tracking.distanceMeters,
                        elapsedMillis = tracking.elapsedMillis
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun startTracking() {
        if (!currentState.hasLocationPermission) {
            sendEffect(MapEffect.RequestLocationPermission)
            return
        }
        runTracker.start()
    }

    private fun stopTracking() {
        viewModelScope.launch {
            runCatching { runTracker.stop() }
                .onSuccess { savedRun ->
                    if (savedRun != null) {
                        sendEffect(MapEffect.ShowWholeRoute(savedRun.points))
                        sendEffect(MapEffect.ShowMessage("Marşrut yadda saxlanıldı"))
                    }
                }
                .onFailure { sendEffect(MapEffect.ShowError("Marşrut saxlanılmadı")) }
        }
    }


    private fun onPermissionChanged(granted: Boolean) {
        setState { copy(hasLocationPermission = granted) }
        if (granted) {
            startObservingLocation()
        } else {
            if (currentState.isTracking) stopTracking()
            stopObservingLocation()
        }
    }


    private fun startObservingLocation() {
        if (locationJob?.isActive == true) return

        locationJob = locationClient.observeLocation(intervalMillis = 2_000L)
            .onEach { point ->
                setState { copy(currentLocation = point) }
                if (!hasCenteredCamera) {
                    hasCenteredCamera = true
                    sendEffect(MapEffect.MoveCamera(point))
                }
            }
            .catch { e -> sendEffect(MapEffect.ShowError(e.message ?: "Mövqe alınmadı")) }
            .launchIn(viewModelScope)
    }

    private fun stopObservingLocation() {
        locationJob?.cancel()
        locationJob = null
    }
}