package com.imt.test.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import com.imt.test.data.database.models.NewsEntity

@Dao
interface NewsDao : BaseDao<NewsEntity> {
    @Query("DELETE FROM NewsEntity")
    fun deleteAll()

    @Query("SELECT * FROM NewsEntity")
    fun getNews() : LiveData<List<NewsEntity>>
}