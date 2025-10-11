package com.imt.test.ui.models

data class CheckPostalCodeResponseUiModel(
    val message: String?,
    val status: Int?,
    val results: List<Any>?
)