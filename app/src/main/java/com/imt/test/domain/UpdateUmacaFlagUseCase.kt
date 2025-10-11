package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import javax.inject.Inject

class UpdateUmacaFlagUseCase @Inject constructor(private val ipatRepository: BaseIpatRepository) :
    LiveDataParametrizedUseCase<Int, Resource<BaseResponseDomainModel<Any>>> {
    override fun invoke(params: Int): LiveData<out Resource<BaseResponseDomainModel<Any>>> {
        return ipatRepository.updateUmacaFlag(params)
    }
}