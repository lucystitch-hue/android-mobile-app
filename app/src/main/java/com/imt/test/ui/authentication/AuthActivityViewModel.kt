package com.imt.test.ui.authentication

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.UrgentNoticeUseCase
import com.imt.test.ui.models.Sys01UiModel
import com.imt.test.ui.models.UrgentNoticeModelUiModel
import com.imt.test.ui.models.UrgentNoticeUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthActivityViewModel @Inject constructor(
    private val urgentNoticeUseCase: UrgentNoticeUseCase,
) : ViewModel() {

    private val _isShowingDialog = MutableLiveData(false)
    val isShowingDiaLog: LiveData<Boolean> = _isShowingDialog

    fun setDialogState(showing: Boolean) {
        _isShowingDialog.value = showing
    }

    fun getUrgentNotice(): LiveData<Resource<UrgentNoticeModelUiModel>> {
        return urgentNoticeUseCase.invoke().map {
            Resource(
                it.status,
                it.data?.let { response ->
                    UrgentNoticeModelUiModel(
                        aysy02 = response.aysy02?.map { mo ->
                            UrgentNoticeUiModel(
                                id = mo?.id,
                                caption = mo?.caption,
                                title = mo?.title,
                                info = mo?.info,
                                hyojiStart = mo?.hyojiStart,
                                hyojiEnd = mo?.hyojiEnd,
                                yukoFlg = mo?.yukoFlg,
                            )
                        },
                        aysy01 = response.aysy01?.map { sys ->
                            Sys01UiModel(
                                sys01keycode = sys?.sys01keycode,
                                sys01name = sys?.sys01name,
                                sys01value = sys?.sys01value,
                                sys01memo = sys?.sys01memo,
                            )
                        },
                    )
                },
                it.message
            )
        }
    }
}