package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.PasswordDomainModel
import javax.inject.Inject

class ChangePasswordUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<Any>>> {
    override fun invoke(params: List<String>): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return authenticationRepository.changePwd(
            userId = params[0],
            currentPwd = params[1],
            newPwd = params[2]
        )
    }
}