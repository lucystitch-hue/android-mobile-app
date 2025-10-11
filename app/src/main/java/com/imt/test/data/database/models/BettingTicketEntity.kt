package com.imt.test.data.database.models

import androidx.room.Entity

@Entity(primaryKeys = ["memorialId"])
data class BettingTicketEntity(
    val memorialId: String,
    val grade: String? = null,
    val date: String,
    val place: String,
    val raceNo: String,
    val name: String,
    val userId: String,
)
