package com.imt.test.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.imt.test.data.database.dao.*
import com.imt.test.data.database.models.*

@Database(
    entities = [DummyEntity::class, CurrentRaceEntity::class, NewsEntity::class, TopicEntity::class,
        UserInfoEntity::class, BettingTicketEntity::class, UmacaEntity::class],
    version = 29,
    exportSchema = false
)
@TypeConverters(ListStringTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract val dummyDao: DummyDao
    abstract val currentRaceDao: CurrentRaceDao
    abstract val newsDao: NewsDao
    abstract val topicDao: TopicDao
    abstract val userInfoDao: UserInfoDao
    abstract val bettingTicketDao: BettingTicketDao
    abstract val umacaDao: UmacaDao
}
