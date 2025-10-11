package com.imt.test.ui.webView

import android.os.Bundle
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
class WebViewViewModel @Inject constructor(
    private val getNotificationDetailUseCase: GetNotificationDetailUseCase,
    private val saveFavHorseUseaCase: SaveFavHorseUseCase,
    private val getFavHorseListUseCase: GetFavHorseListUseCase,
    private val deleteFavHorseUseCase: DeleteFavHorseUseCase,
    private val deleteFavJockeyUseCase: DeleteFavJockeyUseCase,
    private val getFavJockeyListUseCase: GetFavJockeyListUseCase,
    private val saveFavJockeyUseCase: SaveFavJockeyUseCase,
    private val urgentNoticeUseCase: UrgentNoticeUseCase,
    private val getNotificationSettingsUseCase: GetNotificationSettingsUseCase,
) : BaseViewModel() {
    var webViewState = Bundle()
    private var _currentUrl = MutableLiveData("")
    val currentUrl: LiveData<String> = _currentUrl
    var currentName = ""

    fun getNotificationDetail(
        userId: String,
        messageCode: String
    ): LiveData<Resource<BaseResponseUiModel<NotificationUiModel>>> {
        return getNotificationDetailUseCase.invoke(listOf(userId, messageCode)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            NotificationUiModel(
                                status = model.status,
                                title = model.title,
                                message = model.message,
                                messageCode = model.messageCode,
                                sendDate = model.sendDate,
                                url = model.url
                            )
                        }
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

    fun setCurrentUrl(url: String) {
        _currentUrl.value = url
    }

    fun getFavHorseList(userId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return getFavHorseListUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    FavouriteItemUiModel(
                        blr = model.blr,
                        bna = model.bna,
                        sexcod = model.sexcod,
                        age = model.age,
                        delyear = model.delyear,
                        tyn = model.tyn,
                        wkb = model.wkb,
                        rahmaskbn = model.rahmaskbn,
                        shusso = model.shusso,
                        hoboku = model.hoboku,
                        url = model.url,
                        torokuzumi = model.torokuzumi
                    )
                }
            )
        }
    }

    fun saveFavHorse(userId: String, horseId: String): LiveData<Resource<Any>> {
        return saveFavHorseUseaCase.invoke(listOf(userId, horseId)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data
            )
        }
    }

    fun deleteFavHorse(userId: String, horseId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return deleteFavHorseUseCase.invoke(listOf(userId, horseId)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    FavouriteItemUiModel(
                        blr = model.blr,
                        bna = model.bna,
                        sexcod = model.sexcod,
                        age = model.age,
                        delyear = model.delyear,
                        tyn = model.tyn,
                        wkb = model.wkb,
                        rahmaskbn = model.rahmaskbn,
                        shusso = model.shusso,
                        hoboku = model.hoboku,
                        url = model.url,
                        torokuzumi = model.torokuzumi
                    )
                }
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

    fun deleteFavJockey(userId: String, jockeyId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return deleteFavJockeyUseCase.invoke(listOf(userId, jockeyId)).map {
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

    fun saveFavJockey(userId: String, jockeyId: String): LiveData<Resource<Any>> {
        return saveFavJockeyUseCase.invoke(listOf(userId, jockeyId)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data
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