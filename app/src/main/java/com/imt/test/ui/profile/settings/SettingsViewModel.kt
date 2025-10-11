package com.imt.test.ui.profile.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.GetFavHorseListUseCase
import com.imt.test.domain.GetFavJockeyListUseCase
import com.imt.test.domain.GetNotificationSettingsUseCase
import com.imt.test.domain.UpdateNotificationSettingsUseCase
import com.imt.test.domain.models.NotificationSettingsParamsDomainModel
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.FavouriteItemUiModel
import com.imt.test.ui.models.NotificationSettingsUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val updateNotificationSettingsUseCase: UpdateNotificationSettingsUseCase,
    private val getNotificationSettingsUseCase: GetNotificationSettingsUseCase,
    private val getFavJockeyListUseCase: GetFavJockeyListUseCase,
    private val getFavHorseListUseCase: GetFavHorseListUseCase
) :
    BaseViewModel() {
    fun updateNotificationSettings(
        userId: String,
        settingsMap: Map<String, String>
    ): LiveData<Resource<BaseResponseUiModel<Any>>> {
        val params = NotificationSettingsParamsDomainModel(userId = userId, requestBody = settingsMap)
        return updateNotificationSettingsUseCase.invoke(params).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data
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

    fun getJockeyList(userId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return getFavJockeyListUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    FavouriteItemUiModel(
                        joccode = model.joccode,
                        jon = model.jon,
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

    fun getHorseList(userId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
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
}