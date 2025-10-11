package com.imt.test.ui.authentication.login

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.common.util.Utils
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.*
import com.imt.test.ui.models.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userInfoUseCase: UserInfoUseCase,
    private val dropTokenUseCase: DropTokenUseCase,
    private val loginUseCase: LoginUseCase,
    private val state: SavedStateHandle,
    private val checkLoginUseCase: CheckLoginUseCase,
    private val urgentNoticeUseCase: UrgentNoticeUseCase
) : BaseViewModel() {

    var progress = 0f

    fun getUserInfo(context: Context, id: String): LiveData<Resource<List<UserInfoModel>>> {
        return userInfoUseCase.invoke(id).map {
            Resource(
                it.status, it.data?.map { user ->
                    Utils.saveUserInfo(context, user)
                    UserInfoModel(
                        siteUserId = user.siteUserId,
                        parsNo = user.parsNo,
                        pinCode = user.pinCode,
                        cjnCode = user.cjnCode
                    )
                }, it.message
            )
        }
    }

    fun login(email: String, password: String): LiveData<Resource<BaseResponseUiModel<UserInfoDataUiModel>>> {
        return loginUseCase.invoke(listOf(email, password)).map {
            Resource(status = it.status, message = it.message, data = it.data?.let { response ->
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
            })
        }
    }

//    fun checkLogin(): LiveData<Resource<BaseResponseUiModel<UserInfoDataUiModel>>> {
//        return checkLoginUseCase.invoke().map {
//            Resource(
//                it.status,
//                it.data?.let { response ->
//                    BaseResponseUiModel(
//                        success = response.success,
//                        message = response.message,
//                        data = response.data?.let { model ->
//                            UserInfoDataUiModel(
//                                userId = model.userId,
//                                birthday = model.birthday,
//                                sex = model.sex,
//                                job = model.job,
//                                postCode = model.postCode,
//                                racingStartYear = model.racingStartYear,
//                                serviceType = model.serviceType,
//                                regisReason = model.regisReason,
//                                dayOff = model.dayOff,
//                                email = model.email,
//                                iPatId1 = model.iPatId1,
//                                iPatPars1 = model.iPatPars1,
//                                iPatPass1 = model.iPatPass1,
//                                ysnFlg1 = model.ysnFlg1,
//                                iPatId2 = model.iPatId2,
//                                iPatPars2 = model.iPatPars2,
//                                iPatPass2 = model.iPatPass2,
//                                ysnFlg2 = model.ysnFlg2,
//                                userKbn = model.userKbn
//                            )
//                        })
//                },
//                it.message
//            )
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
}