package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.NotificationDomainModel
import javax.inject.Inject

class MarkAllNotificationsAsReadUseCase @Inject constructor(private val notificationRepository: BaseNotificationRepository) :
    LiveDataParametrizedUseCase<String, Resource<BaseResponseDomainModel<List<NotificationDomainModel>>>> {
    override fun invoke(params: String): LiveData<out Resource<BaseResponseDomainModel<List<NotificationDomainModel>>>> {
        return notificationRepository.markAllAsRead(params)
    }
}