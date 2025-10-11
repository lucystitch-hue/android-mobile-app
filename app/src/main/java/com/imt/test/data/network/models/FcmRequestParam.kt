package com.imt.test.data.network.models

data class FcmRequestParam(
    val userId: String,
    val tknNum: String,
    val uToken: String
)

data class DropFcmRequestParam(
    val uToken: String
)
