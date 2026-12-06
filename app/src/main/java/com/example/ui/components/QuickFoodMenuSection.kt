package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HotelAmberPrimary
import com.example.ui.theme.HotelGreenPrimary
import com.example.util.FormatUtils

data class QuickFoodItem(
    val id: String,
    val name: String,
    val price: Double,
    val iconEmoji: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickFoodMenuSection(
    onAddQuickOrder: (itemsSummary: String, totalAmount: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickItems = remember {
        listOf(
            QuickFoodItem("tea", "দুধ চা", 10.0, "☕"),
            QuickFoodItem("paratha", "পরোটা ও ভাজি", 30.0, "🫓"),
            QuickFoodItem("egg", "ডিম ওমলেট/সিদ্ধ", 20.0, "🍳"),
            QuickFoodItem("fish_meal", "ভাত-মাছ মিল", 130.0, "🐟"),
            QuickFoodItem("chicken_meal", "ভাত-মুরগি মিল", 150.0, "🍗"),
            QuickFoodItem("beef_meal", "ভাত-গরুর মাংস", 220.0, "🍖"),
            QuickFoodItem("biryani", "স্পেশাল বিরিয়ানি", 180.0, "🍲"),
            QuickFoodItem("sweet", "রসগোল্লা/মিষ্টি", 25.0, "🥣"),
            QuickFoodItem("drinks", "কোল্ড ড্রিংকস", 25.0, "🥤")
        )
    }

    // Map of item id -> quantity
    val itemQuantities = remember { mutableStateMapOf<String, Int>() }
    var isExpanded by remember { mutableStateOf(false) }

    val totalItemsCount by remember {
        derivedStateOf { itemQuantities.values.sum() }
    }
    val totalAmount by remember {
        derivedStateOf {
            var sum = 0.0
            for (item in quickItems) {
                val qty = itemQuantities[item.id] ?: 0
                if (qty > 0) sum += qty * item.price
            }
            sum
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quick_food_menu_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = HotelAmberPrimary.copy(alpha = 0.15f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_flash_on),
                                contentDescription = null,
                                tint = HotelAmberPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "দ্রুত খাবার বিক্রি (১-ট্যাপ কাউন্টার)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = if (isExpanded) "আইটেমে চাপ দিয়ে সংখ্যা বাড়ান" else "ব্যস্ত সময়ে দ্রুত বিক্রির বোতাম দেখতে ট্যাপ করুন",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isExpanded) Color(0xFFE2E8F0) else Color(0xFFFEF3C7),
                    modifier = Modifier.testTag("toggle_quick_menu_button")
                ) {
                    Text(
                        text = if (isExpanded) "লুকান" else "মেন্যু খুলুন",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isExpanded) Color(0xFF475569) else Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    // Grid of Food Chips
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickItems.forEach { item ->
                            val currentQty = itemQuantities[item.id] ?: 0
                            val isSelected = currentQty > 0

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFFFEF3C7) else Color(0xFFFFFBEB),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFFF59E0B) else Color(0xFFFDE68A)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        itemQuantities[item.id] = currentQty + 1
                                    }
                                    .testTag("quick_item_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = item.iconEmoji, fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = item.name,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color(0xFF451A03) else Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = FormatUtils.formatTaka(item.price),
                                            fontSize = 12.sp,
                                            color = if (isSelected) Color(0xFFB45309) else Color(0xFF334155),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (currentQty > 0) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = CircleShape,
                                            color = HotelGreenPrimary,
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "$currentQty",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(4.dp))
                                        // Minus button
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    if (currentQty <= 1) itemQuantities.remove(item.id)
                                                    else itemQuantities[item.id] = currentQty - 1
                                                }
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = Color(0xFFE2E8F0),
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.ic_remove),
                                                        contentDescription = "মাইনাস",
                                                        tint = Color(0xFF475569),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Order Summary Banner if items selected
                    if (totalItemsCount > 0) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0F172A),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "$totalItemsCount টি আইটেম নির্বাচিত",
                                        fontSize = 12.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Text(
                                        text = "মোট: ${FormatUtils.formatTaka(totalAmount)}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF34D399)
                                    )
                                }

                                Button(
                                    onClick = {
                                        val summaryList = quickItems.mapNotNull { item ->
                                            val qty = itemQuantities[item.id] ?: 0
                                            if (qty > 0) "${item.name} ($qty)" else null
                                        }
                                        val summaryString = summaryList.joinToString(", ")
                                        onAddQuickOrder(summaryString, totalAmount)
                                        itemQuantities.clear()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = HotelGreenPrimary,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("submit_quick_order_button")
                                ) {
                                    Text("✓ ক্যাশে যোগ করুন", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
