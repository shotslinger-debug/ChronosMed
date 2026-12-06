package com.chronosmed.app.features.tracking.di

import com.chronosmed.app.features.tracking.data.remote.api.TrackingRemoteApiService
import com.chronosmed.app.features.tracking.data.repository.RoomTrackingRepositoryImpl
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class TrackingModule {

    @Binds
    @Singleton
    abstract fun bindTrackingRepository(
        impl: RoomTrackingRepositoryImpl
    ): TrackingRepository

    companion object {
        @Provides
        @Singleton
        fun provideTrackingRemoteApiService(retrofit: Retrofit): TrackingRemoteApiService =
            retrofit.create(TrackingRemoteApiService::class.java)
    }
}
