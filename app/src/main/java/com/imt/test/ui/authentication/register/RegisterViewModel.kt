package com.imt.test.ui.authentication.register

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.CheckEmailUseCase
import com.imt.test.domain.SendOtpUseCase
import com.imt.test.domain.UrgentNoticeUseCase
import com.imt.test.ui.models.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val checkEmailUseCase: CheckEmailUseCase,
    private val sendOtpUseCase: SendOtpUseCase,
    private val urgentNoticeUseCase: UrgentNoticeUseCase
) : BaseViewModel() {
    fun checkEmail(email: String): LiveData<Resource<BaseResponseUiModel<SignUpDataUiModel>>> {
        return checkEmailUseCase.invoke(email).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { user ->
                            SignUpDataUiModel(
                                userId = user.userId,
                                factorId = user.factorId,
                                requestState = user.requestState,
                                email = email,
                                requestId = user.requestId
                            )
                        })
                },
                message = it.message
            )
        }
    }

    fun sendOtp(email: String): LiveData<Resource<BaseResponseUiModel<SendOtpDataUiModel>>> {
        return sendOtpUseCase.invoke(email).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { user ->
                            SendOtpDataUiModel(
                                userId = user.userId,
                                requestId = user.requestId,
                                requestState = user.requestState
                            )
                        })
                },
                message = it.message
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