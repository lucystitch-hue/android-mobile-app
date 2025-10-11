package com.imt.test.data.network.models

data class Notification(
    val sendDate: String?,
    val messageCode: String,
    val title: String?,
    val status: String?,
    val message: String?,
    val url: String?
)