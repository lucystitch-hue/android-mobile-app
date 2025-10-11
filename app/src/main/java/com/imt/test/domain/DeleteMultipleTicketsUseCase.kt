package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BettingTicketDomainModel
import javax.inject.Inject

class DeleteMultipleTicketsUseCase @Inject constructor(private val bettingTicketRepository: BaseBettingTicketRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<List<BettingTicketDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<Resource<List<BettingTicketDomainModel>>> {
        return bettingTicketRepository.deleteMultipleTickets(userId = params[0], bakenIds = params[1])
    }
}