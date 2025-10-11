package com.imt.test.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import com.imt.test.data.database.models.UserInfoEntity

@Dao
interface UserInfoDao : BaseDao<UserInfoEntity> {

    @Query("SELECT * FROM UserInfoEntity")
    fun getAll(): LiveData<List<UserInfoEntity>>

    @Query("DELETE FROM UserInfoEntity")
    fun deleteAll()

}