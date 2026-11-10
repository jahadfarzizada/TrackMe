package com.example.trackme.data.tracking

import android.content.Context
import android.util.Log
import com.example.trackme.di.ApplicationScope
import com.example.trackme.domain.location.LocationClient
import com.example.trackme.domain.model.LocationPoint
import com.example.trackme.domain.model.Run
import com.example.trackme.domain.repository.RunRepository
import com.example.trackme.domain.tracking.RunTracker
import com.example.trackme.domain.tracking.TrackingState
import com.example.trackme.domain.util.DistanceCalculator
import com.example.trackme.service.TrackingService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.TimeSource

@Singleton
class DefaultRunTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationClient: LocationClient,
    private val runRepository: RunRepository,
    @ApplicationScope private val appScope: CoroutineScope
) : RunTracker {

    private val _state = MutableStateFlow(TrackingState())
    override val state: StateFlow<TrackingState> = _state.asStateFlow()

    private val stopMutex = Mutex()
    private var locationJob: Job? = null
    private var timerJob: Job? = null
    private var startedAt = 0L

    override fun start() {
        if (_state.value.isTracking) return

        startedAt = System.currentTimeMillis()
        _state.value = TrackingState(isTracking = true)

        startLocationUpdates()
        startTimer()
        TrackingService.start(context)
    }

    override suspend fun stop(): Run? =
        appScope.async { stopAndSave() }.await()

    private suspend fun stopAndSave(): Run? = stopMutex.withLock {
        if (!_state.value.isTracking) return@withLock null

        locationJob?.cancel()
        locationJob = null
        timerJob?.cancel()
        timerJob = null

        val finalState = _state.value
        _state.update { it.copy(isTracking = false) }
        TrackingService.stop(context)

        if (finalState.pathPoints.size < 2) return@withLock null

        val run = Run(
            startedAt = startedAt,
            durationMillis = finalState.elapsedMillis,
            distanceMeters = finalState.distanceMeters,
            points = finalState.pathPoints
        )
        val id = runRepository.saveRun(run)
        run.copy(id = id)
    }

    private fun startLocationUpdates() {
        locationJob = locationClient.observeLocation(intervalMillis = 2_000L)
            .onEach { point -> addPoint(point) }
            .catch { e -> Log.e(TAG, "Location updates failed", e) }
            .launchIn(appScope)
    }

    private fun addPoint(point: LocationPoint) {
        if (point.accuracy > MAX_ACCURACY_METERS) return

        _state.update { current ->
            val last = current.pathPoints.lastOrNull()
            val delta = last?.let { DistanceCalculator.between(it, point) } ?: 0.0

            if (last != null && delta < MIN_DISTANCE_METERS) {
                current
            } else {
                current.copy(
                    pathPoints = current.pathPoints + point,
                    distanceMeters = current.distanceMeters + delta
                )
            }
        }
    }

    private fun startTimer() {
        val startMark = TimeSource.Monotonic.markNow()
        timerJob = appScope.launch {
            while (isActive) {
                _state.update { it.copy(elapsedMillis = startMark.elapsedNow().inWholeMilliseconds) }
                delay(1_000L)
            }
        }
    }

    private companion object {
        const val TAG = "RunTracker"
        const val MAX_ACCURACY_METERS = 25f
        const val MIN_DISTANCE_METERS = 3.0
    }
}