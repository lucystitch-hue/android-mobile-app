package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.CountNotificationDomainModel
import javax.inject.Inject

class CountNotificationUseCase
@Inject constructor(private val countNotiRepository: BaseNotificationRepository) :
    LiveDataParametrizedUseCase<String, Resource<BaseResponseDomainModel<CountNotificationDomainModel>>> {
    override fun invoke(params: String): LiveData<Resource<BaseResponseDomainModel<CountNotificationDomainModel>>> {
        return countNotiRepository.countNotification(params)
    }
}