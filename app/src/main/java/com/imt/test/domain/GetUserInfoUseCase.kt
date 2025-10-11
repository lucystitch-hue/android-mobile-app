package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.UserInfoDataDomainModel
import javax.inject.Inject

class GetUserInfoUseCase @Inject constructor(private val authenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<String, Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
    override fun invoke(params: String): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
        return authenticationRepository.getUserInfo(params)
    }
}