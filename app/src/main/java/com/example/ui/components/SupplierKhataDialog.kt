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
import com.example.data.local.entity.SupplierEntity
import com.example.ui.theme.HotelAmberPrimary
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGreenPrimary
import com.example.util.FormatUtils

@Composable
fun SupplierKhataDialog(
    supplierList: List<SupplierEntity>,
    totalPayable: Double,
    onDismiss: () -> Unit,
    onAddSupplier: (name: String, category: String, phone: String, initialDue: Double, address: String) -> Unit,
    onAddBill: (supplierId: Long, amount: Double, note: String) -> Unit,
    onPaySupplier: (supplierId: Long, amount: Double, note: String, paymentMethod: String) -> Unit,
    onDeleteSupplier: (supplier: SupplierEntity) -> Unit
) {
    var showAddSupplierSection by remember { mutableStateOf(false) }
    var selectedSupplierForAction by remember { mutableStateOf<SupplierEntity?>(null) }
    var actionType by remember { mutableStateOf("BILL") } // "BILL" (বাকিতে মাল) or "PAY" (টাকা পরিশোধ)

    var newName by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("চালের পাইকার") }
    var newPhone by remember { mutableStateOf("") }
    var newDue by remember { mutableStateOf("") }
    var newAddress by remember { mutableStateOf("") }

    var actionAmountText by remember { mutableStateOf("") }
    var actionNoteText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .testTag("supplier_khata_dialog"),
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
                            color = Color(0xFFDC2626).copy(alpha = 0.12f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_local_shipping),
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "মহাজন ও সাপ্লায়ার দেনা খাতা",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "মহাজনদের মোট দেনা: " + FormatUtils.formatTaka(totalPayable),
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

                // Toggle Add Supplier Button
                if (!showAddSupplierSection && selectedSupplierForAction == null) {
                    Button(
                        onClick = { showAddSupplierSection = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("open_add_supplier_form_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নতুন মহাজন / সাপ্লায়ার যোগ করুন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Add Supplier Inline Form
                if (showAddSupplierSection) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("নতুন মহাজনের বিবরণ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newName,
                                onValueChange = { newName = it },
                                label = { Text("দোকান / মহাজনের নাম (যেমন: বিসমিল্লাহ চালের আড়ত)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newCategory,
                                    onValueChange = { newCategory = it },
                                    label = { Text("মালের ধরণ (চাল/মাংস/তেল)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newDue,
                                    onValueChange = { if (FormatUtils.isValidDecimalInput(it)) newDue = it },
                                    label = { Text("বর্তমান দেনা (৳)") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = newPhone,
                                onValueChange = { newPhone = it },
                                label = { Text("মোবাইল নম্বর") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = newAddress,
                                onValueChange = { newAddress = it },
                                label = { Text("ঠিকানা / আড়তের অবস্থান") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (newName.isNotBlank()) {
                                            val due = newDue.toDoubleOrNull() ?: 0.0
                                            onAddSupplier(newName.trim(), newCategory.trim(), newPhone.trim(), due, newAddress.trim())
                                            newName = ""
                                            newDue = ""
                                            newPhone = ""
                                            newAddress = ""
                                            showAddSupplierSection = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = HotelGreenPrimary)
                                ) {
                                    Text("সংরক্ষণ", fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { showAddSupplierSection = false },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B))
                                ) {
                                    Text("বাতিল", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Action form for Bill Added or Payment Given
                selectedSupplierForAction?.let { supplier ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (actionType == "BILL") Color(0xFFFEF2F2) else Color(0xFFECFDF5)),
                        border = BorderStroke(1.dp, if (actionType == "BILL") HotelExpenseRed else HotelGreenPrimary)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (actionType == "BILL") "বাকিতে মাল নেওয়া: ${supplier.name}" else "মহাজনকে বিল পরিশোধ: ${supplier.name}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (actionType == "BILL") HotelExpenseRed else Color(0xFF065F46)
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
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = actionNoteText,
                                onValueChange = { actionNoteText = it },
                                label = { Text("মালের বিবরণ / ভাউচার নম্বর") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        val amt = actionAmountText.toDoubleOrNull() ?: 0.0
                                        if (amt > 0) {
                                            if (actionType == "BILL") {
                                                onAddBill(supplier.id, amt, actionNoteText.trim())
                                            } else {
                                                onPaySupplier(supplier.id, amt, actionNoteText.trim(), "CASH")
                                            }
                                            selectedSupplierForAction = null
                                            actionAmountText = ""
                                            actionNoteText = ""
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (actionType == "BILL") HotelExpenseRed else HotelGreenPrimary)
                                ) {
                                    Text("নিশ্চিত করুন", fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { selectedSupplierForAction = null },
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

                // Supplier List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (supplierList.isEmpty()) {
                        item(contentType = "empty_state") {
                            Text(
                                text = "কোনো মহাজন বা সাপ্লায়ারের নাম যুক্ত নেই",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(supplierList, key = { it.id }, contentType = { "supplier_item" }) { supplier ->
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
                                            Text(text = supplier.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            val subtitle = if (supplier.phone.isNotBlank()) "ধরণ: ${supplier.category} | 📱 ${supplier.phone}" else "ধরণ: ${supplier.category}"
                                            Text(text = subtitle, fontSize = 11.sp, color = Color(0xFF64748B))
                                            Text(
                                                text = "দেনা আছে: " + FormatUtils.formatTaka(supplier.totalPayable),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (supplier.totalPayable > 0) Color(0xFFDC2626) else Color(0xFF059669)
                                            )
                                        }

                                        IconButton(
                                            onClick = { onDeleteSupplier(supplier) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(44.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "মহাজন মুছুন", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                selectedSupplierForAction = supplier
                                                actionType = "BILL"
                                                actionAmountText = ""
                                                actionNoteText = ""
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 42.dp)
                                                .minimumInteractiveComponentSize()
                                        ) {
                                            Text("+ দেনা", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                selectedSupplierForAction = supplier
                                                actionType = "PAY"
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
                                            Text("পরিশোধ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
