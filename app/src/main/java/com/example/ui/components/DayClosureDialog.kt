package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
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
import com.example.ui.theme.HotelGreenPrimary
import com.example.util.FormatUtils
import java.util.Calendar

@Composable
fun DayClosureDialog(
    currentDate: String,
    openingCash: Double,
    totalIn: Double,
    totalOut: Double,
    onDismiss: () -> Unit,
    onConfirmClosure: (tomorrowOpeningAmount: Double) -> Unit
) {
    val netDrawerCash = openingCash + totalIn - totalOut

    val tomorrowStr = remember(currentDate) {
        val cal = Calendar.getInstance()
        FormatUtils.parseDate(currentDate)?.let { cal.time = it }
        cal.add(Calendar.DAY_OF_YEAR, 1)
        FormatUtils.formatDate(cal.timeInMillis)
    }

    var tomorrowCarryAmountText by remember { mutableStateOf(FormatUtils.formatEditableAmount(netDrawerCash)) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("day_closure_dialog"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1E1B4B),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_nightlight_round),
                                    contentDescription = null,
                                    tint = Color(0xFFFDE047),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "দিনের হিসাব সমাপ্তি (Day Close)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "তারিখ: $currentDate",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_day_closure_dialog")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Summary Box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "শুরুর ক্যাশ:", fontSize = 13.sp, color = Color(0xFF64748B))
                            Text(text = FormatUtils.formatTaka(openingCash), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "মোট বিক্রি/জমা (+):", fontSize = 13.sp, color = Color(0xFF047857))
                            Text(text = "+ " + FormatUtils.formatTaka(totalIn), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "মোট খরচ (-):", fontSize = 13.sp, color = Color(0xFFB91C1C))
                            Text(text = "- " + FormatUtils.formatTaka(totalOut), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFECFDF5),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "সমাপনী ক্যাশ ব্যালেন্স:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                                Text(text = FormatUtils.formatTaka(netDrawerCash), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Carry forward option
                Text(
                    text = "আগামীকালের ($tomorrowStr) প্রারম্ভিক ক্যাশ:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = tomorrowCarryAmountText,
                    onValueChange = {
                        if (FormatUtils.isValidDecimalInput(it)) {
                            tomorrowCarryAmountText = it
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("carry_forward_amount_input"),
                    prefix = { Text("৳ ", fontWeight = FontWeight.Bold, color = HotelGreenPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(
                    text = "দোকান বন্ধের পর এই টাকা কালকের জন্য ক্যাশ ড্রয়ারে প্রারম্ভিক হিসেবে জমা থাকবে।",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Confirm Button
                Button(
                    onClick = {
                        val carryAmount = tomorrowCarryAmountText.toDoubleOrNull() ?: netDrawerCash
                        onConfirmClosure(carryAmount)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_day_closure_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E1B4B),
                        contentColor = Color.White
                    )
                ) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "দিনের হিসাব সমাপ্ত ও কালকে ট্রান্সফার",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
