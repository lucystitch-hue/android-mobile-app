package com.imt.test.ui.ticketMemorial.listBettingTicketMemorial

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.BettingTicketsUseCase
import com.imt.test.domain.DeleteBettingTicketUseCase
import com.imt.test.domain.DeleteMultipleTicketsUseCase
import com.imt.test.domain.UrgentNoticeUseCase
import com.imt.test.ui.models.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ListBettingTicketMemorialViewModel @Inject constructor(
    private val bettingTicketsUseCase: BettingTicketsUseCase,
    private val deleteBettingTicketUseCase: DeleteBettingTicketUseCase,
    private val deleteMultipleTicketsUseCase: DeleteMultipleTicketsUseCase,
    private val urgentNoticeUseCase: UrgentNoticeUseCase
) : BaseViewModel() {

    var currentList: List<BettingTicketModel> = listOf()
    private val _currentListLiveData = MutableLiveData<List<BettingTicketModel>>()
    var currentListLiveData: LiveData<List<BettingTicketModel>> = _currentListLiveData
    private var selectedDate = ""
    private var selectedGrade = ""
    private var _countSelected = MutableLiveData(0)
    val countSelected: LiveData<Int> = _countSelected

    fun fetchListBettingTickets(userId: String): LiveData<Resource<List<BettingTicketModel>>> {
        return bettingTicketsUseCase.invoke(userId).map {
            Resource(
                it.status, it.data?.mapIndexed{ index, topic ->
                    BettingTicketModel(
                        id = index,
                        memorialId = topic.memorialId,
                        place = topic.place,
                        date = topic.date,
                        grade = topic.grade,
                        name = topic.name,
                        raceNo = topic.raceNo,
                        userId = topic.userId
                    )
                }, it.message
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

    private fun updateList() {
        if (selectedGrade.isNotEmpty() && selectedDate.isNotEmpty()) {
            var filterResult = currentList
            if (selectedDate == "All" && selectedGrade == "All") filterResult = currentList
            else if (selectedDate == "All" && selectedGrade == "Others") {
                filterResult = currentList.filter {
                    it.grade != "GI" && it.grade != "GII" && it.grade != "GIII" && it.grade != "J-GIII" && it.grade != "J-GII" && it.grade != "J-GI" && it.grade != "JpnIII" && it.grade != "JpnII" && it.grade != "JpnI"
                }
            } else if (selectedDate == "All" && selectedGrade != "Others") {
                filterResult = currentList.filter {
                    it.grade == selectedGrade || it.grade == "J-$selectedGrade" || it.grade == "Jpn${
                        selectedGrade.substring(
                            1
                        )
                    }"
                }
            } else if (selectedDate != "All" && selectedGrade == "All") {
                filterResult = currentList.filter {
                    it.date.subSequence(0, 4).toString() == selectedDate
                }
            } else if (selectedDate != "All" && selectedGrade == "Others") {
                filterResult = currentList.filter {
                    it.grade != "GI" && it.grade != "GII" && it.grade != "GIII" && it.grade != "J-GIII" && it.grade != "J-GII" && it.grade != "J-GI" && it.grade != "JpnIII" && it.grade != "JpnII" && it.grade != "JpnI" && it.date.subSequence(
                        0, 4
                    ).toString() == selectedDate
                }
            } else if (selectedDate != "All" && selectedGrade != "Others") {
                filterResult = currentList.filter {
                    (it.grade == selectedGrade || it.grade == "J-$selectedGrade" || it.grade == "Jpn${
                        selectedGrade.substring(
                            1
                        )
                    }") && it.date.subSequence(0, 4).toString() == selectedDate
                }
            }
            _currentListLiveData.value = filterResult
        }
    }

    fun changeSelectedGrade(grade: String) {
        selectedGrade = grade
        updateList()
    }

    fun changeSelectedDate(date: String) {
        if (date != "All") {
            selectedDate = date.subSequence(0, 4).toString()
        } else {
            selectedDate = "All"
        }
        updateList()
    }

    fun updateTicketListItem(newItem: BettingTicketModel){
        currentList = currentList.map {
            if (it.id == newItem.id)
                newItem
            else
                it
        }
    }

    fun updateTicketListSelectionState(selectionState: Boolean){
        currentList = currentList.map { it.copy(isSelected = selectionState)}
    }

    fun deleteMultipleTickets(userId: String, bakenIds: String): LiveData<Resource<List<BettingTicketModel>>> {
        return deleteMultipleTicketsUseCase.invoke(listOf(userId, bakenIds)).map {
            Resource(
                it.status, it.data?.mapIndexed{ index, topic ->
                    BettingTicketModel(
                        id = index,
                        memorialId = topic.memorialId,
                        place = topic.place,
                        date = topic.date,
                        grade = topic.grade,
                        name = topic.name,
                        raceNo = topic.raceNo,
                        userId = topic.userId
                    )
                }, it.message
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

    fun setCountSelected(count: Int) {
        _countSelected.value = count
    }
}