package com.imt.test.ui.profile.change_password

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.CheckOtpUseCase
import com.imt.test.domain.SendOtpUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.SendOtpDataUiModel
import javax.inject.Inject

class VerifyPasswordViewModel @Inject constructor(
    private val sendOtpUseCase: SendOtpUseCase,
    private val checkOtpUseCase: CheckOtpUseCase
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

//    fun verifyMfaCode(
//        otpCode: String,
//        signUpDataUiModel: SignUpDataUiModel
//    ): LiveData<Resource<BaseResponseUiModel<CheckOtpDataUiModel>>> {
//        return checkOtpUseCase.invoke(
//            listOf(
//                otpCode,
//                signUpDataUiModel.userId,
//                signUpDataUiModel.factorId,
//                signUpDataUiModel.requestState
//            )
//        ).map {
//            Resource(
//                status = it.status,
//                data = it.data?.let { response ->
//                    BaseResponseUiModel(
//                        success = response.success,
//                        message = response.message,
//                        data = response.data?.let { model -> CheckOtpDataUiModel(userId = model.userId) }
//
//                    )
//                },
//                message = it.message
//            )
//        }
//    }
}