package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.CustomerDueDao
import com.example.data.local.dao.DueLogDao
import com.example.data.local.dao.OpeningCashDao
import com.example.data.local.dao.StaffDao
import com.example.data.local.dao.SupplierDao
import com.example.data.local.dao.TransactionDao
import com.example.data.local.entity.CustomerDueEntity
import com.example.data.local.entity.DueLogEntity
import com.example.data.local.entity.OpeningCashEntity
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.StaffPaymentLogEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.SupplierLogEntity
import com.example.data.local.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        CustomerDueEntity::class,
        DueLogEntity::class,
        OpeningCashEntity::class,
        StaffEntity::class,
        StaffPaymentLogEntity::class,
        SupplierEntity::class,
        SupplierLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class HotelCashDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun customerDueDao(): CustomerDueDao
    abstract fun dueLogDao(): DueLogDao
    abstract fun openingCashDao(): OpeningCashDao
    abstract fun staffDao(): StaffDao
    abstract fun supplierDao(): SupplierDao

    companion object {
        @Volatile
        private var INSTANCE: HotelCashDatabase? = null

        fun getDatabase(context: Context): HotelCashDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HotelCashDatabase::class.java,
                    "hotel_cash_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
