package com.imt.test.ui.ticketMemorial.resultScanQrCode

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.BettingTicketsUseCase
import com.imt.test.domain.DeleteBettingTicketUseCase
import com.imt.test.domain.RegistBakenImageUseCase
import com.imt.test.ui.models.BakenImageModel
import com.imt.test.ui.models.BettingTicketModel
import com.imt.test.ui.models.DeleteBettingTicketModel
import com.imt.test.ui.models.ParamsRegistImage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
@HiltViewModel
class ResultScanQrCodeViewModel@Inject constructor(
    private val registBakenImageUseCase: RegistBakenImageUseCase,
    private val bettingTicketsUseCase: BettingTicketsUseCase,
    private val deleteBettingTicketUseCase: DeleteBettingTicketUseCase
) : BaseViewModel() {

    var showLoading = true

    fun registBakenImage(userId: String, qrCode: String): LiveData<Resource<BakenImageModel>> {
        val params = ParamsRegistImage(userId,qrCode)
        return registBakenImageUseCase.invoke(params).map {
            Resource(
                status = it.status,
                data = it.data?.let {
                    BakenImageModel(
                        memorialId = it.memorialId,
                        image = it.image,
                        regDate = it.regDate
                    )
                },
                message = it.message
            )
        }
    }

    fun removeItem(userId: String, bakenId: String): LiveData<Resource<DeleteBettingTicketModel>> {
        return deleteBettingTicketUseCase.invoke(listOf(userId,bakenId)).map {
            Resource(
                it.status,
                it.data?.let { topic ->
                    DeleteBettingTicketModel(
                        status = topic.status,
                    )
                },
                it.message
            )
        }
    }

    fun fetchListBettingTickets(userId: String): LiveData<Resource<List<BettingTicketModel>>> {
        return bettingTicketsUseCase.invoke(userId).map {
            Resource(
                it.status,
                it.data?.map { topic ->
                    BettingTicketModel(
                        memorialId = topic.memorialId,
                        place = topic.place,
                        date = topic.date,
                        grade = topic.grade,
                        name = topic.name,
                        raceNo = topic.raceNo,
                        userId = topic.userId
                    )
                },
                it.message
            )
        }
    }
}