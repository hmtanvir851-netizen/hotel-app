package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HotelExpenseRed
import com.example.ui.theme.HotelGoldDeep
import com.example.ui.theme.HotelGoldPrimary
import com.example.ui.viewmodel.DailyChartPoint
import com.example.util.FormatUtils

private val ChartIncomeColor = Color(0xFF059669)
private val ChartExpenseColor = Color(0xFFDC2626)
private val ChartGridColor = Color(0xFFE2E8F0)
private val ChartDashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

@Composable
fun SalesProfitChartCard(
    points: List<DailyChartPoint>,
    rangeTotalIn: Double,
    rangeTotalOut: Double,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember(points) {
        mutableIntStateOf((points.lastIndex).coerceAtLeast(0))
    }

    val safeIndex = selectedIndex.coerceIn(0, (points.size - 1).coerceAtLeast(0))
    val selectedPoint = points.getOrNull(safeIndex)

    val maxBarValue = remember(points) {
        var max = 100.0
        for (p in points) {
            if (p.totalIn > max) max = p.totalIn
            if (p.totalOut > max) max = p.totalOut
        }
        max
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sales_profit_chart_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFEF3C7),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_bar_chart),
                                contentDescription = null,
                                tint = HotelGoldDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "বিক্রি ও খরচের গ্রাফ বিশ্লেষণ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1B0E)
                        )
                        Text(
                            text = "দিনে চাপ দিয়ে সেই দিনের আয়-ব্যয় দেখুন",
                            fontSize = 11.sp,
                            color = Color(0xFF78716C)
                        )
                    }
                }

                // Legend
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ChartIncomeColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "বিক্রি", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ChartExpenseColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "খরচ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF991B1B))
                    }
                }
            }

            if (points.isEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "এই সময়ের মধ্যে চার্ট দেখানোর মতো ডাটা নেই",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                }
            } else {
                // Selected Day Highlight Pill
                if (selectedPoint != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val dayProfit = selectedPoint.totalIn - selectedPoint.totalOut
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "📅 ${selectedPoint.dateString}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF78350F)
                                )
                                Text(
                                    text = "নিট লাভ: ${FormatUtils.formatTaka(dayProfit)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (dayProfit >= 0) ChartIncomeColor else HotelExpenseRed
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "বিক্রি", fontSize = 10.sp, color = Color(0xFF64748B))
                                    Text(
                                        text = "+${FormatUtils.formatTaka(selectedPoint.totalIn)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ChartIncomeColor
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "খরচ", fontSize = 10.sp, color = Color(0xFF64748B))
                                    Text(
                                        text = "-${FormatUtils.formatTaka(selectedPoint.totalOut)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ChartExpenseColor
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Responsive Bar Chart Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                        .testTag("sales_expense_bar_canvas")
                ) {
                    val chartHeight = size.height
                    val chartWidth = size.width

                    // 3 horizontal dashed grid lines
                    for (step in 1..3) {
                        val y = chartHeight - (chartHeight * step / 3f)
                        drawLine(
                            color = ChartGridColor,
                            start = Offset(0f, y),
                            end = Offset(chartWidth, y),
                            strokeWidth = 1.5f,
                            pathEffect = ChartDashEffect
                        )
                    }
                    // Baseline
                    drawLine(
                        color = Color(0xFFCBD5E1),
                        start = Offset(0f, chartHeight),
                        end = Offset(chartWidth, chartHeight),
                        strokeWidth = 2f
                    )

                    val groupCount = points.size.coerceAtLeast(1)
                    val groupWidth = chartWidth / groupCount
                    val barWidth = (groupWidth * 0.28f).coerceIn(6.dp.toPx(), 18.dp.toPx())
                    val barGap = (groupWidth * 0.08f).coerceIn(2.dp.toPx(), 6.dp.toPx())

                    points.forEachIndexed { idx, point ->
                        val centerX = groupWidth * idx + groupWidth / 2f
                        val isSelected = idx == safeIndex

                        if (isSelected) {
                            drawRoundRect(
                                color = HotelGoldPrimary.copy(alpha = 0.12f),
                                topLeft = Offset(groupWidth * idx + 2f, 0f),
                                size = Size(groupWidth - 4f, chartHeight),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }

                        val inRatio = (point.totalIn / maxBarValue).toFloat().coerceIn(0f, 1f)
                        val outRatio = (point.totalOut / maxBarValue).toFloat().coerceIn(0f, 1f)

                        val inHeight = if (point.totalIn > 0) (chartHeight * 0.92f * inRatio).coerceAtLeast(6.dp.toPx()) else 3.dp.toPx()
                        val outHeight = if (point.totalOut > 0) (chartHeight * 0.92f * outRatio).coerceAtLeast(6.dp.toPx()) else 3.dp.toPx()

                        val leftBarX = centerX - barWidth - (barGap / 2f)
                        val rightBarX = centerX + (barGap / 2f)

                        // Income Bar
                        drawRoundRect(
                            color = if (isSelected) ChartIncomeColor else ChartIncomeColor.copy(alpha = 0.78f),
                            topLeft = Offset(leftBarX, chartHeight - inHeight),
                            size = Size(barWidth, inHeight),
                            cornerRadius = CornerRadius(6f, 6f)
                        )

                        // Expense Bar
                        drawRoundRect(
                            color = if (isSelected) ChartExpenseColor else ChartExpenseColor.copy(alpha = 0.78f),
                            topLeft = Offset(rightBarX, chartHeight - outHeight),
                            size = Size(barWidth, outHeight),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Interactive Day Label Row aligned with bar groups
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    points.forEachIndexed { idx, point ->
                        val isSelected = idx == safeIndex
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) HotelGoldPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedIndex = idx }
                                .padding(vertical = 4.dp)
                                .testTag("chart_day_${point.dateString}")
                        ) {
                            Text(
                                text = point.shortLabel,
                                fontSize = 9.sp,
                                letterSpacing = (-0.2).sp,
                                softWrap = false,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color(0xFF1E1B0E) else Color(0xFF64748B),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }

                // Income vs Expense Ratio Donut Summary
                Spacer(modifier = Modifier.height(14.dp))
                val totalFlow = (rangeTotalIn + rangeTotalOut).coerceAtLeast(1.0)
                val inPercent = ((rangeTotalIn / totalFlow) * 100).toInt().coerceIn(0, 100)
                val outPercent = if (rangeTotalIn + rangeTotalOut == 0.0) 0 else (100 - inPercent)
                val netProfit = rangeTotalIn - rangeTotalOut

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(56.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(56.dp)) {
                                    val strokeWidth = 9.dp.toPx()
                                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                                    if (rangeTotalIn + rangeTotalOut <= 0.0) {
                                        drawArc(
                                            color = Color(0xFFE2E8F0),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                        )
                                    } else {
                                        val inSweep = (rangeTotalIn / totalFlow).toFloat() * 360f
                                        val outSweep = 360f - inSweep
                                        drawArc(
                                            color = ChartIncomeColor,
                                            startAngle = -90f,
                                            sweepAngle = inSweep,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                        )
                                        drawArc(
                                            color = ChartExpenseColor,
                                            startAngle = -90f + inSweep,
                                            sweepAngle = outSweep,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                        )
                                    }
                                }
                                Text(
                                    text = "$inPercent%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "আয় বনাম খরচ অনুপাত",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "আয় $inPercent%  •  খরচ $outPercent%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF475569)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (netProfit >= 0) "নিট লাভ" else "নিট ঘাটতি",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = FormatUtils.formatTaka(netProfit),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (netProfit >= 0) ChartIncomeColor else HotelExpenseRed
                            )
                        }
                    }
                }
            }
        }
    }
}
