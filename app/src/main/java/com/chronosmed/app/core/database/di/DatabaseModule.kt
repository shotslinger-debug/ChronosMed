package com.chronosmed.app.core.database.di

import android.content.Context
import androidx.room.Room
import com.chronosmed.app.core.database.ChronosMedDatabase
import com.chronosmed.app.core.database.dao.DoctorDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "chronosmed_offline.db"

    @Provides
    @Singleton
    fun provideChronosMedDatabase(
        @ApplicationContext context: Context
    ): ChronosMedDatabase = Room.databaseBuilder(
        context,
        ChronosMedDatabase::class.java,
        DATABASE_NAME
    )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    @Provides
    fun provideDoctorDao(database: ChronosMedDatabase): DoctorDao = database.doctorDao()
}
