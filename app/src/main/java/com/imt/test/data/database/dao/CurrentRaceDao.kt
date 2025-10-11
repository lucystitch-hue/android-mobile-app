package com.imt.test.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import com.imt.test.data.database.models.CurrentRaceEntity

@Dao
interface CurrentRaceDao : BaseDao<CurrentRaceEntity>{

    @Query("SELECT * FROM CurrentRaceEntity")
    fun getCurrentRaces() : LiveData<List<CurrentRaceEntity>>

    @Query("DELETE FROM CurrentRaceEntity")
    fun deleteAll()
}