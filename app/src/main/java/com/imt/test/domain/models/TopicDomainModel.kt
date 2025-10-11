package com.imt.test.domain.models

data class TopicDomainModel(
    val place: String,
    val date: String? = "",
    val grade: String? = "",
    val name: String,
    val gradeName: String? = "",
    val coller: String? = ""
): DomainModel
