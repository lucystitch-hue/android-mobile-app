package com.imt.test.domain.models

data class NotificationSettingsParamsDomainModel(
    val userId: String = "",
    val requestBody: Map<String, String>
) : DomainModel

data class CountNotificationDomainModel(
    val count: Int = 0,
) : DomainModel

data class NotificationSettingsDomainModel(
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
