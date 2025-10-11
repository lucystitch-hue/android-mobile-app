package com.imt.test.data.network.models

data class CheckPostalCodeResponse(
    val message: String?,
    val status: Int?,
    val results: List<Any>?
)