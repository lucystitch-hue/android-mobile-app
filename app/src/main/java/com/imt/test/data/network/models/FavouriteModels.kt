package com.imt.test.data.network.models

/*
* 	String bna; // Horse name
	String blr; // Pedigree registration number
	String sexcod; // Gender code
	String age; // Horse age
	String delyear; // Racehorse erasure year
	String tyn; // Trainer name
	String wkb; // East/West classification code
	String rahmaskbn; // Racehorse deletion classification
	String shusso; // Running
	String hoboku; // Grazing
	String url; // URL
	String torokuzumi; // Push horse registered
	* */
data class FavHorseModel(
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
)

/*
* 	String joccode; // Jockey code
	String jon; // Jockey name
	String masflg; // Unregistration flag
	String joewkb; // East/West classification code
	String url; // URL
	String param; // Post parameter
	String torokuzumi; // Push jockey registered
	* */
data class FavJockeyModel(
    val joccode: String? = null,
    val jon: String? = null,
    val initial: String? = null,
    val masflg: String? = null,
    val joewkb: String? = null,
    val url: String? = null,
    val param: String? = null,
    val torokuzumi: String? = null,
)

data class HorseRankingModel(
    val rnknum: String?,
    val blr: String?,
    val bna: String?,
    val count: String?
)

data class RegisDateModel(
    val regisDate: String?,
)