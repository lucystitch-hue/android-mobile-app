package com.imt.test.ui.models

data class BaseResponseUiModel<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)