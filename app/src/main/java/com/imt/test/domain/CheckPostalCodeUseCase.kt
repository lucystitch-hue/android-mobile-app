package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.CheckPostalCodeResponseDomainModel
import javax.inject.Inject

class CheckPostalCodeUseCase @Inject constructor(private val postalCodeRepository: BasePostalCodeRepository) :
    LiveDataParametrizedUseCase<
            String, Resource<CheckPostalCodeResponseDomainModel>> {
    override fun invoke(params: String): LiveData<out Resource<CheckPostalCodeResponseDomainModel>> {
        return postalCodeRepository.checkPostalCode(params)
    }
}