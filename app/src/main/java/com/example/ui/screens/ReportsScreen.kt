package com.example.ui.screens

import android.app.DatePickerDialog
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.components.SalesProfitChartCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.local.dao.CategorySummary
import com.example.ui.theme.HotelAmberPrimary
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGoldDeep
import com.example.ui.theme.HotelGoldPrimary
import com.example.ui.theme.HotelGreenPrimary
import com.example.ui.viewmodel.HotelCashViewModel
import com.example.ui.viewmodel.HotelTab
import com.example.ui.viewmodel.ReportRangePreset
import com.example.util.FormatUtils
import java.util.Calendar
import java.util.Locale

@Composable
fun ReportsScreen(
    viewModel: HotelCashViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val totalInAllTime by viewModel.totalInAllTime.collectAsStateWithLifecycle()
    val totalOutAllTime by viewModel.totalOutAllTime.collectAsStateWithLifecycle()
    val totalUnpaidDues by viewModel.totalUnpaidDues.collectAsStateWithLifecycle()

    val totalStaffAdvance by viewModel.totalStaffAdvance.collectAsStateWithLifecycle()
    val totalSupplierPayable by viewModel.totalSupplierPayable.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()

    val monthlyTotalIn by viewModel.monthlyTotalIn.collectAsStateWithLifecycle()
    val monthlyTotalOut by viewModel.monthlyTotalOut.collectAsStateWithLifecycle()
    val monthlyNetProfit by viewModel.monthlyNetProfit.collectAsStateWithLifecycle()

    val reportPreset by viewModel.reportRangePreset.collectAsStateWithLifecycle()
    val reportStartDate by viewModel.reportStartDate.collectAsStateWithLifecycle()
    val reportEndDate by viewModel.reportEndDate.collectAsStateWithLifecycle()
    val rangeTransactions by viewModel.rangeTransactions.collectAsStateWithLifecycle()
    val rangeTotalIn by viewModel.rangeTotalIn.collectAsStateWithLifecycle()
    val rangeTotalOut by viewModel.rangeTotalOut.collectAsStateWithLifecycle()
    val rangeNetProfit by viewModel.rangeNetProfit.collectAsStateWithLifecycle()
    val rangeCategorySummaries by viewModel.rangeCategorySummaries.collectAsStateWithLifecycle()
    val dailyChartPoints by viewModel.dailyChartPoints.collectAsStateWithLifecycle()

    val currentMonthName = remember(selectedDate) {
        FormatUtils.formatBanglaMonthYear(selectedDate)
    }

    val netProfit = remember(totalInAllTime, totalOutAllTime) {
        totalInAllTime - totalOutAllTime
    }

    val (incomeSummaries, expenseSummaries) = remember(rangeCategorySummaries) {
        rangeCategorySummaries.partition { it.type == "IN" }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("reports_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Overall Summary Hero Card
        item(contentType = "overall_hero") {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.15f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_assessment),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "সার্বিক হিসাব বিবরণী",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Button(
                            onClick = {
                                val text = viewModel.generateDailyReportSummary()
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R) হিসাব রিপোর্ট")
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                try {
                                    context.startActivity(Intent.createChooser(shareIntent, "রিপোর্ট শেয়ার করুন"))
                                } catch (_: Exception) {
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("share_summary_report_button")
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("শেয়ার", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "সর্বমোট বিক্রি / আয়",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = FormatUtils.formatTaka(totalInAllTime),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF34D399)
                            )
                        }

                        Column {
                            Text(
                                text = "সর্বমোট খরচ",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = FormatUtils.formatTaka(totalOutAllTime),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF87171)
                            )
                        }

                        Column {
                            Text(
                                text = "নিট লাভ / ব্যালেন্স",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = FormatUtils.formatTaka(netProfit),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (netProfit >= 0) Color(0xFF6EE7B7) else Color(0xFFFCA5A5)
                            )
                        }
                    }
                }
            }
        }

        // Custom Date Range & PDF / Excel (CSV) Export Card
        item(contentType = "custom_range_export") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_custom_range_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFFEF3C7),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = HotelGoldDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "তারিখ অনুযায়ী হিসাব ও এক্সপোর্ট",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E1B0E)
                                )
                                Text(
                                    text = "${rangeTransactions.size} টি লেনদেন পাওয়া গেছে",
                                    fontSize = 11.sp,
                                    color = Color(0xFF78716C)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick Presets Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            ReportRangePreset.TODAY to { viewModel.setReportPresetToday() },
                            ReportRangePreset.LAST_7_DAYS to { viewModel.setReportPresetLast7Days() },
                            ReportRangePreset.THIS_MONTH to { viewModel.setReportPresetThisMonth() }
                        )
                        presets.forEach { (preset, onSelect) ->
                            val isSelected = reportPreset == preset
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) HotelGoldPrimary else Color(0xFFFFFBEB),
                                border = BorderStroke(1.dp, if (isSelected) HotelGoldDeep else Color(0xFFFDE68A)),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelect() }
                                    .testTag("report_preset_${preset.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = preset.labelBn,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFF1E1B0E) else Color(0xFF78350F),
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Custom Start & End Date Pickers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Start Date Picker
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    val cal = Calendar.getInstance()
                                    FormatUtils.parseDate(reportStartDate)?.let { cal.time = it }
                                    DatePickerDialog(
                                        context,
                                        { _, y, m, d ->
                                            val picked = "%04d-%02d-%02d".format(Locale.US, y, m + 1, d)
                                            viewModel.setReportCustomRange(picked, reportEndDate)
                                        },
                                        cal.get(Calendar.YEAR),
                                        cal.get(Calendar.MONTH),
                                        cal.get(Calendar.DAY_OF_MONTH)
                                    ).show()
                                }
                                .testTag("report_start_date_picker")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(text = "শুরুর তারিখ", fontSize = 10.sp, color = Color(0xFF78716C))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = HotelGoldDeep,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = reportStartDate,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E1B0E)
                                    )
                                }
                            }
                        }

                        // End Date Picker
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    val cal = Calendar.getInstance()
                                    FormatUtils.parseDate(reportEndDate)?.let { cal.time = it }
                                    DatePickerDialog(
                                        context,
                                        { _, y, m, d ->
                                            val picked = "%04d-%02d-%02d".format(Locale.US, y, m + 1, d)
                                            viewModel.setReportCustomRange(reportStartDate, picked)
                                        },
                                        cal.get(Calendar.YEAR),
                                        cal.get(Calendar.MONTH),
                                        cal.get(Calendar.DAY_OF_MONTH)
                                    ).show()
                                }
                                .testTag("report_end_date_picker")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(text = "শেষের তারিখ", fontSize = 10.sp, color = Color(0xFF78716C))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = HotelGoldDeep,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = reportEndDate,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E1B0E)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Range Summary Metrics
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "মোট বিক্রি", fontSize = 11.sp, color = Color(0xFF64748B))
                                Text(
                                    text = FormatUtils.formatTaka(rangeTotalIn),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF059669)
                                )
                            }
                            Column {
                                Text(text = "মোট খরচ", fontSize = 11.sp, color = Color(0xFF64748B))
                                Text(
                                    text = FormatUtils.formatTaka(rangeTotalOut),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HotelExpenseRed
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "নিট লাভ", fontSize = 11.sp, color = Color(0xFF64748B))
                                Text(
                                    text = FormatUtils.formatTaka(rangeNetProfit),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (rangeNetProfit >= 0) Color(0xFF047857) else HotelExpenseRed
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Export Action Buttons: PDF + Excel (CSV)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.generateAndShareRangePdfReport(context) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1E3A8A),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reports_print_pdf_button")
                        ) {
                            Icon(painter = painterResource(id = R.drawable.ic_print), contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF রিপোর্ট", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.exportAndShareRangeCsvReport(context) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF059669),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reports_export_csv_button")
                        ) {
                            Icon(painter = painterResource(id = R.drawable.ic_table_chart), contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Excel (CSV)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Interactive Sales vs Expense Chart Card
        item(contentType = "sales_profit_chart") {
            SalesProfitChartCard(
                points = dailyChartPoints,
                rangeTotalIn = rangeTotalIn,
                rangeTotalOut = rangeTotalOut
            )
        }

        // Market & Ledger Liabilities / Assets Overview Card
        item(contentType = "liabilities_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_ledger_overview_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚖️ দেনা-পাওনা ও অগ্রিম বিবরণী",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "বর্তমান স্থিতি",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Customer Dues Card
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setTab(HotelTab.DUE_LEDGER) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                            border = BorderStroke(1.dp, Color(0xFFFECACA)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "কাস্টমার বাকি", fontSize = 10.sp, color = Color(0xFF991B1B))
                                Text(
                                    text = FormatUtils.formatTaka(totalUnpaidDues),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDC2626)
                                )
                                Text(text = "পাওনা ↗", fontSize = 9.sp, color = Color(0xFFB91C1C))
                            }
                        }

                        // Supplier Debt Card
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.openSupplierKhataDialog() },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "মহাজন দেনা", fontSize = 10.sp, color = Color(0xFF92400E))
                                Text(
                                    text = FormatUtils.formatTaka(totalSupplierPayable),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD97706)
                                )
                                Text(text = "দিতে হবে ↗", fontSize = 9.sp, color = Color(0xFFB45309))
                            }
                        }

                        // Staff Advance Card
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.openStaffKhataDialog() },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F3FF)),
                            border = BorderStroke(1.dp, Color(0xFFDDD6FE)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "স্টাফ অগ্রিম", fontSize = 10.sp, color = Color(0xFF5B21B6))
                                Text(
                                    text = FormatUtils.formatTaka(totalStaffAdvance),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7C3AED)
                                )
                                Text(text = "কর্তনযোগ্য ↗", fontSize = 9.sp, color = Color(0xFF6D28D9))
                            }
                        }
                    }
                }
            }
        }

        // Monthly Profit & Expense Analytics Card
        item(contentType = "monthly_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_monthly_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = HotelGreenPrimary.copy(alpha = 0.12f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = HotelGreenPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "মাসিক হিসাব ($currentMonthName)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "মাসিক লাভ ও খরচের তুলনামূলক চিত্র",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "মাসিক মোট বিক্রি", fontSize = 11.sp, color = Color(0xFF64748B))
                            Text(
                                text = FormatUtils.formatTaka(monthlyTotalIn),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = HotelGreenPrimary
                            )
                        }

                        Column {
                            Text(text = "মাসিক মোট খরচ", fontSize = 11.sp, color = Color(0xFF64748B))
                            Text(
                                text = FormatUtils.formatTaka(monthlyTotalOut),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = HotelExpenseRed
                            )
                        }

                        Column {
                            Text(text = "মাসিক নিট লাভ", fontSize = 11.sp, color = Color(0xFF64748B))
                            Text(
                                text = FormatUtils.formatTaka(monthlyNetProfit),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (monthlyNetProfit >= 0) Color(0xFF047857) else Color(0xFFB91C1C)
                            )
                        }
                    }
                }
            }
        }

        // Backup & Restore Action Card in Reports
        item(contentType = "backup_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.openBackupRestoreDialog() }
                    .testTag("reports_backup_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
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
                            color = HotelGreenPrimary.copy(alpha = 0.15f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_security),
                                    contentDescription = null,
                                    tint = HotelGreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ডাটা ব্যাকআপ ও রিস্টোর",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF14532D)
                            )
                            Text(
                                text = "হোটেল হিসাবের স্থায়ী কপি রাখুন বা ফিরিয়ে আনুন",
                                fontSize = 11.sp,
                                color = Color(0xFF15803D)
                            )
                        }
                    }

                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Top Income Categories Breakdown (for selected range)
        item(contentType = "income_breakdown") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📥 আয়ের খাতসমূহ (বিক্রি)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = HotelGreenPrimary
                        )
                        Text(
                            text = "$reportStartDate - $reportEndDate",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (incomeSummaries.isEmpty()) {
                        Text(
                            text = "নির্বাচিত সময়ে কোনো আয়ের তথ্য পাওয়া যায়নি",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    } else {
                        val maxIncome = rangeTotalIn.coerceAtLeast(1.0)
                        incomeSummaries.forEach { item ->
                            CategoryProgressRow(
                                title = item.category,
                                amount = item.totalAmount,
                                total = maxIncome,
                                count = item.count,
                                barColor = Color(0xFF059669)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }
        }

        // Top Expense Categories Breakdown (for selected range)
        item(contentType = "expense_breakdown") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📤 খরচের প্রধান প্রধান খাত",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = HotelExpenseRed
                        )
                        Text(
                            text = "$reportStartDate - $reportEndDate",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (expenseSummaries.isEmpty()) {
                        Text(
                            text = "নির্বাচিত সময়ে কোনো খরচের তথ্য পাওয়া যায়নি",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    } else {
                        val maxExpense = rangeTotalOut.coerceAtLeast(1.0)
                        expenseSummaries.forEach { item ->
                            CategoryProgressRow(
                                title = item.category,
                                amount = item.totalAmount,
                                total = maxExpense,
                                count = item.count,
                                barColor = HotelExpenseRed
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }
        }

        item(contentType = "bottom_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CategoryProgressRow(
    title: String,
    amount: Double,
    total: Double,
    count: Int,
    barColor: Color
) {
    val progress = (amount / total).toFloat().coerceIn(0f, 1f)
    val percentage = (progress * 100).toInt()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$title ($count টি)",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF334155)
            )
            Text(
                text = "${FormatUtils.formatTaka(amount)} ($percentage%)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = Color(0xFFF1F5F9)
        )
    }
}
