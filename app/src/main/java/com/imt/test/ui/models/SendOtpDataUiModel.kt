package com.imt.test.ui.models

data class SendOtpDataUiModel(
    val userId: String?,
    val requestId: String? = null,
    val requestState: String?,
    val factorId: String? = null
) : UiModel