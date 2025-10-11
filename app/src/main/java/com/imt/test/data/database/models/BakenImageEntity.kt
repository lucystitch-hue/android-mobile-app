package com.imt.test.data.database.models

import androidx.room.Entity

@Entity(primaryKeys = ["memorialId"])
data class BakenImageEntity(
    val memorialId: String,
    val image: String?,
)
