package com.imt.test.ui.models

data class NewsUiModel(
    val date: String,
    val title: String,
    val description: String,
    val link: String
) : UiModel