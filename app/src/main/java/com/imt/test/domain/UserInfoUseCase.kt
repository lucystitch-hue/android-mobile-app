package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.UserInfoDataDomainModel
import com.imt.test.domain.models.UserInfoDomainModel
import javax.inject.Inject

class UserInfoUseCase @Inject constructor(private val userInfoRepository: BaseUserInfoRepository) :
    LiveDataParametrizedUseCase<String, Resource<List<UserInfoDomainModel>>> {
    override fun invoke(params: String): LiveData<Resource<List<UserInfoDomainModel>>> {
        return userInfoRepository.getUserInfo(params)
    }
}

class UserInfoLoggedInUseCase @Inject constructor(private val baseAuthenticationRepository: BaseAuthenticationRepository) :
    LiveDataParametrizedUseCase<String, Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
    override fun invoke(params: String): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
        return baseAuthenticationRepository.getUserInfo(params)
    }
}

class PushTokenUseCase @Inject constructor(private val fcmRepository: BaseFcmRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<Any>>> {
    override fun invoke(params: List<String>): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return fcmRepository.pushFcmToken(userId = params[0], tknNum = params[1], uToken = params[2])
    }
}

class DropTokenUseCase @Inject constructor(private val fcmRepository: BaseFcmRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<Any>>> {
    override fun invoke(params: List<String>): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return fcmRepository.dropFcmToken(userId = params[0], uToken = params[1])
    }
}