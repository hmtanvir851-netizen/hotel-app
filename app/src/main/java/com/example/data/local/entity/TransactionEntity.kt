package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["dateString", "type"]),
        Index(value = ["type"]),
        Index(value = ["timestamp"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String, // "IN" (জমা / বিক্রি) or "OUT" (খরচ)
    val amount: Double,
    val category: String, // e.g. "সকালের নাস্তা", "কাঁচাবাজার", etc.
    val note: String = "",
    val paymentMethod: String = "CASH", // CASH, BKASH, NAGAD, CARD
    val timestamp: Long = System.currentTimeMillis(),
    val dateString: String, // "yyyy-MM-dd"
    val customerDueId: Long? = null
)
