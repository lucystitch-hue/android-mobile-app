package com.imt.test.domain.models

data class CurrentRaceDomainModel(
    val date: String,
    val place: String,
    val coller: String,
    val races: List<Race>
) : DomainModel

data class Race(
    val no: String?,
    val name: String?,
    val mark: String? = null,
    val starttime: String?,
    val cource: String?,
    val distance: String?,
    val count: String?,
    val result: Boolean?,
    val odds: Boolean?,
    val video: Boolean?,
    val resultUrl: String? = null,
    val oddsUrl: String? = null,
    val linkUrl: String? = null,
    val videoUrl: String? = null
)