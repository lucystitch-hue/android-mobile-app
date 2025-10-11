package com.imt.test.data.network.models

data class SignUpData(
    val userId: String,
    val factorId: String?,
    val requestState: String,
    val requestId: String?
)