package com.example.trackme.di

import android.content.Context
import androidx.room.Room
import com.example.trackme.data.RunDao
import com.example.trackme.data.TrackMeDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TrackMeDatabase =
        Room.databaseBuilder(
            context,
            TrackMeDatabase::class.java,
            "trackme.db"
        ).build()

    @Provides
    fun provideRunDao(database: TrackMeDatabase): RunDao = database.runDao()
}