package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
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
import com.example.data.local.entity.CustomerDueEntity
import com.example.ui.theme.HotelAmberPrimary
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGreenPrimary
import com.example.ui.viewmodel.HotelCashViewModel
import com.example.util.FormatUtils
import com.example.util.WhatsAppHelper

@Composable
fun DueLedgerScreen(
    viewModel: HotelCashViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customers by viewModel.filteredCustomers.collectAsStateWithLifecycle()
    val searchQuery by viewModel.customerSearchQuery.collectAsStateWithLifecycle()
    val totalUnpaidDues by viewModel.totalUnpaidDues.collectAsStateWithLifecycle()

    val activeDueCount = remember(customers) { customers.count { it.totalDue > 0 } }
    val onOpenDetail: (CustomerDueEntity) -> Unit = remember(viewModel) {
        { viewModel.openCustomerDetail(it) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("due_ledger_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Total Unpaid Due Hero Card
        item(contentType = "hero_card") {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("total_unpaid_dues_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                border = BorderStroke(1.dp, Color(0xFFFECACA)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = " বাজারে মোট বকেয়া পাওনা",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF991B1B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = FormatUtils.formatTaka(totalUnpaidDues),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HotelExpenseRed
                        )
                        Text(
                            text = "মোট দেনাদার: $activeDueCount জন",
                            fontSize = 12.sp,
                            color = Color(0xFFB91C1C)
                        )
                    }

                    Button(
                        onClick = { viewModel.openAddCustomerDialog() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HotelGreenPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_customer_button")
                    ) {
                        Icon(painter = painterResource(id = R.drawable.ic_person_add), contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নতুন খাতা", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Search Field
        item(contentType = "search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setCustomerSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_search_input"),
                placeholder = { Text("গ্রাহকের নাম বা মোবাইল নম্বর খুঁজুন...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFF64748B)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setCustomerSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = Color(0xFF64748B)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )
        }

        // List Header
        item(contentType = "list_header") {
            Text(
                text = "গ্রাহক তালিকা (${customers.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
        }

        // Customers List or Empty State
        if (customers.isEmpty()) {
            item(contentType = "empty_state") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_people),
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "কোনো বাকি খাতা পাওয়া যায়নি",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "নতুন খাতা খুলতে উপরের বোতামটি ব্যবহার করুন",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        } else {
            items(customers, key = { it.id }, contentType = { "customer_item" }) { customer ->
                val onClick = remember(customer.id) { { onOpenDetail(customer) } }
                val onWhatsApp = remember(customer.id, customer.name, customer.phone, customer.totalDue) {
                    {
                        WhatsAppHelper.sendDueReminderViaWhatsApp(
                            context = context,
                            customerName = customer.name,
                            phone = customer.phone,
                            totalDue = customer.totalDue
                        )
                    }
                }
                CustomerDueCard(
                    customer = customer,
                    onClick = onClick,
                    onWhatsApp = onWhatsApp
                )
            }
        }

        item(contentType = "bottom_spacer") {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun CustomerDueCard(
    customer: CustomerDueEntity,
    onClick: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val lastUpdatedStr = remember(customer.lastUpdated) {
        FormatUtils.formatDisplayDate(customer.lastUpdated)
    }
    val hasDue = customer.totalDue > 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("customer_card_${customer.id}"),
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
            // Left: Initial Avatar + Info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (hasDue) Color(0xFFFEE2E2) else Color(0xFFE2E8F0),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = customer.name.firstOrNull()?.toString() ?: "C",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasDue) HotelExpenseRed else Color(0xFF475569)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = customer.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    if (customer.phone.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "📱 ${customer.phone}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155)
                        )
                    }

                    if (customer.addressOrNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = customer.addressOrNote,
                            fontSize = 12.sp,
                            color = Color(0xFF475569),
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "শেষ আপডেট: $lastUpdatedStr",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // Right: Due Amount + Quick WhatsApp Reminder + Details arrow
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasDue && customer.phone.isNotBlank()) {
                    IconButton(
                        onClick = onWhatsApp,
                        modifier = Modifier.testTag("whatsapp_due_card_${customer.id}")
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chat),
                            contentDescription = "হোয়াটসঅ্যাপে তাগাদা পাঠান",
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = FormatUtils.formatTaka(customer.totalDue),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (hasDue) HotelExpenseRed else Color(0xFF166534)
                    )
                    Text(
                        text = if (hasDue) "বাকি আছে" else "পরিশোধিত",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hasDue) HotelExpenseRed else Color(0xFF166534)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
