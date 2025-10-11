package com.imt.test.ui.authentication.confirmationCode

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.*
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.CheckOtpDataUiModel
import com.imt.test.ui.models.SignUpDataUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ConfirmationCodeViewModel @Inject constructor(
    private val checkOtpUseCase: CheckOtpUseCase,
    private val checkOtpNewUserUseCase: CheckOtpNewUserUseCase,
    private val sendOtpUseCase: SendOtpUseCase,
    private val checkEmailUseCase: CheckEmailUseCase,
    private val sendOtpUseCaseBirthDay: SendOtpUseCaseBirthDay
) :
    BaseViewModel() {

    fun verifyMfaCode(
        otpCode: String,
        signUpDataUiModel: SignUpDataUiModel
    ): LiveData<Resource<BaseResponseUiModel<CheckOtpDataUiModel>>> {
        return checkOtpUseCase.invoke(
            listOf(
                otpCode,
                signUpDataUiModel.userId,
                signUpDataUiModel.factorId,
                signUpDataUiModel.requestState,
                signUpDataUiModel.requestId
            )
        ).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model -> CheckOtpDataUiModel(userId = model.userId) }

                    )
                },
                message = it.message
            )
        }
    }

    fun checkOtpNewUser(
        otpCode: String,
        signUpDataUiModel: SignUpDataUiModel
    ): LiveData<Resource<BaseResponseUiModel<CheckOtpDataUiModel>>> {
        return checkOtpNewUserUseCase.invoke(
            listOf(
                otpCode,
                signUpDataUiModel.userId,
                signUpDataUiModel.factorId,
                signUpDataUiModel.requestState,
                signUpDataUiModel.requestId
            )
        ).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model -> CheckOtpDataUiModel(userId = model.userId) }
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

    fun sendOtpBirthday(email: String, birthday: String): LiveData<Resource<BaseResponseUiModel<SignUpDataUiModel>>> {
        return sendOtpUseCaseBirthDay.invoke(listOf(email, birthday)).map {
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