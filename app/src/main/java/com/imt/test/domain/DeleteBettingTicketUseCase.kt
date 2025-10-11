package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.DeleteBettingTicketDomainModel
import javax.inject.Inject

class DeleteBettingTicketUseCase @Inject constructor(private val baseBettingTicketRepository: BaseBettingTicketRepository) {
    fun invoke(params: List<String>): LiveData<Resource<DeleteBettingTicketDomainModel>> {
        return baseBettingTicketRepository.deleteBettingTicket(userId = params[0], bakenId = params[1])
    }
}