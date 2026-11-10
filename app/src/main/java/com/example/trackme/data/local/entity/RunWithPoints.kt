package com.example.trackme.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Embedded
import androidx.room.Relation
data class RunWithPoints(
    @Embedded val run: RunEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "runId"
    )
    val points: List<RoutePointEntity>
)