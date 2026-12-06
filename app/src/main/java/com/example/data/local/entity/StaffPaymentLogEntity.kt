package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "staff_payment_logs",
    indices = [Index(value = ["staffId"])]
)
data class StaffPaymentLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val staffId: Long,
    val type: String, // "ADVANCE" (অগ্রিম নেওয়া) or "SALARY_PAID" (বেতন পরিশোধ)
    val amount: Double,
    val note: String = "",
    val dateString: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
