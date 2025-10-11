package com.imt.test.domain.models

data class FavHorseDomainModel(
    val blr: String? = null,
    val bna: String? = null,
    val sexcod: String? = null,
    val age: String? = null,
    val delyear: String? = null,
    val tyn: String? = null,
    val wkb: String? = null,
    val rahmaskbn: String? = null,
    val shusso: String? = null,
    val hoboku: String? = null,
    val url: String? = null,
    val torokuzumi: String? = null
) : DomainModel

data class FavJockeyDomainModel(
    val joccode: String? = null,
    val jon: String? = null,
    val initial: String? = null,
    val masflg: String? = null,
    val joewkb: String? = null,
    val url: String? = null,
    val param: String? = null,
    val torokuzumi: String? = null,
) : DomainModel

data class HorseRankingDomainModel(
    val rnknum: String?,
    val blr: String?,
    val bna: String?,
    val count: String?
) : DomainModel

data class RegisDateDomainModel(
    val regisDate: String?
) : DomainModel