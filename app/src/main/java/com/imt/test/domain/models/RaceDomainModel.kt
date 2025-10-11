package com.imt.test.domain.models

data class RaceDomainModel(
    val id: Int,
    val location: String,
    val date: String,
    val type: String,
    val name: String,
): DomainModel
