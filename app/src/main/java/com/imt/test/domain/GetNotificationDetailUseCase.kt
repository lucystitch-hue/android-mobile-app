package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.NotificationDomainModel
import javax.inject.Inject

class GetNotificationDetailUseCase @Inject constructor(private val notificationRepository: BaseNotificationRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<NotificationDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<BaseResponseDomainModel<NotificationDomainModel>>> {
        return notificationRepository.getNotificationDetail(userId = params[0], messageCode = params[1])
    }

}