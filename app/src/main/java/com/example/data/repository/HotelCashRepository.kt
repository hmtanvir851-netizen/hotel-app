package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.HotelCashDatabase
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf

class HotelCashRepository(
    private val transactionDao: TransactionDao,
    private val customerDueDao: CustomerDueDao,
    private val dueLogDao: DueLogDao,
    private val openingCashDao: OpeningCashDao,
    private val staffDao: StaffDao? = null,
    private val supplierDao: SupplierDao? = null,
    private val database: HotelCashDatabase? = null
) {
    private suspend fun <T> runAtomic(block: suspend () -> T): T {
        return if (database != null) {
            database.withTransaction(block)
        } else {
            block()
        }
    }

    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val totalInAllTime: Flow<Double> = transactionDao.getTotalInAllTime()
    val totalOutAllTime: Flow<Double> = transactionDao.getTotalOutAllTime()

    val allCustomers: Flow<List<CustomerDueEntity>> = customerDueDao.getAllCustomers()
    val totalUnpaidDues: Flow<Double> = customerDueDao.getTotalUnpaidDues()

    val allStaff: Flow<List<StaffEntity>> = staffDao?.getAllStaff() ?: flowOf(emptyList())
    val totalStaffAdvance: Flow<Double> = staffDao?.getTotalStaffAdvance() ?: flowOf(0.0)

    val allSuppliers: Flow<List<SupplierEntity>> = supplierDao?.getAllSuppliers() ?: flowOf(emptyList())
    val totalSupplierPayable: Flow<Double> = supplierDao?.getTotalSupplierPayable() ?: flowOf(0.0)

    fun getRecentTransactions(limit: Int = 10): Flow<List<TransactionEntity>> =
        transactionDao.getRecentTransactions(limit)

    fun getTransactionsForDate(dateString: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByDate(dateString)

    fun getTransactionsForDateRange(startDate: String, endDate: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByDateRange(startDate, endDate)

    fun getTotalInForDate(dateString: String): Flow<Double> =
        transactionDao.getTotalInForDate(dateString)

    fun getTotalOutForDate(dateString: String): Flow<Double> =
        transactionDao.getTotalOutForDate(dateString)

    fun getTotalInByMonthPrefix(monthPrefix: String): Flow<Double> =
        transactionDao.getTotalInByMonthPrefix(monthPrefix)

    fun getTotalOutByMonthPrefix(monthPrefix: String): Flow<Double> =
        transactionDao.getTotalOutByMonthPrefix(monthPrefix)

    fun getDueLogs(customerId: Long): Flow<List<DueLogEntity>> =
        dueLogDao.getLogsByCustomerId(customerId)

    fun getOpeningCash(dateString: String): Flow<OpeningCashEntity?> =
        openingCashDao.getOpeningCash(dateString)

    suspend fun addTransaction(transaction: TransactionEntity): Long {
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun insertTransactionsBatch(transactions: List<TransactionEntity>) {
        if (transactions.isNotEmpty()) transactionDao.insertTransactions(transactions)
    }

    suspend fun insertCustomersBatch(customers: List<CustomerDueEntity>) {
        if (customers.isNotEmpty()) customerDueDao.insertCustomers(customers)
    }

    suspend fun insertStaffBatch(staffList: List<StaffEntity>) {
        if (staffList.isNotEmpty()) staffDao?.insertStaffList(staffList)
    }

    suspend fun insertSuppliersBatch(suppliers: List<SupplierEntity>) {
        if (suppliers.isNotEmpty()) supplierDao?.insertSuppliers(suppliers)
    }

    suspend fun importAllBatchesAtomic(
        customers: List<CustomerDueEntity>,
        transactions: List<TransactionEntity>,
        staffList: List<StaffEntity>,
        suppliers: List<SupplierEntity>
    ) = runAtomic {
        if (customers.isNotEmpty()) customerDueDao.insertCustomers(customers)
        if (transactions.isNotEmpty()) transactionDao.insertTransactions(transactions)
        if (staffList.isNotEmpty()) staffDao?.insertStaffList(staffList)
        if (suppliers.isNotEmpty()) supplierDao?.insertSuppliers(suppliers)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun addCustomer(customer: CustomerDueEntity): Long = runAtomic {
        val id = customerDueDao.insertCustomer(customer)
        if (customer.totalDue > 0) {
            dueLogDao.insertDueLog(
                DueLogEntity(
                    customerId = id,
                    type = "DUE_ADDED",
                    amount = customer.totalDue,
                    note = "প্রারম্ভিক বকেয়া",
                    timestamp = customer.createdAt
                )
            )
        }
        id
    }

    suspend fun deleteCustomer(customerId: Long) = runAtomic {
        dueLogDao.deleteLogsByCustomerId(customerId)
        customerDueDao.deleteCustomerById(customerId)
    }

    suspend fun recordDueAdded(customerId: Long, amount: Double, note: String): Long = runAtomic {
        val logId = dueLogDao.insertDueLog(
            DueLogEntity(
                customerId = customerId,
                type = "DUE_ADDED",
                amount = amount,
                note = note,
                timestamp = System.currentTimeMillis()
            )
        )
        val customer = customerDueDao.getCustomerById(customerId).firstOrNull()
        if (customer != null) {
            val newDue = (customer.totalDue + amount).coerceAtLeast(0.0)
            customerDueDao.updateCustomerDue(customerId, newDue, System.currentTimeMillis())
        }
        logId
    }

    suspend fun recordDuePaid(
        customerId: Long,
        amount: Double,
        note: String,
        paymentMethod: String,
        dateString: String
    ): Long = runAtomic {
        val now = System.currentTimeMillis()
        val logId = dueLogDao.insertDueLog(
            DueLogEntity(
                customerId = customerId,
                type = "DUE_PAID",
                amount = amount,
                note = note,
                timestamp = now
            )
        )
        val customer = customerDueDao.getCustomerById(customerId).firstOrNull()
        if (customer != null) {
            val newDue = (customer.totalDue - amount).coerceAtLeast(0.0)
            customerDueDao.updateCustomerDue(customerId, newDue, now)

            transactionDao.insertTransaction(
                TransactionEntity(
                    type = "IN",
                    amount = amount,
                    category = "বাকি আদায়",
                    note = "বাকি পরিশোধ: ${customer.name}${if (note.isNotBlank()) " ($note)" else ""}",
                    paymentMethod = paymentMethod,
                    timestamp = now,
                    dateString = dateString,
                    customerDueId = customerId
                )
            )
        }
        logId
    }

    suspend fun setOpeningCash(dateString: String, amount: Double, note: String = "") {
        openingCashDao.setOpeningCash(
            OpeningCashEntity(
                dateString = dateString,
                amount = amount,
                note = note
            )
        )
    }

    // Staff operations
    suspend fun addStaff(staff: StaffEntity): Long {
        return staffDao?.insertStaff(staff) ?: 0L
    }

    suspend fun deleteStaff(staff: StaffEntity) = runAtomic {
        staffDao?.deleteStaff(staff)
        staffDao?.deleteLogsForStaff(staff.id)
    }

    suspend fun recordStaffAdvance(staffId: Long, amount: Double, note: String, dateString: String) = runAtomic {
        val now = System.currentTimeMillis()
        staffDao?.insertLog(
            StaffPaymentLogEntity(
                staffId = staffId,
                type = "ADVANCE",
                amount = amount,
                note = note,
                dateString = dateString,
                timestamp = now
            )
        )
        val staff = staffDao?.getStaffById(staffId)
        if (staff != null) {
            staffDao.updateStaff(staff.copy(totalAdvanceTaken = staff.totalAdvanceTaken + amount, lastUpdated = now))
            transactionDao.insertTransaction(
                TransactionEntity(
                    type = "OUT",
                    amount = amount,
                    category = "কর্মচারী খরচ",
                    note = "অগ্রিম: ${staff.name}${if (note.isNotBlank()) " ($note)" else ""}",
                    paymentMethod = "CASH",
                    timestamp = now,
                    dateString = dateString
                )
            )
        }
    }

    suspend fun recordStaffSalaryPaid(staffId: Long, amount: Double, advanceDeducted: Double, note: String, dateString: String) = runAtomic {
        val now = System.currentTimeMillis()
        staffDao?.insertLog(
            StaffPaymentLogEntity(
                staffId = staffId,
                type = "SALARY_PAID",
                amount = amount,
                note = note,
                dateString = dateString,
                timestamp = now
            )
        )
        val staff = staffDao?.getStaffById(staffId)
        if (staff != null) {
            val remainingAdvance = (staff.totalAdvanceTaken - advanceDeducted).coerceAtLeast(0.0)
            staffDao.updateStaff(staff.copy(totalAdvanceTaken = remainingAdvance, lastUpdated = now))
            transactionDao.insertTransaction(
                TransactionEntity(
                    type = "OUT",
                    amount = amount,
                    category = "কর্মচারী বেতন",
                    note = "মাসিক বেতন: ${staff.name}${if (note.isNotBlank()) " ($note)" else ""}",
                    paymentMethod = "CASH",
                    timestamp = now,
                    dateString = dateString
                )
            )
        }
    }

    // Supplier operations
    suspend fun addSupplier(supplier: SupplierEntity): Long {
        return supplierDao?.insertSupplier(supplier) ?: 0L
    }

    suspend fun deleteSupplier(supplier: SupplierEntity) = runAtomic {
        supplierDao?.deleteSupplier(supplier)
        supplierDao?.deleteLogsForSupplier(supplier.id)
    }

    suspend fun recordSupplierBillAdded(supplierId: Long, amount: Double, note: String, dateString: String) = runAtomic {
        val now = System.currentTimeMillis()
        supplierDao?.insertLog(
            SupplierLogEntity(
                supplierId = supplierId,
                type = "BILL_ADDED",
                amount = amount,
                note = note,
                dateString = dateString,
                timestamp = now
            )
        )
        val supplier = supplierDao?.getSupplierById(supplierId)
        if (supplier != null) {
            supplierDao.updateSupplier(supplier.copy(totalPayable = supplier.totalPayable + amount, lastUpdated = now))
        }
    }

    suspend fun recordSupplierPaymentGiven(supplierId: Long, amount: Double, note: String, paymentMethod: String, dateString: String) = runAtomic {
        val now = System.currentTimeMillis()
        supplierDao?.insertLog(
            SupplierLogEntity(
                supplierId = supplierId,
                type = "PAYMENT_GIVEN",
                amount = amount,
                note = note,
                dateString = dateString,
                timestamp = now
            )
        )
        val supplier = supplierDao?.getSupplierById(supplierId)
        if (supplier != null) {
            val newPayable = (supplier.totalPayable - amount).coerceAtLeast(0.0)
            supplierDao.updateSupplier(supplier.copy(totalPayable = newPayable, lastUpdated = now))
            transactionDao.insertTransaction(
                TransactionEntity(
                    type = "OUT",
                    amount = amount,
                    category = "মহাজন দেনা পরিশোধ",
                    note = "সাপ্লায়ার বিল পরিশোধ: ${supplier.name}${if (note.isNotBlank()) " ($note)" else ""}",
                    paymentMethod = paymentMethod,
                    timestamp = now,
                    dateString = dateString
                )
            )
        }
    }
}
