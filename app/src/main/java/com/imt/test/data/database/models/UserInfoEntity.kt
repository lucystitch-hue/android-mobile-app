package com.imt.test.data.database.models

import androidx.room.Entity

@Entity(primaryKeys = ["siteUserId", "parsNo"])
data class UserInfoEntity(
    val siteUserId: String ="",
    val parsNo: String,
    val pinCode: String,

    // Club TEST
    val cjnCode: String?
)
