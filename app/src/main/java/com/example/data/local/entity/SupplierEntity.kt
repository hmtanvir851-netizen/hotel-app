package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "suppliers",
    indices = [Index(value = ["name"])]
)
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String = "কাঁচাবাজার", // চালের আড়ত, মাংস সাপ্লাই, মাছের পাইকার, গ্যাস ইত্যাদি
    val phone: String = "",
    val totalPayable: Double = 0.0, // আমরা মহাজনকে কত টাকা দেবো
    val address: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)
