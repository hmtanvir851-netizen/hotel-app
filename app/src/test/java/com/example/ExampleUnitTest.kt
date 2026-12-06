package com.example

import com.example.data.local.entity.TransactionEntity
import com.example.util.CsvExportHelper
import com.example.util.FormatUtils
import com.example.util.WhatsAppHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun normalizeBdPhone_handlesCommonFormats() {
    assertEquals("8801712345678", WhatsAppHelper.normalizeBdPhone("01712-345678"))
    assertEquals("8801712345678", WhatsAppHelper.normalizeBdPhone("+8801712345678"))
    assertEquals("8801712345678", WhatsAppHelper.normalizeBdPhone("8801712345678"))
    assertEquals("8801712345678", WhatsAppHelper.normalizeBdPhone("1712345678"))
    assertEquals("", WhatsAppHelper.normalizeBdPhone("   "))
  }

  @Test
  fun buildCustomerDueReminderText_containsCustomerNameAndBranding() {
    val msg = WhatsAppHelper.buildCustomerDueReminderText("রহিম মিয়া", 1250.0)
    assertTrue(msg.contains("রুচিবিলাস হোটেল & রেস্টুরেন্ট (RH&R)"))
    assertTrue(msg.contains("রহিম মিয়া"))
    assertTrue(msg.contains("1,250"))
  }

  @Test
  fun buildTransactionMemoText_containsMemoDetails() {
    val tx = TransactionEntity(
      id = 42L,
      type = "IN",
      category = "দুপুরের খাবার",
      amount = 550.0,
      paymentMethod = "BKASH",
      note = "টেবিল ৩, বিরিয়ানি",
      dateString = "2026-11-14",
      timestamp = 1763100000000L
    )
    val memo = WhatsAppHelper.buildTransactionMemoText(tx)
    assertTrue(memo.contains("#42"))
    assertTrue(memo.contains("দুপুরের খাবার"))
    assertTrue(memo.contains("বিকাশ"))
    assertTrue(memo.contains("টেবিল ৩, বিরিয়ানি"))
    assertTrue(memo.contains("550"))
  }

  @Test
  fun buildCsvContent_includesUtf8BomEscapingAndTotals() {
    val txs = listOf(
      TransactionEntity(
        id = 1L,
        type = "IN",
        category = "সকালের নাস্তা",
        amount = 1500.0,
        paymentMethod = "CASH",
        note = "পরোটা, ডাল ও চা",
        dateString = "2026-11-14",
        timestamp = 1763100000000L
      ),
      TransactionEntity(
        id = 2L,
        type = "OUT",
        category = "কাঁচাবাজার",
        amount = 600.0,
        paymentMethod = "NAGAD",
        note = "সবজি \"ফ্রেশ\"",
        dateString = "2026-11-14",
        timestamp = 1763103600000L
      )
    )

    val csv = CsvExportHelper.buildCsvContent(
      startDate = "2026-11-14",
      endDate = "2026-11-14",
      totalIn = 1500.0,
      totalOut = 600.0,
      unpaidDues = 300.0,
      supplierPayable = 200.0,
      staffAdvance = 100.0,
      transactions = txs
    )

    assertTrue("CSV must start with UTF-8 BOM", csv.startsWith("\uFEFF"))
    assertTrue(csv.contains("\"পরোটা, ডাল ও চা\""))
    assertTrue(csv.contains("\"সবজি \"\"ফ্রেশ\"\"\""))
    assertTrue(csv.contains("মোট বিক্রি / আয়,1500"))
    assertTrue(csv.contains("মোট খরচ,600"))
    assertTrue(csv.contains("নিট লাভ / স্থিতি,900"))
  }

  @Test
  fun formatUtils_validatesSingleDecimalAndParsesDates() {
    assertTrue(FormatUtils.isValidDecimalInput(""))
    assertTrue(FormatUtils.isValidDecimalInput("1250"))
    assertTrue(FormatUtils.isValidDecimalInput("125.50"))
    assertTrue(FormatUtils.isValidDecimalInput(".5"))
    assertFalse(FormatUtils.isValidDecimalInput("12.3.4"))
    assertFalse(FormatUtils.isValidDecimalInput("12a"))

    val parsed = FormatUtils.parseDate("2026-11-17")
    assertNotNull(parsed)
    assertEquals("2026-11-17", FormatUtils.formatDate(parsed!!.time))
  }

  @Test
  fun formatUtils_formatsEditableAmountAndBanglaMonthYear() {
    assertEquals("1500", FormatUtils.formatEditableAmount(1500.0))
    assertEquals("125.5", FormatUtils.formatEditableAmount(125.50))
    assertEquals("0", FormatUtils.formatEditableAmount(0.0))
    val monthYear = FormatUtils.formatBanglaMonthYear("2026-11-17")
    assertTrue(monthYear.contains("2026") || monthYear.contains("২০২৬"))
  }
}

