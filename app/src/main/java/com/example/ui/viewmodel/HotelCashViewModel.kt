package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.example.data.local.HotelCashDatabase
import com.example.data.local.dao.CategorySummary
import com.example.data.local.entity.CustomerDueEntity
import com.example.data.local.entity.DueLogEntity
import com.example.data.local.entity.OpeningCashEntity
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.SupplierEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.repository.HotelCashRepository
import com.example.data.repository.FirestoreSyncRepository
import com.example.util.CsvExportHelper
import com.example.util.FormatUtils
import com.example.util.PdfReportHelper
import com.example.util.PinSecurityManager
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date

enum class HotelTab(val titleBn: String, val titleEn: String) {
    DASHBOARD("আজকের হিসাব", "Dashboard"),
    TRANSACTIONS("লেনদেন খাতা", "Transactions"),
    DUE_LEDGER("বাকি খাতা", "Due Ledger"),
    REPORTS("রিপোর্ট", "Reports")
}

data class DailyChartPoint(
    val dateString: String,
    val shortLabel: String,
    val totalIn: Double,
    val totalOut: Double
)

enum class ReportRangePreset(val labelBn: String) {
    TODAY("আজ"),
    LAST_7_DAYS("গত ৭ দিন"),
    THIS_MONTH("এই মাস"),
    CUSTOM("কাস্টম")
}

class HotelCashViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HotelCashRepository

    // Current selected date in "yyyy-MM-dd"
    private val _selectedDate = MutableStateFlow(FormatUtils.formatDate(System.currentTimeMillis()))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Navigation Tab
    private val _currentTab = MutableStateFlow(HotelTab.DASHBOARD)
    val currentTab: StateFlow<HotelTab> = _currentTab.asStateFlow()

    // Search and Filters
    private val _transactionSearchQuery = MutableStateFlow("")
    val transactionSearchQuery: StateFlow<String> = _transactionSearchQuery.asStateFlow()

    private val _transactionTypeFilter = MutableStateFlow("ALL") // "ALL", "IN", "OUT"
    val transactionTypeFilter: StateFlow<String> = _transactionTypeFilter.asStateFlow()

    private val _customerSearchQuery = MutableStateFlow("")
    val customerSearchQuery: StateFlow<String> = _customerSearchQuery.asStateFlow()

    // Dialog & Sheet States
    private val _showAddCustomerDialog = MutableStateFlow(false)
    val showAddCustomerDialog: StateFlow<Boolean> = _showAddCustomerDialog.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<CustomerDueEntity?>(null)
    val selectedCustomer: StateFlow<CustomerDueEntity?> = _selectedCustomer.asStateFlow()

    private val _showSetOpeningCashDialog = MutableStateFlow(false)
    val showSetOpeningCashDialog: StateFlow<Boolean> = _showSetOpeningCashDialog.asStateFlow()

    private val _showDeleteConfirmDialog = MutableStateFlow<TransactionEntity?>(null)
    val showDeleteConfirmDialog: StateFlow<TransactionEntity?> = _showDeleteConfirmDialog.asStateFlow()

    private val _transactionToEdit = MutableStateFlow<TransactionEntity?>(null)
    val transactionToEdit: StateFlow<TransactionEntity?> = _transactionToEdit.asStateFlow()

    // New Dialog states: Cash Counter, Day Closure, Backup & Restore
    private val _showCashCounterDialog = MutableStateFlow(false)
    val showCashCounterDialog: StateFlow<Boolean> = _showCashCounterDialog.asStateFlow()

    private val _showDayClosureDialog = MutableStateFlow(false)
    val showDayClosureDialog: StateFlow<Boolean> = _showDayClosureDialog.asStateFlow()

    private val _showBackupRestoreDialog = MutableStateFlow(false)
    val showBackupRestoreDialog: StateFlow<Boolean> = _showBackupRestoreDialog.asStateFlow()

    // Cloud Sync States
    private val syncRepository = FirestoreSyncRepository(application)
    private var autoSyncJob: Job? = null
    private val _isCloudSyncing = MutableStateFlow(false)
    val isCloudSyncing: StateFlow<Boolean> = _isCloudSyncing.asStateFlow()

    private val _lastCloudSyncTime = MutableStateFlow<String?>(null)
    val lastCloudSyncTime: StateFlow<String?> = _lastCloudSyncTime.asStateFlow()

    private val _showCloudSyncDialog = MutableStateFlow(false)
    val showCloudSyncDialog: StateFlow<Boolean> = _showCloudSyncDialog.asStateFlow()

    fun openCloudSyncDialog() {
        _showCloudSyncDialog.value = true
    }

    fun closeCloudSyncDialog() {
        _showCloudSyncDialog.value = false
    }

    fun syncAllToCloud() {
        val user = Firebase.auth.currentUser
        if (user == null) {
            viewModelScope.launch {
                _eventMessage.emit("⚠️ ক্লাউড সিঙ্ক করতে প্রথমে Google সাইন-ইন করুন")
            }
            return
        }

        viewModelScope.launch {
            _isCloudSyncing.value = true
            try {
                val syncTime = withContext(Dispatchers.IO) {
                    val txs = repository.allTransactions.first()
                    val custs = repository.allCustomers.first()
                    val staffList = repository.allStaff.first()
                    val suppList = repository.allSuppliers.first()

                    syncRepository.saveUserProfile(user.uid, user.email ?: "", "রুচিবিলাস হোটেল & রেস্টুরেন্ট")
                    syncRepository.syncTransactions(user.uid, txs)
                    syncRepository.syncCustomers(user.uid, custs)
                    syncRepository.syncStaff(user.uid, staffList)
                    syncRepository.syncSuppliers(user.uid, suppList)
                    FormatUtils.formatTime(System.currentTimeMillis())
                }
                _lastCloudSyncTime.value = syncTime
                _eventMessage.emit("☁️ সব ডাটা সফলভাবে গুগল ক্লাউডে সিঙ্ক হয়েছে ($syncTime)")
            } catch (e: Exception) {
                _eventMessage.emit("❌ ক্লাউড সিঙ্কে সমস্যা: ${e.localizedMessage}")
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun restoreFromCloud() {
        val user = Firebase.auth.currentUser
        if (user == null) {
            viewModelScope.launch {
                _eventMessage.emit("⚠️ ডাটা রিস্টোর করতে প্রথমে Google সাইন-ইন করুন")
            }
            return
        }

        viewModelScope.launch {
            _isCloudSyncing.value = true
            try {
                val txCount = withContext(Dispatchers.IO) {
                    val cloudBundle = syncRepository.fetchCloudData(user.uid)
                    repository.insertTransactionsBatch(cloudBundle.transactions)
                    repository.insertCustomersBatch(cloudBundle.customers)
                    repository.insertStaffBatch(cloudBundle.staff)
                    repository.insertSuppliersBatch(cloudBundle.suppliers)
                    cloudBundle.transactions.size
                }
                _eventMessage.emit("🎉 ক্লাউড থেকে ${txCount}টি লেনদেন ও হিসাব রিস্টোর সম্পন্ন হয়েছে!")
            } catch (e: Exception) {
                _eventMessage.emit("❌ ক্লাউড থেকে ডাটা আনতে সমস্যা: ${e.localizedMessage}")
            } finally {
                _isCloudSyncing.value = false
            }
        }
    }

    fun signOutUser(context: Context = getApplication()) {
        autoSyncJob?.cancel()
        autoSyncJob = null
        viewModelScope.launch {
            withContext(NonCancellable) {
                try {
                    CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                } catch (_: Exception) {
                    // Best-effort clear credential state
                }
                Firebase.auth.signOut()
            }
            _eventMessage.emit("গুগল অ্যাকাউন্ট থেকে সাইন-আউট করা হয়েছে")
        }
    }

    private fun triggerAutoCloudSyncSilently() {
        val user = Firebase.auth.currentUser ?: return
        autoSyncJob?.cancel()
        autoSyncJob = viewModelScope.launch(Dispatchers.IO) {
            delay(1500L)
            try {
                val activeUser = Firebase.auth.currentUser ?: return@launch
                if (activeUser.uid != user.uid) return@launch
                val txs = repository.allTransactions.first()
                val custs = repository.allCustomers.first()
                val staffList = repository.allStaff.first()
                val suppList = repository.allSuppliers.first()

                syncRepository.saveUserProfile(activeUser.uid, activeUser.email ?: "", "রুচিবিলাস হোটেল & রেস্টুরেন্ট")
                syncRepository.syncTransactions(activeUser.uid, txs)
                syncRepository.syncCustomers(activeUser.uid, custs)
                syncRepository.syncStaff(activeUser.uid, staffList)
                syncRepository.syncSuppliers(activeUser.uid, suppList)
                _lastCloudSyncTime.value = FormatUtils.formatTime(System.currentTimeMillis())
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Background silent auto-sync
            }
        }
    }


    // Staff & Supplier Dialogs
    private val _showStaffKhataDialog = MutableStateFlow(false)
    val showStaffKhataDialog: StateFlow<Boolean> = _showStaffKhataDialog.asStateFlow()


    private val _showSupplierKhataDialog = MutableStateFlow(false)
    val showSupplierKhataDialog: StateFlow<Boolean> = _showSupplierKhataDialog.asStateFlow()

    // PIN Security States
    private val _showPinSettingsDialog = MutableStateFlow(false)
    val showPinSettingsDialog: StateFlow<Boolean> = _showPinSettingsDialog.asStateFlow()

    private val _isAppLocked = MutableStateFlow(PinSecurityManager.isPinEnabled(application))
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    // Full Add Entry Screen state
    private val _isAddEntryScreenOpen = MutableStateFlow(false)
    val isAddEntryScreenOpen: StateFlow<Boolean> = _isAddEntryScreenOpen.asStateFlow()

    private val _addEntryInitialType = MutableStateFlow("IN")
    val addEntryInitialType: StateFlow<String> = _addEntryInitialType.asStateFlow()

    // UI Event messages (Toast/Snackbar)
    private val _eventMessage = MutableSharedFlow<String>()
    val eventMessage: SharedFlow<String> = _eventMessage.asSharedFlow()

    init {
        val database = HotelCashDatabase.getDatabase(application)
        repository = HotelCashRepository(
            transactionDao = database.transactionDao(),
            customerDueDao = database.customerDueDao(),
            dueLogDao = database.dueLogDao(),
            openingCashDao = database.openingCashDao(),
            staffDao = database.staffDao(),
            supplierDao = database.supplierDao(),
            database = database
        )
    }

    // Opening Cash for selected date
    @OptIn(ExperimentalCoroutinesApi::class)
    val openingCash: StateFlow<OpeningCashEntity?> = _selectedDate
        .flatMapLatest { date -> repository.getOpeningCash(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Transactions for selected date
    @OptIn(ExperimentalCoroutinesApi::class)
    val todayTransactions: StateFlow<List<TransactionEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getTransactionsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recent transactions (bounded SQL query for Dashboard fallback)
    val recentTransactions: StateFlow<List<TransactionEntity>> = repository.getRecentTransactions(10)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All transactions (for Transactions tab search & filter)
    val allTransactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered transactions for the Transactions tab
    val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
        allTransactions,
        _transactionSearchQuery,
        _transactionTypeFilter
    ) { list, query, typeFilter ->
        val trimmed = query.trim()
        if (trimmed.isEmpty() && typeFilter == "ALL") {
            list
        } else {
            val hasDigits = trimmed.any { it.isDigit() }
            list.filter { tx ->
                val matchesType = when (typeFilter) {
                    "IN" -> tx.type == "IN"
                    "OUT" -> tx.type == "OUT"
                    else -> true
                }
                if (!matchesType) return@filter false
                if (trimmed.isEmpty()) return@filter true

                tx.category.contains(trimmed, ignoreCase = true) ||
                        tx.note.contains(trimmed, ignoreCase = true) ||
                        (hasDigits && tx.amount.toLong().toString().contains(trimmed))
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Total Cash In for selected date
    @OptIn(ExperimentalCoroutinesApi::class)
    val totalInForSelectedDate: StateFlow<Double> = _selectedDate
        .flatMapLatest { date -> repository.getTotalInForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Total Cash Out for selected date
    @OptIn(ExperimentalCoroutinesApi::class)
    val totalOutForSelectedDate: StateFlow<Double> = _selectedDate
        .flatMapLatest { date -> repository.getTotalOutForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // All-time totals
    val totalInAllTime: StateFlow<Double> = repository.totalInAllTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalOutAllTime: StateFlow<Double> = repository.totalOutAllTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Customers list
    val allCustomers: StateFlow<List<CustomerDueEntity>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredCustomers: StateFlow<List<CustomerDueEntity>> = combine(
        allCustomers,
        _customerSearchQuery
    ) { list, query ->
        if (query.isBlank()) list else {
            list.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.phone.contains(query, ignoreCase = true) ||
                        it.addressOrNote.contains(query, ignoreCase = true)
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Total Unpaid Dues
    val totalUnpaidDues: StateFlow<Double> = repository.totalUnpaidDues
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Due logs for selected customer
    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedCustomerDueLogs: StateFlow<List<DueLogEntity>> = _selectedCustomer
        .flatMapLatest { cust ->
            if (cust != null) repository.getDueLogs(cust.id)
            else MutableStateFlow(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Staff StateFlows
    val allStaff: StateFlow<List<StaffEntity>> = repository.allStaff
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalStaffAdvance: StateFlow<Double> = repository.totalStaffAdvance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Supplier StateFlows
    val allSuppliers: StateFlow<List<SupplierEntity>> = repository.allSuppliers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalSupplierPayable: StateFlow<Double> = repository.totalSupplierPayable
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Actions
    fun setTab(tab: HotelTab) {
        _currentTab.value = tab
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    fun setDateToToday() {
        _selectedDate.value = FormatUtils.formatDate(System.currentTimeMillis())
    }

    fun setDateToYesterday() {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        _selectedDate.value = FormatUtils.formatDate(cal.timeInMillis)
    }

    fun setTransactionSearchQuery(query: String) {
        _transactionSearchQuery.value = query
    }

    fun setTransactionTypeFilter(filter: String) {
        _transactionTypeFilter.value = filter
    }

    fun setCustomerSearchQuery(query: String) {
        _customerSearchQuery.value = query
    }

    fun openAddCustomerDialog() {
        _showAddCustomerDialog.value = true
    }

    fun closeAddCustomerDialog() {
        _showAddCustomerDialog.value = false
    }

    fun openCustomerDetail(customer: CustomerDueEntity) {
        _selectedCustomer.value = customer
    }

    fun closeCustomerDetail() {
        _selectedCustomer.value = null
    }

    fun openSetOpeningCashDialog() {
        _showSetOpeningCashDialog.value = true
    }

    fun closeSetOpeningCashDialog() {
        _showSetOpeningCashDialog.value = false
    }

    fun openDeleteConfirmDialog(transaction: TransactionEntity) {
        _showDeleteConfirmDialog.value = transaction
    }

    fun closeDeleteConfirmDialog() {
        _showDeleteConfirmDialog.value = null
    }

    fun openAddEntryScreen(type: String = "IN") {
        _addEntryInitialType.value = type
        _isAddEntryScreenOpen.value = true
    }

    fun closeAddEntryScreen() {
        _isAddEntryScreenOpen.value = false
    }

    fun addTransaction(
        type: String,
        amount: Double,
        category: String,
        note: String,
        paymentMethod: String,
        dateString: String = _selectedDate.value,
        timestamp: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val tx = TransactionEntity(
                type = type,
                amount = amount,
                category = category,
                note = note,
                paymentMethod = paymentMethod,
                timestamp = timestamp,
                dateString = dateString
            )
            repository.addTransaction(tx)
            closeAddEntryScreen()
            _selectedDate.value = dateString
            triggerAutoCloudSyncSilently()
            _eventMessage.emit(if (type == "IN") "✅ দৈনিক বিক্রি/আয় সফলভাবে যুক্ত হয়েছে" else "✅ দৈনিক খরচ সফলভাবে যুক্ত হয়েছে")
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            closeDeleteConfirmDialog()
            Firebase.auth.currentUser?.let { user ->
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        syncRepository.deleteTransaction(user.uid, transaction.id)
                    } catch (_: Exception) {
                    }
                }
            }
            _eventMessage.emit("🗑️ লেনদেনটি মুছে ফেলা হয়েছে")
        }
    }

    fun openEditTransactionDialog(transaction: TransactionEntity) {
        _transactionToEdit.value = transaction
    }

    fun closeEditTransactionDialog() {
        _transactionToEdit.value = null
    }

    fun updateExistingTransaction(
        id: Long,
        type: String,
        amount: Double,
        category: String,
        note: String,
        paymentMethod: String,
        dateString: String = _selectedDate.value,
        timestamp: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val tx = TransactionEntity(
                id = id,
                type = type,
                amount = amount,
                category = category,
                note = note,
                paymentMethod = paymentMethod,
                timestamp = timestamp,
                dateString = dateString
            )
            repository.updateTransaction(tx)
            closeEditTransactionDialog()
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ লেনদেনটি সফলভাবে আপডেট হয়েছে")
        }
    }


    fun saveOpeningCash(amount: Double, note: String) {
        viewModelScope.launch {
            val dateStr = _selectedDate.value
            repository.setOpeningCash(dateStr, amount, note)
            closeSetOpeningCashDialog()
            _eventMessage.emit("✅ প্রারম্ভিক ক্যাশ ড্রয়ার আপডেট হয়েছে")
        }
    }

    fun addCustomer(name: String, phone: String, addressOrNote: String, initialDue: Double) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val customer = CustomerDueEntity(
                name = name,
                phone = phone,
                addressOrNote = addressOrNote,
                totalDue = initialDue,
                createdAt = now,
                lastUpdated = now
            )
            repository.addCustomer(customer)
            closeAddCustomerDialog()
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ নতুন গ্রাহকের বাকি খাতা তৈরি হয়েছে")
        }
    }

    fun recordDueAdded(customerId: Long, amount: Double, note: String) {
        viewModelScope.launch {
            repository.recordDueAdded(customerId, amount, note)
            // Update selectedCustomer in state
            val current = _selectedCustomer.value
            if (current != null && current.id == customerId) {
                _selectedCustomer.value = current.copy(
                    totalDue = current.totalDue + amount,
                    lastUpdated = System.currentTimeMillis()
                )
            }
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ বাকি যোগ করা হয়েছে")
        }
    }

    fun recordDuePaid(customerId: Long, amount: Double, note: String, paymentMethod: String) {
        viewModelScope.launch {
            val dateStr = _selectedDate.value
            repository.recordDuePaid(customerId, amount, note, paymentMethod, dateStr)
            val current = _selectedCustomer.value
            if (current != null && current.id == customerId) {
                val updatedDue = (current.totalDue - amount).coerceAtLeast(0.0)
                _selectedCustomer.value = current.copy(
                    totalDue = updatedDue,
                    lastUpdated = System.currentTimeMillis()
                )
            }
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ বাকি আদায় ক্যাশে যোগ হয়েছে")
        }
    }

    fun deleteCustomer(customerId: Long) {
        viewModelScope.launch {
            repository.deleteCustomer(customerId)
            closeCustomerDetail()
            Firebase.auth.currentUser?.let { user ->
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        syncRepository.deleteCustomer(user.uid, customerId)
                    } catch (_: Exception) {
                    }
                }
            }
            _eventMessage.emit("🗑️ গ্রাহকের খাতা মুছে ফেলা হয়েছে")
        }
    }


    fun formatTaka(amount: Double): String {
        return FormatUtils.formatTaka(amount)
    }

    fun generateDailyReportSummary(): String {
        val dateStr = _selectedDate.value
        val openCash = openingCash.value?.amount ?: 0.0
        val totalIn = totalInForSelectedDate.value
        val totalOut = totalOutForSelectedDate.value
        val netCash = openCash + totalIn - totalOut
        val unpaidDues = totalUnpaidDues.value

        return buildString {
            appendLine("🏨 রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R)")
            appendLine("📅 দৈনিক ক্যাশ হিসাব বিবরণী • তারিখ: $dateStr")
            appendLine("------------------------------")
            appendLine("💵 শুরুর ড্রয়ার ক্যাশ: ${formatTaka(openCash)}")
            appendLine("📥 মোট বিক্রি/জমা (+): ${formatTaka(totalIn)}")
            appendLine("📤 মোট খরচ (-): ${formatTaka(totalOut)}")
            appendLine("------------------------------")
            appendLine("💰 ড্রয়ারে নিট ক্যাশ: ${formatTaka(netCash)}")
            appendLine("📋 বাজারে মোট বকেয়া বাকি: ${formatTaka(unpaidDues)}")
            appendLine("------------------------------")
            appendLine("রুচিবিলাস হোটেল & রেস্টুরেন্ট ক্যাশ ম্যানেজার।")
        }
    }

    // Monthly Statistics (tracks selectedDate's month via SQL prefix SUM)
    @OptIn(ExperimentalCoroutinesApi::class)
    val monthlyTotalIn: StateFlow<Double> = _selectedDate
        .flatMapLatest { selected ->
            val prefix = if (selected.length >= 7) selected.take(7) else FormatUtils.formatYearMonth(System.currentTimeMillis())
            repository.getTotalInByMonthPrefix(prefix)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val monthlyTotalOut: StateFlow<Double> = _selectedDate
        .flatMapLatest { selected ->
            val prefix = if (selected.length >= 7) selected.take(7) else FormatUtils.formatYearMonth(System.currentTimeMillis())
            repository.getTotalOutByMonthPrefix(prefix)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val monthlyNetProfit: StateFlow<Double> = combine(monthlyTotalIn, monthlyTotalOut) { inAmt, outAmt ->
        inAmt - outAmt
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Custom Date Range & Chart Analytics for Reports
    private val _reportRangePreset = MutableStateFlow(ReportRangePreset.LAST_7_DAYS)
    val reportRangePreset: StateFlow<ReportRangePreset> = _reportRangePreset.asStateFlow()

    private val _reportStartDate = MutableStateFlow(
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }.let { FormatUtils.formatDate(it.timeInMillis) }
    )
    val reportStartDate: StateFlow<String> = _reportStartDate.asStateFlow()

    private val _reportEndDate = MutableStateFlow(FormatUtils.formatDate(System.currentTimeMillis()))
    val reportEndDate: StateFlow<String> = _reportEndDate.asStateFlow()

    fun setReportPresetToday() {
        val today = FormatUtils.formatDate(System.currentTimeMillis())
        _reportStartDate.value = today
        _reportEndDate.value = today
        _reportRangePreset.value = ReportRangePreset.TODAY
    }

    fun setReportPresetLast7Days() {
        val end = FormatUtils.formatDate(System.currentTimeMillis())
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -6) }
        _reportStartDate.value = FormatUtils.formatDate(cal.timeInMillis)
        _reportEndDate.value = end
        _reportRangePreset.value = ReportRangePreset.LAST_7_DAYS
    }

    fun setReportPresetThisMonth() {
        val end = FormatUtils.formatDate(System.currentTimeMillis())
        val cal = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
        _reportStartDate.value = FormatUtils.formatDate(cal.timeInMillis)
        _reportEndDate.value = end
        _reportRangePreset.value = ReportRangePreset.THIS_MONTH
    }

    fun setReportCustomRange(startDate: String, endDate: String) {
        if (startDate <= endDate) {
            _reportStartDate.value = startDate
            _reportEndDate.value = endDate
        } else {
            _reportStartDate.value = endDate
            _reportEndDate.value = startDate
        }
        _reportRangePreset.value = ReportRangePreset.CUSTOM
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val rangeTransactions: StateFlow<List<TransactionEntity>> = combine(
        _reportStartDate,
        _reportEndDate
    ) { start, end -> start to end }
        .flatMapLatest { (start, end) ->
            repository.getTransactionsForDateRange(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rangeTotalIn: StateFlow<Double> = rangeTransactions.map { list ->
        var sum = 0.0
        for (tx in list) {
            if (tx.type == "IN") sum += tx.amount
        }
        sum
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val rangeTotalOut: StateFlow<Double> = rangeTransactions.map { list ->
        var sum = 0.0
        for (tx in list) {
            if (tx.type == "OUT") sum += tx.amount
        }
        sum
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val rangeNetProfit: StateFlow<Double> = combine(rangeTotalIn, rangeTotalOut) { inAmt, outAmt ->
        inAmt - outAmt
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val rangeCategorySummaries: StateFlow<List<CategorySummary>> = rangeTransactions.map { list ->
        list.groupBy { it.category to it.type }
            .map { (key, txs) ->
                CategorySummary(
                    category = key.first,
                    type = key.second,
                    totalAmount = txs.sumOf { it.amount },
                    count = txs.size
                )
            }
            .sortedByDescending { it.totalAmount }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyChartPoints: StateFlow<List<DailyChartPoint>> = combine(
        rangeTransactions,
        _reportStartDate,
        _reportEndDate
    ) { list, startStr, endStr ->
        val grouped = list.groupBy { it.dateString }
        val points = mutableListOf<DailyChartPoint>()

        val startDate = FormatUtils.parseDate(startStr)
        val endDate = FormatUtils.parseDate(endStr)

        if (startDate != null && endDate != null) {
            val cal = Calendar.getInstance().apply { time = endDate }
            val tempDays = mutableListOf<Date>()
            // Show up to 10 most recent days in the selected range for clean bar chart readability
            while (!cal.time.before(startDate) && tempDays.size < 10) {
                tempDays.add(cal.time)
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            tempDays.reverse()
            for (d in tempDays) {
                val timeMs = d.time
                val ds = FormatUtils.formatDate(timeMs)
                val dayTxs = grouped[ds].orEmpty()
                var dayIn = 0.0
                var dayOut = 0.0
                for (tx in dayTxs) {
                    if (tx.type == "IN") dayIn += tx.amount else dayOut += tx.amount
                }
                points.add(
                    DailyChartPoint(
                        dateString = ds,
                        shortLabel = FormatUtils.formatShortDayMonth(timeMs),
                        totalIn = dayIn,
                        totalOut = dayOut
                    )
                )
            }
        }
        points
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dialog openers and actions
    fun openCashCounterDialog() { _showCashCounterDialog.value = true }
    fun closeCashCounterDialog() { _showCashCounterDialog.value = false }

    fun openDayClosureDialog() { _showDayClosureDialog.value = true }
    fun closeDayClosureDialog() { _showDayClosureDialog.value = false }

    fun openBackupRestoreDialog() { _showBackupRestoreDialog.value = true }
    fun closeBackupRestoreDialog() { _showBackupRestoreDialog.value = false }

    fun openStaffKhataDialog() { _showStaffKhataDialog.value = true }
    fun closeStaffKhataDialog() { _showStaffKhataDialog.value = false }

    fun openSupplierKhataDialog() { _showSupplierKhataDialog.value = true }
    fun closeSupplierKhataDialog() { _showSupplierKhataDialog.value = false }

    fun openPinSettingsDialog() { _showPinSettingsDialog.value = true }
    fun closePinSettingsDialog() { _showPinSettingsDialog.value = false }

    fun unlockApp() { _isAppLocked.value = false }
    fun refreshPinLockStatus(context: Context) {
        val enabled = PinSecurityManager.isPinEnabled(context)
        if (!enabled) _isAppLocked.value = false
    }

    // Staff actions
    fun addStaff(name: String, role: String, salary: Double, phone: String) {
        viewModelScope.launch {
            repository.addStaff(
                StaffEntity(name = name, role = role, monthlySalary = salary, phone = phone)
            )
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ নতুন কর্মচারী সফলভাবে যুক্ত হয়েছে")
        }
    }

    fun recordStaffAdvance(staffId: Long, amount: Double, note: String) {
        viewModelScope.launch {
            repository.recordStaffAdvance(staffId, amount, note, _selectedDate.value)
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ কর্মচারীর অগ্রিম টাকা ড্রয়ার থেকে কাটা হয়েছে")
        }
    }

    fun recordStaffSalary(staffId: Long, amount: Double, advanceDeduct: Double, note: String) {
        viewModelScope.launch {
            repository.recordStaffSalaryPaid(staffId, amount, advanceDeduct, note, _selectedDate.value)
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ কর্মচারীর বেতন পরিশোধ ড্রয়ারে যুক্ত হয়েছে")
        }
    }

    fun deleteStaff(staff: StaffEntity) {
        viewModelScope.launch {
            repository.deleteStaff(staff)
            Firebase.auth.currentUser?.let { user ->
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        syncRepository.deleteStaff(user.uid, staff.id)
                    } catch (_: Exception) {
                    }
                }
            }
            _eventMessage.emit("🗑️ কর্মচারী তালিকা থেকে সরানো হয়েছে")
        }
    }

    // Supplier actions
    fun addSupplier(name: String, category: String, phone: String, initialDue: Double, address: String) {
        viewModelScope.launch {
            repository.addSupplier(
                SupplierEntity(name = name, category = category, phone = phone, totalPayable = initialDue, address = address)
            )
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ নতুন মহাজন / সাপ্লায়ার যুক্ত হয়েছে")
        }
    }

    fun recordSupplierBill(supplierId: Long, amount: Double, note: String) {
        viewModelScope.launch {
            repository.recordSupplierBillAdded(supplierId, amount, note, _selectedDate.value)
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ বাকিতে মালের দেনা যুক্ত হয়েছে")
        }
    }

    fun recordSupplierPayment(supplierId: Long, amount: Double, note: String, paymentMethod: String) {
        viewModelScope.launch {
            repository.recordSupplierPaymentGiven(supplierId, amount, note, paymentMethod, _selectedDate.value)
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("✅ মহাজনের দেনা পরিশোধ ক্যাশ ড্রয়ার থেকে কাটা হয়েছে")
        }
    }

    fun deleteSupplier(supplier: SupplierEntity) {
        viewModelScope.launch {
            repository.deleteSupplier(supplier)
            Firebase.auth.currentUser?.let { user ->
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        syncRepository.deleteSupplier(user.uid, supplier.id)
                    } catch (_: Exception) {
                    }
                }
            }
            _eventMessage.emit("🗑️ মহাজন তালিকা থেকে সরানো হয়েছে")
        }
    }


    // PDF & Excel (CSV) generation offloaded to Dispatchers.IO
    fun generateAndSharePdfReport(context: Context) {
        val dateStr = _selectedDate.value
        val openAmount = openingCash.value?.amount ?: 0.0
        val inAmt = totalInForSelectedDate.value
        val outAmt = totalOutForSelectedDate.value
        val unpaid = totalUnpaidDues.value
        val payable = totalSupplierPayable.value
        val advance = totalStaffAdvance.value
        val txs = todayTransactions.value

        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                PdfReportHelper.createDailyPdfFile(
                    context = context,
                    dateString = dateStr,
                    openingCash = openAmount,
                    totalIn = inAmt,
                    totalOut = outAmt,
                    unpaidDues = unpaid,
                    supplierPayable = payable,
                    staffAdvance = advance,
                    transactions = txs
                )
            }
            if (file != null) {
                val shared = PdfReportHelper.sharePdfFile(
                    context = context,
                    file = file,
                    subject = "রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R) দৈনিক রিপোর্ট ($dateStr)"
                )
                if (!shared) {
                    _eventMessage.emit("⚠️ PDF শেয়ার করার জন্য কোনো উপযুক্ত অ্যাপ পাওয়া যায়নি")
                }
            } else {
                _eventMessage.emit("❌ PDF ফাইল তৈরিতে সমস্যা হয়েছে")
            }
        }
    }

    fun generateAndShareRangePdfReport(context: Context) {
        val startDate = _reportStartDate.value
        val endDate = _reportEndDate.value
        val inAmt = rangeTotalIn.value
        val outAmt = rangeTotalOut.value
        val unpaid = totalUnpaidDues.value
        val payable = totalSupplierPayable.value
        val advance = totalStaffAdvance.value
        val txs = rangeTransactions.value

        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                PdfReportHelper.createRangePdfFile(
                    context = context,
                    startDate = startDate,
                    endDate = endDate,
                    totalIn = inAmt,
                    totalOut = outAmt,
                    unpaidDues = unpaid,
                    supplierPayable = payable,
                    staffAdvance = advance,
                    transactions = txs
                )
            }
            if (file != null) {
                val shared = PdfReportHelper.sharePdfFile(
                    context = context,
                    file = file,
                    subject = "রুচিবিলাস হোটেল (RH&R) PDF রিপোর্ট ($startDate - $endDate)"
                )
                if (!shared) {
                    _eventMessage.emit("⚠️ PDF শেয়ার করার জন্য কোনো উপযুক্ত অ্যাপ পাওয়া যায়নি")
                }
            } else {
                _eventMessage.emit("❌ PDF ফাইল তৈরিতে সমস্যা হয়েছে")
            }
        }
    }

    fun exportAndShareRangeCsvReport(context: Context) {
        val startDate = _reportStartDate.value
        val endDate = _reportEndDate.value
        val inAmt = rangeTotalIn.value
        val outAmt = rangeTotalOut.value
        val unpaid = totalUnpaidDues.value
        val payable = totalSupplierPayable.value
        val advance = totalStaffAdvance.value
        val txs = rangeTransactions.value

        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                CsvExportHelper.createCsvReportFile(
                    context = context,
                    startDate = startDate,
                    endDate = endDate,
                    totalIn = inAmt,
                    totalOut = outAmt,
                    unpaidDues = unpaid,
                    supplierPayable = payable,
                    staffAdvance = advance,
                    transactions = txs
                )
            }
            if (file != null) {
                CsvExportHelper.shareCsvFile(context, file, startDate, endDate)
            } else {
                _eventMessage.emit("❌ Excel/CSV ফাইল তৈরিতে সমস্যা হয়েছে")
            }
        }
    }

    fun addQuickFoodOrder(itemsSummary: String, totalAmount: Double, paymentMethod: String = "CASH") {
        val dateStr = _selectedDate.value
        addTransaction(
            type = "IN",
            amount = totalAmount,
            category = "দ্রুত খাবার বিক্রি",
            note = itemsSummary,
            paymentMethod = paymentMethod,
            dateString = dateStr
        )
    }

    fun closeDayAndCarryForward(tomorrowOpeningAmount: Double) {
        val currentDateStr = _selectedDate.value
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val cal = Calendar.getInstance()
                val parsed = FormatUtils.parseDate(currentDateStr)
                if (parsed != null) cal.time = parsed
                cal.add(Calendar.DAY_OF_YEAR, 1)
                val tomorrowDate = FormatUtils.formatDate(cal.timeInMillis)

                repository.setOpeningCash(tomorrowDate, tomorrowOpeningAmount, "আগের দিনের সমাপনী ক্যাশ")
            }
            closeDayClosureDialog()
            _eventMessage.emit("🌙 দিনের হিসাব সমাপ্ত হয়েছে ও কালকের প্রারম্ভিক ক্যাশ সেট হয়েছে")
        }
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val txs = repository.allTransactions.first()
        val custs = repository.allCustomers.first()
        val staffList = repository.allStaff.first()
        val suppList = repository.allSuppliers.first()

        val root = org.json.JSONObject()
        root.put("app", "RH&R_Hotel_Cash")
        root.put("version", 1)
        root.put("exportDate", System.currentTimeMillis())

        val txArray = org.json.JSONArray()
        txs.forEach { tx ->
            val obj = org.json.JSONObject()
            obj.put("type", tx.type)
            obj.put("amount", tx.amount)
            obj.put("category", tx.category)
            obj.put("note", tx.note)
            obj.put("paymentMethod", tx.paymentMethod)
            obj.put("timestamp", tx.timestamp)
            obj.put("dateString", tx.dateString)
            txArray.put(obj)
        }
        root.put("transactions", txArray)

        val custArray = org.json.JSONArray()
        custs.forEach { c ->
            val obj = org.json.JSONObject()
            obj.put("name", c.name)
            obj.put("phone", c.phone)
            obj.put("addressOrNote", c.addressOrNote)
            obj.put("totalDue", c.totalDue)
            obj.put("createdAt", c.createdAt)
            obj.put("lastUpdated", c.lastUpdated)
            custArray.put(obj)
        }
        root.put("customers", custArray)

        val staffArray = org.json.JSONArray()
        staffList.forEach { s ->
            val obj = org.json.JSONObject()
            obj.put("name", s.name)
            obj.put("role", s.role)
            obj.put("monthlySalary", s.monthlySalary)
            obj.put("phone", s.phone)
            obj.put("totalAdvanceTaken", s.totalAdvanceTaken)
            staffArray.put(obj)
        }
        root.put("staff", staffArray)

        val suppArray = org.json.JSONArray()
        suppList.forEach { sp ->
            val obj = org.json.JSONObject()
            obj.put("name", sp.name)
            obj.put("category", sp.category)
            obj.put("phone", sp.phone)
            obj.put("totalPayable", sp.totalPayable)
            obj.put("address", sp.address)
            suppArray.put(obj)
        }
        root.put("suppliers", suppArray)

        root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Boolean {
        return try {
            val parsed = withContext(Dispatchers.Default) {
                val root = org.json.JSONObject(jsonString)
                val txArray = root.optJSONArray("transactions")
                val custArray = root.optJSONArray("customers")
                val staffArray = root.optJSONArray("staff")
                val suppArray = root.optJSONArray("suppliers")
                if (txArray == null && custArray == null && staffArray == null && suppArray == null) {
                    throw IllegalArgumentException("Missing backup sections")
                }
                val defaultDateStr = FormatUtils.formatDate(System.currentTimeMillis())

                val customers = buildList {
                    if (custArray != null) {
                        for (i in 0 until custArray.length()) {
                            val c = custArray.getJSONObject(i)
                            add(
                                CustomerDueEntity(
                                    name = c.optString("name", "গ্রাহক"),
                                    phone = c.optString("phone", ""),
                                    addressOrNote = c.optString("addressOrNote", ""),
                                    totalDue = c.optDouble("totalDue", 0.0).coerceAtLeast(0.0),
                                    createdAt = c.optLong("createdAt", System.currentTimeMillis()),
                                    lastUpdated = c.optLong("lastUpdated", System.currentTimeMillis())
                                )
                            )
                        }
                    }
                }

                val transactions = buildList {
                    if (txArray != null) {
                        for (i in 0 until txArray.length()) {
                            val t = txArray.getJSONObject(i)
                            val rawType = t.optString("type", "IN")
                            add(
                                TransactionEntity(
                                    type = if (rawType == "OUT") "OUT" else "IN",
                                    amount = t.optDouble("amount", 0.0).coerceAtLeast(0.0),
                                    category = t.optString("category", "সাধারণ"),
                                    note = t.optString("note", ""),
                                    paymentMethod = t.optString("paymentMethod", "CASH"),
                                    timestamp = t.optLong("timestamp", System.currentTimeMillis()),
                                    dateString = t.optString("dateString", defaultDateStr)
                                )
                            )
                        }
                    }
                }

                val staffList = buildList {
                    if (staffArray != null) {
                        for (i in 0 until staffArray.length()) {
                            val s = staffArray.getJSONObject(i)
                            add(
                                StaffEntity(
                                    name = s.optString("name", "কর্মচারী"),
                                    role = s.optString("role", "স্টাফ"),
                                    monthlySalary = s.optDouble("monthlySalary", 0.0).coerceAtLeast(0.0),
                                    phone = s.optString("phone", ""),
                                    totalAdvanceTaken = s.optDouble("totalAdvanceTaken", 0.0).coerceAtLeast(0.0)
                                )
                            )
                        }
                    }
                }

                val suppliers = buildList {
                    if (suppArray != null) {
                        for (i in 0 until suppArray.length()) {
                            val sp = suppArray.getJSONObject(i)
                            add(
                                SupplierEntity(
                                    name = sp.optString("name", "মহাজন"),
                                    category = sp.optString("category", "সাপ্লায়ার"),
                                    phone = sp.optString("phone", ""),
                                    totalPayable = sp.optDouble("totalPayable", 0.0).coerceAtLeast(0.0),
                                    address = sp.optString("address", "")
                                )
                            )
                        }
                    }
                }

                Tuple4(customers, transactions, staffList, suppliers)
            }

            withContext(Dispatchers.IO) {
                repository.importAllBatchesAtomic(
                    customers = parsed.customers,
                    transactions = parsed.transactions,
                    staffList = parsed.staffList,
                    suppliers = parsed.suppliers
                )
            }
            triggerAutoCloudSyncSilently()
            _eventMessage.emit("🎉 ব্যাকআপ ডাটা সফলভাবে রিস্টোর হয়েছে!")
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    private data class Tuple4<A, B, C, D>(
        val customers: A,
        val transactions: B,
        val staffList: C,
        val suppliers: D
    )
}
