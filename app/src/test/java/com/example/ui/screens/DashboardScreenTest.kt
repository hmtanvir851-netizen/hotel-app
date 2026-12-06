package com.example.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.local.entity.TransactionEntity
import com.example.ui.theme.HotelCashTheme
import com.example.util.FormatUtils
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class DashboardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun displaysTodaysIncomeExpenseSummaryAndRecentTransactions() {
        val today = FormatUtils.formatDate(System.currentTimeMillis())
        val todayTransactions = listOf(
            TransactionEntity(
                id = 1L,
                type = "IN",
                amount = 8500.0,
                category = "দুপুরের খাবার বিক্রি",
                note = "টেবিল ৫ ক্যাশ",
                paymentMethod = "CASH",
                dateString = today,
                timestamp = System.currentTimeMillis()
            ),
            TransactionEntity(
                id = 2L,
                type = "OUT",
                amount = 3200.0,
                category = "কাঁচাবাজার ও সবজি",
                note = "সকালের বাজার",
                paymentMethod = "CASH",
                dateString = today,
                timestamp = System.currentTimeMillis() - 60_000L
            )
        )

        composeTestRule.setContent {
            HotelCashTheme {
                DashboardContent(
                    selectedDate = today,
                    openingCash = 2000.0,
                    totalIn = 12500.0,
                    totalOut = 3200.0,
                    todayTransactions = todayTransactions,
                    recentFallbackTransactions = emptyList(),
                    totalUnpaidDues = 1500.0,
                    onSelectToday = {},
                    onSelectYesterday = {},
                    onSelectDate = {},
                    onEditOpeningCash = {},
                    onShareReport = {},
                    onAddCashIn = {},
                    onAddCashOut = {},
                    onAddQuickOrder = { _, _ -> },
                    onOpenCashCounter = {},
                    onOpenDayClosure = {},
                    onOpenBackupRestore = {},
                    onOpenStaffKhata = {},
                    onOpenSupplierKhata = {},
                    onOpenPdfReport = {},
                    onOpenDueLedger = {},
                    onOpenAllTransactions = {},
                    onDeleteTransaction = {},
                    onEditTransaction = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify Income and Expense summary cards
        composeTestRule.onNodeWithTag("stat_total_in_card").assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("stat_total_in_card") and hasAnyDescendant(hasText("আজকের আয় / বিক্রি")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("stat_total_in_card") and hasAnyDescendant(hasText("+ ৳ 12,500")),
            useUnmergedTree = true
        ).assertIsDisplayed()

        composeTestRule.onNodeWithTag("stat_total_out_card").assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("stat_total_out_card") and hasAnyDescendant(hasText("আজকের মোট খরচ")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("stat_total_out_card") and hasAnyDescendant(hasText("- ৳ 3,200")),
            useUnmergedTree = true
        ).assertIsDisplayed()

        // Verify Daily Net Summary strip
        composeTestRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasTestTag("stat_daily_net_summary"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("stat_daily_net_summary").assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("stat_daily_net_summary") and hasAnyDescendant(hasText("+ ৳ 9,300")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("stat_daily_net_summary") and hasAnyDescendant(hasText("মোট 2 টি লেনদেনের সারসংক্ষেপ")),
            useUnmergedTree = true
        ).assertIsDisplayed()

        // Scroll to recent transactions list and verify header + items
        composeTestRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText("আজকের সাম্প্রতিক লেনদেন (2)"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("আজকের সাম্প্রতিক লেনদেন (2)").assertIsDisplayed()

        composeTestRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasTestTag("transaction_item_1"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("transaction_item_1").assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("transaction_item_1") and hasAnyDescendant(hasText("দুপুরের খাবার বিক্রি")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("transaction_item_1") and hasAnyDescendant(hasText("+ ৳ 8,500")),
            useUnmergedTree = true
        ).assertIsDisplayed()

        composeTestRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasTestTag("transaction_item_2"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("transaction_item_2").assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("transaction_item_2") and hasAnyDescendant(hasText("কাঁচাবাজার ও সবজি")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeTestRule.onNode(
            hasTestTag("transaction_item_2") and hasAnyDescendant(hasText("- ৳ 3,200")),
            useUnmergedTree = true
        ).assertIsDisplayed()
    }

    @Test
    fun displaysRecentFallbackTransactionsWhenTodayIsEmpty() {
        val today = FormatUtils.formatDate(System.currentTimeMillis())
        val fallbackList = listOf(
            TransactionEntity(
                id = 99L,
                type = "IN",
                amount = 4500.0,
                category = "ডিনার বিক্রি",
                note = "গতকালের অর্ডার",
                paymentMethod = "BKASH",
                dateString = "2026-10-20",
                timestamp = System.currentTimeMillis() - 86_400_000L
            )
        )

        composeTestRule.setContent {
            HotelCashTheme {
                DashboardContent(
                    selectedDate = today,
                    openingCash = 1000.0,
                    totalIn = 0.0,
                    totalOut = 0.0,
                    todayTransactions = emptyList(),
                    recentFallbackTransactions = fallbackList,
                    totalUnpaidDues = 0.0,
                    onSelectToday = {},
                    onSelectYesterday = {},
                    onSelectDate = {},
                    onEditOpeningCash = {},
                    onShareReport = {},
                    onAddCashIn = {},
                    onAddCashOut = {},
                    onAddQuickOrder = { _, _ -> },
                    onOpenCashCounter = {},
                    onOpenDayClosure = {},
                    onOpenBackupRestore = {},
                    onOpenStaffKhata = {},
                    onOpenSupplierKhata = {},
                    onOpenPdfReport = {},
                    onOpenDueLedger = {},
                    onOpenAllTransactions = {},
                    onDeleteTransaction = {},
                    onEditTransaction = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasTestTag("recent_transactions_fallback_banner"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("recent_transactions_fallback_banner").assertIsDisplayed()

        composeTestRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasTestTag("transaction_item_99"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("transaction_item_99").assertIsDisplayed()
        composeTestRule.onNodeWithText("ডিনার বিক্রি").assertIsDisplayed()
        composeTestRule.onNodeWithText("+ ৳ 4,500").assertIsDisplayed()
    }

    @Test
    fun displaysEmptyStateAndInvokesAddActionWhenNoTransactionsExist() {
        val today = FormatUtils.formatDate(System.currentTimeMillis())
        var addCashInClicked = false

        composeTestRule.setContent {
            HotelCashTheme {
                DashboardContent(
                    selectedDate = today,
                    openingCash = 0.0,
                    totalIn = 0.0,
                    totalOut = 0.0,
                    todayTransactions = emptyList(),
                    recentFallbackTransactions = emptyList(),
                    totalUnpaidDues = 0.0,
                    onSelectToday = {},
                    onSelectYesterday = {},
                    onSelectDate = {},
                    onEditOpeningCash = {},
                    onShareReport = {},
                    onAddCashIn = { addCashInClicked = true },
                    onAddCashOut = {},
                    onAddQuickOrder = { _, _ -> },
                    onOpenCashCounter = {},
                    onOpenDayClosure = {},
                    onOpenBackupRestore = {},
                    onOpenStaffKhata = {},
                    onOpenSupplierKhata = {},
                    onOpenPdfReport = {},
                    onOpenDueLedger = {},
                    onOpenAllTransactions = {},
                    onDeleteTransaction = {},
                    onEditTransaction = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasTestTag("empty_state_add_tx_button"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dashboard_empty_transactions_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("empty_state_add_tx_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertTrue(addCashInClicked)
    }
}
