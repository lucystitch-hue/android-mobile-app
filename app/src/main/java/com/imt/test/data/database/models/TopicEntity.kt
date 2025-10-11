package com.imt.test.data.database.models

import androidx.room.Entity

@Entity(primaryKeys = ["name", "place"])
data class TopicEntity(
    val place: String,
    val date: String? = "",
    val grade: String? = "",
    val name: String,
    val gradeName: String? = "",
    val coller: String? = ""
)
