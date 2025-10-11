package com.imt.test.ui.profile.send_otp

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.SendOtpUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.SendOtpDataUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SendOtpViewModel @Inject constructor(
    private val sendOtpUseCase: SendOtpUseCase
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
}