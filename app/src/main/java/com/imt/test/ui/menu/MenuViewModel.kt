package com.imt.test.ui.menu

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.GetLatestEventDateUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.LatestEventDateUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val getLatestEventDateUseCase: GetLatestEventDateUseCase
) : BaseViewModel() {
    private val _scrollEnabled = MutableLiveData(true)
    val scrollEnabled: LiveData<Boolean> = _scrollEnabled

    fun getLatestEventDate(): LiveData<Resource<BaseResponseUiModel<LatestEventDateUiModel>>> {
        return getLatestEventDateUseCase.invoke().map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            LatestEventDateUiModel(
                                latestEventDate = model.latestEventDate
                            )
                        }
                    )
                },
                message = it.message
            )
        }
    }

    fun setScrollEnabled(newVal: Boolean) {
        _scrollEnabled.value = newVal
    }
}