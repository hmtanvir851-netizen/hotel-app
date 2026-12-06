package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "opening_cash")
data class OpeningCashEntity(
    @PrimaryKey
    val dateString: String, // "yyyy-MM-dd"
    val amount: Double,
    val note: String = ""
)
