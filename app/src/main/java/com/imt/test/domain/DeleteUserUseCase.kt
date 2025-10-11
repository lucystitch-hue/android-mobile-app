package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import javax.inject.Inject

class DeleteUserUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<String, Resource<BaseResponseDomainModel<Any>>> {
    override fun invoke(params: String): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return authenticationRepository.deleteUser(userId = params)
    }
}