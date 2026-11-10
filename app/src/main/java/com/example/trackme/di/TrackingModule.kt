package com.example.trackme.di

import com.example.trackme.data.tracking.DefaultRunTracker
import com.example.trackme.domain.tracking.RunTracker
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TrackingModule {

    @Binds
    @Singleton
    abstract fun bindRunTracker(impl: DefaultRunTracker): RunTracker
}