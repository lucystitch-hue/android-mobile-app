package com.imt.test.data.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import com.imt.test.data.database.models.BettingTicketEntity
import com.imt.test.data.database.models.CurrentRaceEntity

@Dao
interface BettingTicketDao : BaseDao<BettingTicketEntity>{

    @Query("SELECT * FROM BettingTicketEntity")
    fun getAll() : LiveData<List<BettingTicketEntity>>

//    @Query("DELETE FROM DummyEntity WHERE :id = id")
//    fun deleteBettingTicket(id: Int) : LiveData<BettingTicketEntity>

    @Query("DELETE FROM BettingTicketEntity")
    fun deleteAll()
}