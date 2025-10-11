package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.RaceDomainModel
import javax.inject.Inject

class DummyDetailUseCase @Inject constructor(private val dummyRepository: BaseDummyRepository) :
    LiveDataParametrizedUseCase<Int, Resource<RaceDomainModel>> {
    override fun invoke(params: Int): LiveData<Resource<RaceDomainModel>> {
        return dummyRepository.getDummy(params)
    }
}