package com.imt.test.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.imt.test.data.database.models.FavHorseEntity
import com.imt.test.data.database.models.FavJockeyEntity

@Dao
interface FavHorseDao : BaseDao<FavHorseEntity> {

    @Query("SELECT * FROM FavHorseEntity WHERE :userId = userId")
    fun getFavHorseList(userId: String): List<FavHorseEntity>

    @Query("DELETE FROM FavHorseEntity WHERE :userId = userId AND :horseId = horseId")
    fun deleteFavHorse(userId: String, horseId: String)

    @Query("DELETE FROM FavHorseEntity WHERE :userId = userId AND horseId in (:horseIds)")
    fun deleteMultipleFavHorses(userId: String, horseIds: List<String>)
}


@Dao
interface FavJockeyDao : BaseDao<FavJockeyEntity> {

    @Query("SELECT * FROM FavJockeyEntity WHERE :userId = userId")
    fun getFavJockeyList(userId: String): List<FavJockeyEntity>

    @Query("DELETE FROM FavJockeyEntity WHERE :userId = userId AND :jockeyId = jockeyId")
    fun deleteFavJockey(userId: String, jockeyId: String)

    @Query("DELETE FROM FavJockeyEntity WHERE :userId = userId AND jockeyId in (:jockeyIds)")
    fun deleteMultipleFavJockeys(userId: String, jockeyIds: List<String>)
}