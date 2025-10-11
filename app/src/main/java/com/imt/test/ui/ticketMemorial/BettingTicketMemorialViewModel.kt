package com.imt.test.ui.ticketMemorial

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.BettingTicketsUseCase
import com.imt.test.domain.DeleteBettingTicketUseCase
import com.imt.test.domain.RegistBakenImageUseCase
import com.imt.test.domain.UrgentNoticeUseCase
import com.imt.test.ui.models.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BettingTicketMemorialViewModel @Inject constructor(
    private val registBakenImageUseCase: RegistBakenImageUseCase,
    private val bettingTicketsUseCase: BettingTicketsUseCase,
    private val deleteBettingTicketUseCase: DeleteBettingTicketUseCase,
    private val urgentNoticeUseCase: UrgentNoticeUseCase
) : BaseViewModel() {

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

    fun getUrgentNotice(): LiveData<Resource<UrgentNoticeModelUiModel>> {
        return urgentNoticeUseCase.invoke().map {
            Resource(
                it.status,
                it.data?.let { response ->
                    UrgentNoticeModelUiModel(
                        aysy02 = response.aysy02?.map { mo ->
                            UrgentNoticeUiModel(
                                id = mo?.id,
                                caption = mo?.caption,
                                title = mo?.title,
                                info = mo?.info,
                                hyojiStart = mo?.hyojiStart,
                                hyojiEnd = mo?.hyojiEnd,
                                yukoFlg = mo?.yukoFlg,
                            )
                        },
                        aysy01 = response.aysy01?.map { sys ->
                            Sys01UiModel(
                                sys01keycode = sys?.sys01keycode,
                                sys01name = sys?.sys01name,
                                sys01value = sys?.sys01value,
                                sys01memo = sys?.sys01memo,
                            )
                        },
                    )
                },
                it.message
            )
        }
    }
}