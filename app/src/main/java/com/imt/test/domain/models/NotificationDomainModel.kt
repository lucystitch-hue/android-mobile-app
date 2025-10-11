package com.imt.test.domain.models

data class NotificationDomainModel(
    val sendDate: String?,
    val messageCode: String,
    val title: String?,
    val status: String?,
    val message: String?,
    val url: String?
) : DomainModel