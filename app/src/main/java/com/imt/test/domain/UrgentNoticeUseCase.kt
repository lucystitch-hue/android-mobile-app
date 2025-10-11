package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.UrgentNoticeDomainModel
import com.imt.test.domain.models.UrgentNoticeModelDomainModel
import javax.inject.Inject

class UrgentNoticeUseCase @Inject constructor(private val urgentNoticeRepository: BaseUrgentNotice) :
    LiveDataUseCase<Resource<UrgentNoticeModelDomainModel>> {
    override fun invoke(): LiveData<Resource<UrgentNoticeModelDomainModel>> {
        return urgentNoticeRepository.getUrgentNotice()
    }
}