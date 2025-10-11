package com.imt.test.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import com.imt.test.data.database.models.BakenImageEntity
import com.imt.test.data.database.models.DummyEntity

@Dao
interface BakenImageDao : BaseDao<BakenImageEntity> {

    @Query("SELECT * FROM BakenImageEntity")
    fun getAll(): LiveData<BakenImageEntity>

    @Query("DELETE FROM BakenImageEntity")
    fun deleteAll()

    @Query("SELECT * FROM BakenImageEntity WHERE :memorialId = memorialId")
    fun getTicketById(memorialId: String) : LiveData<BakenImageEntity>

}