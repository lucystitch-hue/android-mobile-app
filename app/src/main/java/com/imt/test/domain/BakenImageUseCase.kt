package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BakenImageDomainModel
import com.imt.test.ui.models.ParamsRegistImage
import javax.inject.Inject

class RegistBakenImageUseCase @Inject constructor(private val bakenImageRepository: BaseBakenImageRepository) :
    LiveDataParametrizedUseCase<ParamsRegistImage, Resource<BakenImageDomainModel>> {
    override fun invoke(params: ParamsRegistImage): LiveData<Resource<BakenImageDomainModel>> {
        return bakenImageRepository.registBakenImage(params.userId,params.qrData)
    }
}