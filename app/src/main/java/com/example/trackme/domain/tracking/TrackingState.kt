package com.example.trackme.domain.tracking

import com.example.trackme.domain.model.LocationPoint

data class TrackingState(
    val isTracking: Boolean = false,
    val pathPoints: List<LocationPoint> = emptyList(),
    val distanceMeters: Double = 0.0,
    val elapsedMillis: Long = 0L
)