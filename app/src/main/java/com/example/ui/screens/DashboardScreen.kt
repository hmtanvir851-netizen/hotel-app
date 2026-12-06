package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.TransactionEntity
import com.example.ui.components.DrawerCashHeroCard
import com.example.ui.components.InOutStatCards
import com.example.ui.components.QuickActionButtons
import com.example.ui.components.QuickFoodMenuSection
import com.example.ui.components.TransactionItem
import com.example.ui.theme.HotelAmberPrimary
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGreenPrimary
import com.example.ui.viewmodel.HotelCashViewModel
import com.example.ui.viewmodel.HotelTab
import com.example.util.FormatUtils
import java.util.Calendar

@Composable
fun DashboardScreen(
    viewModel: HotelCashViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val openingCashObj by viewModel.openingCash.collectAsStateWithLifecycle()
    val totalIn by viewModel.totalInForSelectedDate.collectAsStateWithLifecycle()
    val totalOut by viewModel.totalOutForSelectedDate.collectAsStateWithLifecycle()
    val todayTransactions by viewModel.todayTransactions.collectAsStateWithLifecycle()
    val recentTransactions by viewModel.recentTransactions.collectAsStateWithLifecycle()
    val totalUnpaidDues by viewModel.totalUnpaidDues.collectAsStateWithLifecycle()

    val recentFallbackTransactions = remember(todayTransactions, recentTransactions) {
        if (todayTransactions.isNotEmpty()) emptyList() else recentTransactions
    }

    val onOpenDelete: (TransactionEntity) -> Unit = remember(viewModel) {
        { viewModel.openDeleteConfirmDialog(it) }
    }
    val onOpenEdit: (TransactionEntity) -> Unit = remember(viewModel) {
        { viewModel.openEditTransactionDialog(it) }
    }

    DashboardContent(
        selectedDate = selectedDate,
        openingCash = openingCashObj?.amount ?: 0.0,
        totalIn = totalIn,
        totalOut = totalOut,
        todayTransactions = todayTransactions,
        recentFallbackTransactions = recentFallbackTransactions,
        totalUnpaidDues = totalUnpaidDues,
        onSelectToday = { viewModel.setDateToToday() },
        onSelectYesterday = { viewModel.setDateToYesterday() },
        onSelectDate = { picked -> viewModel.setSelectedDate(picked) },
        onEditOpeningCash = { viewModel.openSetOpeningCashDialog() },
        onShareReport = {
            val reportText = viewModel.generateDailyReportSummary()
            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_SUBJECT, "রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R) দৈনিক ক্যাশ হিসাব")
                putExtra(android.content.Intent.EXTRA_TEXT, reportText)
            }
            try {
                context.startActivity(android.content.Intent.createChooser(shareIntent, "দৈনিক হিসাব শেয়ার করুন"))
            } catch (_: Exception) {
            }
        },
        onAddCashIn = { viewModel.openAddEntryScreen("IN") },
        onAddCashOut = { viewModel.openAddEntryScreen("OUT") },
        onAddQuickOrder = { summary, totalAmount -> viewModel.addQuickFoodOrder(summary, totalAmount) },
        onOpenCashCounter = { viewModel.openCashCounterDialog() },
        onOpenDayClosure = { viewModel.openDayClosureDialog() },
        onOpenBackupRestore = { viewModel.openBackupRestoreDialog() },
        onOpenStaffKhata = { viewModel.openStaffKhataDialog() },
        onOpenSupplierKhata = { viewModel.openSupplierKhataDialog() },
        onOpenPdfReport = { viewModel.generateAndSharePdfReport(context) },
        onOpenDueLedger = { viewModel.setTab(HotelTab.DUE_LEDGER) },
        onOpenAllTransactions = { viewModel.setTab(HotelTab.TRANSACTIONS) },
        onDeleteTransaction = onOpenDelete,
        onEditTransaction = onOpenEdit,
        modifier = modifier
    )
}

@Composable
fun DashboardContent(
    selectedDate: String,
    openingCash: Double,
    totalIn: Double,
    totalOut: Double,
    todayTransactions: List<TransactionEntity>,
    recentFallbackTransactions: List<TransactionEntity>,
    totalUnpaidDues: Double,
    onSelectToday: () -> Unit,
    onSelectYesterday: () -> Unit,
    onSelectDate: (String) -> Unit,
    onEditOpeningCash: () -> Unit,
    onShareReport: () -> Unit,
    onAddCashIn: () -> Unit,
    onAddCashOut: () -> Unit,
    onAddQuickOrder: (itemsSummary: String, totalAmount: Double) -> Unit,
    onOpenCashCounter: () -> Unit,
    onOpenDayClosure: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenStaffKhata: () -> Unit,
    onOpenSupplierKhata: () -> Unit,
    onOpenPdfReport: () -> Unit,
    onOpenDueLedger: () -> Unit,
    onOpenAllTransactions: () -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val todayDateString = remember {
        FormatUtils.formatDate(System.currentTimeMillis())
    }
    val yesterdayDateString = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        FormatUtils.formatDate(cal.timeInMillis)
    }

    val isToday = remember(selectedDate, todayDateString) {
        selectedDate == todayDateString
    }
    val isYesterday = remember(selectedDate, yesterdayDateString) {
        selectedDate == yesterdayDateString
    }

    val displayedTransactions = if (todayTransactions.isNotEmpty()) {
        todayTransactions
    } else {
        recentFallbackTransactions
    }
    val isShowingFallbackRecent = todayTransactions.isEmpty() && recentFallbackTransactions.isNotEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Ruchibilas Top Brand Banner
        item(contentType = "banner") {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .testTag("ruchibilas_brand_banner"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.banner_ruchibilas),
                        contentDescription = "রুচিবিলাস হোটেল & রেস্টুরেন্ট",
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    )
                }
            }
        }

        // Date selector header
        item(contentType = "date_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isToday) Color(0xFFF59E0B) else Color(0xFFFEF3C7),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSelectToday)
                            .testTag("date_filter_today")
                    ) {
                        Text(
                            text = "আজ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isToday) Color(0xFF1E1B0E) else Color(0xFF78716C),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isYesterday) Color(0xFFF59E0B) else Color(0xFFFFFBEB),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isYesterday) Color(0xFFD97706) else Color(0xFFFDE68A)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSelectYesterday)
                            .testTag("date_filter_yesterday")
                    ) {
                        Text(
                            text = "গতকাল",
                            fontSize = 13.sp,
                            fontWeight = if (isYesterday) FontWeight.Bold else FontWeight.Medium,
                            color = if (isYesterday) Color(0xFF1E1B0E) else Color(0xFF78716C),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                // Custom Date Picker chip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFFBEB),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            val cal = Calendar.getInstance()
                            FormatUtils.parseDate(selectedDate)?.let { cal.time = it }
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val picked = "%04d-%02d-%02d".format(java.util.Locale.US, y, m + 1, d)
                                    onSelectDate(picked)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                        .testTag("date_picker_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "তারিখ নির্বাচন",
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedDate,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF78350F)
                        )
                    }
                }
            }
        }

        // Hero Drawer Balance Card
        item(contentType = "drawer_hero") {
            DrawerCashHeroCard(
                openingCash = openingCash,
                totalIn = totalIn,
                totalOut = totalOut,
                onEditOpeningCash = onEditOpeningCash,
                onShareReport = onShareReport,
                dateTitle = if (isToday) "আজকের ক্যাশ ড্রয়ার" else "ক্যাশ ড্রয়ার ($selectedDate)"
            )
        }

        // In & Out Cards + Daily Net Balance
        item(contentType = "in_out_stats") {
            InOutStatCards(
                totalIn = totalIn,
                totalOut = totalOut,
                isToday = isToday,
                transactionCount = todayTransactions.size
            )
        }

        // Quick Action Buttons (+ বিক্রি / - খরচ)
        item(contentType = "quick_actions") {
            QuickActionButtons(
                onAddCashIn = onAddCashIn,
                onAddCashOut = onAddCashOut
            )
        }

        // 1-Tap Quick Food Menu Counter
        item(contentType = "quick_food") {
            QuickFoodMenuSection(
                onAddQuickOrder = onAddQuickOrder
            )
        }

        // Quick Management Tools Row
        item(contentType = "tools_row1") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Cash Denomination Counter Button
                Card(
                    onClick = onOpenCashCounter,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_cash_counter_tool"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = HotelGreenPrimary.copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_calculate),
                                    contentDescription = null,
                                    tint = HotelGreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "নোট গণক",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "ক্যাশ গণনা",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                // Day Closure Button
                Card(
                    onClick = onOpenDayClosure,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_day_closure_tool"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1E1B4B).copy(alpha = 0.1f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_nightlight_round),
                                    contentDescription = null,
                                    tint = Color(0xFF1E1B4B),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "দিনের হিসাব",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "সমাপ্তি ও ট্রান্সফার",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                // Backup & Restore Button
                Card(
                    onClick = onOpenBackupRestore,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_backup_tool"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF0284C7).copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_security),
                                    contentDescription = null,
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ডাটা ব্যাকআপ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "সংরক্ষণ",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        // Additional Management Tools Row (স্টাফ খাতা, মহাজন দেনা, PDF রিপোর্ট)
        item(contentType = "tools_row2") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Staff Khata Button
                Card(
                    onClick = onOpenStaffKhata,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_staff_khata_tool"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF2563EB).copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_badge),
                                    contentDescription = null,
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "স্টাফ খাতা",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "বেতন ও অগ্রিম",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                // Supplier Khata Button
                Card(
                    onClick = onOpenSupplierKhata,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_supplier_khata_tool"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFDC2626).copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_local_shipping),
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "মহাজন দেনা",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "সাপ্লায়ার বাকি",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                // PDF Export / Print Button
                Card(
                    onClick = onOpenPdfReport,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_pdf_report_tool"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFEA580C).copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_picture_as_pdf),
                                    contentDescription = null,
                                    tint = Color(0xFFEA580C),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "PDF প্রিন্ট",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "মেমো রিপোর্ট",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        // Due Ledger Shortcut Card
        item(contentType = "due_shortcut") {
            Card(
                onClick = onOpenDueLedger,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("due_ledger_quick_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = HotelAmberPrimary.copy(alpha = 0.15f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_menu_book),
                                    contentDescription = null,
                                    tint = HotelAmberPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "বাকি খাতা (Customer Dues)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                            Text(
                                text = "মোট পাওনা: " + FormatUtils.formatTaka(totalUnpaidDues),
                                fontSize = 12.sp,
                                color = Color(0xFFB45309),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "খাতা দেখুন",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_right),
                            contentDescription = null,
                            tint = Color(0xFF92400E),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Header for today's / recent transactions list
        item(contentType = "tx_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        todayTransactions.isNotEmpty() && isToday -> "আজকের সাম্প্রতিক লেনদেন (${todayTransactions.size})"
                        todayTransactions.isNotEmpty() -> "$selectedDate-এর লেনদেন (${todayTransactions.size})"
                        isShowingFallbackRecent -> "সাম্প্রতিক লেনদেন (${displayedTransactions.size})"
                        else -> "সাম্প্রতিক লেনদেন (0)"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )

                if (displayedTransactions.isNotEmpty()) {
                    Text(
                        text = "সকল খাতা দেখুন",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HotelGreenPrimary,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenAllTransactions)
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("view_all_transactions_button")
                    )
                }
            }
        }

        if (isShowingFallbackRecent) {
            item(contentType = "recent_fallback_notice") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFFBEB),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recent_transactions_fallback_banner")
                ) {
                    Text(
                        text = if (isToday) {
                            "আজকের তারিখে এখনো কোনো নতুন লেনদেন নেই — নিচে সর্বশেষ সাম্প্রতিক লেনদেনগুলো দেখানো হচ্ছে"
                        } else {
                            "$selectedDate তারিখে কোনো লেনদেন নেই — নিচে সর্বশেষ সাম্প্রতিক লেনদেন দেখানো হচ্ছে"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Transactions list or empty state
        if (displayedTransactions.isEmpty()) {
            item(contentType = "empty_state") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_empty_transactions_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_restaurant),
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "এখনও কোনো লেনদেন যুক্ত করা হয়নি",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "নতুন বিক্রি বা খরচ যুক্ত করে হিসাব শুরু করুন",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onAddCashIn,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HotelGreenPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("empty_state_add_tx_button")
                        ) {
                            Text(
                                text = "+ প্রথম লেনদেন যোগ করুন",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            items(displayedTransactions, key = { it.id }, contentType = { "transaction" }) { tx ->
                val onDelete = remember(tx.id) { { onDeleteTransaction(tx) } }
                val onEdit = remember(tx.id) { { onEditTransaction(tx) } }
                TransactionItem(
                    transaction = tx,
                    onDelete = onDelete,
                    onEdit = onEdit
                )
            }
        }

        item(contentType = "bottom_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
