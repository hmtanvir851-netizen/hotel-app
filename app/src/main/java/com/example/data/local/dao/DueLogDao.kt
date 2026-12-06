package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.DueLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DueLogDao {
    @Query("SELECT * FROM due_logs WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getLogsByCustomerId(customerId: Long): Flow<List<DueLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDueLog(log: DueLogEntity): Long

    @Delete
    suspend fun deleteDueLog(log: DueLogEntity)

    @Query("DELETE FROM due_logs WHERE customerId = :customerId")
    suspend fun deleteLogsByCustomerId(customerId: Long)

    @Query("DELETE FROM due_logs WHERE id = :id")
    suspend fun deleteDueLogById(id: Long)
}
