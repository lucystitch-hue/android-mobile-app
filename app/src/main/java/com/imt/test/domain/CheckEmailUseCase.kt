package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.SignUpDataDomainModel
import javax.inject.Inject

class CheckEmailUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<String, Resource<BaseResponseDomainModel<SignUpDataDomainModel>>> {
    override fun invoke(params: String): LiveData<out Resource<BaseResponseDomainModel<SignUpDataDomainModel>>> {
        return authenticationRepository.checkEmail(params)
    }
}