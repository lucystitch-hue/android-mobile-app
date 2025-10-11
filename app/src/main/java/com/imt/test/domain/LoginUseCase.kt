package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.UserInfoDataDomainModel
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
        return authenticationRepository.login(email = params[0], password = params[1])
    }
}