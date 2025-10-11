package com.imt.test.data.network.models

data class UserInfo(
    val siteUserId: String ="",
    val parsNo: String,
    val pinCode: String,

    // Club TEST
    val cjnCode: String?
)
