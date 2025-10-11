package com.imt.test.ui.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BettingTicketModel(
    val id: Int = 0,
    val memorialId: String,
    val grade: String? = null,
    val date: String,
    val place: String,
    val raceNo: String,
    val name: String,
    val userId: String,
    val isSelected: Boolean? = null
) : UiModel, Parcelable

class DeleteBettingTicketModel(
    val status: String,
) : UiModel