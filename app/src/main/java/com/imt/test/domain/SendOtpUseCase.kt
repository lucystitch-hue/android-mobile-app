package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.SignUpDataDomainModel
import javax.inject.Inject

class SendOtpUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<String, Resource<BaseResponseDomainModel<SignUpDataDomainModel>>> {
    override fun invoke(params: String): LiveData<out Resource<BaseResponseDomainModel<SignUpDataDomainModel>>> {
        return authenticationRepository.sendOtp(params)
    }
}

class SendOtpUseCaseBirthDay @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<SignUpDataDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<BaseResponseDomainModel<SignUpDataDomainModel>>> {
        return authenticationRepository.sendOtpBirthday(email = params[0], birthday = params[1])
    }
}