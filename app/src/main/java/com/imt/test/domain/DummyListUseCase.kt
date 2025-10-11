package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.RaceDomainModel
import javax.inject.Inject

class DummyListUseCase @Inject constructor(private val dummyRepository: BaseDummyRepository) :
    LiveDataUseCase<Resource<List<RaceDomainModel>>> {
    override fun invoke(): LiveData<Resource<List<RaceDomainModel>>> {
        return dummyRepository.getAllDummy()
    }
}