package com.imt.test.data.database.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DummyEntity(
    @PrimaryKey
    val id: Int,
    val location: String,
    val date: String,
    val type: String,
    val name: String,
)