package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.StaffEntity
import com.example.ui.theme.HotelAmberPrimary
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGreenPrimary
import com.example.util.FormatUtils

@Composable
fun StaffKhataDialog(
    staffList: List<StaffEntity>,
    totalAdvance: Double,
    onDismiss: () -> Unit,
    onAddStaff: (name: String, role: String, salary: Double, phone: String) -> Unit,
    onRecordAdvance: (staffId: Long, amount: Double, note: String) -> Unit,
    onRecordSalary: (staffId: Long, amount: Double, advanceDeduct: Double, note: String) -> Unit,
    onDeleteStaff: (staff: StaffEntity) -> Unit
) {
    var showAddStaffSection by remember { mutableStateOf(false) }
    var selectedStaffForAction by remember { mutableStateOf<StaffEntity?>(null) }
    var actionType by remember { mutableStateOf("ADVANCE") } // "ADVANCE" or "SALARY"

    var newName by remember { mutableStateOf("") }
    var newRole by remember { mutableStateOf("বাবুর্চি") }
    var newSalary by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }

    var actionAmountText by remember { mutableStateOf("") }
    var actionNoteText by remember { mutableStateOf("") }
    var actionDeductText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .testTag("staff_khata_dialog"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF2563EB).copy(alpha = 0.12f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_badge),
                                    contentDescription = null,
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "কর্মচারী বেতন ও অগ্রিম খাতা",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "মোট অগ্রিম বাকি: " + FormatUtils.formatTaka(totalAdvance),
                                fontSize = 11.sp,
                                color = Color(0xFFDC2626),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Toggle Add Staff Button
                if (!showAddStaffSection && selectedStaffForAction == null) {
                    Button(
                        onClick = { showAddStaffSection = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("open_add_staff_form_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নতুন কর্মচারী যোগ করুন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Add Staff Inline Form
                if (showAddStaffSection) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("নতুন কর্মচারী তথ্য", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newName,
                                onValueChange = { newName = it },
                                label = { Text("নাম (যেমন: আলমগীর)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newRole,
                                    onValueChange = { newRole = it },
                                    label = { Text("পদবী (বাবুর্চি/বয়)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newSalary,
                                    onValueChange = { if (it.all { ch -> ch.isDigit() }) newSalary = it },
                                    label = { Text("মাসিক বেতন (৳)") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = newPhone,
                                onValueChange = { newPhone = it },
                                label = { Text("মোবাইল নম্বর (ঐচ্ছিক)") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (newName.isNotBlank()) {
                                            val sal = newSalary.toDoubleOrNull() ?: 0.0
                                            onAddStaff(newName.trim(), newRole.trim(), sal, newPhone.trim())
                                            newName = ""
                                            newSalary = ""
                                            newPhone = ""
                                            showAddStaffSection = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = HotelGreenPrimary)
                                ) {
                                    Text("সংরক্ষণ", fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { showAddStaffSection = false },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B))
                                ) {
                                    Text("বাতিল", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Advance or Salary Action Form
                selectedStaffForAction?.let { staff ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (actionType == "ADVANCE") Color(0xFFFFFBEB) else Color(0xFFECFDF5)),
                        border = BorderStroke(1.dp, if (actionType == "ADVANCE") HotelAmberPrimary else HotelGreenPrimary)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (actionType == "ADVANCE") "অগ্রিম টাকা প্রদান: ${staff.name}" else "বেতন পরিশোধ: ${staff.name}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (actionType == "ADVANCE") Color(0xFF92400E) else Color(0xFF065F46)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = actionAmountText,
                                onValueChange = { if (FormatUtils.isValidDecimalInput(it)) actionAmountText = it },
                                label = { Text("টাকার পরিমাণ (৳)") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            if (actionType == "SALARY") {
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = actionDeductText,
                                    onValueChange = { if (FormatUtils.isValidDecimalInput(it)) actionDeductText = it },
                                    label = { Text("পূর্বের অগ্রিম থেকে কর্তন (৳)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = actionNoteText,
                                onValueChange = { actionNoteText = it },
                                label = { Text("মন্তব্য / নোট") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        val amt = actionAmountText.toDoubleOrNull() ?: 0.0
                                        if (amt > 0) {
                                            if (actionType == "ADVANCE") {
                                                onRecordAdvance(staff.id, amt, actionNoteText.trim())
                                            } else {
                                                val deduct = actionDeductText.toDoubleOrNull() ?: 0.0
                                                onRecordSalary(staff.id, amt, deduct, actionNoteText.trim())
                                            }
                                            selectedStaffForAction = null
                                            actionAmountText = ""
                                            actionNoteText = ""
                                            actionDeductText = ""
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (actionType == "ADVANCE") HotelAmberPrimary else HotelGreenPrimary)
                                ) {
                                    Text("নিশ্চিত করুন", fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { selectedStaffForAction = null },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B))
                                ) {
                                    Text("বাতিল", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Staff Members List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (staffList.isEmpty()) {
                        item(contentType = "empty_state") {
                            Text(
                                text = "কোনো কর্মচারীর নাম যুক্ত নেই",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(staffList, key = { it.id }, contentType = { "staff_item" }) { staff ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = staff.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            if (staff.phone.isNotBlank()) {
                                                Text(text = "📱 ${staff.phone}", fontSize = 11.sp, color = Color(0xFF64748B))
                                            }
                                            Text(text = "পদবী: ${staff.role} | বেতন: " + FormatUtils.formatTaka(staff.monthlySalary), fontSize = 11.sp, color = Color(0xFF64748B))
                                            Text(
                                                text = "অগ্রিম নিয়েছে: " + FormatUtils.formatTaka(staff.totalAdvanceTaken),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (staff.totalAdvanceTaken > 0) Color(0xFFDC2626) else Color(0xFF059669)
                                            )
                                        }

                                        IconButton(
                                            onClick = { onDeleteStaff(staff) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(44.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "কর্মচারী মুছুন", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                selectedStaffForAction = staff
                                                actionType = "ADVANCE"
                                                actionAmountText = ""
                                                actionNoteText = ""
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 42.dp)
                                                .minimumInteractiveComponentSize()
                                        ) {
                                            Text("অগ্রিম", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                selectedStaffForAction = staff
                                                actionType = "SALARY"
                                                actionAmountText = ""
                                                actionNoteText = ""
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = HotelGreenPrimary),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 42.dp)
                                                .minimumInteractiveComponentSize()
                                        ) {
                                            Text("বেতন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
