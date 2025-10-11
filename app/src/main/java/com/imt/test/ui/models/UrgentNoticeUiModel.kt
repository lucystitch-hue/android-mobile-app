package com.imt.test.ui.models

data class UrgentNoticeUiModel(
    val id: String?,
    val caption: String?,
    val title: String?,
    val info: String?,
    val hyojiStart: String?,
    val hyojiEnd: String?,
    val yukoFlg: String?
): UiModel

data class UrgentNoticeModelUiModel(
    val aysy01: List<Sys01UiModel?>?,
    val aysy02: List<UrgentNoticeUiModel?>?
): UiModel

data class Sys01UiModel(
    val sys01keycode: String?,
    val sys01name: String?,
    val sys01value: String?,
    val sys01memo: String?,
): UiModel