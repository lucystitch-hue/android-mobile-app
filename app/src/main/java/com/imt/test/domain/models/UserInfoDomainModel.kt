package com.imt.test.domain.models

data class UserInfoDomainModel (
    val siteUserId: String ="",
    val parsNo: String,
    val pinCode: String,

    // Club TEST
    val cjnCode: String?
) : DomainModel