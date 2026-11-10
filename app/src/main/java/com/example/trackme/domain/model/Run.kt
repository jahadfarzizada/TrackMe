package com.example.trackme.domain.model

data class Run(
    val id: Long = 0,
    val startedAt: Long,
    val durationMillis: Long,
    val distanceMeters: Double,
    val points: List<LocationPoint> = emptyList()
) {
    val averageSpeedKmh: Double
        get() = if (durationMillis > 0) {
            (distanceMeters / 1000.0) / (durationMillis / 3_600_000.0)
        } else 0.0
}