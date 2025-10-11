package com.imt.test.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import com.imt.test.data.database.models.TopicEntity

@Dao
interface TopicDao : BaseDao<TopicEntity> {

    @Query("SELECT * FROM TopicEntity")
    fun getAll(): LiveData<List<TopicEntity>>

    @Query("DELETE FROM TopicEntity")
    fun deleteAll()

}