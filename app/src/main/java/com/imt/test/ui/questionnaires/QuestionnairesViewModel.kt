package com.imt.test.ui.questionnaires

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.UrgentNoticeUseCase
import com.imt.test.ui.models.Sys01UiModel
import com.imt.test.ui.models.UrgentNoticeModelUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class QuestionnairesViewModel @Inject constructor(private val sysEnvUseCase: UrgentNoticeUseCase) : BaseViewModel() {

    fun getAysy01(): LiveData<Resource<UrgentNoticeModelUiModel>> {
        return sysEnvUseCase.invoke().map {
            Resource(
                it.status,
                it.data?.let { response ->
                    UrgentNoticeModelUiModel(
                        aysy02 = null,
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