package com.imt.test.data.database.models

import androidx.room.Entity

@Entity(primaryKeys = ["userId"])
data class UmacaEntity(
    val userId: String,
    val accountNo: String,
    val birthday: String,
    val pin: String,
    val isSelected: Boolean
)