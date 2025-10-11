package com.imt.test.data.network.models


data class LoginInfoData(
    val expiresIn: String,
    val birthday: String,
    val serviceType: String?,
    val dayOff: String?,
    val iPatId1: String? = null,
    val iPatId2: String? = null,
    val sex: String,
    val userId: String,
    val regisReason: String?,
    val racingStartYear: String,
    val iPatPass2: String? = null,
    val iPatPass1: String? = null,
    val iPatPars2: String? = null,
    val iPatPars1: String? = null,
    val postCode: String,
    val ysnFlg1: String? = null,
    val ysnFlg2: String? = null,
    val job: String,
    val email: String? = null,
)

data class UserInfoData(
    val birthday: String?,
    val serviceType: String?,
    val dayOff: String?,
    val iPatId1: String? = null,
    val iPatId2: String? = null,
    val sex: String?,
    val userId: String?,
    val regisReason: String?,
    val racingStartYear: String?,
    val iPatPass2: String? = null,
    val iPatPass1: String? = null,
    val iPatPars2: String? = null,
    val iPatPars1: String? = null,
    val postCode: String?,
    val ysnFlg1: String? = null,
    val ysnFlg2: String? = null,
    val job: String?,
    val email: String? = null,
    val userKbn: String? = null
)

data class UpdateInfoParams(
    val birthday: String?,
    val sex: String?,
    val job: String?,
    val postCode: String?,
    val racingStartYear: String?,
    val serviceType: String?,
    val regisReason: String?,
    val dayOff: String?
)

data class SignUpParams(
    val password: String?,
    val birthday: String?,
    val sex: String?,
    val job: String?,
    val postCode: String?,
    val racingStartYear: String?,
    val serviceType: String?,
    val regisReason: String?,
    val dayOff: String?,
    val email: String?
)