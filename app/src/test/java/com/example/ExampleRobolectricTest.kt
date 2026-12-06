package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HotelCashDatabase
import com.example.data.local.entity.CustomerDueEntity
import com.example.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: HotelCashDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, HotelCashDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("RH&R", appName)
    }

    @Test
    fun `insert and retrieve transactions from Room database`() = runBlocking {
        val txDao = db.transactionDao()
        val tx = TransactionEntity(
            type = "IN",
            amount = 1500.0,
            category = "দুপুরের খাবার",
            note = "ভাত ও মাছ বিক্রি",
            paymentMethod = "CASH",
            dateString = "2026-10-21"
        )
        val id = txDao.insertTransaction(tx)
        assertNotNull(id)

        val list = txDao.getTransactionsByDate("2026-10-21").first()
        assertEquals(1, list.size)
        assertEquals(1500.0, list[0].amount, 0.001)
        assertEquals("দুপুরের খাবার", list[0].category)
    }

    @Test
    fun `insert income and expense with custom date picker dates and verify totals`() = runBlocking {
        val txDao = db.transactionDao()
        val customDate = "2026-10-25"

        // Add Income Entry
        txDao.insertTransaction(
            TransactionEntity(
                type = "IN",
                amount = 2500.0,
                category = "সকালের নাস্তা",
                note = "পরোটা ও ডিম",
                paymentMethod = "CASH",
                dateString = customDate
            )
        )

        // Add Expense Entry
        txDao.insertTransaction(
            TransactionEntity(
                type = "OUT",
                amount = 900.0,
                category = "কাঁচাবাজার ও সবজি",
                note = "আলু ও পেঁয়াজ",
                paymentMethod = "CASH",
                dateString = customDate
            )
        )

        val totalIn = txDao.getTotalInForDate(customDate).first()
        val totalOut = txDao.getTotalOutForDate(customDate).first()

        assertEquals(2500.0, totalIn, 0.001)
        assertEquals(900.0, totalOut, 0.001)
    }

    @Test
    fun `insert customer due and verify balance`() = runBlocking {
        val custDao = db.customerDueDao()
        val customer = CustomerDueEntity(
            name = "করিম ভাই",
            phone = "01700000000",
            totalDue = 450.0
        )
        val id = custDao.insertCustomer(customer)
        assertNotNull(id)

        val totalDue = custDao.getTotalUnpaidDues().first()
        assertEquals(450.0, totalDue, 0.001)
    }

    @Test
    fun `day closure carry forward saves tomorrow opening cash in Room`() = runBlocking {
        val openingDao = db.openingCashDao()
        val tomorrow = "2026-10-23"
        val openingCash = com.example.data.local.entity.OpeningCashEntity(
            dateString = tomorrow,
            amount = 3500.0,
            note = "আগের দিনের সমাপনী ক্যাশ"
        )
        openingDao.setOpeningCash(openingCash)

        val retrieved = openingDao.getOpeningCash(tomorrow).first()
        assertNotNull(retrieved)
        assertEquals(3500.0, retrieved?.amount ?: 0.0, 0.001)
        assertEquals("আগের দিনের সমাপনী ক্যাশ", retrieved?.note)
    }

    @Test
    fun `insert staff and manage salary advance in Room`() = runBlocking {
        val staffDao = db.staffDao()
        val initialStaff = com.example.data.local.entity.StaffEntity(
            name = "আব্দুর রহিম (শেফ)",
            role = "হেড শেফ / বাবুর্চি",
            phone = "01711223344",
            monthlySalary = 18000.0,
            totalAdvanceTaken = 0.0
        )
        val staffId = staffDao.insertStaff(initialStaff)

        // Advance taken: 2500
        val created = staffDao.getStaffById(staffId)
        assertNotNull(created)
        staffDao.updateStaff(created!!.copy(totalAdvanceTaken = 2500.0))

        val totalAdvance = staffDao.getTotalStaffAdvance().first()
        assertEquals(2500.0, totalAdvance, 0.001)

        val updated = staffDao.getStaffById(staffId)
        assertNotNull(updated)
        assertEquals(2500.0, updated?.totalAdvanceTaken ?: 0.0, 0.001)

        // Salary paid and advance cleared
        staffDao.updateStaff(updated!!.copy(totalAdvanceTaken = 0.0))
        val clearedAdvance = staffDao.getTotalStaffAdvance().first()
        assertEquals(0.0, clearedAdvance, 0.001)
    }

    @Test
    fun `insert supplier and manage credit bills and debt payment in Room`() = runBlocking {
        val supplierDao = db.supplierDao()
        val initialSupplier = com.example.data.local.entity.SupplierEntity(
            name = "কালাম মিট সাপ্লায়ার",
            category = "মাংস (গরু ও খাসি)",
            phone = "01811223344",
            totalPayable = 8500.0
        )
        val supplierId = supplierDao.insertSupplier(initialSupplier)

        val initialPayable = supplierDao.getTotalSupplierPayable().first()
        assertEquals(8500.0, initialPayable, 0.001)

        // Partial payment 5000 tk -> 3500 remaining
        val created = supplierDao.getSupplierById(supplierId)
        assertNotNull(created)
        supplierDao.updateSupplier(created!!.copy(totalPayable = 3500.0))
        val remainingPayable = supplierDao.getTotalSupplierPayable().first()
        assertEquals(3500.0, remainingPayable, 0.001)
    }

    @Test
    fun `verify PinSecurityManager setting checking and disabling 4-digit PIN`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pinManager = com.example.util.PinSecurityManager

        // Initially disabled
        pinManager.disablePin(context)
        assertEquals(false, pinManager.isPinEnabled(context))

        // Set PIN
        pinManager.setPin(context, "1234")
        assertEquals(true, pinManager.isPinEnabled(context))

        // Verify correct PIN
        assertEquals(true, pinManager.verifyPin(context, "1234"))

        // Reject wrong PIN
        assertEquals(false, pinManager.verifyPin(context, "0000"))
        assertEquals(false, pinManager.verifyPin(context, "9876"))

        // Disable PIN
        pinManager.disablePin(context)
        assertEquals(false, pinManager.isPinEnabled(context))
    }

    @Test
    fun `verify SQL recent limit, date range, and monthly prefix queries in TransactionDao`() = runBlocking {
        val txDao = db.transactionDao()
        val entries = (1..12).map { idx ->
            val day = "%02d".format(idx)
            TransactionEntity(
                type = if (idx % 2 == 0) "IN" else "OUT",
                amount = idx * 100.0,
                category = "খাত-$idx",
                dateString = "2026-10-$day",
                timestamp = 1_000L + idx
            )
        } + TransactionEntity(
            type = "IN",
            amount = 5000.0,
            category = "নভেম্বর",
            dateString = "2026-11-01",
            timestamp = 2_000L
        )
        txDao.insertTransactions(entries)

        val recent = txDao.getRecentTransactions(10).first()
        assertEquals(10, recent.size)
        assertEquals("2026-11-01", recent.first().dateString)

        val range = txDao.getTransactionsByDateRange("2026-10-05", "2026-10-08").first()
        assertEquals(4, range.size)

        val octIn = txDao.getTotalInByMonthPrefix("2026-10").first()
        val octOut = txDao.getTotalOutByMonthPrefix("2026-10").first()
        assertEquals((2 + 4 + 6 + 8 + 10 + 12) * 100.0, octIn, 0.001)
        assertEquals((1 + 3 + 5 + 7 + 9 + 11) * 100.0, octOut, 0.001)
    }
}

