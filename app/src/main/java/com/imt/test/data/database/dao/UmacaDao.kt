package com.imt.test.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.imt.test.data.database.models.UmacaEntity

@Dao
interface UmacaDao : BaseDao<UmacaEntity> {
    @Query("SELECT * FROM UmacaEntity WHERE :userId = userId")
    fun getUmacaForUserId(userId: String): UmacaEntity?

    @Query("DELETE FROM UmacaEntity WHERE :userId = userId")
    fun deleteUmacaForUserId(userId: String)
}