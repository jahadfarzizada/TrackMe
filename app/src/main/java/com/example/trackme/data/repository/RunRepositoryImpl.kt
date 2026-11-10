package com.example.trackme.data.repository

import com.example.trackme.data.RunDao
import com.example.trackme.data.toDomain
import com.example.trackme.data.toEntity
import com.example.trackme.domain.model.Run
import com.example.trackme.domain.repository.RunRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RunRepositoryImpl @Inject constructor(
    private val dao: RunDao
) : RunRepository {

    override fun observeRuns(): Flow<List<Run>> =
        dao.observeRuns().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getRun(id: Long): Run? =
        dao.getRunWithPoints(id)?.toDomain()

    override suspend fun saveRun(run: Run): Long =
        dao.insertRunWithPoints(
            run = run.toEntity(),
            points = run.points.mapIndexed { index, point -> point.toEntity(index) }
        )

    override suspend fun deleteRun(id: Long) =
        dao.deleteRun(id)
}