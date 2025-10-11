package com.imt.test.ui.profile.umaca

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.GetUmacaUseCase
import com.imt.test.domain.SaveUmacaUseCase
import com.imt.test.domain.UpdateUmacaFlagUseCase
import com.imt.test.domain.models.UmacaDomainModel
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.UmacaUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UmacaInfoViewModel @Inject constructor(
    private val updateUmacaFlagUseCase: UpdateUmacaFlagUseCase,
    private val saveUmacaUseCase: SaveUmacaUseCase,
    private val getUmacaUseCase: GetUmacaUseCase
) : BaseViewModel() {

    private val _umacaInfo = MutableLiveData<UmacaUiModel?>()
    val umacaInfo: LiveData<UmacaUiModel?> = _umacaInfo

    fun updateUmacaFlag(flag: Int): LiveData<Resource<BaseResponseUiModel<Any>>> {
        return updateUmacaFlagUseCase.invoke(flag).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data
                    )
                }
            )
        }
    }

    fun saveUmaca(userId: String, item: UmacaUiModel) {
        viewModelScope.launch(Dispatchers.IO) {
            saveUmacaUseCase.invoke(
                userId,
                UmacaDomainModel(
                    accountNo = item.accountNo,
                    birthday = item.birthday,
                    pin = item.pin,
                    isSelected = item.isSelected
                )
            )
        }
    }

    suspend fun getUmaca(userId: String): UmacaUiModel? {
        val result = getUmacaUseCase.invoke(userId)
        result?.let {
            return UmacaUiModel(
                accountNo = it.accountNo, birthday = it.birthday, pin = it.pin, isSelected = it.isSelected
            )
        } ?: run {
            return null
        }
    }
}