package com.imt.test.ui.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FavouriteItemUiModel(
    // horse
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
    //jockey
    val joccode: String? = null,
    val initial: String? = null,
    val jon: String? = null,
    val masflg: String? = null,
    val joewkb: String? = null,
    val param: String? = null,
    //common
    val url: String? = null,
    val torokuzumi: String? = null,
    val isSelected: Boolean? = null
) : UiModel, Parcelable

data class HorseRankingModelUiModel(
    val rnknum: String?,
    val blr: String?,
    val bna: String?,
    val count: String?,
    val isSelected: Boolean = false
) : UiModel

data class JockeyResultUiModel(
    val title: String,
    val jockeyList: List<FavouriteItemUiModel>
) : UiModel

