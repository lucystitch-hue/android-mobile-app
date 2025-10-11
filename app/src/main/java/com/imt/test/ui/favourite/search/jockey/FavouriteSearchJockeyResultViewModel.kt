package com.imt.test.ui.favourite.search.jockey

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.*
import com.imt.test.ui.models.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FavouriteSearchJockeyResultViewModel @Inject constructor(
    private val searchJockeyUseCase: SearchJockeyUseCase,
    private val urgentNoticeUseCase: UrgentNoticeUseCase,
    private val saveFavJockeyUseCase: SaveFavJockeyUseCase,
    private val getFavJockeyListUseCase: GetFavJockeyListUseCase,
    private val getNotificationSettingsUseCase: GetNotificationSettingsUseCase
) : BaseViewModel() {

    private var _jockeyList = MutableLiveData<List<Pair<String, List<FavouriteItemUiModel>>>>()
    val jockeyList: LiveData<List<Pair<String, List<FavouriteItemUiModel>>>> = _jockeyList
//    var resultList = listOf<Pair<String, List<FavouriteItemUiModel>>>()

    fun setData(newValue: List<Pair<String, List<FavouriteItemUiModel>>>) {
        _jockeyList.value = newValue
    }


    fun searchJockey(userId: String, param: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return searchJockeyUseCase.invoke(listOf(userId, param)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    FavouriteItemUiModel(
                        joccode = model.joccode,
                        jon = model.jon,
                        initial = model.initial,
                        masflg = model.masflg,
                        joewkb = model.joewkb,
                        param = model.param,
                        url = model.url,
                        torokuzumi = model.torokuzumi
                    )
                }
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

    fun saveFavJockey(userId: String, jockeyId: String): LiveData<Resource<Any>> {
        return saveFavJockeyUseCase.invoke(listOf(userId, jockeyId)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data
            )
        }
    }

    fun getJockeyList(userId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return getFavJockeyListUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    FavouriteItemUiModel(
                        joccode = model.joccode,
                        masflg = model.masflg,
                        joewkb = model.joewkb,
                        param = model.param,
                        url = model.url,
                        torokuzumi = model.torokuzumi
                    )
                }
            )
        }
    }

    fun getNotificationSettings(userId: String): LiveData<Resource<BaseResponseUiModel<NotificationSettingsUiModel>>> {
        return getNotificationSettingsUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            NotificationSettingsUiModel(
                                news = model.news,
                                torikeshi = model.torikeshi,
                                jogai = model.jogai,
                                kisyu = model.kisyu,
                                harai = model.harai,
                                thisWeek = model.thisWeek,
                                mokuden = model.mokuden,
                                baba = model.baba,
                                utokubetsu = model.utokubetsu,
                                jikoku = model.jikoku,
                                weather = model.weather,
                                umaWeight = model.umaWeight,
                                yokuden = model.yokuden,
                                favTokubetsu = model.favTokubetsu,
                                favYokuden = model.favYokuden,
                                favHarai = model.favHarai,
                                favJoc = model.favJoc
                            )
                        }
                    )
                }
            )
        }
    }
}