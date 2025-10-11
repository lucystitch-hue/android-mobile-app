package com.imt.test.domain.models

data class NewsDomainModel (
    val date: String,
    val title: String,
    val description: String,
    val link: String
) : DomainModel