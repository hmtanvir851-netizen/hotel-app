package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "due_logs",
    indices = [Index(value = ["customerId"])]
)
data class DueLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val customerId: Long,
    val type: String, // "DUE_ADDED" (বাকি নেওয়া) or "DUE_PAID" (বাকি পরিশোধ)
    val amount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
