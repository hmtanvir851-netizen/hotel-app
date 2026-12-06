package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.local.entity.CustomerDueEntity
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.TransactionEntity
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class FirestoreSyncRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun syncAllEntitiesAndDelete_authenticatedUser_succeeds() = runBlocking {
        val uid = signInTestUser("hotel_owner@test.com")
        val repo = FirestoreSyncRepository(firestore)

        val txList = listOf(
            TransactionEntity(
                id = 1L,
                type = "IN",
                amount = 1200.0,
                category = "দুপুরের খাবার বিক্রয়",
                note = "ক্যাশ কাউন্টার",
                paymentMethod = "BKASH",
                dateString = "2026-11-03",
                timestamp = System.currentTimeMillis()
            )
        )
        val customers = listOf(
            CustomerDueEntity(
                id = 10L,
                name = "করিম ভাই",
                phone = "01712345678",
                addressOrNote = "বাজার রোড",
                totalDue = 450.0
            )
        )
        val staff = listOf(
            StaffEntity(
                id = 20L,
                name = "রহিম",
                role = "বাবুর্চি",
                monthlySalary = 15000.0,
                totalAdvanceTaken = 1000.0,
                phone = "01812345678"
            )
        )
        val suppliers = listOf(
            SupplierEntity(
                id = 30L,
                name = "বিসমিল্লাহ স্টোর",
                category = "চাল ও ডাল",
                phone = "01912345678",
                totalPayable = 3000.0,
                address = "বড় বাজার"
            )
        )

        withTimeout(8000L) {
            repo.saveUserProfile(uid, "hotel_owner@test.com", "রুচিবিলাস হোটেল & রেস্টুরেন্ট")
            repo.syncTransactions(uid, txList)
            repo.syncCustomers(uid, customers)
            repo.syncStaff(uid, staff)
            repo.syncSuppliers(uid, suppliers)
        }

        val cloudData = withTimeout(5000L) {
            repo.fetchCloudData(uid)
        }

        assertEquals(1, cloudData.transactions.size)
        assertEquals("BKASH", cloudData.transactions[0].paymentMethod)
        assertEquals(1200.0, cloudData.transactions[0].amount, 0.01)
        assertEquals(1, cloudData.customers.size)
        assertEquals(1, cloudData.staff.size)
        assertEquals(1, cloudData.suppliers.size)

        withTimeout(5000L) {
            repo.deleteTransaction(uid, 1L)
            repo.deleteCustomer(uid, 10L)
            repo.deleteStaff(uid, 20L)
            repo.deleteSupplier(uid, 30L)
        }

        val afterDelete = withTimeout(5000L) {
            repo.fetchCloudData(uid)
        }
        assertTrue(afterDelete.transactions.isEmpty())
        assertTrue(afterDelete.customers.isEmpty())
        assertTrue(afterDelete.staff.isEmpty())
        assertTrue(afterDelete.suppliers.isEmpty())
    }

    @Test
    fun syncTransactions_differentUserUid_fails() = runBlocking {
        signInTestUser("alice@test.com")
        val repo = FirestoreSyncRepository(firestore)
        val otherUid = "bob_other_user_uid"

        val txList = listOf(
            TransactionEntity(
                id = 5L,
                type = "IN",
                amount = 800.0,
                category = "চা বিক্রি",
                dateString = "2026-11-03",
                timestamp = System.currentTimeMillis()
            )
        )

        try {
            withTimeout(5000L) {
                repo.syncTransactions(otherUid, txList)
            }
            fail("Expected FirebaseFirestoreException for cross-user write")
        } catch (e: Exception) {
            val firestoreException = e.unwrapFirestoreException()
            assertNotNull("Expected unwrapped Firestore exception", firestoreException)
            assertEquals(
                FirebaseFirestoreException.Code.PERMISSION_DENIED,
                firestoreException?.code
            )
        }
    }

    @Test
    fun syncTransactions_unauthenticatedUser_fails() = runBlocking {
        auth.signOut()
        val repo = FirestoreSyncRepository(firestore)
        val dummyUid = "random_unauth_uid"

        val txList = listOf(
            TransactionEntity(
                id = 2L,
                type = "OUT",
                amount = 500.0,
                category = "কাঁচাবাজার",
                dateString = "2026-11-03",
                timestamp = System.currentTimeMillis()
            )
        )

        try {
            withTimeout(5000L) {
                repo.syncTransactions(dummyUid, txList)
            }
            fail("Expected FirebaseFirestoreException for unauthenticated write")
        } catch (e: Exception) {
            val firestoreException = e.unwrapFirestoreException()
            assertNotNull("Expected unwrapped Firestore exception", firestoreException)
            assertEquals(
                FirebaseFirestoreException.Code.PERMISSION_DENIED,
                firestoreException?.code
            )
        }
    }
}
