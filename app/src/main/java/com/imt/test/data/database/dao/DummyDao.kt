package com.imt.test.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import com.imt.test.data.database.models.DummyEntity

@Dao
interface DummyDao : BaseDao<DummyEntity> {

    @Query("SELECT * FROM DummyEntity")
    fun getAll(): LiveData<List<DummyEntity>>

    @Query("SELECT * FROM DummyEntity WHERE :id = id")
    fun getByID(id: Int): LiveData<DummyEntity>


    @Query("DELETE FROM DummyEntity")
    fun deleteAll()
}