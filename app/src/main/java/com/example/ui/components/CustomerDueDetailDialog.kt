package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.CustomerDueEntity
import com.example.data.local.entity.DueLogEntity
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGreenPrimary
import com.example.util.FormatUtils
import com.example.util.WhatsAppHelper

@Composable
fun CustomerDueDetailDialog(
    customer: CustomerDueEntity,
    logs: List<DueLogEntity>,
    onDismiss: () -> Unit,
    onAddDue: (amount: Double, note: String) -> Unit,
    onPayDue: (amount: Double, note: String, paymentMethod: String) -> Unit,
    onDeleteCustomer: () -> Unit
) {
    val context = LocalContext.current
    var showAddDueSection by remember { mutableStateOf(false) }
    var showPayDueSection by remember { mutableStateOf(false) }

    var actionAmountText by remember { mutableStateOf("") }
    var actionNoteText by remember { mutableStateOf("") }
    var actionPaymentMethod by remember { mutableStateOf("CASH") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .testTag("customer_due_detail_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = customer.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        if (customer.phone.isNotBlank()) {
                            Text(
                                text = "📱 ${customer.phone}",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        if (customer.addressOrNote.isNotBlank()) {
                            Text(
                                text = "📍 ${customer.addressOrNote}",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    Row {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_customer_icon_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "মুছুন",
                                tint = Color(0xFF94A3B8)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_customer_detail_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color(0xFF64748B)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Due Balance Banner & Communication Strip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (customer.totalDue > 0) Color(0xFFFEF2F2) else Color(0xFFF0FDF4),
                    border = BorderStroke(
                        1.dp,
                        if (customer.totalDue > 0) Color(0xFFFECACA) else Color(0xFFBBF7D0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (customer.totalDue > 0) "মোট বকেয়া পাওনা" else "কোনো বকেয়া নেই",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (customer.totalDue > 0) HotelExpenseRed else Color(0xFF166534)
                                )
                                Text(
                                    text = FormatUtils.formatTaka(customer.totalDue),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (customer.totalDue > 0) HotelExpenseRed else Color(0xFF166534)
                                )
                            }

                            // Direct WhatsApp Reminder Pill (always available)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF16A34A),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        WhatsAppHelper.sendDueReminderViaWhatsApp(
                                            context = context,
                                            customerName = customer.name,
                                            phone = customer.phone,
                                            totalDue = customer.totalDue
                                        )
                                    }
                                    .testTag("whatsapp_customer_due_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_chat),
                                        contentDescription = "WhatsApp তাগাদা",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "WhatsApp",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (customer.phone.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF0284C7).copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                                data = Uri.parse("tel:${customer.phone}")
                                            }
                                            try {
                                                context.startActivity(intent)
                                            } catch (_: Exception) {
                                            }
                                        }
                                        .testTag("call_customer_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "Call",
                                            tint = Color(0xFF0284C7),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("কল", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF16A34A).copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            val formattedDue = FormatUtils.formatTaka(customer.totalDue)
                                            val message = "শ্রদ্ধেয় ${customer.name}, রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R)-এ আপনার বকেয়া হিসাব $formattedDue। সুবিধাজনক সময়ে পরিশোধের অনুরোধ রইল। ধন্যবাদ।"
                                            val sendIntent = Intent(Intent.ACTION_VIEW).apply {
                                                data = Uri.parse("sms:${customer.phone}")
                                                putExtra("sms_body", message)
                                            }
                                            try {
                                                context.startActivity(sendIntent)
                                            } catch (_: Exception) {
                                            }
                                        }
                                        .testTag("sms_customer_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_message),
                                            contentDescription = "SMS",
                                            tint = Color(0xFF16A34A),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SMS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFD97706).copy(alpha = 0.15f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            val formattedDue = FormatUtils.formatTaka(customer.totalDue)
                                            val dateStr = FormatUtils.formatBanglaDisplayDate(System.currentTimeMillis())
                                            val memoText = buildString {
                                                appendLine("🏨 রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R)")
                                                appendLine("🧾 বকেয়া মেমো ভাউচার")
                                                appendLine("--------------------------------")
                                                appendLine("👤 গ্রাহক: ${customer.name}")
                                                if (customer.phone.isNotBlank()) appendLine("📱 মোবাইল: ${customer.phone}")
                                                if (customer.addressOrNote.isNotBlank()) appendLine("📍 পরিচয়: ${customer.addressOrNote}")
                                                appendLine("📅 তারিখ: $dateStr")
                                                appendLine("--------------------------------")
                                                appendLine("💰 বর্তমান মোট বকেয়া: $formattedDue")
                                                appendLine("--------------------------------")
                                                appendLine("ধন্যবাদান্তে: রুচিবিলাস হোটেল & রেস্টুরেন্ট")
                                            }
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, "রুচিবিলাস হোটেল বকেয়া মেমো - ${customer.name}")
                                                putExtra(Intent.EXTRA_TEXT, memoText)
                                            }
                                            try {
                                                context.startActivity(Intent.createChooser(shareIntent, "ডিজিটাল মেমো শেয়ার করুন"))
                                            } catch (_: Exception) {
                                            }
                                        }
                                        .testTag("share_due_memo_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "ডিজিটাল মেমো",
                                            tint = Color(0xFFB45309),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("মেমো", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Buttons: + বাকি যোগ and ✓ বাকি আদায়
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            showAddDueSection = !showAddDueSection
                            showPayDueSection = false
                            actionAmountText = ""
                            actionNoteText = ""
                            errorMessage = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("toggle_add_due_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showAddDueSection) Color(0xFFB91C1C) else HotelExpenseRed,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("বাকি দেওয়া (+)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            showPayDueSection = !showPayDueSection
                            showAddDueSection = false
                            actionAmountText = if (customer.totalDue > 0) FormatUtils.formatEditableAmount(customer.totalDue) else ""
                            actionNoteText = ""
                            errorMessage = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("toggle_pay_due_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showPayDueSection) Color(0xFF047857) else HotelGreenPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("বাকি আদায় (✓)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // In-line Form for Adding Due or Receiving Due
                if (showAddDueSection || showPayDueSection) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (showAddDueSection) "নতুন বাকি যোগ করুন" else "বকেয়া টাকা জমা নিন (ক্যাশে যুক্ত হবে)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showAddDueSection) HotelExpenseRed else HotelGreenPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = actionAmountText,
                                onValueChange = {
                                    if (FormatUtils.isValidDecimalInput(it)) {
                                        actionAmountText = it
                                        errorMessage = null
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("action_due_amount_input"),
                                prefix = { Text("৳ ", fontWeight = FontWeight.Bold) },
                                placeholder = { Text("টাকার পরিমাণ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = actionNoteText,
                                onValueChange = { actionNoteText = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("action_due_note_input"),
                                placeholder = { Text(if (showAddDueSection) "খাবারের বিবরণ (যেমন: লাঞ্চ ও মিষ্টি)" else "নোট (ঐচ্ছিক)") },
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )

                            if (showPayDueSection) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("CASH" to "ক্যাশ", "BKASH" to "বিকাশ", "NAGAD" to "নগদ").forEach { (method, label) ->
                                        val isSelected = actionPaymentMethod == method
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) Color(0xFF0F172A) else Color(0xFFE2E8F0),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 44.dp)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { actionPaymentMethod = method }
                                                .padding(vertical = 8.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = label,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) Color.White else Color(0xFF334155)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (errorMessage != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = errorMessage!!, color = HotelExpenseRed, fontSize = 12.sp)
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    val amount = actionAmountText.toDoubleOrNull()
                                    if (amount == null || amount <= 0.0) {
                                        errorMessage = "সঠিক টাকার পরিমাণ দিন"
                                        return@Button
                                    }
                                    if (showAddDueSection) {
                                        onAddDue(amount, actionNoteText.trim())
                                        showAddDueSection = false
                                    } else {
                                        onPayDue(amount, actionNoteText.trim(), actionPaymentMethod)
                                        showPayDueSection = false
                                    }
                                    actionAmountText = ""
                                    actionNoteText = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("submit_due_action_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (showAddDueSection) HotelExpenseRed else HotelGreenPrimary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("নিশ্চিত করুন", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // History Title
                Text(
                    text = "লেনদেন ইতিহাস (History)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF334155)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Due Logs List
                if (logs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "কোনো পূর্বের রেকর্ড পাওয়া যায়নি",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        items(logs, key = { it.id }, contentType = { "due_log" }) { log ->
                            val isAdded = log.type == "DUE_ADDED"
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isAdded) "বাকি নেওয়া হয়েছে (+)" else "বাকি পরিশোধ করা হয়েছে (-)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isAdded) HotelExpenseRed else HotelGreenPrimary
                                        )
                                        if (log.note.isNotBlank()) {
                                            Text(
                                                text = log.note,
                                                fontSize = 12.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                        Text(
                                            text = FormatUtils.formatDisplayDate(log.timestamp),
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }

                                    Text(
                                        text = "${if (isAdded) "+" else "-"} " + FormatUtils.formatTaka(log.amount),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAdded) HotelExpenseRed else HotelGreenPrimary
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(top = 6.dp),
                                    color = Color(0xFFF1F5F9)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation
    if (showDeleteConfirm) {
        Dialog(onDismissRequest = { showDeleteConfirm = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "খাতা মুছে ফেলতে চান?",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = HotelExpenseRed
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${customer.name} এর সকল বকেয়া ও লেনদেন ইতিহাস স্থায়ীভাবে মুছে যাবে।",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { showDeleteConfirm = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0))
                        ) {
                            Text("না", color = Color(0xFF334155))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                showDeleteConfirm = false
                                onDeleteCustomer()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HotelExpenseRed)
                        ) {
                            Text("হ্যাঁ, মুছুন", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
