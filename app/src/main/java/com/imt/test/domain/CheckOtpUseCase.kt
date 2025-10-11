package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.CheckOtpDataDomainModel
import javax.inject.Inject

class CheckOtpUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<List<String?>, Resource<BaseResponseDomainModel<CheckOtpDataDomainModel>>> {
    override fun invoke(params: List<String?>): LiveData<out Resource<BaseResponseDomainModel<CheckOtpDataDomainModel>>> {
        return authenticationRepository.checkOtp(
            otpCode = params[0],
            userId = params[1],
            factorId = params[2],
            requestState = params[3],
        )
    }
}

class CheckOtpNewUserUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<List<String?>, Resource<BaseResponseDomainModel<CheckOtpDataDomainModel>>> {
    override fun invoke(params: List<String?>): LiveData<out Resource<BaseResponseDomainModel<CheckOtpDataDomainModel>>> {
        return authenticationRepository.checkOtpNewUser(
            otpCode = params[0],
            userId = params[1],
            factorId = params[2],
            requestState = params[3],
            requestId = params[4]
        )
    }
}