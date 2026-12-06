package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "supplier_logs",
    indices = [Index(value = ["supplierId"])]
)
data class SupplierLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val supplierId: Long,
    val type: String, // "BILL_ADDED" (বাকিতে মাল নেওয়া) or "PAYMENT_GIVEN" (মহাজনকে টাকা দেওয়া)
    val amount: Double,
    val note: String = "",
    val dateString: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
