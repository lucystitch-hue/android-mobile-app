package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.NotificationSettingsDomainModel
import javax.inject.Inject

class GetNotificationSettingsUseCase @Inject constructor(private val notificationSettingsRepository: BaseNotificationRepository) :
    LiveDataParametrizedUseCase<String, Resource<BaseResponseDomainModel<NotificationSettingsDomainModel>>> {

    override fun invoke(params: String): LiveData<Resource<BaseResponseDomainModel<NotificationSettingsDomainModel>>> {
        return notificationSettingsRepository.getSettings(params)
    }
}