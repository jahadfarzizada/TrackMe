package com.example.trackme.domain.tracking

import com.example.trackme.domain.model.Run
import kotlinx.coroutines.flow.StateFlow

interface RunTracker {
    val state: StateFlow<TrackingState>
    fun start()

    suspend fun stop(): Run?
}