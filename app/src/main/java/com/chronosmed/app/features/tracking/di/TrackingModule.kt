package com.chronosmed.app.features.tracking.di

import com.chronosmed.app.features.tracking.data.repository.RoomTrackingRepositoryImpl
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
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
    abstract fun bindTrackingRepository(
        impl: RoomTrackingRepositoryImpl
    ): TrackingRepository
}
