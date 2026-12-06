package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.StaffPaymentLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff_members ORDER BY name ASC")
    fun getAllStaff(): Flow<List<StaffEntity>>

    @Query("SELECT * FROM staff_members WHERE id = :staffId LIMIT 1")
    suspend fun getStaffById(staffId: Long): StaffEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(staff: StaffEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffList(staffList: List<StaffEntity>)

    @Update
    suspend fun updateStaff(staff: StaffEntity)

    @Delete
    suspend fun deleteStaff(staff: StaffEntity)

    @Query("SELECT COALESCE(SUM(totalAdvanceTaken), 0.0) FROM staff_members")
    fun getTotalStaffAdvance(): Flow<Double>

    @Query("SELECT * FROM staff_payment_logs WHERE staffId = :staffId ORDER BY timestamp DESC")
    fun getLogsForStaff(staffId: Long): Flow<List<StaffPaymentLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: StaffPaymentLogEntity): Long

    @Query("DELETE FROM staff_payment_logs WHERE staffId = :staffId")
    suspend fun deleteLogsForStaff(staffId: Long)
}
