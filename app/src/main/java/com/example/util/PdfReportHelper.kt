package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.entity.TransactionEntity
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object PdfReportHelper {

    fun createDailyPdfFile(
        context: Context,
        dateString: String,
        openingCash: Double,
        totalIn: Double,
        totalOut: Double,
        unpaidDues: Double,
        supplierPayable: Double,
        staffAdvance: Double,
        transactions: List<TransactionEntity>
    ): File? {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Standard A4 (points)
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply { isAntiAlias = true }

        // Background
        canvas.drawColor(Color.WHITE)

        // Top Brand Header Banner
        paint.color = Color.rgb(15, 23, 42) // Dark Navy
        canvas.drawRect(0f, 0f, 595f, 100f, paint)

        // Hotel Name
        paint.color = Color.rgb(52, 211, 153) // Mint Green
        paint.textSize = 22f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Ruchibilas Hotel & Restaurant (RH&R)", 35f, 42f, paint)

        paint.color = Color.WHITE
        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Daily Cash & Ledger Summary Statement", 35f, 65f, paint)

        // Date & Print Timestamp
        paint.color = Color.rgb(203, 213, 225)
        paint.textSize = 11f
        val printTimestamp = FormatUtils.formatPrintTimestamp(System.currentTimeMillis())
        canvas.drawText("Date: $dateString  |  Generated: $printTimestamp", 35f, 85f, paint)

        // Summary Statistics Box
        paint.color = Color.rgb(241, 245, 249) // Light grey background
        canvas.drawRoundRect(35f, 115f, 560f, 215f, 12f, 12f, paint)

        // Stroke border
        paint.color = Color.rgb(226, 232, 240)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        canvas.drawRoundRect(35f, 115f, 560f, 215f, 12f, 12f, paint)
        paint.style = Paint.Style.FILL

        // Column 1: Cash in Drawer Summary
        paint.color = Color.rgb(71, 85, 105)
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Opening Cash:", 55f, 140f, paint)
        canvas.drawText("Total Income (+):", 55f, 162f, paint)
        canvas.drawText("Total Expense (-):", 55f, 184f, paint)
        canvas.drawText("Net Drawer Cash:", 55f, 204f, paint)

        paint.color = Color.rgb(15, 23, 42)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val netCash = openingCash + totalIn - totalOut
        canvas.drawText("Tk %,.0f".format(Locale.US, openingCash), 170f, 140f, paint)

        paint.color = Color.rgb(4, 120, 87)
        canvas.drawText("+ Tk %,.0f".format(Locale.US, totalIn), 170f, 162f, paint)

        paint.color = Color.rgb(185, 28, 28)
        canvas.drawText("- Tk %,.0f".format(Locale.US, totalOut), 170f, 184f, paint)

        paint.color = Color.rgb(4, 120, 87)
        paint.textSize = 13f
        canvas.drawText("Tk %,.0f".format(Locale.US, netCash), 170f, 204f, paint)

        // Vertical divider
        paint.color = Color.rgb(203, 213, 225)
        paint.strokeWidth = 1f
        canvas.drawLine(300f, 125f, 300f, 205f, paint)

        // Column 2: Market Dues, Supplier, Staff
        paint.color = Color.rgb(71, 85, 105)
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Customer Due (Unpaid):", 320f, 145f, paint)
        canvas.drawText("Supplier Payable (Dena):", 320f, 172f, paint)
        canvas.drawText("Staff Total Advance:", 320f, 199f, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(180, 83, 9)
        canvas.drawText("Tk %,.0f".format(Locale.US, unpaidDues), 470f, 145f, paint)

        paint.color = Color.rgb(185, 28, 28)
        canvas.drawText("Tk %,.0f".format(Locale.US, supplierPayable), 470f, 172f, paint)

        paint.color = Color.rgb(37, 99, 235)
        canvas.drawText("Tk %,.0f".format(Locale.US, staffAdvance), 470f, 199f, paint)

        // Table Header
        val tableTop = 240f
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawRoundRect(35f, tableTop, 560f, tableTop + 28f, 6f, 6f, paint)

        paint.color = Color.WHITE
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("#", 45f, tableTop + 18f, paint)
        canvas.drawText("Time", 75f, tableTop + 18f, paint)
        canvas.drawText("Type", 135f, tableTop + 18f, paint)
        canvas.drawText("Category / Description", 195f, tableTop + 18f, paint)
        canvas.drawText("Method", 440f, tableTop + 18f, paint)
        canvas.drawText("Amount", 500f, tableTop + 18f, paint)

        // Table Rows
        var currentY = tableTop + 48f

        val displayList = transactions.take(24) // Fit cleanly on 1 page

        displayList.forEachIndexed { index, tx ->
            val isEven = index % 2 == 0
            if (isEven) {
                paint.color = Color.rgb(248, 250, 252)
                canvas.drawRect(35f, currentY - 14f, 560f, currentY + 6f, paint)
            }

            paint.color = Color.rgb(100, 116, 139)
            paint.textSize = 10f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("${index + 1}", 45f, currentY, paint)

            val timeStr = FormatUtils.formatTime(tx.timestamp)
            canvas.drawText(timeStr, 75f, currentY, paint)

            // Type
            if (tx.type == "IN") {
                paint.color = Color.rgb(4, 120, 87)
                canvas.drawText("IN (+)", 135f, currentY, paint)
            } else {
                paint.color = Color.rgb(185, 28, 28)
                canvas.drawText("OUT (-)", 135f, currentY, paint)
            }

            // Category & Note
            paint.color = Color.rgb(30, 41, 59)
            val desc = if (tx.note.isNotBlank()) "${tx.category} (${tx.note})" else tx.category
            val truncatedDesc = if (desc.length > 35) desc.take(33) + ".." else desc
            canvas.drawText(truncatedDesc, 195f, currentY, paint)

            // Method
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText(tx.paymentMethod, 440f, currentY, paint)

            // Amount
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.color = if (tx.type == "IN") Color.rgb(4, 120, 87) else Color.rgb(185, 28, 28)
            val sign = if (tx.type == "IN") "+" else "-"
            canvas.drawText("$sign ৳ %,.0f".format(Locale.US, tx.amount), 500f, currentY, paint)

            currentY += 20f
        }

        // Footer
        paint.color = Color.rgb(148, 163, 184)
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("RH&R Hotel Cash Manager  •  Auto Generated System Report  •  Customer Due & Cash Ledger", 90f, 815f, paint)

        document.finishPage(page)

        // Save to cache file
        return try {
            val cacheDir = context.cacheDir
            val file = File(cacheDir, "RHR_Cash_Report_${dateString.replace("-", "")}.pdf")
            FileOutputStream(file).use { outputStream ->
                document.writeTo(outputStream)
            }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            document.close()
            null
        }
    }

    fun createRangePdfFile(
        context: Context,
        startDate: String,
        endDate: String,
        totalIn: Double,
        totalOut: Double,
        unpaidDues: Double,
        supplierPayable: Double,
        staffAdvance: Double,
        transactions: List<TransactionEntity>
    ): File? {
        val document = PdfDocument()
        val paint = Paint().apply { isAntiAlias = true }
        val printTimestamp = FormatUtils.formatPrintTimestamp(System.currentTimeMillis())
        val periodLabel = if (startDate == endDate) startDate else "$startDate to $endDate"

        val firstPageRows = 22
        val nextPageRows = 33
        val chunks = mutableListOf<List<TransactionEntity>>()
        if (transactions.isEmpty()) {
            chunks.add(emptyList())
        } else {
            chunks.add(transactions.take(firstPageRows))
            var offset = firstPageRows
            while (offset < transactions.size) {
                chunks.add(transactions.subList(offset, (offset + nextPageRows).coerceAtMost(transactions.size)))
                offset += nextPageRows
            }
        }

        var globalIndex = 0
        chunks.forEachIndexed { pageIdx, pageItems ->
            val pageNumber = pageIdx + 1
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
            val page = document.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            canvas.drawColor(Color.WHITE)

            var tableTop = 45f

            if (pageIdx == 0) {
                // Header Banner
                paint.color = Color.rgb(30, 27, 14) // Warm Deep Charcoal
                canvas.drawRect(0f, 0f, 595f, 100f, paint)

                paint.color = Color.rgb(251, 191, 36) // Golden Amber
                paint.textSize = 22f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("Ruchibilas Hotel & Restaurant (RH&R)", 35f, 40f, paint)

                paint.color = Color.WHITE
                paint.textSize = 13f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText("Statement Period: $periodLabel  (${transactions.size} Entries)", 35f, 64f, paint)

                paint.color = Color.rgb(254, 243, 199)
                paint.textSize = 10.5f
                canvas.drawText("Generated: $printTimestamp  |  Page $pageNumber of ${chunks.size}", 35f, 84f, paint)

                // Summary Box
                paint.color = Color.rgb(255, 251, 235)
                canvas.drawRoundRect(35f, 115f, 560f, 210f, 12f, 12f, paint)
                paint.color = Color.rgb(253, 230, 138)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.5f
                canvas.drawRoundRect(35f, 115f, 560f, 210f, 12f, 12f, paint)
                paint.style = Paint.Style.FILL

                paint.color = Color.rgb(71, 85, 105)
                paint.textSize = 11f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText("Period Income (+):", 55f, 142f, paint)
                canvas.drawText("Period Expense (-):", 55f, 166f, paint)
                canvas.drawText("Net Profit / Balance:", 55f, 192f, paint)

                val netProfit = totalIn - totalOut
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.color = Color.rgb(4, 120, 87)
                canvas.drawText("+ Tk %,.0f".format(Locale.US, totalIn), 185f, 142f, paint)

                paint.color = Color.rgb(185, 28, 28)
                canvas.drawText("- Tk %,.0f".format(Locale.US, totalOut), 185f, 166f, paint)

                paint.color = if (netProfit >= 0) Color.rgb(4, 120, 87) else Color.rgb(185, 28, 28)
                paint.textSize = 13f
                canvas.drawText("Tk %,.0f".format(Locale.US, netProfit), 185f, 192f, paint)

                paint.color = Color.rgb(253, 230, 138)
                paint.strokeWidth = 1f
                canvas.drawLine(305f, 125f, 305f, 200f, paint)

                paint.color = Color.rgb(71, 85, 105)
                paint.textSize = 11f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText("Customer Due (Unpaid):", 322f, 142f, paint)
                canvas.drawText("Supplier Payable (Dena):", 322f, 166f, paint)
                canvas.drawText("Staff Total Advance:", 322f, 192f, paint)

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.color = Color.rgb(180, 83, 9)
                canvas.drawText("Tk %,.0f".format(Locale.US, unpaidDues), 472f, 142f, paint)

                paint.color = Color.rgb(185, 28, 28)
                canvas.drawText("Tk %,.0f".format(Locale.US, supplierPayable), 472f, 166f, paint)

                paint.color = Color.rgb(37, 99, 235)
                canvas.drawText("Tk %,.0f".format(Locale.US, staffAdvance), 472f, 192f, paint)

                tableTop = 232f
            } else {
                paint.color = Color.rgb(100, 116, 139)
                paint.textSize = 10f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("RH&R Statement ($periodLabel) - Page $pageNumber of ${chunks.size}", 35f, 28f, paint)
            }

            // Table Header
            paint.color = Color.rgb(30, 27, 14)
            canvas.drawRoundRect(35f, tableTop, 560f, tableTop + 26f, 6f, 6f, paint)

            paint.color = Color.rgb(254, 243, 199)
            paint.textSize = 10.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("#", 43f, tableTop + 17f, paint)
            canvas.drawText("Date/Time", 68f, tableTop + 17f, paint)
            canvas.drawText("Type", 150f, tableTop + 17f, paint)
            canvas.drawText("Category / Note", 205f, tableTop + 17f, paint)
            canvas.drawText("Method", 438f, tableTop + 17f, paint)
            canvas.drawText("Amount", 495f, tableTop + 17f, paint)

            var currentY = tableTop + 44f
            if (pageItems.isEmpty()) {
                paint.color = Color.rgb(100, 116, 139)
                paint.textSize = 11f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText("No transactions found in the selected date range.", 170f, currentY + 12f, paint)
            } else {
                pageItems.forEachIndexed { idx, tx ->
                    globalIndex++
                    if (idx % 2 == 0) {
                        paint.color = Color.rgb(248, 250, 252)
                        canvas.drawRect(35f, currentY - 13f, 560f, currentY + 6f, paint)
                    }
                    paint.color = Color.rgb(100, 116, 139)
                    paint.textSize = 9.5f
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    canvas.drawText("$globalIndex", 43f, currentY, paint)
                    canvas.drawText(FormatUtils.formatDayMonthTime(tx.timestamp), 68f, currentY, paint)

                    if (tx.type == "IN") {
                        paint.color = Color.rgb(4, 120, 87)
                        canvas.drawText("IN (+)", 150f, currentY, paint)
                    } else {
                        paint.color = Color.rgb(185, 28, 28)
                        canvas.drawText("OUT (-)", 150f, currentY, paint)
                    }

                    paint.color = Color.rgb(30, 41, 59)
                    val desc = if (tx.note.isNotBlank()) "${tx.category} (${tx.note})" else tx.category
                    val truncatedDesc = if (desc.length > 34) desc.take(32) + ".." else desc
                    canvas.drawText(truncatedDesc, 205f, currentY, paint)

                    paint.color = Color.rgb(100, 116, 139)
                    canvas.drawText(tx.paymentMethod, 438f, currentY, paint)

                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    paint.color = if (tx.type == "IN") Color.rgb(4, 120, 87) else Color.rgb(185, 28, 28)
                    val sign = if (tx.type == "IN") "+" else "-"
                    canvas.drawText("$sign ৳ %,.0f".format(Locale.US, tx.amount), 495f, currentY, paint)

                    currentY += 20f
                }
            }

            paint.color = Color.rgb(148, 163, 184)
            paint.textSize = 9f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("RH&R Hotel Cash Manager  •  Custom Period Statement  •  Page $pageNumber/${chunks.size}", 115f, 818f, paint)

            document.finishPage(page)
        }

        return try {
            val fileName = if (startDate == endDate) {
                "RHR_Report_${startDate.replace("-", "")}.pdf"
            } else {
                "RHR_Report_${startDate.replace("-", "")}_to_${endDate.replace("-", "")}.pdf"
            }
            val file = File(context.cacheDir, fileName)
            FileOutputStream(file).use { outputStream ->
                document.writeTo(outputStream)
            }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            document.close()
            null
        }
    }

    fun sharePdfFile(context: Context, file: File, subject: String): Boolean {
        return try {
            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "PDF রিপোর্ট ওপেন বা প্রিন্ট করুন"))
            true
        } catch (_: Exception) {
            false
        }
    }
}
