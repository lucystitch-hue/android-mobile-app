package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.RequestEmailDomainModel
import javax.inject.Inject

class RequestChangeEmailUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<RequestEmailDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<BaseResponseDomainModel<RequestEmailDomainModel>>> {
        return authenticationRepository.requestChangeEmail(
            userId = params[0],
            newEmail = params[1],
            password = params[2]
        )
    }
}