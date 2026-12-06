package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TransactionEntity
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGreenPrimary
import com.example.util.FormatUtils
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEntryScreen(
    initialType: String = "IN",
    initialDate: String,
    transactionToEdit: TransactionEntity? = null,
    onNavigateBack: () -> Unit,
    onSaveEntry: (
        type: String,
        amount: Double,
        category: String,
        note: String,
        paymentMethod: String,
        dateString: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onNavigateBack()
    }

    val isEditing = transactionToEdit != null
    var entryType by remember(transactionToEdit, initialType) {
        mutableStateOf(transactionToEdit?.type ?: initialType)
    }
    var selectedDateString by remember(transactionToEdit, initialDate) {
        mutableStateOf(transactionToEdit?.dateString ?: initialDate)
    }
    var amountText by remember(transactionToEdit) {
        mutableStateOf(transactionToEdit?.let { FormatUtils.formatEditableAmount(it.amount) } ?: "")
    }
    var categoryText by remember(transactionToEdit, initialType) {
        mutableStateOf(
            transactionToEdit?.category
                ?: if (initialType == "IN") "সকালের নাস্তা" else "কাঁচাবাজার ও সবজি"
        )
    }
    var noteText by remember(transactionToEdit) {
        mutableStateOf(transactionToEdit?.note ?: "")
    }
    var tableOrBillNo by remember(transactionToEdit) { mutableStateOf("") }
    var paymentMethod by remember(transactionToEdit) {
        mutableStateOf(transactionToEdit?.paymentMethod ?: "CASH")
    }

    var showDatePickerDialog by remember { mutableStateOf(false) }
    var errorMessage by remember(transactionToEdit) { mutableStateOf<String?>(null) }

    val incomePresetCategories = listOf(
        "সকালের নাস্তা",
        "দুপুরের খাবার",
        "রাতের খাবার",
        "চা ও নাস্তা",
        "পার্সেল ডেলিভারি",
        "মিষ্টি ও দই",
        "কোল্ড ড্রিংকস ও পান",
        "বাকি আদায়",
        "অন্যান্য বিক্রি"
    )

    val expensePresetCategories = listOf(
        "কাঁচাবাজার ও সবজি",
        "মাছ ও মাংস",
        "চাল, ডাল ও তেল",
        "মসলা সামগ্রী",
        "গ্যাস সিলিন্ডার",
        "দুধ ও ময়দা",
        "স্টাফ বেতন / হাজিরা",
        "বিদ্যুৎ ও পানির বিল",
        "দোকান ভাড়া",
        "অন্যান্য খরচ"
    )

    val currentPresets = if (entryType == "IN") incomePresetCategories else expensePresetCategories
    val quickAmounts = listOf(100, 200, 500, 1000, 2000, 5000)

    val isIncome = entryType == "IN"
    val themeColor = if (isIncome) HotelGreenPrimary else HotelExpenseRed

    // Date Picker state
    val initialDateMillis = remember(selectedDateString) {
        FormatUtils.parseDate(selectedDateString)?.time ?: System.currentTimeMillis()
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateMillis)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("add_entry_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when {
                                isEditing -> "লেনদেন সম্পাদনা করুন"
                                isIncome -> "নতুন আয় / বিক্রি যোগ করুন"
                                else -> "নতুন ব্যয় / খরচ যোগ করুন"
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = if (isEditing) "তথ্য পরিবর্তন ও আপডেট করুন" else "দৈনিক ক্যাশ ও ভাউচার এন্ট্রি",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("add_entry_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = Color(0xFF1E293B)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            amountText = ""
                            noteText = ""
                            tableOrBillNo = ""
                            errorMessage = null
                        },
                        modifier = Modifier.testTag("reset_entry_form_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "রিসেট",
                            tint = Color(0xFF64748B)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // 1. Entry Type Segmented Switcher (আয় / বিক্রি (+) vs ব্যয় / খরচ (-))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isIncome) HotelGreenPrimary else Color.Transparent)
                            .clickable {
                                entryType = "IN"
                                if (categoryText in expensePresetCategories) {
                                    categoryText = incomePresetCategories.first()
                                }
                            }
                            .padding(vertical = 12.dp)
                            .testTag("entry_type_income"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📥 আয় / বিক্রি (+)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isIncome) Color.White else Color(0xFF475569)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (!isIncome) HotelExpenseRed else Color.Transparent)
                            .clickable {
                                entryType = "OUT"
                                if (categoryText in incomePresetCategories) {
                                    categoryText = expensePresetCategories.first()
                                }
                            }
                            .padding(vertical = 12.dp)
                            .testTag("entry_type_expense"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📤 ব্যয় / খরচ (-)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isIncome) Color.White else Color(0xFF475569)
                        )
                    }
                }
            }

            // 2. DatePicker Card with Date selector
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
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
                                color = themeColor.copy(alpha = 0.12f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = themeColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "হিসাবের তারিখ (Date)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                        }

                        Button(
                            onClick = { showDatePickerDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themeColor.copy(alpha = 0.12f),
                                contentColor = themeColor
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("entry_date_picker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("তারিখ বদলান", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Date display text
                    val dateMillis = remember(selectedDateString) {
                        FormatUtils.parseDate(selectedDateString)?.time ?: System.currentTimeMillis()
                    }
                    val formattedBanglaDate = remember(dateMillis) {
                        FormatUtils.formatBanglaFullDate(dateMillis)
                    }
                    val todayStr = remember { FormatUtils.formatDate(System.currentTimeMillis()) }
                    val yesterdayStr = remember {
                        val cal = Calendar.getInstance()
                        cal.add(Calendar.DAY_OF_YEAR, -1)
                        FormatUtils.formatDate(cal.timeInMillis)
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePickerDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = formattedBanglaDate,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "YYYY-MM-DD: $selectedDateString",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                            if (selectedDateString == todayStr) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = HotelGreenPrimary.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "আজকের দিন",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HotelGreenPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Date Chips: আজ / গতকাল
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedDateString == todayStr) themeColor else Color(0xFFF1F5F9),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedDateString = todayStr }
                        ) {
                            Text(
                                text = "আজ (Today)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedDateString == todayStr) Color.White else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedDateString == yesterdayStr) themeColor else Color(0xFFF1F5F9),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedDateString = yesterdayStr }
                        ) {
                            Text(
                                text = "গতকাল (Yesterday)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedDateString == yesterdayStr) Color.White else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // 3. Amount Section (টাকার পরিমাণ)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "টাকার পরিমাণ (Amount)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            if (FormatUtils.isValidDecimalInput(it)) {
                                amountText = it
                                errorMessage = null
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_amount_input"),
                        placeholder = { Text("0.00", fontSize = 24.sp, color = Color(0xFF94A3B8)) },
                        prefix = {
                            Text(
                                text = "৳ ",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = themeColor
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Amount Chips
                    Text(
                        text = "দ্রুত টাকার পরিমাণ যোগ করুন:",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickAmounts.forEach { chipVal ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val cur = amountText.toDoubleOrNull() ?: 0.0
                                        amountText = FormatUtils.formatEditableAmount(cur + chipVal)
                                        errorMessage = null
                                    }
                            ) {
                                Text(
                                    text = "+৳$chipVal",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Category Section (খাত বা ক্যাটাগরি)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "খাত বা ক্যাটাগরি (Category)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = categoryText,
                        onValueChange = {
                            categoryText = it
                            errorMessage = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_category_input"),
                        placeholder = { Text("খাতের নাম লিখুন বা নিচের তালিকা থেকে বাছুন") },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Preset Chips
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentPresets.forEach { preset ->
                            val isSelected = categoryText.trim() == preset
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) {
                                    if (isIncome) Color(0xFFD1FAE5) else Color(0xFFFEE2E2)
                                } else Color(0xFFF8FAFC),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) themeColor else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { categoryText = preset }
                            ) {
                                Text(
                                    text = preset,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) {
                                        if (isIncome) Color(0xFF065F46) else Color(0xFF991B1B)
                                    } else Color(0xFF475569),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Payment Method
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "পেমেন্টের মাধ্যম (Payment Method)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val methods = listOf(
                            "CASH" to "ক্যাশ / নগদ",
                            "BKASH" to "বিকাশ",
                            "NAGAD" to "নগদ",
                            "CARD" to "কার্ড"
                        )

                        methods.forEach { (key, label) ->
                            val isSelected = paymentMethod == key
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFF0F172A) else Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { paymentMethod = key }
                                    .padding(vertical = 10.dp)
                                    .testTag("entry_payment_method_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else Color(0xFF334155)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Description / Note & Table/Bill No.
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "বিবরণ ও রেফারেন্স (Note & Details)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_note_input"),
                        placeholder = { Text("বিস্তারিত বিবরণ (যেমন: টেবিল নং ৪, ৫ প্যাকেট খাবার বা বাজার তালিকা)...") },
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = tableOrBillNo,
                        onValueChange = { tableOrBillNo = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_bill_no_input"),
                        placeholder = { Text("মেমো / রসিদ / টেবিল নম্বর (ঐচ্ছিক)") },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            }

            // Error Message (if any)
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = HotelExpenseRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // 7. Save Button
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (amount == null || amount <= 0.0) {
                        errorMessage = "দয়া করে সঠিক টাকার পরিমাণ লিখুন"
                        return@Button
                    }
                    if (categoryText.isBlank()) {
                        errorMessage = "দয়া করে খাতের নাম লিখুন বা নির্বাচন করুন"
                        return@Button
                    }

                    val finalNote = buildString {
                        if (tableOrBillNo.isNotBlank()) {
                            append("[মেমো/টেবিল: ${tableOrBillNo.trim()}] ")
                        }
                        append(noteText.trim())
                    }.trim()

                    onSaveEntry(
                        entryType,
                        amount,
                        categoryText.trim(),
                        finalNote,
                        paymentMethod,
                        selectedDateString
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_entry_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = themeColor,
                    contentColor = Color.White
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isEditing -> "✓ পরিবর্তন সংরক্ষণ করুন"
                            isIncome -> "✓ বিক্রি সংরক্ষণ করুন (Save Income)"
                            else -> "✓ খরচ সংরক্ষণ করুন (Save Expense)"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Material 3 DatePickerDialog
    if (showDatePickerDialog) {
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedMillis = datePickerState.selectedDateMillis
                        if (pickedMillis != null) {
                            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                            cal.timeInMillis = pickedMillis
                            selectedDateString = "%04d-%02d-%02d".format(
                                Locale.US,
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH) + 1,
                                cal.get(Calendar.DAY_OF_MONTH)
                            )
                        }
                        showDatePickerDialog = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm_button")
                ) {
                    Text("ঠিক আছে", fontWeight = FontWeight.Bold, color = themeColor)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePickerDialog = false },
                    modifier = Modifier.testTag("date_picker_cancel_button")
                ) {
                    Text("বাতিল", color = Color(0xFF64748B))
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = "হিসাবের তারিখ নির্বাচন করুন",
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }
            )
        }
    }
}
