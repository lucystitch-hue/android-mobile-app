package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import javax.inject.Inject

class UpdateEmailUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<Any>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<BaseResponseDomainModel<Any>>> {
        return authenticationRepository.updateEmail(
            userId = params[0],
            newEmail = params[1],
            otpCode = params[2],
            requestId = params[3],
            requestState = params[4])
    }
}