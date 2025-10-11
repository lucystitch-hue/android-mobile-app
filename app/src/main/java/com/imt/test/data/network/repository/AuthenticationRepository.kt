/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.*
import com.imt.test.domain.BaseAuthenticationRepository
import com.imt.test.domain.models.*
import dagger.hilt.android.qualifiers.ApplicationContext

class AuthenticationRepository(
    @ApplicationContext val context: Context,
    private val appService: AppService
) : BaseAuthenticationRepository {
    override fun signUp(params: SignUpParamsDomainModel): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<UserInfoDataDomainModel>, BaseResponse<UserInfoData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<UserInfoData>>> {
                return appService.signUp(
                    SignUpParams(
                        password = params.password,
                        birthday = params.birthday,
                        sex = params.sex,
                        job = params.job,
                        postCode = params.postCode,
                        racingStartYear = params.racingStartYear,
                        serviceType = params.serviceType,
                        regisReason = params.regisReason,
                        dayOff = params.dayOff,
                        email = params.email
                    )
                )
            }

            override fun transform(item: BaseResponse<UserInfoData>): BaseResponseDomainModel<UserInfoDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        UserInfoDataDomainModel(
                            userId = model.userId,
                            birthday = model.birthday,
                            sex = model.sex,
                            job = model.job,
                            postCode = model.postCode,
                            racingStartYear = model.racingStartYear,
                            serviceType = model.serviceType,
                            regisReason = model.regisReason,
                            dayOff = model.dayOff,
                            iPatId1 = model.iPatId1,
                            iPatPars1 = model.iPatPars1,
                            iPatPass1 = model.iPatPass1,
                            ysnFlg1 = model.ysnFlg1,
                            iPatId2 = model.iPatId2,
                            iPatPars2 = model.iPatPars2,
                            iPatPass2 = model.iPatPass2,
                            ysnFlg2 = model.ysnFlg2,
                            email = model.email,
                            userKbn = model.userKbn
                        )
                    }

                )
            }
        }.asLiveData()
    }

    override fun checkEmail(email: String): LiveData<Resource<BaseResponseDomainModel<SignUpDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<SignUpDataDomainModel>, BaseResponse<SignUpData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<SignUpData>>> {
                return appService.checkEmail(mapOf("email" to email))
            }

            override fun transform(item: BaseResponse<SignUpData>): BaseResponseDomainModel<SignUpDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        SignUpDataDomainModel(
                            requestState = model.requestState,
                            factorId = model.factorId,
                            userId = model.userId,
                            requestId = model.requestId
                        )
                    }
                )
            }
        }.asLiveData()
    }

    override fun sendOtp(
        email: String,
    ): LiveData<Resource<BaseResponseDomainModel<SignUpDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<SignUpDataDomainModel>, BaseResponse<SignUpData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<SignUpData>>> {
                val requestBody = mapOf(
                    "email" to email
                )
                return appService.sendOtp(requestBody)
            }

            override fun transform(item: BaseResponse<SignUpData>): BaseResponseDomainModel<SignUpDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        SignUpDataDomainModel(
                            userId = model.userId,
                            requestId = model.requestId,
                            requestState = model.requestState,
                            factorId = model.factorId,
                        )
                    }
                )
            }
        }.asLiveData()
    }

    override fun sendOtpBirthday(
        email: String,
        birthday: String
    ): LiveData<Resource<BaseResponseDomainModel<SignUpDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<SignUpDataDomainModel>, BaseResponse<SignUpData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<SignUpData>>> {
                val requestBody = mapOf(
                    "email" to email,
                    "happyDay" to birthday
                )
                return appService.sendOtp(requestBody)
            }

            override fun transform(item: BaseResponse<SignUpData>): BaseResponseDomainModel<SignUpDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        SignUpDataDomainModel(
                            userId = model.userId,
                            requestId = model.requestId,
                            requestState = model.requestState,
                            factorId = model.factorId,
                        )
                    }
                )
            }
        }.asLiveData()
    }

    override fun checkOtp(
        otpCode: String?,
        userId: String?,
        factorId: String?,
        requestState: String?
    ): LiveData<Resource<BaseResponseDomainModel<CheckOtpDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<CheckOtpDataDomainModel>, BaseResponse<CheckOtpData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<CheckOtpData>>> {
                val requestBody = mapOf(
                    "userId" to userId,
                    "otpCode" to otpCode,
                    "requestId" to factorId,
                    "requestState" to requestState
                )
                return appService.checkOtp(requestBody)
            }

            override fun transform(item: BaseResponse<CheckOtpData>): BaseResponseDomainModel<CheckOtpDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        CheckOtpDataDomainModel(userId = model.userId)
                    }
                )
            }
        }.asLiveData()
    }

    override fun checkOtpNewUser(
        otpCode: String?,
        userId: String?,
        factorId: String?,
        requestState: String?,
        requestId: String?
    ): LiveData<Resource<BaseResponseDomainModel<CheckOtpDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<CheckOtpDataDomainModel>, BaseResponse<CheckOtpData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<CheckOtpData>>> {
                val requestBody = mapOf(
                    "otpCode" to otpCode,
                    "userId" to userId,
                    "factorId" to factorId,
                    "requestState" to requestState,
                    "requestId" to requestId
                )
                return appService.checkOtpNewUser(requestBody)
            }

            override fun transform(item: BaseResponse<CheckOtpData>): BaseResponseDomainModel<CheckOtpDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        CheckOtpDataDomainModel(userId = model.userId)
                    }
                )
            }
        }.asLiveData()
    }

    override fun updateUserInfo(requestParams: UpdateInfoParamsDomainModel): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<UserInfoDataDomainModel>, BaseResponse<UserInfoData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<UserInfoData>>> {
                return appService.updateUserInfo(
                    requestParams.userId ?: "",
                    UpdateInfoParams(
                        birthday = requestParams.birthday,
                        sex = requestParams.sex,
                        job = requestParams.job,
                        postCode = requestParams.postCode,
                        racingStartYear = requestParams.racingStartYear,
                        serviceType = requestParams.serviceType,
                        regisReason = requestParams.regisReason,
                        dayOff = requestParams.dayOff
                    )
                )
            }

            override fun transform(item: BaseResponse<UserInfoData>): BaseResponseDomainModel<UserInfoDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        UserInfoDataDomainModel(
                            userId = model.userId,
                            birthday = model.birthday,
                            sex = model.sex,
                            job = model.job,
                            postCode = model.postCode,
                            racingStartYear = model.racingStartYear,
                            serviceType = model.serviceType,
                            regisReason = model.regisReason,
                            dayOff = model.dayOff,
                            iPatId1 = model.iPatId1,
                            iPatPars1 = model.iPatPars1,
                            iPatPass1 = model.iPatPass1,
                            ysnFlg1 = model.ysnFlg1,
                            iPatId2 = model.iPatId2,
                            iPatPars2 = model.iPatPars2,
                            iPatPass2 = model.iPatPass2,
                            ysnFlg2 = model.ysnFlg2,
                            email = model.email,
                            userKbn = model.userKbn
                        )
                    }
                )
            }
        }
            .asLiveData()
    }

    override fun getUserInfo(userId: String): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<UserInfoDataDomainModel>, BaseResponse<UserInfoData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<UserInfoData>>> {
                return appService.fetchUserInfo(userId)
            }

            override fun transform(item: BaseResponse<UserInfoData>): BaseResponseDomainModel<UserInfoDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        UserInfoDataDomainModel(
                            userId = model.userId,
                            birthday = model.birthday,
                            sex = model.sex,
                            job = model.job,
                            postCode = model.postCode,
                            racingStartYear = model.racingStartYear,
                            serviceType = model.serviceType,
                            regisReason = model.regisReason,
                            dayOff = model.dayOff,
                            email = model.email,
                            iPatId1 = model.iPatId1,
                            iPatPars1 = model.iPatPars1,
                            iPatPass1 = model.iPatPass1,
                            ysnFlg1 = model.ysnFlg1,
                            iPatId2 = model.iPatId2,
                            iPatPars2 = model.iPatPars2,
                            iPatPass2 = model.iPatPass2,
                            ysnFlg2 = model.ysnFlg2,
                            userKbn = model.userKbn
                        )
                    }
                )
            }
        }.asLiveData()
    }

    override fun changePwd(
        userId: String,
        currentPwd: String,
        newPwd: String
    ): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                val requestBody = mapOf(
                    "currentPassword" to currentPwd,
                    "newPassword" to newPwd,
                )
                return appService.changePwd(userId, requestBody)
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data
                )
            }
        }.asLiveData()
    }

    override fun resetPwd(
        userId: String,
        newPwd: String
    ): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                val requestBody = mapOf(
                    "newPassword" to newPwd,
                )
                return appService.resetPwd(userId, requestBody)
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data
                )
            }
        }.asLiveData()
    }

    override fun deleteUser(userId: String): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                return appService.deleteUser(userId)
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data
                )
            }

        }.asLiveData()
    }

    override fun login(
        email: String,
        password: String
    ): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<UserInfoDataDomainModel>, BaseResponse<UserInfoData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<UserInfoData>>> {
                return appService.login(
                    mapOf(
                        "email" to email,
                        "password" to password
                    )
                )
            }

            override fun transform(item: BaseResponse<UserInfoData>): BaseResponseDomainModel<UserInfoDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        UserInfoDataDomainModel(
                            userId = model.userId,
                            birthday = model.birthday,
                            sex = model.sex,
                            job = model.job,
                            postCode = model.postCode,
                            racingStartYear = model.racingStartYear,
                            serviceType = model.serviceType,
                            regisReason = model.regisReason,
                            dayOff = model.dayOff,
                            email = model.email,
                            iPatId1 = model.iPatId1,
                            iPatPars1 = model.iPatPars1,
                            iPatPass1 = model.iPatPass1,
                            ysnFlg1 = model.ysnFlg1,
                            iPatId2 = model.iPatId2,
                            iPatPars2 = model.iPatPars2,
                            iPatPass2 = model.iPatPass2,
                            ysnFlg2 = model.ysnFlg2,
                            userKbn = model.userKbn
                        )

                    }
                )
            }
        }.asLiveData()
    }


    override fun requestChangeEmail(
        userId: String,
        newEmail: String,
        password: String
    ): LiveData<Resource<BaseResponseDomainModel<RequestEmailDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<RequestEmailDomainModel>, BaseResponse<RequestEmail>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<RequestEmail>>> {
                val requestBody = mapOf(
                    "newEmail" to newEmail,
                    "password" to password
                )
                return appService.requestChangeEmail(userId, requestBody)
            }

            override fun transform(item: BaseResponse<RequestEmail>): BaseResponseDomainModel<RequestEmailDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        RequestEmailDomainModel(
                            newEmail = model.newEmail,
                            userId = model.userId
                        )
                    })
            }
        }.asLiveData()
    }

    override fun updateEmail(
        userId: String,
        newEmail: String,
        otpCode: String,
        requestId: String,
        requestState: String
    ): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                val requestBody = mapOf(
                    "newEmail" to newEmail,
                    "otpCode" to otpCode,
                    "requestId" to requestId,
                    "requestState" to requestState,
                )
                return appService.updateEmail(userId, requestBody)
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(success = item.success, message = item.message, data = item.data)
            }
        }.asLiveData()
    }

    override fun checkLogin(
        userId: String,
        email: String
    ): LiveData<Resource<BaseResponseDomainModel<UserInfoDataDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<UserInfoDataDomainModel>, BaseResponse<UserInfoData>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<UserInfoData>>> {
                return appService.checkLogin(userId, mapOf("email" to email))
            }

            override fun transform(item: BaseResponse<UserInfoData>): BaseResponseDomainModel<UserInfoDataDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        UserInfoDataDomainModel(
                            userId = model.userId,
                            birthday = model.birthday,
                            sex = model.sex,
                            job = model.job,
                            postCode = model.postCode,
                            racingStartYear = model.racingStartYear,
                            serviceType = model.serviceType,
                            regisReason = model.regisReason,
                            dayOff = model.dayOff,
                            email = model.email,
                            iPatId1 = model.iPatId1,
                            iPatPars1 = model.iPatPars1,
                            iPatPass1 = model.iPatPass1,
                            ysnFlg1 = model.ysnFlg1,
                            iPatId2 = model.iPatId2,
                            iPatPars2 = model.iPatPars2,
                            iPatPass2 = model.iPatPass2,
                            ysnFlg2 = model.ysnFlg2,
                            userKbn = model.userKbn
                        )
                    }
                )
            }
        }.asLiveData()
    }

    override fun checkChangeEmail(userId: String): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                return appService.checkChangeEmail(userId)
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(success = item.success, message = item.message, data = item.data)
            }

        }.asLiveData()
    }

    override fun checkChangePassword(userId: String): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                return appService.checkChangePass(userId)
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(success = item.success, message = item.message, data = item.data)
            }

        }.asLiveData()
    }

    override fun verifyCredential(
        email: String,
        password: String
    ): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                return appService.checkLogin(
                    mapOf(
                        "email" to email,
                        "password" to password
                    )
                )
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(success = item.success, message = item.message, data = item.data)
            }
        }.asLiveData()
    }

    override fun updateLatestLoginValue(userId: String): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                return appService.updateLatestLoginValue(
                    mapOf("userId" to userId)
                )
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(success = item.success, message = item.message, data = item.data)
            }

        }.asLiveData()
    }

}
