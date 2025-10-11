package com.imt.test.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.imt.test.common.Constants
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.CheckLoginUseCase
import com.imt.test.domain.CountNotificationUseCase
import com.imt.test.domain.DropTokenUseCase
import com.imt.test.domain.GetFavHorseListUseCase
import com.imt.test.domain.GetFavJockeyListUseCase
import com.imt.test.domain.GetNotificationSettingsUseCase
import com.imt.test.domain.GetUmacaUseCase
import com.imt.test.domain.GetUserInfoUseCase
import com.imt.test.domain.PushTokenUseCase
import com.imt.test.domain.UpdateLatestLoginValueUseCase
import com.imt.test.domain.UrgentNoticeUseCase
import com.imt.test.domain.VerifyCredentialUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.CountNotificationsModel
import com.imt.test.ui.models.FavouriteItemUiModel
import com.imt.test.ui.models.NotificationSettingsUiModel
import com.imt.test.ui.models.Sys01UiModel
import com.imt.test.ui.models.UmacaUiModel
import com.imt.test.ui.models.UrgentNoticeModelUiModel
import com.imt.test.ui.models.UrgentNoticeUiModel
import com.imt.test.ui.models.UserInfoDataUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val getUserInfoUseCase: GetUserInfoUseCase,
    private val countNotificationUseCase: CountNotificationUseCase,
    private val pushTokenUseCase: PushTokenUseCase,
    private val dropTokenUseCase: DropTokenUseCase,
    private val getNotificationSettingsUseCase: GetNotificationSettingsUseCase,
    private val checkLoginUseCase: CheckLoginUseCase,
//    private val loginUseCase: LoginUseCase,
    private val urgentNoticeUseCase: UrgentNoticeUseCase,
    private val getUmacaUseCase: GetUmacaUseCase,
    private val updateLatestLoginValueUseCase: UpdateLatestLoginValueUseCase,
    private val getFavHorseListUseCase: GetFavHorseListUseCase,
    private val getFavJockeyListUseCase: GetFavJockeyListUseCase,
    private val verifyCredentialUseCase: VerifyCredentialUseCase
) : ViewModel() {

    private val _showPopup = MutableLiveData(true)
    val showPopup: LiveData<Boolean> = _showPopup
    private val _showBadge = MutableLiveData(false)
    val showBadge: LiveData<Boolean> = _showBadge
    var prevDateTime: LocalDateTime = LocalDateTime.now(ZoneId.of(Constants.VN_TZ))
    var shouldChangeDate = true
    val settingsMap = mutableMapOf<String, String>()
    val oldMap = mutableMapOf<String, String>()
    private val _started = MutableLiveData(false)
    val started: LiveData<Boolean> = _started

    fun startOrPause() {
        _started.value = _started.value != true
    }

    fun setStartOrPause(newVal: Boolean) {
        _started.value = newVal
    }

    fun setShowPopup(newValue: Boolean) {
        _showPopup.value = newValue
    }

    fun setShowBadge(state: Boolean) {
        _showBadge.value = state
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

    fun getUserInfoLoggedIn(userId: String): LiveData<Resource<BaseResponseUiModel<UserInfoDataUiModel>>> {
        return getUserInfoUseCase.invoke(userId).map {
            Resource(
                it.status,
                it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data =
                        response.data?.let { model ->
                            UserInfoDataUiModel(
                                userId = model.userId,
                                birthday = model.birthday,
                                sex = model.sex,
                                job = model.job,
                                postCode = model.postCode,
                                racingStartYear = model.racingStartYear,
                                serviceType = model.serviceType,
                                regisReason = model.regisReason,
                                dayOff = model.dayOff,
                                email = model.email,
                                iPatId1 = model.iPatId1,
                                iPatPars1 = model.iPatPars1,
                                iPatPass1 = model.iPatPass1,
                                ysnFlg1 = model.ysnFlg1,
                                iPatId2 = model.iPatId2,
                                iPatPars2 = model.iPatPars2,
                                iPatPass2 = model.iPatPass2,
                                ysnFlg2 = model.ysnFlg2,
                                userKbn = model.userKbn
                            )
                        })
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

    fun pushToken(userId: String, tknNumb: String, uToken: String): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return pushTokenUseCase.invoke(listOf(userId, tknNumb, uToken)).map {
            Resource(
                it.status,
                it.data?.let { response ->
                    BaseResponseUiModel(success = response.success, message = response.message, data = response.data)
                },
                it.message
            )
        }
    }

    fun dropToken(userId: String, oldToken: String): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return dropTokenUseCase.invoke(listOf(userId, oldToken)).map {
            Resource(
                it.status,
                it.data?.let { response ->
                    BaseResponseUiModel(success = response.success, message = response.message, data = response.data)
                },
                it.message
            )
        }
    }

    fun checkLogin(userId: String, email: String): LiveData<Resource<BaseResponseUiModel<UserInfoDataUiModel>>> {
        return checkLoginUseCase.invoke(listOf(userId, email)).map {
            Resource(
                it.status,
                it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            UserInfoDataUiModel(
                                userId = model.userId,
                                birthday = model.birthday,
                                sex = model.sex,
                                job = model.job,
                                postCode = model.postCode,
                                racingStartYear = model.racingStartYear,
                                serviceType = model.serviceType,
                                regisReason = model.regisReason,
                                dayOff = model.dayOff,
                                email = model.email,
                                iPatId1 = model.iPatId1,
                                iPatPars1 = model.iPatPars1,
                                iPatPass1 = model.iPatPass1,
                                ysnFlg1 = model.ysnFlg1,
                                iPatId2 = model.iPatId2,
                                iPatPars2 = model.iPatPars2,
                                iPatPass2 = model.iPatPass2,
                                ysnFlg2 = model.ysnFlg2,
                                userKbn = model.userKbn
                            )
                        })
                },
                it.message
            )
        }
    }

//    fun login(userId: String, password: String): LiveData<Resource<BaseResponseUiModel<UserInfoDataUiModel>>> {
//        return loginUseCase.invoke(listOf(userId, password)).map {
//            Resource(status = it.status, message = it.message, data = it.data?.let { response ->
//                BaseResponseUiModel(
//                    success = response.success,
//                    message = response.message,
//                    data = response.data?.let { model ->
//                        UserInfoDataUiModel(
//                            userId = model.userId,
//                            birthday = model.birthday,
//                            sex = model.sex,
//                            job = model.job,
//                            postCode = model.postCode,
//                            racingStartYear = model.racingStartYear,
//                            serviceType = model.serviceType,
//                            regisReason = model.regisReason,
//                            dayOff = model.dayOff,
//                            email = model.email,
//                            iPatId1 = model.iPatId1,
//                            iPatPars1 = model.iPatPars1,
//                            iPatPass1 = model.iPatPass1,
//                            ysnFlg1 = model.ysnFlg1,
//                            iPatId2 = model.iPatId2,
//                            iPatPars2 = model.iPatPars2,
//                            iPatPass2 = model.iPatPass2,
//                            ysnFlg2 = model.ysnFlg2,
//                            userKbn = model.userKbn
//                        )
//                    })
//            })
//        }
//    }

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

    fun updateLatestLoginValue(userId: String): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return updateLatestLoginValueUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { res ->
                    BaseResponseUiModel(success = res.success, message = res.message, data = res.data)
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

    fun checkKeepLogin(email: String, password: String): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return verifyCredentialUseCase.invoke(listOf(email, password)).map {
            Resource(status = it.status, message = it.message, data = it.data?.let { response ->
                BaseResponseUiModel(
                    success = response.success,
                    message = response.message,
                    data = response.data
                )
            })
        }
    }
}