package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.OpeningCashEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OpeningCashDao {
    @Query("SELECT * FROM opening_cash WHERE dateString = :dateString LIMIT 1")
    fun getOpeningCash(dateString: String): Flow<OpeningCashEntity?>

    @Query("SELECT * FROM opening_cash WHERE dateString = :dateString LIMIT 1")
    suspend fun getOpeningCashDirect(dateString: String): OpeningCashEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setOpeningCash(openingCash: OpeningCashEntity)
}
