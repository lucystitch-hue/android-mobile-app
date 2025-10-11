package com.imt.test.ui.home

import android.util.Log
import android.widget.TextView
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.common.util.DayOfWeekType
import com.imt.test.common.util.Utils
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.CountNotificationUseCase
import com.imt.test.domain.CurrentRaceListUseCase
import com.imt.test.domain.FetchNewsUseCase
import com.imt.test.domain.GetLatestEventDateUseCase
import com.imt.test.domain.GetOverseaRacesUseCase
import com.imt.test.domain.GetUmacaUseCase
import com.imt.test.domain.GetUserInfoUseCase
import com.imt.test.domain.TopicsUseCase
import com.imt.test.domain.UrgentNoticeUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.CountNotificationsModel
import com.imt.test.ui.models.CurrentRaceUIModel
import com.imt.test.ui.models.LatestEventDateUiModel
import com.imt.test.ui.models.NewsUiModel
import com.imt.test.ui.models.Race
import com.imt.test.ui.models.Sys01UiModel
import com.imt.test.ui.models.TopicUiModel
import com.imt.test.ui.models.UmacaUiModel
import com.imt.test.ui.models.UrgentNoticeModelUiModel
import com.imt.test.ui.models.UrgentNoticeUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.collections.set

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val currentRaceListUseCase: CurrentRaceListUseCase,
    private val topicList: TopicsUseCase,
    private val getUserInfoUseCase: GetUserInfoUseCase,
    private val urgentNoticeUseCase: UrgentNoticeUseCase,
    private val getOverseaRacesUseCase: GetOverseaRacesUseCase,
    private val countNotificationUseCase: CountNotificationUseCase,
    private val getLatestEventDateUseCase: GetLatestEventDateUseCase,
    private val state: SavedStateHandle,
    private val getUmacaUseCase: GetUmacaUseCase,
    private val fetchNewsUseCase: FetchNewsUseCase
) : BaseViewModel() {
    private val TAG = "HomeViewModel"
    private val _date = MutableLiveData<List<String>>()
    val date: LiveData<List<String>> = _date
    private val _location = MutableLiveData<List<String>>()
    val location: LiveData<List<String>> = _location
    var currentRaceListData: List<CurrentRaceUIModel> = listOf()
    private var _dateMap = mutableMapOf<String, String>()
    val dateMap: Map<String, String> = _dateMap
    private val _currentRaceListLiveData = MutableLiveData<List<Race>>()
    var currentRaceListLiveData: LiveData<List<Race>> = _currentRaceListLiveData
    private var selectedDate = ""
    private var selectedLocation = ""
    private val _selectedColler = MutableLiveData("")
    val selectedColler: LiveData<String> = _selectedColler
    private val _selectedDayOfWeekType = MutableLiveData<DayOfWeekType>()
    val selectedDayOfWeekType: LiveData<DayOfWeekType> = _selectedDayOfWeekType
    private val _overseasRaces: MutableLiveData<List<TopicUiModel>> = MutableLiveData()
    val overseasRaces: LiveData<List<TopicUiModel>> = _overseasRaces
    private val _featuredRaces: MutableLiveData<List<TopicUiModel>> = MutableLiveData()
    val featuredRace: LiveData<List<TopicUiModel>> = _featuredRaces
    private var _placeMap = mutableMapOf<String, String>()
    val placeMap: Map<String, String> = _placeMap
    var dateClickedIdx = 0
    var placeClickedIdx = 0
    var dateList = listOf<String>()
    var shouldCheckPriority = true
    private val _newsList = MutableLiveData<List<NewsUiModel>?>()
    val newsList: LiveData<List<NewsUiModel>?> = _newsList

    //    var selectedDateTab: TextView? = null
//        var selectedPlaceTab: TextView? = null
    var selectedDateTabId: Int? = null
    var selectedPlaceTabId: Int? = null
    var tvDateList = mutableListOf<TextView>()
    var tvPlaceList = mutableListOf<TextView>()
    var currentDateTime: LocalDateTime = LocalDateTime.now(ZoneId.of(Constants.VN_TZ))

    fun saveSelection() {
        Log.i(TAG, "saving state")
        state["selectedDateTabId"] = selectedDateTabId
        state["selectedPlaceTabId"] = selectedPlaceTabId
        state["dateClickedIdx"] = dateClickedIdx
        state["placeClickedIdx"] = placeClickedIdx
        state["dateList"] = dateList
    }

    fun restoreSelection() {
        Log.i(TAG, "restoring state")
        selectedDateTabId = state["selectedDateTabId"]
        selectedPlaceTabId = state["selectedPlaceTabId"]
        dateClickedIdx = state["dateClickedIdx"] ?: 0
        placeClickedIdx = state["placeClickedIdx"] ?: 0
        dateList = state["dateList"] ?: emptyList()
    }

    fun setFeaturedRace(list: List<TopicUiModel>) {
        _featuredRaces.value = list
    }

    fun setOverseaRace(list: List<TopicUiModel>) {
        _overseasRaces.value = list
    }

    fun changeSelectedDate(newDate: String) {
        selectedDate = newDate
        val unFormattedDate =
            LocalDate.parse(_dateMap[newDate], DateTimeFormatter.ofPattern("yyyyMMdd"))
        when (unFormattedDate.dayOfWeek) {
            DayOfWeek.SATURDAY -> _selectedDayOfWeekType.value = DayOfWeekType.Sat
            DayOfWeek.SUNDAY -> _selectedDayOfWeekType.value = DayOfWeekType.Sun
            else -> _selectedDayOfWeekType.value = DayOfWeekType.Holiday
        }
        _location.value = currentRaceListData.filter { it.date == _dateMap[newDate] }.map { it.place }.distinct()
        updateRaceList()
    }

    fun changeSelectedLocation(newLocation: String) {
        selectedLocation = newLocation
        updateRaceList()
    }

    private fun updateRaceList() {
        if (selectedDate.isNotEmpty() && selectedLocation.isNotEmpty()) {
            val filterResult =
                currentRaceListData.filter { it.date == _dateMap[selectedDate] && it.place == selectedLocation }
            if (filterResult.isNotEmpty()) {
                val newList = filterResult.first().races.map { it.copy(coller = filterResult.first().coller) }
                _currentRaceListLiveData.value = newList
                _selectedColler.value = filterResult.first().coller
            } else {
                _currentRaceListLiveData.value = emptyList()
                with(currentRaceListData.filter { it.place == selectedLocation }) {
                    if (this.isNotEmpty()) _selectedColler.value = this.first().coller
                }
            }
        }
    }

    fun getListTopic(): LiveData<Resource<List<TopicUiModel>>> {
        return topicList.invoke().map {
            Resource(
                it.status,
                it.data?.map { topic ->
                    TopicUiModel(
                        place = topic.place,
                        date = topic.date,
                        grade = topic.grade,
                        name = topic.name,
                        gradeName = topic.gradeName,
                        coller = topic.coller
                    )
                },
                it.message
            )
        }
    }

    fun getOverseaRace(): LiveData<Resource<List<TopicUiModel>>> {
        val systemDate = LocalDate.now(ZoneId.of(Constants.VN_TZ)).format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        return getOverseaRacesUseCase.invoke(systemDate.toString()).map {
            Resource(
                it.status,
                it.data?.map { topic ->
                    TopicUiModel(
                        place = topic.place,
                        date = topic.date,
                        grade = topic.grade,
                        name = topic.name,
                        gradeName = topic.gradeName,
                        coller = topic.coller
                    )
                },
                it.message
            )
        }
    }

    fun fetchCurrentRaceList(): LiveData<Resource<List<CurrentRaceUIModel>>> {
        val currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")).toString()
        return currentRaceListUseCase.invoke(currentDate).map {
            Resource(
                status = it.status,
                data = it.data?.map { model ->
                    CurrentRaceUIModel(
                        date = model.date,
                        place = model.place,
                        coller = model.coller,
                        races = model.races.map { it1 ->
                            Race(
                                no = it1.no,
                                name = it1.name,
                                mark = it1.mark,
                                starttime = it1.starttime,
                                cource = it1.cource,
                                distance = it1.distance,
                                count = it1.count,
                                result = it1.result,
                                odds = it1.odds,
                                video = it1.video,
                                oddsUrl = it1.oddsUrl,
                                linkUrl = it1.linkUrl,
                                resultUrl = it1.resultUrl,
                                videoUrl = it1.videoUrl
                            )
                        })
                },
                message = it.message
            )
        }
    }

    fun setCurrentRaceList(list: List<CurrentRaceUIModel>) {
        _dateMap.clear()
        _placeMap.clear()
        _currentRaceListLiveData.value = emptyList()
        _selectedColler.value = ""
        _location.value = emptyList()
        // Reset clicked indices if 2 lists differ
//        if (currentRaceList != list) {
//            dateClickedIdx = 0
//            placeClickedIdx = 0
//        }
        currentRaceListData = list
        if (list.isEmpty()) {
            _date.value = emptyList()
        } else {
            dateList = list.map { it.date }.distinct()
            dateList.forEach {
                _dateMap[Utils.convertToJapDate(it)] = it
            }
            list.forEach {
                _placeMap[it.place] = it.coller
            }
            _date.value = _dateMap.keys.toList()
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

    fun getCountNotification(userId: String): LiveData<Resource<BaseResponseUiModel<CountNotificationsModel>>> {
        return countNotificationUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            CountNotificationsModel(
                                count = model.count,
                            )
                        }
                    )
                },
                message = it.message
            )
        }
    }

    fun getLatestEventDate(): LiveData<Resource<BaseResponseUiModel<LatestEventDateUiModel>>> {
        return getLatestEventDateUseCase.invoke().map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            LatestEventDateUiModel(
                                latestEventDate = model.latestEventDate
                            )
                        }
                    )
                },
                message = it.message
            )
        }
    }

    suspend fun getUmaca(userId: String): UmacaUiModel? {
        val result = getUmacaUseCase.invoke(userId)
        result?.let {
            return UmacaUiModel(
                accountNo = it.accountNo, birthday = it.birthday, pin = it.pin, isSelected = it.isSelected
            )
        } ?: run {
            return null
        }
    }

    fun fetchNews(maxValue: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _newsList.postValue(fetchNewsUseCase.invoke(maxValue)?.map { model ->
                NewsUiModel(date = model.date, description = model.description, title = model.title, link = model.link)
            })
        }

    }
}