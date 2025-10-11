package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.LatestEventDateDomainModel
import javax.inject.Inject

class GetLatestEventDateUseCase @Inject constructor(private val currentRaceRepository: BaseCurrentRaceRepository) :
    LiveDataUseCase<Resource<BaseResponseDomainModel<LatestEventDateDomainModel>>> {
    override fun invoke(): LiveData<Resource<BaseResponseDomainModel<LatestEventDateDomainModel>>> {
        return currentRaceRepository.getLatestEventDate()
    }
}