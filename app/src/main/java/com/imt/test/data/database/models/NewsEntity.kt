package com.imt.test.data.database.models

import androidx.room.Entity

@Entity(primaryKeys = ["date", "title", "description", "link"])
data class NewsEntity(
    val date: String,
    val title: String,
    val description: String,
    val link: String
)