package com.imt.test.domain.models

data class BaseResponseDomainModel<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
) : DomainModel