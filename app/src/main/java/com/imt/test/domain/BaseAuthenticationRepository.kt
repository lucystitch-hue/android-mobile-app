package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.*

interface BaseAuthenticationRepository : BaseRepository {
    fun signUp(params: SignUpParamsDomainModel): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>>

    fun checkEmail(email: String): LiveData<Resource<BaseResponseDomainModel<SignUpDataDomainModel>>>
    fun sendOtp(email: String): LiveData<Resource<BaseResponseDomainModel<SignUpDataDomainModel>>>
    fun sendOtpBirthday(
        email: String,
        birthday: String
    ): LiveData<Resource<BaseResponseDomainModel<SignUpDataDomainModel>>>

    fun checkOtp(
        otpCode: String?,
        userId: String?,
        factorId: String?,
        requestState: String?
    ): LiveData<Resource<BaseResponseDomainModel<CheckOtpDataDomainModel>>>

    fun checkOtpNewUser(
        otpCode: String?,
        userId: String?,
        factorId: String?,
        requestState: String?,
        requestId: String?
    ): LiveData<Resource<BaseResponseDomainModel<CheckOtpDataDomainModel>>>

    fun updateUserInfo(
        requestParams: UpdateInfoParamsDomainModel
    ): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>>

    fun getUserInfo(userId: String): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>>
    fun deleteUser(userId: String): LiveData<Resource<BaseResponseDomainModel<Any>>>
    fun changePwd(
        userId: String,
        currentPwd: String,
        newPwd: String
    ): LiveData<Resource<BaseResponseDomainModel<Any>>>

    fun resetPwd(
        userId: String,
        newPwd: String
    ): LiveData<Resource<BaseResponseDomainModel<Any>>>

    fun login(email: String, password: String): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>>
    fun requestChangeEmail(
        userId: String,
        newEmail: String,
        password: String
    ): LiveData<Resource<BaseResponseDomainModel<RequestEmailDomainModel>>>

    fun updateEmail(
        userId: String,
        newEmail: String,
        otpCode: String,
        requestId: String,
        requestState: String
    ): LiveData<Resource<BaseResponseDomainModel<Any>>>

    fun checkLogin(userId: String, email: String): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>>

    fun checkChangeEmail(userId: String): LiveData<Resource<BaseResponseDomainModel<Any>>>
    fun checkChangePassword(userId: String): LiveData<Resource<BaseResponseDomainModel<Any>>>

    fun verifyCredential(email: String, password: String): LiveData<Resource<BaseResponseDomainModel<Any>>>

    fun updateLatestLoginValue(userId: String): LiveData<Resource<BaseResponseDomainModel<Any>>>
}