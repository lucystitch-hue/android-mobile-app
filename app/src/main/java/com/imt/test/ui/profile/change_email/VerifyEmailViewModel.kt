package com.imt.test.ui.profile.change_email

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.RequestChangeEmailUseCase
import com.imt.test.domain.SendOtpUseCase
import com.imt.test.domain.UpdateEmailUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.RequestEmailUiModel
import com.imt.test.ui.models.SendOtpDataUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
@HiltViewModel
class VerifyEmailViewModel @Inject constructor(
    private val sendOtpUseCase: SendOtpUseCase,
    private val requestChangeEmailUseCase: RequestChangeEmailUseCase,
    private val updateEmailUseCase: UpdateEmailUseCase
) : BaseViewModel() {
    fun sendOtp(email: String): LiveData<Resource<BaseResponseUiModel<SendOtpDataUiModel>>> {
        return sendOtpUseCase.invoke(email).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            SendOtpDataUiModel(
                                userId = model.userId,
                                requestId = model.requestId,
                                requestState = model.requestState
                            )
                        })
                },
                message = it.message
            )
        }
    }
    fun requestEmail(
        userId: String,
        newEmail: String
    ): LiveData<Resource<BaseResponseUiModel<RequestEmailUiModel>>> {
        return requestChangeEmailUseCase.invoke(
            listOf(
                userId,
                newEmail,
            )
        ).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            RequestEmailUiModel(
                                userId = model.userId,
                                newEmail = model.newEmail
                            )
                        }
                    )
                },
                message = it.message
            )
        }
    }

    fun updateEmail(
        userId: String,
        newEmail: String,
        otpCode: String,
        requestId: String,
        requestState: String
    ): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return updateEmailUseCase.invoke(
            listOf(
                userId,
                newEmail,
                otpCode,
                requestId,
                requestState,
            )
        ).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data,
                    )
                },
                message = it.message
            )
        }
    }

}