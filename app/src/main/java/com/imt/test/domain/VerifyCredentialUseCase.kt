package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import javax.inject.Inject

class VerifyCredentialUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<Any>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<BaseResponseDomainModel<Any>>> {
        return authenticationRepository.verifyCredential(email = params[0], password = params[1])
    }
}