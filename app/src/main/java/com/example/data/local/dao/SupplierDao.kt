package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.SupplierLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplierDao {
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    fun getAllSuppliers(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers WHERE id = :supplierId LIMIT 1")
    suspend fun getSupplierById(supplierId: Long): SupplierEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuppliers(suppliers: List<SupplierEntity>)

    @Update
    suspend fun updateSupplier(supplier: SupplierEntity)

    @Delete
    suspend fun deleteSupplier(supplier: SupplierEntity)

    @Query("SELECT COALESCE(SUM(totalPayable), 0.0) FROM suppliers")
    fun getTotalSupplierPayable(): Flow<Double>

    @Query("SELECT * FROM supplier_logs WHERE supplierId = :supplierId ORDER BY timestamp DESC")
    fun getLogsForSupplier(supplierId: Long): Flow<List<SupplierLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SupplierLogEntity): Long

    @Query("DELETE FROM supplier_logs WHERE supplierId = :supplierId")
    suspend fun deleteLogsForSupplier(supplierId: Long)
}
