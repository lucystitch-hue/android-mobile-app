package com.imt.test.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.CheckChangeEmailUseCase
import com.imt.test.domain.CheckChangePasswordUseCase
import com.imt.test.domain.GetUmacaUseCase
import com.imt.test.domain.SendOtpUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.SendOtpDataUiModel
import com.imt.test.ui.models.UmacaUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sendOtpUseCase: SendOtpUseCase,
    private val checkChangeEmailUseCase: CheckChangeEmailUseCase,
    private val checkChangePasswordUseCase: CheckChangePasswordUseCase,
    private val getUmacaUseCase: GetUmacaUseCase
) : BaseViewModel() {

    fun sendOtp(email: String): LiveData<Resource<BaseResponseUiModel<SendOtpDataUiModel>>> {
        return sendOtpUseCase.invoke(email).map {
            Resource(
                status = it.status, data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            SendOtpDataUiModel(
                                userId = model.userId, requestId = model.requestId, requestState = model.requestState
                            )
                        })
                }, message = it.message
            )
        }
    }

    fun checkChangeEmail(userId: String): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return checkChangeEmailUseCase.invoke(userId).map {
            Resource(status = it.status, message = it.message, data = it.data?.let { response ->
                BaseResponseUiModel(
                    success = response.success, message = response.message, data = response.data
                )
            })
        }
    }

    fun checkChangePassword(userId: String): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return checkChangePasswordUseCase.invoke(userId).map {
            Resource(status = it.status, message = it.message, data = it.data?.let { response ->
                BaseResponseUiModel(
                    success = response.success, message = response.message, data = response.data
                )
            })
        }
    }

    suspend fun getUmaca(userId: String): UmacaUiModel? {
        val job = viewModelScope.async(Dispatchers.IO) {
            return@async getUmacaUseCase.invoke(userId)
        }
        return job.await()?.let {
            UmacaUiModel(
                accountNo = it.accountNo, birthday = it.birthday, pin = it.pin, isSelected = it.isSelected
            )
        }
    }
}