package com.imt.test.data.network.models

data class BaseResponse<T> (
    val success: Boolean,
    val message: String?,
    val expiredAt: String? = null,
    val data: T?
)