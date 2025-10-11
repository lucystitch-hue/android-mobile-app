package com.imt.test.ui.profile.change_email

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.VerifyCredentialUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ChangeEmailViewModel @Inject constructor(
    private val verifyCredentialUseCase: VerifyCredentialUseCase
) : BaseViewModel() {

    fun verifyPass(email: String, password: String): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return verifyCredentialUseCase.invoke(listOf(email, password)).map {
            Resource(status = it.status, message = it.message, data = it.data?.let { response ->
                BaseResponseUiModel(
                    success = response.success,
                    message = response.message,
                    data = response.data
                )
            })
        }
    }
}