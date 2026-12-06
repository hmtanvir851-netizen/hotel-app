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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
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
import com.example.ui.theme.HotelAmberPrimary
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGreenPrimary
import com.example.util.FormatUtils
import java.util.Locale

data class NoteDenomination(
    val value: Int,
    val labelBn: String,
    val isCoin: Boolean = false
)

@Composable
fun CashCounterDialog(
    systemDrawerBalance: Double,
    onDismiss: () -> Unit
) {
    val denominations = remember {
        listOf(
            NoteDenomination(1000, "১০০০ টাকার নোট"),
            NoteDenomination(500, "৫০০ টাকার নোট"),
            NoteDenomination(200, "২০০ টাকার নোট"),
            NoteDenomination(100, "১০০ টাকার নোট"),
            NoteDenomination(50, "৫০ টাকার নোট"),
            NoteDenomination(20, "২০ টাকার নোট"),
            NoteDenomination(10, "১০ টাকার নোট"),
            NoteDenomination(5, "৫ টাকার নোট/কয়েন", isCoin = true),
            NoteDenomination(2, "২ ও ১ টাকার খুচরা কয়েন", isCoin = true)
        )
    }

    // Map of note value -> quantity entered
    val counts = remember { mutableStateMapOf<Int, String>() }

    val countedTotal by remember {
        androidx.compose.runtime.derivedStateOf {
            var total = 0L
            for (denom in denominations) {
                val qty = counts[denom.value]?.toLongOrNull() ?: 0L
                total += qty * denom.value
            }
            total.toDouble()
        }
    }

    val difference = countedTotal - systemDrawerBalance

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .testTag("cash_counter_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                    painter = painterResource(id = R.drawable.ic_calculate),
                                    contentDescription = null,
                                    tint = HotelGreenPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ক্যাশ ড্রয়ার নোট গণক",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "নোট গুনে ড্রয়ার হিসাব মেলান",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    Row {
                        IconButton(
                            onClick = { counts.clear() },
                            modifier = Modifier.testTag("clear_cash_counter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "রিসেট",
                                tint = Color(0xFF64748B)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_cash_counter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "বন্ধ",
                                tint = Color(0xFF64748B)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Comparison Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF0F172A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "হাতে গোনা নগদ ক্যাশ",
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8)
                                )
                                Text(
                                    text = FormatUtils.formatTaka(countedTotal),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF34D399)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "সিস্টেম ড্রয়ার ব্যালেন্স",
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8)
                                )
                                Text(
                                    text = FormatUtils.formatTaka(systemDrawerBalance),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Match or Discrepancy indicator
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                countedTotal == 0.0 -> Color.White.copy(alpha = 0.1f)
                                difference == 0.0 -> Color(0xFF10B981).copy(alpha = 0.2f)
                                difference > 0.0 -> HotelAmberPrimary.copy(alpha = 0.2f)
                                else -> HotelExpenseRed.copy(alpha = 0.2f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        difference == 0.0 && countedTotal > 0.0 -> Icons.Default.CheckCircle
                                        else -> Icons.Default.Warning
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        countedTotal == 0.0 -> Color.White
                                        difference == 0.0 -> Color(0xFF34D399)
                                        difference > 0.0 -> Color(0xFFFBBF24)
                                        else -> Color(0xFFF87171)
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        countedTotal == 0.0 -> "নিচে নোটের সংখ্যা বসান"
                                        difference == 0.0 -> "🎉 আলহামদুলিল্লাহ! ড্রয়ার ক্যাশ পুরোপুরি মিলেছে"
                                        difference > 0.0 -> "⚠️ ড্রয়ারে ${FormatUtils.formatTaka(difference)} বেশি পাওয়া গেছে"
                                        else -> "⚠️ ড্রয়ারে ${FormatUtils.formatTaka(-difference)} ঘাটতি রয়েছে"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "নোট ও কয়েনের সংখ্যা বসান:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF334155)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Denomination input rows
                denominations.forEach { denom ->
                    val currentVal = counts[denom.value] ?: ""
                    val lineTotal = (currentVal.toLongOrNull() ?: 0L) * denom.value

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(
                                text = "৳ ${denom.value}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = denom.labelBn,
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }

                        // Quantity Input TextField
                        OutlinedTextField(
                            value = currentVal,
                            onValueChange = {
                                if (it.all { ch -> ch.isDigit() }) {
                                    counts[denom.value] = it
                                }
                            },
                            modifier = Modifier
                                .weight(0.9f)
                                .height(50.dp)
                                .testTag("count_input_${denom.value}"),
                            placeholder = { Text("০ টি") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        // Row Subtotal
                        Text(
                            text = "= ৳ %,d".format(Locale.US, lineTotal),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (lineTotal > 0) HotelGreenPrimary else Color(0xFF94A3B8),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("finish_counting_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HotelGreenPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text("গণনা সম্পন্ন করুন", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
