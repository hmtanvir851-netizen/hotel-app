package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.local.entity.TransactionEntity
import java.io.File
import java.io.FileOutputStream

object CsvExportHelper {

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    fun buildCsvContent(
        startDate: String,
        endDate: String,
        totalIn: Double,
        totalOut: Double,
        unpaidDues: Double,
        supplierPayable: Double,
        staffAdvance: Double,
        transactions: List<TransactionEntity>
    ): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel renders Bengali characters cleanly
        sb.append('\uFEFF')

        sb.appendLine("রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R) - হিসাব রিপোর্ট")
        sb.appendLine("সময়কাল,${escapeCsv("$startDate থেকে $endDate")}")
        sb.appendLine()
        sb.appendLine("তারিখ,সময়,ধরন,খাত,মাধ্যম,বিবরণ,পরিমাণ (টাকা)")

        for (tx in transactions) {
            val typeLabel = if (tx.type == "IN") "বিক্রি / আয় (+)" else "খরচ (-)"
            val methodLabel = when (tx.paymentMethod) {
                "BKASH" -> "বিকাশ"
                "NAGAD" -> "নগদ"
                "CARD" -> "কার্ড"
                else -> "ক্যাশ"
            }
            val timeStr = FormatUtils.formatTime(tx.timestamp)
            val signedAmount = if (tx.type == "IN") tx.amount.toLong() else -tx.amount.toLong()

            sb.append(escapeCsv(tx.dateString)).append(',')
            sb.append(escapeCsv(timeStr)).append(',')
            sb.append(escapeCsv(typeLabel)).append(',')
            sb.append(escapeCsv(tx.category)).append(',')
            sb.append(escapeCsv(methodLabel)).append(',')
            sb.append(escapeCsv(tx.note)).append(',')
            sb.appendLine(signedAmount.toString())
        }

        sb.appendLine()
        sb.appendLine("সারসংক্ষেপ (Summary),পরিমাণ (টাকা)")
        sb.appendLine("মোট বিক্রি / আয়,${totalIn.toLong()}")
        sb.appendLine("মোট খরচ,${totalOut.toLong()}")
        sb.appendLine("নিট লাভ / স্থিতি,${(totalIn - totalOut).toLong()}")
        sb.appendLine("মোট কাস্টমার বকেয়া পাওনা,${unpaidDues.toLong()}")
        sb.appendLine("মোট মহাজন দেনা,${supplierPayable.toLong()}")
        sb.appendLine("মোট স্টাফ অগ্রিম,${staffAdvance.toLong()}")

        return sb.toString()
    }

    fun createCsvReportFile(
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
        return try {
            val csvContent = buildCsvContent(
                startDate = startDate,
                endDate = endDate,
                totalIn = totalIn,
                totalOut = totalOut,
                unpaidDues = unpaidDues,
                supplierPayable = supplierPayable,
                staffAdvance = staffAdvance,
                transactions = transactions
            )

            val fileName = if (startDate == endDate) {
                "RHR_Excel_${startDate.replace("-", "")}.csv"
            } else {
                "RHR_Excel_${startDate.replace("-", "")}_to_${endDate.replace("-", "")}.csv"
            }
            val file = File(context.cacheDir, fileName)
            FileOutputStream(file).use { out ->
                out.write(csvContent.toByteArray(Charsets.UTF_8))
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareCsvFile(context: Context, file: File, startDate: String, endDate: String): Boolean {
        return try {
            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "রুচিবিলাস হোটেল (RH&R) Excel/CSV রিপোর্ট ($startDate - $endDate)"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Excel / CSV রিপোর্ট শেয়ার বা সেভ করুন"))
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
