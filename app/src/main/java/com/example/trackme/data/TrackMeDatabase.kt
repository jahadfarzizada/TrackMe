package com.example.trackme.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.trackme.data.local.entity.RunEntity
import com.example.trackme.data.local.entity.RoutePointEntity
@Database(
    entities = [RunEntity::class, RoutePointEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TrackMeDatabase : RoomDatabase() {
    abstract fun runDao(): RunDao
}