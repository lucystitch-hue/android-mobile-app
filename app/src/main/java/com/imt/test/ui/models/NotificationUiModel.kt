package com.imt.test.ui.models

data class NotificationUiModel(
    val sendDate: String?,
    val messageCode: String,
    val title: String?,
    val status: String?,
    val message: String?,
    val url: String?
) : UiModel

data class CountNotificationsModel(
    var count: Int,
) : UiModel

data class NotificationSettingsUiModel(
    val news: String?,
    val torikeshi: String?,
    val jogai: String?,
    val kisyu: String?,
    val harai: String?,
    val thisWeek: String?,
    val mokuden: String?,
    val baba: String?,
    val utokubetsu: String?,
    val jikoku: String?,
    val weather: String?,
    val umaWeight: String?,
    val yokuden: String?,
    val favTokubetsu: String?,
    val favYokuden: String?,
    val favHarai: String?,
    val favJoc: String?
)