package com.chronosmed.app.core.session.di

import com.chronosmed.app.core.session.data.repository.DataStoreSessionManagerImpl
import com.chronosmed.app.core.session.domain.repository.SessionManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {
    @Binds
    @Singleton
    abstract fun bindSessionManager(impl: DataStoreSessionManagerImpl): SessionManager
}
