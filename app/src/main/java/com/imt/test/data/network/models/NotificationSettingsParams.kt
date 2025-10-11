package com.imt.test.data.network.models

data class NotificationSettingsParams(
    val userId: String = "",
    val requestBody: Map<String, String>
)

data class NumNotification(
    val count: Int = 0,
)

data class NotificationSettings(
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
