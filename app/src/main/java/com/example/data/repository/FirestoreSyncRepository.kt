package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.entity.CustomerDueEntity
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.TransactionEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

enum class OperationType {
    CREATE, UPDATE, DELETE, GET, LIST, WRITE
}

class FirestoreSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        private const val TAG = "FirestoreSyncRepo"
        private val VALID_PAYMENT_METHODS = setOf("CASH", "BKASH", "NAGAD", "CARD")
    }

    private fun handleFirestoreError(
        error: Throwable,
        operationType: OperationType,
        path: String?
    ): Nothing {
        if (error is CancellationException) throw error
        val user = try { Firebase.auth.currentUser } catch (_: Exception) { null }
        val payload = JSONObject().apply {
            put("error", error.message ?: "Unknown Firestore error")
            put("operationType", operationType.name.lowercase())
            put("path", path ?: "")
            put("authInfo", JSONObject().apply {
                put("userId", user?.uid ?: "")
                put("email", user?.email ?: "")
                put("emailVerified", user?.isEmailVerified ?: false)
            })
        }
        try {
            Log.e(TAG, "Firestore Error: $payload", error)
        } catch (_: RuntimeException) {
            // android.util.Log not mocked in plain JVM test contexts without Robolectric
        }
        throw error
    }

    private suspend fun commitInBatches(
        collection: CollectionReference,
        path: String,
        entries: List<Pair<String, Map<String, Any>>>
    ) {
        if (entries.isEmpty()) return
        // Firestore batch limit is 500 writes; keep chunk size 400 for safety
        val chunkSize = 400
        var offset = 0
        try {
            while (offset < entries.size) {
                val end = (offset + chunkSize).coerceAtMost(entries.size)
                val batch = db.batch()
                for (i in offset until end) {
                    val (docId, payload) = entries[i]
                    val docRef = if (docId.isNotEmpty()) collection.document(docId) else collection.document()
                    batch.set(docRef, payload, SetOptions.merge())
                }
                batch.commit().await()
                offset = end
            }
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
        }
    }

    suspend fun saveUserProfile(userId: String, email: String, hotelName: String) {
        val path = "users/$userId/user_profile/profile"
        val data = mapOf(
            "email" to email.take(120),
            "hotelName" to hotelName.ifBlank { "রুচিবিলাস হোটেল & রেস্টুরেন্ট" }.take(100),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            db.collection("users").document(userId)
                .collection("user_profile").document("profile")
                .set(data, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
        }
    }

    suspend fun syncTransactions(userId: String, transactions: List<TransactionEntity>) {
        if (transactions.isEmpty()) return
        val path = "users/$userId/transactions"
        val userTxCol = db.collection("users").document(userId).collection("transactions")
        val entries = transactions.map { tx ->
            val docId = if (tx.id > 0) tx.id.toString() else ""
            val safeType = if (tx.type == "OUT") "OUT" else "IN"
            val safePayment = if (tx.paymentMethod in VALID_PAYMENT_METHODS) tx.paymentMethod else "CASH"
            val safeCategory = tx.category.ifBlank { "সাধারণ" }.take(100)
            val safeDate = tx.dateString.ifBlank { "1970-01-01" }.take(20)
            val safeTimestamp = if (tx.timestamp > 0L) tx.timestamp else System.currentTimeMillis()
            val safeAmount = tx.amount.coerceIn(0.0, 100_000_000.0)

            val data = mutableMapOf<String, Any>(
                "type" to safeType,
                "amount" to safeAmount,
                "category" to safeCategory,
                "paymentMethod" to safePayment,
                "dateString" to safeDate,
                "timestamp" to safeTimestamp,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (tx.note.isNotBlank()) {
                data["note"] = tx.note.take(300)
            }
            docId to data
        }
        commitInBatches(userTxCol, path, entries)
    }

    suspend fun syncCustomers(userId: String, customers: List<CustomerDueEntity>) {
        if (customers.isEmpty()) return
        val path = "users/$userId/customers"
        val col = db.collection("users").document(userId).collection("customers")
        val entries = customers.map { c ->
            val docId = if (c.id > 0) c.id.toString() else ""
            val data = mutableMapOf<String, Any>(
                "name" to c.name.ifBlank { "গ্রাহক" }.take(100),
                "totalDue" to c.totalDue.coerceIn(0.0, 100_000_000.0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (c.phone.isNotBlank()) data["phone"] = c.phone.take(30)
            if (c.addressOrNote.isNotBlank()) data["address"] = c.addressOrNote.take(200)
            docId to data
        }
        commitInBatches(col, path, entries)
    }

    suspend fun syncStaff(userId: String, staffList: List<StaffEntity>) {
        if (staffList.isEmpty()) return
        val path = "users/$userId/staff"
        val col = db.collection("users").document(userId).collection("staff")
        val entries = staffList.map { s ->
            val docId = if (s.id > 0) s.id.toString() else ""
            val data = mutableMapOf<String, Any>(
                "name" to s.name.ifBlank { "কর্মচারী" }.take(100),
                "role" to s.role.take(100),
                "monthlySalary" to s.monthlySalary.coerceIn(0.0, 10_000_000.0),
                "totalAdvanceTaken" to s.totalAdvanceTaken.coerceIn(0.0, 10_000_000.0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (s.phone.isNotBlank()) data["phone"] = s.phone.take(30)
            docId to data
        }
        commitInBatches(col, path, entries)
    }

    suspend fun syncSuppliers(userId: String, suppliers: List<SupplierEntity>) {
        if (suppliers.isEmpty()) return
        val path = "users/$userId/suppliers"
        val col = db.collection("users").document(userId).collection("suppliers")
        val entries = suppliers.map { s ->
            val docId = if (s.id > 0) s.id.toString() else ""
            val data = mutableMapOf<String, Any>(
                "name" to s.name.ifBlank { "মহাজন" }.take(100),
                "category" to s.category.take(100),
                "totalPayable" to s.totalPayable.coerceIn(0.0, 100_000_000.0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (s.phone.isNotBlank()) data["phone"] = s.phone.take(30)
            if (s.address.isNotBlank()) data["address"] = s.address.take(200)
            docId to data
        }
        commitInBatches(col, path, entries)
    }

    suspend fun deleteTransaction(userId: String, txId: Long) {
        if (txId <= 0) return
        val path = "users/$userId/transactions/$txId"
        try {
            db.collection("users").document(userId)
                .collection("transactions").document(txId.toString())
                .delete().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
        }
    }

    suspend fun deleteCustomer(userId: String, customerId: Long) {
        if (customerId <= 0) return
        val path = "users/$userId/customers/$customerId"
        try {
            db.collection("users").document(userId)
                .collection("customers").document(customerId.toString())
                .delete().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
        }
    }

    suspend fun deleteStaff(userId: String, staffId: Long) {
        if (staffId <= 0) return
        val path = "users/$userId/staff/$staffId"
        try {
            db.collection("users").document(userId)
                .collection("staff").document(staffId.toString())
                .delete().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
        }
    }

    suspend fun deleteSupplier(userId: String, supplierId: Long) {
        if (supplierId <= 0) return
        val path = "users/$userId/suppliers/$supplierId"
        try {
            db.collection("users").document(userId)
                .collection("suppliers").document(supplierId.toString())
                .delete().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
        }
    }

    suspend fun fetchCloudData(userId: String): CloudBackupBundle = coroutineScope {
        val path = "users/$userId"
        try {
            val userDoc = db.collection("users").document(userId)
            val txDeferred = async { userDoc.collection("transactions").get().await() }
            val custDeferred = async { userDoc.collection("customers").get().await() }
            val staffDeferred = async { userDoc.collection("staff").get().await() }
            val suppDeferred = async { userDoc.collection("suppliers").get().await() }

            val txDocs = txDeferred.await()
            val custDocs = custDeferred.await()
            val staffDocs = staffDeferred.await()
            val suppDocs = suppDeferred.await()

            val transactions = txDocs.documents.mapNotNull { doc ->
                try {
                    TransactionEntity(
                        id = doc.id.toLongOrNull() ?: 0L,
                        type = doc.getString("type") ?: "IN",
                        amount = (doc.get("amount") as? Number)?.toDouble() ?: 0.0,
                        category = doc.getString("category") ?: "সাধারণ",
                        note = doc.getString("note") ?: "",
                        paymentMethod = doc.getString("paymentMethod") ?: "CASH",
                        dateString = doc.getString("dateString") ?: "",
                        timestamp = (doc.get("timestamp") as? Number)?.toLong() ?: System.currentTimeMillis()
                    )
                } catch (_: Exception) {
                    null
                }
            }

            val customers = custDocs.documents.mapNotNull { doc ->
                try {
                    CustomerDueEntity(
                        id = doc.id.toLongOrNull() ?: 0L,
                        name = doc.getString("name") ?: "",
                        phone = doc.getString("phone") ?: "",
                        addressOrNote = doc.getString("address") ?: "",
                        totalDue = (doc.get("totalDue") as? Number)?.toDouble() ?: 0.0
                    )
                } catch (_: Exception) {
                    null
                }
            }

            val staff = staffDocs.documents.mapNotNull { doc ->
                try {
                    StaffEntity(
                        id = doc.id.toLongOrNull() ?: 0L,
                        name = doc.getString("name") ?: "",
                        role = doc.getString("role") ?: "স্টাফ",
                        monthlySalary = (doc.get("monthlySalary") as? Number)?.toDouble() ?: 0.0,
                        totalAdvanceTaken = (doc.get("totalAdvanceTaken") as? Number)?.toDouble() ?: 0.0,
                        phone = doc.getString("phone") ?: ""
                    )
                } catch (_: Exception) {
                    null
                }
            }

            val suppliers = suppDocs.documents.mapNotNull { doc ->
                try {
                    SupplierEntity(
                        id = doc.id.toLongOrNull() ?: 0L,
                        name = doc.getString("name") ?: "",
                        category = doc.getString("category") ?: "কাঁচাবাজার",
                        phone = doc.getString("phone") ?: "",
                        totalPayable = (doc.get("totalPayable") as? Number)?.toDouble() ?: 0.0,
                        address = doc.getString("address") ?: ""
                    )
                } catch (_: Exception) {
                    null
                }
            }

            CloudBackupBundle(
                transactions = transactions,
                customers = customers,
                staff = staff,
                suppliers = suppliers
            )
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
        }
    }
}

data class CloudBackupBundle(
    val transactions: List<TransactionEntity>,
    val customers: List<CustomerDueEntity>,
    val staff: List<StaffEntity>,
    val suppliers: List<SupplierEntity>
)

