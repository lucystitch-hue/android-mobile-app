package com.imt.test.ui.profile.app_withdrawal

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.DeleteUserUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AppWithdrawalViewModel @Inject constructor(private val deleteUserUseCase: DeleteUserUseCase) :
    BaseViewModel() {

    fun deleteUser(userId: String): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return deleteUserUseCase.invoke(userId).map {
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