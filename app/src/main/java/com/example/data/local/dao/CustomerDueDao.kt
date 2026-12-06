package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.CustomerDueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDueDao {
    @Query("SELECT * FROM customer_dues ORDER BY totalDue DESC, lastUpdated DESC")
    fun getAllCustomers(): Flow<List<CustomerDueEntity>>

    @Query("SELECT * FROM customer_dues WHERE id = :id")
    fun getCustomerById(id: Long): Flow<CustomerDueEntity?>

    @Query("SELECT COALESCE(SUM(totalDue), 0.0) FROM customer_dues WHERE totalDue > 0")
    fun getTotalUnpaidDues(): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerDueEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(customers: List<CustomerDueEntity>)

    @Update
    suspend fun updateCustomer(customer: CustomerDueEntity)

    @Delete
    suspend fun deleteCustomer(customer: CustomerDueEntity)

    @Query("UPDATE customer_dues SET totalDue = :newDue, lastUpdated = :timestamp WHERE id = :id")
    suspend fun updateCustomerDue(id: Long, newDue: Double, timestamp: Long)

    @Query("DELETE FROM customer_dues WHERE id = :id")
    suspend fun deleteCustomerById(id: Long)
}
