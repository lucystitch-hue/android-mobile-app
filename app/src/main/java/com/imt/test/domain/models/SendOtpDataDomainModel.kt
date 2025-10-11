package com.imt.test.domain.models

data class SendOtpDataDomainModel(
    val userId: String?,
    val requestId: String?,
    val requestState: String?
) : DomainModel