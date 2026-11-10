package com.example.trackme.data

import com.example.trackme.data.local.entity.RoutePointEntity
import com.example.trackme.data.local.entity.RunEntity
import com.example.trackme.data.local.entity.RunWithPoints
import com.example.trackme.domain.model.LocationPoint
import com.example.trackme.domain.model.Run

fun RunEntity.toDomain(points: List<LocationPoint> = emptyList()) = Run(
    id = id,
    startedAt = startedAt,
    durationMillis = durationMillis,
    distanceMeters = distanceMeters,
    points = points
)

fun RunWithPoints.toDomain() = run.toDomain(
    points = points
        .sortedBy { it.orderIndex }
        .map { it.toDomain() }
)

fun RoutePointEntity.toDomain() = LocationPoint(
    latitude = latitude,
    longitude = longitude,
    accuracy = accuracy,
    timestamp = timestamp
)

fun Run.toEntity() = RunEntity(
    id = id,
    startedAt = startedAt,
    durationMillis = durationMillis,
    distanceMeters = distanceMeters
)

fun LocationPoint.toEntity(orderIndex: Int) = RoutePointEntity(
    runId = 0,
    orderIndex = orderIndex,
    latitude = latitude,
    longitude = longitude,
    accuracy = accuracy,
    timestamp = timestamp
)