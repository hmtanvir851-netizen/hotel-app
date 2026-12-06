package com.example.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HotelAmberPrimary
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGreenDark
import com.example.ui.theme.HotelGreenPrimary
import com.example.util.FormatUtils

private val DrawerHeroGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFFBBF24), // Vibrant honey gold
        Color(0xFFF59E0B), // Golden amber
        Color(0xFFD97706)  // Deep amber
    )
)

@Composable
fun DrawerCashHeroCard(
    openingCash: Double,
    totalIn: Double,
    totalOut: Double,
    onEditOpeningCash: () -> Unit,
    onShareReport: () -> Unit,
    modifier: Modifier = Modifier,
    dateTitle: String = "আজকের ক্যাশ ড্রয়ার"
) {
    val netCashInDrawer = remember(openingCash, totalIn, totalOut) {
        openingCash + totalIn - totalOut
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("drawer_cash_card"),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, Color(0xFFFDE68A))
    ) {
        Box(
            modifier = Modifier
                .background(brush = DrawerHeroGradient)
                .padding(22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top header row: Logo touch + Label and Share button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.5.dp, Color(0xFFFEF3C7)),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Image(
                                painter = painterResource(id = com.example.R.drawable.ic_ruchibilas_emblem),
                                contentDescription = "রুচিবিলাস লোগো",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = dateTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E1B0E)
                            )
                            Text(
                                text = "Total Drawer Balance",
                                fontSize = 11.sp,
                                color = Color(0xFF451A03).copy(alpha = 0.85f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Share button
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onShareReport)
                            .testTag("share_daily_report_button"),
                        color = Color.White.copy(alpha = 0.35f),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "শেয়ার",
                                tint = Color(0xFF1E1B0E),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "শেয়ার",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E1B0E)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Big Net Cash Amount
                Text(
                    text = FormatUtils.formatTaka(netCashInDrawer),
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E1B0E),
                    letterSpacing = 1.sp,
                    modifier = Modifier.testTag("net_cash_amount_text")
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Opening Cash pill with edit option
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onEditOpeningCash)
                        .testTag("edit_opening_cash_chip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_account_balance_wallet),
                                contentDescription = null,
                                tint = Color(0xFF451A03),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "প্রারম্ভিক ক্যাশ (শুরু): ${FormatUtils.formatTaka(openingCash)}",
                                fontSize = 13.sp,
                                color = Color(0xFF1E1B0E),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit opening cash",
                            tint = Color(0xFF451A03),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

}

@Composable
fun InOutStatCards(
    totalIn: Double,
    totalOut: Double,
    modifier: Modifier = Modifier,
    isToday: Boolean = true,
    transactionCount: Int = 0
) {
    val netDaily = remember(totalIn, totalOut) { totalIn - totalOut }
    val isNetPositive = netDaily >= 0.0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total In (বিক্রি / আয়)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .testTag("stat_total_in_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isToday) "আজকের আয় / বিক্রি" else "মোট আয় / বিক্রি",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF065F46)
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFD1FAE5),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_downward),
                                    contentDescription = null,
                                    tint = Color(0xFF047857),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "+ ${FormatUtils.formatTaka(totalIn)}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857)
                    )
                    Text(
                        text = if (isToday) "Cash In Today" else "Total Cash In",
                        fontSize = 11.sp,
                        color = Color(0xFF059669)
                    )
                }
            }

            // Total Out (মোট খরচ)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .testTag("stat_total_out_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                border = BorderStroke(1.dp, Color(0xFFFECACA)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isToday) "আজকের মোট খরচ" else "মোট খরচ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF991B1B)
                        )
                        Surface(
                            shape = CircleShape,
                            color = HotelExpenseRed.copy(alpha = 0.15f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_upward),
                                    contentDescription = null,
                                    tint = HotelExpenseRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "- ${FormatUtils.formatTaka(totalOut)}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = HotelExpenseRed
                    )
                    Text(
                        text = if (isToday) "Cash Out Today" else "Total Cash Out",
                        fontSize = 11.sp,
                        color = Color(0xFFDC2626)
                    )
                }
            }
        }

        // Daily Net Summary Strip
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("stat_daily_net_summary")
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
                        text = if (isToday) "আজকের নিট আয়-ব্যয়" else "নির্বাচিত দিনের নিট স্থিতি",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF334155)
                    )
                    if (transactionCount > 0) {
                        Text(
                            text = "মোট $transactionCount টি লেনদেনের সারসংক্ষেপ",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isNetPositive) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                ) {
                    Text(
                        text = if (isNetPositive) {
                            "+ ${FormatUtils.formatTaka(netDaily)}"
                        } else {
                            "- ${FormatUtils.formatTaka(-netDaily)}"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isNetPositive) Color(0xFF047857) else HotelExpenseRed,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionButtons(
    onAddCashIn: () -> Unit,
    onAddCashOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Add Cash In button (Golden amber matching reference)
        Button(
            onClick = onAddCashIn,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("add_cash_in_quick_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF59E0B),
                contentColor = Color(0xFF1E1B0E)
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_downward),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "+ বিক্রি / জমা",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Add Cash Out button
        Button(
            onClick = onAddCashOut,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("add_cash_out_quick_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HotelExpenseRed,
                contentColor = Color.White
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_upward),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "- নতুন খরচ",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
