package com.example.trackme.di

import com.example.trackme.data.repository.RunRepositoryImpl
import com.example.trackme.domain.repository.RunRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRunRepository(impl: RunRepositoryImpl): RunRepository
}