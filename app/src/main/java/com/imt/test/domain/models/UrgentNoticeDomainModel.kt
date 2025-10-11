package com.imt.test.domain.models

data class UrgentNoticeDomainModel(
    val id: String?,
    val caption: String?,
    val title: String?,
    val info: String?,
    val hyojiStart: String?,
    val hyojiEnd: String?,
    val yukoFlg: String?
): DomainModel

data class Sys01DomainModel(
    val sys01keycode: String?,
    val sys01name: String?,
    val sys01value: String?,
    val sys01memo: String?,
): DomainModel