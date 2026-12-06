package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.R

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import com.example.data.local.entity.TransactionEntity
import com.example.ui.theme.HotelExpenseRed
import com.example.util.FormatUtils
import com.example.util.WhatsAppHelper

@Composable
fun TransactionItem(
    transaction: TransactionEntity,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isIncome = transaction.type == "IN"
    val timeString = remember(transaction.timestamp) {
        FormatUtils.formatTime(transaction.timestamp)
    }
    val formattedAmount = remember(transaction.amount, isIncome) {
        "${if (isIncome) "+" else "-"} ${FormatUtils.formatTaka(transaction.amount)}"
    }


    Card(
        modifier = (if (onEdit != null) modifier.clickable { onEdit() } else modifier)
            .fillMaxWidth()
            .testTag("transaction_item_${transaction.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Icon & Description
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isIncome) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(
                                id = if (isIncome) R.drawable.ic_arrow_downward else R.drawable.ic_arrow_upward
                            ),
                            contentDescription = if (isIncome) "বিক্রি" else "খরচ",
                            tint = if (isIncome) Color(0xFF047857) else HotelExpenseRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = transaction.category,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Payment method badge
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (transaction.paymentMethod) {
                                "BKASH" -> Color(0xFFE2136E).copy(alpha = 0.14f)
                                "NAGAD" -> Color(0xFFF7941D).copy(alpha = 0.18f)
                                "CARD" -> Color(0xFF3B82F6).copy(alpha = 0.14f)
                                else -> Color(0xFF64748B).copy(alpha = 0.14f)
                            }
                        ) {
                            Text(
                                text = when (transaction.paymentMethod) {
                                    "BKASH" -> "বিকাশ"
                                    "NAGAD" -> "নগদ"
                                    "CARD" -> "কার্ড"
                                    else -> "ক্যাশ"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (transaction.paymentMethod) {
                                    "BKASH" -> Color(0xFFBE123C)
                                    "NAGAD" -> Color(0xFFC2410C)
                                    "CARD" -> Color(0xFF1D4ED8)
                                    else -> Color(0xFF334155)
                                },
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }
                    }

                    if (transaction.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = transaction.note,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155),
                            maxLines = 2
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "$timeString • ${transaction.dateString}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // Right: Amount stacked cleanly above compact action buttons
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = formattedAmount,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isIncome) Color(0xFF047857) else HotelExpenseRed
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            WhatsAppHelper.sendTransactionReceiptViaWhatsApp(context, transaction)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .testTag("whatsapp_tx_${transaction.id}")
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chat),
                            contentDescription = "হোয়াটসঅ্যাপে রসিদ পাঠান",
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val memoText = WhatsAppHelper.buildTransactionMemoText(transaction)
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, memoText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "ক্যাশ মেমো ভাউচার শেয়ার করুন")
                            try {
                                context.startActivity(shareIntent)
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .testTag("share_tx_${transaction.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "রসিদ শেয়ার করুন",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (onEdit != null) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .testTag("edit_tx_${transaction.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "সম্পাদনা করুন",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .testTag("delete_tx_${transaction.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "মুছুন",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}
