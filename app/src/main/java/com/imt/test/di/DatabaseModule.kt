package com.imt.test.di

import android.content.Context
import androidx.room.Room
import com.imt.test.data.database.AppDatabase
import com.imt.test.data.database.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object DatabaseModule {
    private const val DATABASE_NAME = "app_db"
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideDummyDao(appDatabase: AppDatabase): DummyDao {
        return appDatabase.dummyDao
    }

    @Provides
    fun provideCurrentRaceDao(appDatabase: AppDatabase) : CurrentRaceDao {
        return appDatabase.currentRaceDao
    }

    @Provides
    fun provideNewsDao(appDatabase: AppDatabase) : NewsDao {
        return appDatabase.newsDao
    }
    @Provides
    fun provideTopicDao(appDatabase: AppDatabase): TopicDao {
        return appDatabase.topicDao
    }
    @Provides
    fun provideUserInfoDao(appDatabase: AppDatabase): UserInfoDao {
        return appDatabase.userInfoDao
    }
    @Provides
    fun provideBettingTicketDao(appDatabase: AppDatabase): BettingTicketDao {
        return appDatabase.bettingTicketDao
    }

    @Provides
    fun provideUmacaDao(appDatabase: AppDatabase): UmacaDao {
        return appDatabase.umacaDao
    }
}