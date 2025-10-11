package com.imt.test.ui.models

data class UserInfoModel(
    val siteUserId: String="",
    val parsNo: String,
    val pinCode: String,

    // Club TEST
    val cjnCode: String?
): UiModel
data class UserInfoSkipLoginModel(
    val siteUserId: String="",
    val parsNo: String,
    val pinCode: String,
    val flag: String
): UiModel
