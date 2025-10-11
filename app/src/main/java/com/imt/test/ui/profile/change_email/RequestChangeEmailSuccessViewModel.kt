package com.imt.test.ui.profile.change_email

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.RequestChangeEmailUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.RequestEmailUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RequestChangeEmailSuccessViewModel @Inject constructor(
    private val requestChangeEmailUseCase: RequestChangeEmailUseCase
) : BaseViewModel() {

    fun requestEmail(
        userId: String,
        newEmail: String,
        password: String
    ): LiveData<Resource<BaseResponseUiModel<RequestEmailUiModel>>> {
        return requestChangeEmailUseCase.invoke(
            listOf(
                userId,
                newEmail,
                password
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
}