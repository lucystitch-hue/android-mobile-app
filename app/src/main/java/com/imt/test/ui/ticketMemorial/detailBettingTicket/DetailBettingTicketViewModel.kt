package com.imt.test.ui.ticketMemorial.detailBettingTicket

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.BakenImageDetailUseCase
import com.imt.test.domain.DeleteBettingTicketUseCase
import com.imt.test.ui.models.BakenImageModel
import com.imt.test.ui.models.DeleteBettingTicketModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DetailBettingTicketViewModel @Inject constructor(
    private val bakenImageDetailUseCase: BakenImageDetailUseCase,
    private val deleteBettingTicketUseCase: DeleteBettingTicketUseCase
) :
    BaseViewModel() {

    fun viewTicket(userId: String, bakenId: String): LiveData<Resource<BakenImageModel>> {
        return bakenImageDetailUseCase.invoke(listOf(userId, bakenId)).map {
            Resource(
                status = it.status,
                data = it.data?.let { model ->
                    BakenImageModel(
                        memorialId = model.memorialId,
                        image = model.image,
                        regDate = model.regDate
                    )
                },
                message = it.message
            )
        }
    }

    fun removeItem(userId: String, bakenId: String): LiveData<Resource<DeleteBettingTicketModel>> {
        return deleteBettingTicketUseCase.invoke(listOf(userId, bakenId)).map {
            Resource(
                it.status, it.data?.let { topic ->
                    DeleteBettingTicketModel(
                        status = topic.status,
                    )
                }, it.message
            )
        }
    }
}