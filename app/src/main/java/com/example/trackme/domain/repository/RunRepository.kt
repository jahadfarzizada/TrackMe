package com.example.trackme.domain.repository

import com.example.trackme.domain.model.Run
import kotlinx.coroutines.flow.Flow

interface RunRepository {
    fun observeRuns(): Flow<List<Run>>
    suspend fun getRun(id: Long): Run?
    suspend fun saveRun(run: Run): Long
    suspend fun deleteRun(id: Long)
}