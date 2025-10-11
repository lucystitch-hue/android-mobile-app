package com.imt.test.data.network.models

data class BettingTicket(
    val memorialId: String,
    val grade: String? = null,
    val date: String,
    val place: String,
    val raceNo: String,
    val name: String,
    val userId: String,
)
data class DeleteBettingTicket(
    val status: String,
)
