package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "staff_members")
data class StaffEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val role: String = "কর্মচারী",
    val monthlySalary: Double = 0.0,
    val totalAdvanceTaken: Double = 0.0,
    val phone: String = "",
    val joinedDate: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)
