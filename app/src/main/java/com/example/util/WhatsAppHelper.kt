package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.local.entity.TransactionEntity

object WhatsAppHelper {

    /**
     * Normalizes a Bangladeshi phone number into international digits without '+'
     * for WhatsApp `wa.me/<number>` deep links.
     * Examples:
     * - "01712-345678" -> "8801712345678"
     * - "+8801712345678" -> "8801712345678"
     * - "8801712345678" -> "8801712345678"
     * - "1712345678" -> "8801712345678"
     */
    fun normalizeBdPhone(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.isEmpty() -> ""
            digits.startsWith("880") && digits.length >= 13 -> digits
            digits.startsWith("01") && digits.length == 11 -> "88$digits"
            digits.startsWith("1") && digits.length == 10 -> "880$digits"
            else -> digits
        }
    }

    fun buildTransactionMemoText(transaction: TransactionEntity): String {
        val isIncome = transaction.type == "IN"
        val timeString = FormatUtils.formatTime(transaction.timestamp)
        val typeLabel = if (isIncome) "বিক্রি/আদায়" else "খরচ/পরিশোধ"
        val payMethodLabel = when (transaction.paymentMethod) {
            "BKASH" -> "বিকাশ"
            "NAGAD" -> "নগদ"
            "CARD" -> "কার্ড"
            else -> "ক্যাশ"
        }
        return buildString {
            appendLine("🏨 *রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R)*")
            appendLine("🧾 ডিজিটাল ক্যাশ মেমো #${transaction.id}")
            appendLine("--------------------------------")
            appendLine("📅 তারিখ: ${transaction.dateString} ($timeString)")
            appendLine("🏷️ ধরন: $typeLabel")
            appendLine("🍲 খাত: ${transaction.category}")
            appendLine("💳 মাধ্যম: $payMethodLabel")
            if (transaction.note.isNotBlank()) {
                appendLine("📝 বিবরণ: ${transaction.note}")
            }
            appendLine("--------------------------------")
            appendLine("💰 মোট পরিমাণ: *${FormatUtils.formatTaka(transaction.amount)}*")
            appendLine("--------------------------------")
            appendLine("আমাদের সাথে থাকার জন্য ধন্যবাদ! আবার আসবেন।")
        }
    }

    fun buildCustomerDueReminderText(customerName: String, totalDue: Double): String {
        val formattedDue = FormatUtils.formatTaka(totalDue)
        val dateStr = FormatUtils.formatDisplayDate(System.currentTimeMillis())
        return buildString {
            appendLine("🏨 *রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R)*")
            appendLine("🔔 বকেয়া হিসাবের রিমাইন্ডার")
            appendLine("--------------------------------")
            appendLine("শ্রদ্ধেয় *$customerName*,")
            appendLine("তারিখ: $dateStr অনুযায়ী আমাদের হোটেলে আপনার বর্তমান বকেয়া হিসাব *$formattedDue*।")
            appendLine("সুবিধাজনক সময়ে বকেয়া পরিশোধ করার জন্য বিনীত অনুরোধ রইল।")
            appendLine("--------------------------------")
            appendLine("ধন্যবাদান্তে,")
            appendLine("রুচিবিলাস হোটেল & রেস্টুরেন্ট")
        }
    }

    fun sendDueReminderViaWhatsApp(
        context: Context,
        customerName: String,
        phone: String,
        totalDue: Double
    ) {
        val message = buildCustomerDueReminderText(customerName, totalDue)
        openWhatsAppChatWithMessage(context, phone, message)
    }

    fun sendTransactionReceiptViaWhatsApp(
        context: Context,
        transaction: TransactionEntity,
        phone: String? = null
    ) {
        val memo = buildTransactionMemoText(transaction)
        openWhatsAppChatWithMessage(context, phone, memo)
    }

    fun openWhatsAppChatWithMessage(
        context: Context,
        phone: String?,
        message: String
    ) {
        val normalizedPhone = phone?.let { normalizeBdPhone(it) }.orEmpty()

        if (normalizedPhone.length >= 10) {
            val waUrl = "https://wa.me/$normalizedPhone?text=${Uri.encode(message)}"
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
            try {
                context.startActivity(waIntent)
                return
            } catch (_: ActivityNotFoundException) {
                // Fallback below
            } catch (_: Exception) {
                // Fallback below
            }
        }

        // Try direct WhatsApp or WhatsApp Business package share intent
        val packagesToTry = listOf("com.whatsapp", "com.whatsapp.w4b")
        for (pkg in packagesToTry) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                setPackage(pkg)
            }
            try {
                context.startActivity(intent)
                return
            } catch (_: ActivityNotFoundException) {
                // Try next package
            } catch (_: Exception) {
                // Try next package
            }
        }

        // Universal fallback chooser so the user can still send via WhatsApp/SMS/other apps
        val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        try {
            context.startActivity(Intent.createChooser(fallbackIntent, "হোয়াটসঅ্যাপে পাঠান"))
        } catch (_: ActivityNotFoundException) {
            // No share targets installed
        } catch (_: Exception) {
            // Ignore unexpected activity start failure
        }
    }
}
