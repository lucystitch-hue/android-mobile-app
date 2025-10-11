package com.imt.test.domain.models

data class SignUpDataDomainModel(
    val userId: String,
    val factorId: String?,
    val requestState: String,
    val requestId: String?
): DomainModel