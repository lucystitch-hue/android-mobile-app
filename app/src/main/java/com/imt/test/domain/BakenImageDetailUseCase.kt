package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BakenImageDomainModel
import javax.inject.Inject

class BakenImageDetailUseCase @Inject constructor(private val bakenImageRepository: BaseBakenImageRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BakenImageDomainModel>> {
    override fun invoke(params: List<String>): LiveData<Resource<BakenImageDomainModel>> {
        return bakenImageRepository.getBakenImageById(userId = params[0], bakenId = params[1])
    }
}