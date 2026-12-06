package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import com.example.ui.components.AddCustomerDialog
import com.example.ui.components.BackupRestoreDialog
import com.example.ui.components.CashCounterDialog
import com.example.ui.components.CloudSyncDialog
import com.example.ui.components.CustomerDueDetailDialog
import com.example.ui.components.DayClosureDialog
import com.example.ui.components.PinSettingsDialog
import com.example.ui.components.SetOpeningCashDialog
import com.example.ui.components.StaffKhataDialog
import com.example.ui.components.SupplierKhataDialog
import com.example.ui.screens.AddEntryScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DueLedgerScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SignInScreen
import com.example.ui.screens.TransactionsListScreen
import com.example.ui.theme.HotelCashTheme
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGreenPrimary
import com.example.ui.viewmodel.HotelCashViewModel
import com.example.ui.viewmodel.HotelTab
import com.example.util.FormatUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {

    private val viewModel: HotelCashViewModel by viewModels()


    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HotelCashTheme {
                val context = LocalContext.current
                val snackbarHostState = remember { SnackbarHostState() }
                val auth = Firebase.auth
                val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

                val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
                val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()
                val isAddEntryScreenOpen by viewModel.isAddEntryScreenOpen.collectAsStateWithLifecycle()
                val addEntryInitialType by viewModel.addEntryInitialType.collectAsStateWithLifecycle()
                val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()

                // Dialog visibility states (heavy lists collected only inside open dialogs)
                val showAddCust by viewModel.showAddCustomerDialog.collectAsStateWithLifecycle()
                val selectedCust by viewModel.selectedCustomer.collectAsStateWithLifecycle()
                val showSetOpening by viewModel.showSetOpeningCashDialog.collectAsStateWithLifecycle()
                val txToDelete by viewModel.showDeleteConfirmDialog.collectAsStateWithLifecycle()
                val txToEdit by viewModel.transactionToEdit.collectAsStateWithLifecycle()

                val showCashCounter by viewModel.showCashCounterDialog.collectAsStateWithLifecycle()
                val showDayClosure by viewModel.showDayClosureDialog.collectAsStateWithLifecycle()
                val showBackupRestore by viewModel.showBackupRestoreDialog.collectAsStateWithLifecycle()
                val showStaffKhata by viewModel.showStaffKhataDialog.collectAsStateWithLifecycle()
                val showSupplierKhata by viewModel.showSupplierKhataDialog.collectAsStateWithLifecycle()
                val showPinSettings by viewModel.showPinSettingsDialog.collectAsStateWithLifecycle()
                val showCloudSync by viewModel.showCloudSyncDialog.collectAsStateWithLifecycle()
                var showTopBarMenu by remember { mutableStateOf(false) }

                val isEntryEditorOpen = isAddEntryScreenOpen || txToEdit != null

                // System BackHandler for non-dashboard tabs and customer details
                BackHandler(enabled = currentUser != null && !isAppLocked && !isEntryEditorOpen) {
                    if (selectedCust != null) {
                        viewModel.closeCustomerDetail()
                    } else if (currentTab != HotelTab.DASHBOARD) {
                        viewModel.setTab(HotelTab.DASHBOARD)
                    }
                }

                // Collect event messages for Snackbar
                LaunchedEffect(Unit) {
                    viewModel.eventMessage.collectLatest { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    val isMainScaffoldVisible = currentUser != null && !isAppLocked && !isEntryEditorOpen
                    if (currentUser == null) {
                        // Google Sign-In Gate (Auth required for cloud synchronization & data integrity)
                        SignInScreen(
                            onSignInSuccess = {
                                viewModel.openCloudSyncDialog()
                            }
                        )
                    } else key(currentUser!!.uid) {
                        if (isAppLocked) {
                            // Security PIN Lock Screen
                            PinLockScreen(
                                onUnlockSuccess = { viewModel.unlockApp() }
                            )
                        } else if (isEntryEditorOpen) {
                            // Unified Jetpack Compose Entry / Edit Screen
                            val editingTx = txToEdit
                            AddEntryScreen(
                                initialType = editingTx?.type ?: addEntryInitialType,
                                initialDate = editingTx?.dateString ?: selectedDate,
                                transactionToEdit = editingTx,
                                onNavigateBack = {
                                    if (editingTx != null) viewModel.closeEditTransactionDialog()
                                    else viewModel.closeAddEntryScreen()
                                },
                                onSaveEntry = { type, amount, category, note, paymentMethod, dateString ->
                                    if (editingTx != null) {
                                        viewModel.updateExistingTransaction(
                                            id = editingTx.id,
                                            type = type,
                                            amount = amount,
                                            category = category,
                                            note = note,
                                            paymentMethod = paymentMethod,
                                            dateString = dateString,
                                            timestamp = editingTx.timestamp
                                        )
                                    } else {
                                        viewModel.addTransaction(
                                            type = type,
                                            amount = amount,
                                            category = category,
                                            note = note,
                                            paymentMethod = paymentMethod,
                                            dateString = dateString
                                        )
                                    }
                                }
                            )
                        } else {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val isWideScreen = maxWidth >= 600.dp
                                val tabs = remember {
                                    listOf(
                                        HotelTab.DASHBOARD to R.drawable.ic_point_of_sale,
                                        HotelTab.TRANSACTIONS to R.drawable.ic_receipt_long,
                                        HotelTab.DUE_LEDGER to R.drawable.ic_menu_book,
                                        HotelTab.REPORTS to R.drawable.ic_assessment
                                    )
                                }

                                Scaffold(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .windowInsetsPadding(WindowInsets.safeDrawing),
                                    snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                title = {
                                    BatchedHotelTitle()
                                },
                                actions = {
                                    IconButton(
                                        onClick = { viewModel.openCashCounterDialog() },
                                        modifier = Modifier.testTag("appbar_cash_counter_button")
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_calculate),
                                            contentDescription = "নোট গণক",
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(23.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.openCloudSyncDialog() },
                                        modifier = Modifier.testTag("appbar_cloud_sync_button")
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_cloud_sync),
                                            contentDescription = "ক্লাউড সিঙ্ক",
                                            tint = Color(0xFF2563EB),
                                            modifier = Modifier.size(23.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.openAddEntryScreen("IN") },
                                        modifier = Modifier.testTag("appbar_add_entry_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddCircle,
                                            contentDescription = "নতুন এন্ট্রি যোগ করুন",
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Box {
                                        IconButton(
                                            onClick = { showTopBarMenu = true },
                                            modifier = Modifier.testTag("appbar_more_menu_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MoreVert,
                                                contentDescription = "আরো অপশন",
                                                tint = Color(0xFF0F172A),
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = showTopBarMenu,
                                            onDismissRequest = { showTopBarMenu = false },
                                            modifier = Modifier.background(Color.White)
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "PDF ডাউনলোড ও প্রিন্ট",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF0F172A)
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.ic_picture_as_pdf),
                                                        contentDescription = null,
                                                        tint = Color(0xFFDC2626),
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                },
                                                onClick = {
                                                    showTopBarMenu = false
                                                    viewModel.generateAndSharePdfReport(context)
                                                },
                                                modifier = Modifier.testTag("appbar_pdf_button")
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "পিন সিকিউরিটি",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF0F172A)
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Lock,
                                                        contentDescription = null,
                                                        tint = Color(0xFF0F172A)
                                                    )
                                                },
                                                onClick = {
                                                    showTopBarMenu = false
                                                    viewModel.openPinSettingsDialog()
                                                },
                                                modifier = Modifier.testTag("appbar_pin_button")
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "ডাটা ব্যাকআপ ও রিস্টোর",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF0F172A)
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.ic_security),
                                                        contentDescription = null,
                                                        tint = Color(0xFF059669),
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                },
                                                onClick = {
                                                    showTopBarMenu = false
                                                    viewModel.openBackupRestoreDialog()
                                                },
                                                modifier = Modifier.testTag("appbar_backup_button")
                                            )
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color(0xFFFFFDF5)
                                )
                            )
                        },
                        bottomBar = {
                            if (!isWideScreen) {
                                NavigationBar(
                                    containerColor = Color(0xFFFFFDF5),
                                    tonalElevation = 8.dp,
                                    modifier = Modifier.testTag("hotel_bottom_navigation")
                                ) {
                                    tabs.forEach { (tab, iconRes) ->
                                        val isSelected = currentTab == tab
                                        NavigationBarItem(
                                            selected = isSelected,
                                            onClick = { viewModel.setTab(tab) },
                                            icon = {
                                                Icon(
                                                    painter = painterResource(id = iconRes),
                                                    contentDescription = tab.titleBn,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.titleBn,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = Color(0xFFB45309),
                                                selectedTextColor = Color(0xFFB45309),
                                                indicatorColor = Color(0xFFFDE68A),
                                                unselectedIconColor = Color(0xFF78716C),
                                                unselectedTextColor = Color(0xFF78716C)
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .background(Color(0xFFFFFDF5))
                        ) {
                            if (isWideScreen) {
                                NavigationRail(
                                    containerColor = Color(0xFFFFFDF5),
                                    modifier = Modifier.testTag("hotel_navigation_rail")
                                ) {
                                    tabs.forEach { (tab, iconRes) ->
                                        val isSelected = currentTab == tab
                                        NavigationRailItem(
                                            selected = isSelected,
                                            onClick = { viewModel.setTab(tab) },
                                            icon = {
                                                Icon(
                                                    painter = painterResource(id = iconRes),
                                                    contentDescription = tab.titleBn,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.titleBn,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = Color(0xFFB45309),
                                                selectedTextColor = Color(0xFFB45309),
                                                indicatorColor = Color(0xFFFDE68A),
                                                unselectedIconColor = Color(0xFF78716C),
                                                unselectedTextColor = Color(0xFF78716C)
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 840.dp)
                                        .fillMaxSize()
                                ) {
                                    Crossfade(
                                        targetState = currentTab,
                                        animationSpec = tween(120),
                                        label = "tab_crossfade"
                                    ) { tab ->
                                        when (tab) {
                                            HotelTab.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                                            HotelTab.TRANSACTIONS -> TransactionsListScreen(viewModel = viewModel)
                                            HotelTab.DUE_LEDGER -> DueLedgerScreen(viewModel = viewModel)
                                            HotelTab.REPORTS -> ReportsScreen(viewModel = viewModel)
                                        }
                                    }
                                }
                            }
                        }

                        if (showSetOpening) {
                            val openingCashObj by viewModel.openingCash.collectAsStateWithLifecycle()
                            SetOpeningCashDialog(
                                initialAmount = openingCashObj?.amount ?: 0.0,
                                onDismiss = { viewModel.closeSetOpeningCashDialog() },
                                onSave = { amount, note ->
                                    viewModel.saveOpeningCash(amount, note)
                                }
                            )
                        }

                        if (showAddCust) {
                            AddCustomerDialog(
                                onDismiss = { viewModel.closeAddCustomerDialog() },
                                onSave = { name, phone, address, initialDue ->
                                    viewModel.addCustomer(name, phone, address, initialDue)
                                }
                            )
                        }

                        selectedCust?.let { cust ->
                            val selectedCustDueLogs by viewModel.selectedCustomerDueLogs.collectAsStateWithLifecycle()
                            CustomerDueDetailDialog(
                                customer = cust,
                                logs = selectedCustDueLogs,
                                onDismiss = { viewModel.closeCustomerDetail() },
                                onAddDue = { amount, note ->
                                    viewModel.recordDueAdded(cust.id, amount, note)
                                },
                                onPayDue = { amount, note, method ->
                                    viewModel.recordDuePaid(cust.id, amount, note, method)
                                },
                                onDeleteCustomer = {
                                    viewModel.deleteCustomer(cust.id)
                                }
                            )
                        }

                        txToDelete?.let { tx ->
                            AlertDialog(
                                onDismissRequest = { viewModel.closeDeleteConfirmDialog() },
                                title = {
                                    Text(
                                        text = "লেনদেনটি মুছতে চান?",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = HotelExpenseRed
                                    )
                                },
                                text = {
                                    val formattedAmount = FormatUtils.formatTaka(tx.amount)
                                    Text(
                                        text = "খাত: ${tx.category}\nটাকা: $formattedAmount\nএটি স্থায়ীভাবে মুছে যাবে।",
                                        fontSize = 13.sp
                                    )
                                },
                                confirmButton = {
                                    Button(
                                        onClick = { viewModel.deleteTransaction(tx) },
                                        colors = ButtonDefaults.buttonColors(containerColor = HotelExpenseRed)
                                    ) {
                                        Text("মুছে ফেলুন", color = Color.White)
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { viewModel.closeDeleteConfirmDialog() }) {
                                        Text("বাতিল")
                                    }
                                }
                            )
                        }

                        // Cash Denomination Counter Dialog
                        if (showCashCounter) {
                            val openingCashObj by viewModel.openingCash.collectAsStateWithLifecycle()
                            val totalIn by viewModel.totalInForSelectedDate.collectAsStateWithLifecycle()
                            val totalOut by viewModel.totalOutForSelectedDate.collectAsStateWithLifecycle()
                            val drawerBalance = (openingCashObj?.amount ?: 0.0) + totalIn - totalOut
                            CashCounterDialog(
                                systemDrawerBalance = drawerBalance,
                                onDismiss = { viewModel.closeCashCounterDialog() }
                            )
                        }

                        // Day Closure Dialog
                        if (showDayClosure) {
                            val openingCashObj by viewModel.openingCash.collectAsStateWithLifecycle()
                            val totalIn by viewModel.totalInForSelectedDate.collectAsStateWithLifecycle()
                            val totalOut by viewModel.totalOutForSelectedDate.collectAsStateWithLifecycle()
                            DayClosureDialog(
                                currentDate = selectedDate,
                                openingCash = openingCashObj?.amount ?: 0.0,
                                totalIn = totalIn,
                                totalOut = totalOut,
                                onDismiss = { viewModel.closeDayClosureDialog() },
                                onConfirmClosure = { tomorrowCarry ->
                                    viewModel.closeDayAndCarryForward(tomorrowCarry)
                                }
                            )
                        }

                        // Backup & Restore Dialog
                        if (showBackupRestore) {
                            BackupRestoreDialog(
                                onDismiss = { viewModel.closeBackupRestoreDialog() },
                                onExportBackup = { viewModel.exportBackupJson() },
                                onImportBackup = { json -> viewModel.importBackupJson(json) }
                            )
                        }

                        // Staff Salary & Advance Khata Dialog
                        if (showStaffKhata) {
                            val allStaff by viewModel.allStaff.collectAsStateWithLifecycle()
                            val totalStaffAdvance by viewModel.totalStaffAdvance.collectAsStateWithLifecycle()
                            StaffKhataDialog(
                                staffList = allStaff,
                                totalAdvance = totalStaffAdvance,
                                onDismiss = { viewModel.closeStaffKhataDialog() },
                                onAddStaff = { name, role, salary, phone ->
                                    viewModel.addStaff(name, role, salary, phone)
                                },
                                onRecordAdvance = { staffId, amount, note ->
                                    viewModel.recordStaffAdvance(staffId, amount, note)
                                },
                                onRecordSalary = { staffId, amount, advanceDeduct, note ->
                                    viewModel.recordStaffSalary(staffId, amount, advanceDeduct, note)
                                },
                                onDeleteStaff = { staff ->
                                    viewModel.deleteStaff(staff)
                                }
                            )
                        }

                        // Supplier Dena Khata Dialog
                        if (showSupplierKhata) {
                            val allSuppliers by viewModel.allSuppliers.collectAsStateWithLifecycle()
                            val totalSupplierPayable by viewModel.totalSupplierPayable.collectAsStateWithLifecycle()
                            SupplierKhataDialog(
                                supplierList = allSuppliers,
                                totalPayable = totalSupplierPayable,
                                onDismiss = { viewModel.closeSupplierKhataDialog() },
                                onAddSupplier = { name, category, phone, due, address ->
                                    viewModel.addSupplier(name, category, phone, due, address)
                                },
                                onAddBill = { supplierId, amount, note ->
                                    viewModel.recordSupplierBill(supplierId, amount, note)
                                },
                                onPaySupplier = { supplierId, amount, note, method ->
                                    viewModel.recordSupplierPayment(supplierId, amount, note, method)
                                },
                                onDeleteSupplier = { supplier ->
                                    viewModel.deleteSupplier(supplier)
                                }
                            )
                        }

                        // Security PIN Lock Settings Dialog
                        if (showPinSettings) {
                            PinSettingsDialog(
                                onDismiss = { viewModel.closePinSettingsDialog() },
                                onPinUpdated = { viewModel.refreshPinLockStatus(context) }
                            )
                        }

                        // Google Cloud Firestore Sync Dialog
                        if (showCloudSync) {
                            val isCloudSyncing by viewModel.isCloudSyncing.collectAsStateWithLifecycle()
                            val lastSyncTime by viewModel.lastCloudSyncTime.collectAsStateWithLifecycle()
                            CloudSyncDialog(
                                userEmail = currentUser?.email,
                                isSyncing = isCloudSyncing,
                                lastSyncTime = lastSyncTime,
                                onSyncToCloud = { viewModel.syncAllToCloud() },
                                onRestoreFromCloud = { viewModel.restoreFromCloud() },
                                onSignOut = { viewModel.signOutUser(context) },
                                onDismiss = { viewModel.closeCloudSyncDialog() }
                            )
                        }
                    }
                            }
                        }
                    }

                    if (!isMainScaffoldVisible) {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BatchedHotelTitle() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFFEF3C7),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFF59E0B)),
            modifier = Modifier.size(40.dp)
        ) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_ruchibilas_emblem),
                contentDescription = "রুচিবিলাস লোগো",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "রুচিবিলাস হোটেল & রেস্টুরেন্ট",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E1B0E),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "RH&R • দৈনিক ক্যাশ ও বাকি খাতা",
                fontSize = 11.sp,
                color = Color(0xFF78716C),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
