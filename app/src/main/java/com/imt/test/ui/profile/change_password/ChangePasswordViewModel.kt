package com.imt.test.ui.profile.change_password

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.ChangePasswordUseCase
import com.imt.test.domain.SendOtpUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.SignUpDataUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val changePasswordUseCase: ChangePasswordUseCase,
    private val sendOtpUseCase: SendOtpUseCase
) : BaseViewModel() {
    fun changePwd(
        userId: String,
        currentPwd: String,
        newPwd: String,
    ): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return changePasswordUseCase.invoke(
            listOf(
                userId,
                currentPwd,
                newPwd,
            )
        ).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data
                    )
                },
                message = it.message
            )
        }
    }

    fun sendOtp(email: String): LiveData<Resource<BaseResponseUiModel<SignUpDataUiModel>>> {
        return sendOtpUseCase.invoke(email).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            SignUpDataUiModel(
                                userId = model.userId,
                                requestId = model.requestId,
                                requestState = model.requestState,
                                factorId = model.factorId,
                                email = ""
                            )
                        }
                    )
                }
            )
        }
    }
}