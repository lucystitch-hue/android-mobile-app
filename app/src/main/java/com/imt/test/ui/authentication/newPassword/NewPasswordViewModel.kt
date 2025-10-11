package com.imt.test.ui.authentication.newPassword

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.ResetPasswordUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NewPasswordViewModel @Inject constructor(
    private val resetPasswordUseCase: ResetPasswordUseCase
) : BaseViewModel() {
    fun resetPwd(
        userId: String,
        newPwd: String,
    ): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return resetPasswordUseCase.invoke(
            listOf(
                userId,
                newPwd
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
}