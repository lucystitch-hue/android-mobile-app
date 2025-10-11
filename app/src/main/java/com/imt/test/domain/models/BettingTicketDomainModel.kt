package com.imt.test.domain.models

data class BettingTicketDomainModel(
    val memorialId: String,
    val grade: String? = null,
    val date: String,
    val place: String,
    val raceNo: String,
    val name: String,
    val userId: String,
): DomainModel

data class DeleteBettingTicketDomainModel(
    val status: String,
): DomainModel
