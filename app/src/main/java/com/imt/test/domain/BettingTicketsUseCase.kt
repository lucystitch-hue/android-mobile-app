package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BettingTicketDomainModel
import javax.inject.Inject

class BettingTicketsUseCase @Inject constructor(private val bettingTicketRepository: BaseBettingTicketRepository) :
    LiveDataParametrizedUseCase<String, Resource<List<BettingTicketDomainModel>>> {
    override fun invoke(params: String): LiveData<Resource<List<BettingTicketDomainModel>>> {
        return bettingTicketRepository.getListBettingTicket(params)
    }
}