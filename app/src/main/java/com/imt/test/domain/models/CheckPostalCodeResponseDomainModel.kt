package com.imt.test.domain.models

data class CheckPostalCodeResponseDomainModel(
    val message: String?,
    val status: Int?,
    val results: List<Any>?
)