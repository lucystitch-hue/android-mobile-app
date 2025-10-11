package com.imt.test.data.database.models

import androidx.room.Entity


@Entity(primaryKeys = ["userId", "horseId"])
data class FavHorseEntity(
    val userId: String,
    val horseId: String,
    val name: String? = null,
    val type: String? = null,
    val isRetired: Boolean? = null,
    val isGrazing: Boolean? = null,
    val isRunning: Boolean? = null
)

@Entity(primaryKeys = ["userId", "jockeyId"])
data class FavJockeyEntity(
    val userId: String,
    val jockeyId: String,
    val name: String? = null,
    val type: String? = null,
    val isRetired: Boolean? = null
)