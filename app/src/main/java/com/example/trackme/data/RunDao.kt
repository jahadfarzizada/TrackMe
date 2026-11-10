package com.example.trackme.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.trackme.data.local.entity.RoutePointEntity
import com.example.trackme.data.local.entity.RunEntity
import com.example.trackme.data.local.entity.RunWithPoints
import kotlinx.coroutines.flow.Flow

@Dao
abstract class RunDao {

    @Query("SELECT * FROM runs ORDER BY startedAt DESC")
    abstract fun observeRuns(): Flow<List<RunEntity>>

    @Transaction
    @Query("SELECT * FROM runs WHERE id = :runId")
    abstract suspend fun getRunWithPoints(runId: Long): RunWithPoints?

    @Insert
    protected abstract suspend fun insertRun(run: RunEntity): Long

    @Insert
    protected abstract suspend fun insertPoints(points: List<RoutePointEntity>)

    @Transaction
    open suspend fun insertRunWithPoints(
        run: RunEntity,
        points: List<RoutePointEntity>
    ): Long {
        val runId = insertRun(run)
        insertPoints(points.map { it.copy(runId = runId) })
        return runId
    }

    @Query("DELETE FROM runs WHERE id = :runId")
    abstract suspend fun deleteRun(runId: Long)
}