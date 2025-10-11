package com.imt.test.ui.models

data class TopicUiModel(
    val place: String,
    val date: String? = "",
    val grade: String? = "",
    val name: String,
    val gradeName: String? = "",
    val coller: String? = ""
) : UiModel
