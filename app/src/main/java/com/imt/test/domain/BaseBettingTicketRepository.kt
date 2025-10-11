package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BettingTicketDomainModel
import com.imt.test.domain.models.DeleteBettingTicketDomainModel

interface BaseBettingTicketRepository : BaseRepository {
    fun getListBettingTicket(userId: String): LiveData<Resource<List<BettingTicketDomainModel>>>
    fun deleteBettingTicket(userId: String, bakenId: String): LiveData<Resource<DeleteBettingTicketDomainModel>>
    fun deleteMultipleTickets(userId: String, bakenIds: String): LiveData<Resource<List<BettingTicketDomainModel>>>

}