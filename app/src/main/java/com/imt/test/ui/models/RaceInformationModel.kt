package com.imt.test.ui.models

data class RaceInformationModel(
    val id: Int,
    val location: String,
    val date: String,
    val type: String? = null,
    val name: String,

    val round: Int? = null,
    val time: String? = null,
    val year: String?  = null,
    val length: String?  = null,
    val isComplete: Boolean?  = null,
    val footageAvailable: Boolean? = null
) : UiModel