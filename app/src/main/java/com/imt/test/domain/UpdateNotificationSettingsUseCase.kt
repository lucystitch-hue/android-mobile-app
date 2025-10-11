package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.NotificationSettingsParamsDomainModel
import javax.inject.Inject

class UpdateNotificationSettingsUseCase @Inject constructor(private val notificationSettingsRepository: BaseNotificationRepository) :
    LiveDataParametrizedUseCase<NotificationSettingsParamsDomainModel, Resource<BaseResponseDomainModel<Any>>> {

    override fun invoke(params: NotificationSettingsParamsDomainModel): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return notificationSettingsRepository.updateSettings(params)
    }
}