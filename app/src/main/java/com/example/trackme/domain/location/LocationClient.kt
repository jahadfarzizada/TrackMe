package com.example.trackme.domain.location

import com.example.trackme.domain.model.LocationPoint
import kotlinx.coroutines.flow.Flow

interface LocationClient {
    fun observeLocation(intervalMillis: Long): Flow<LocationPoint>
}