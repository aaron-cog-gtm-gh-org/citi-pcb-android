package com.citi.mobile.data

import com.citi.mobile.ui.theme.CategoryGroceries
import com.citi.mobile.ui.theme.CategoryHealth
import com.citi.mobile.ui.theme.CategoryHousing
import com.citi.mobile.ui.theme.CategoryRestaurants
import com.citi.mobile.ui.theme.CategoryShopping
import com.citi.mobile.ui.theme.CategoryTransport

/** Static demo data. There is no backend; every screen reads from here. */
object MockBank {
    const val CHECKING_ID = "checking"
    const val SAVINGS_ID = "savings"
    const val CARD_ID = "card"

    val customer = Customer(
        firstName = "Jordan",
        lastName = "Alvarez",
        userId = "jordan.alvarez",
        phoneLast4 = "0142",
    )

    /** Any 6-digit code is accepted in the demo; this one is pre-filled hints/tests can use. */
    const val DEMO_OTP = "428193"

    const val ROUTING_NUMBER = "021000089"
    const val LAST_UPDATED = "8:42 AM"
    const val SPENDING_MONTH = "November"
    const val PREVIOUS_MONTH = "October"
    const val DAILY_DEPOSIT_LIMIT = 5000.00

    val checking = Account(
        id = CHECKING_ID,
        type = AccountType.CHECKING,
        name = "Citi Priority Checking",
        shortName = "Checking",
        last4 = "4821",
        balance = 6284.53,
        currentBalance = 6412.03,
        pendingCount = 1,
    )

    val savings = Account(
        id = SAVINGS_ID,
        type = AccountType.SAVINGS,
        name = "Citi Accelerate Savings",
        shortName = "Savings",
        last4 = "9037",
        balance = 12121.68,
        apy = "4.10% APY",
    )

    val card = Account(
        id = CARD_ID,
        type = AccountType.CREDIT_CARD,
        name = "Citi Double Cash® Card",
        shortName = "Double Cash",
        last4 = "7752",
        balance = 1152.40,
        creditLimit = 5000.00,
    )

    val accounts = listOf(checking, savings, card)

    fun account(id: String): Account = accounts.first { it.id == id }

    /** Checking + savings available. */
    val totalAvailable: Double get() = checking.balance + savings.balance

    val billReminder = BillReminder(
        accountId = CARD_ID,
        message = "Double Cash payment of \$85.00 due Dec 14",
        amount = 85.00,
    )

    val transactions = listOf(
        Transaction("t1", CHECKING_ID, "Today", "Greenline Grocers", "Pending · Debit card", -127.50, TransactionKind.WITHDRAWAL, pending = true),
        Transaction("t2", CHECKING_ID, "Today", "Corner Coffee Co.", "Debit card", -6.75, TransactionKind.WITHDRAWAL),
        Transaction("t3", CHECKING_ID, "Nov 30", "Payroll deposit", "Direct deposit", 2840.00, TransactionKind.DEPOSIT),
        Transaction("t4", CHECKING_ID, "Nov 30", "Rent · Oakview Apts", "Online transfer", -1650.00, TransactionKind.WITHDRAWAL),
        Transaction("t5", CHECKING_ID, "Nov 30", "Metro Transit", "Debit card", -32.00, TransactionKind.WITHDRAWAL),
        Transaction("t6", CHECKING_ID, "Nov 29", "From Savings •••• 9037", "Internal transfer", 300.00, TransactionKind.DEPOSIT),
        Transaction("t7", CHECKING_ID, "Nov 28", "Check #1042", "Check paid", -240.00, TransactionKind.CHECK),
        Transaction("t8", CHECKING_ID, "Nov 27", "Mobile deposit", "Check deposit", 450.00, TransactionKind.DEPOSIT),
        Transaction("t9", CHECKING_ID, "Nov 26", "Streamline Utilities", "Bill pay", -118.32, TransactionKind.WITHDRAWAL),
        Transaction("t10", SAVINGS_ID, "Nov 30", "Interest payment", "Monthly interest", 41.07, TransactionKind.DEPOSIT),
        Transaction("t11", SAVINGS_ID, "Nov 29", "To Checking •••• 4821", "Internal transfer", -300.00, TransactionKind.WITHDRAWAL),
        Transaction("t12", SAVINGS_ID, "Nov 15", "From Checking •••• 4821", "Internal transfer", 500.00, TransactionKind.DEPOSIT),
        Transaction("t13", CARD_ID, "Nov 29", "Bayside Bistro", "Restaurants", -68.20, TransactionKind.WITHDRAWAL),
        Transaction("t14", CARD_ID, "Nov 27", "Northwind Outfitters", "Shopping", -98.40, TransactionKind.WITHDRAWAL),
        Transaction("t15", CARD_ID, "Nov 24", "Payment — thank you", "Autopay", 250.00, TransactionKind.DEPOSIT),
    )

    fun transactionsFor(accountId: String) = transactions.filter { it.accountId == accountId }

    val spendingCategories = listOf(
        SpendingCategory("Housing", 650.00, 650.00, CategoryHousing),
        SpendingCategory("Groceries", 284.10, 312.44, CategoryGroceries),
        SpendingCategory("Restaurants", 156.30, 241.90, CategoryRestaurants),
        SpendingCategory("Shopping", 98.40, 187.15, CategoryShopping),
        SpendingCategory("Transport", 62.00, 58.00, CategoryTransport),
        SpendingCategory("Health & pharmacy", 33.80, 47.46, CategoryHealth),
    )

    val totalSpending: Double get() = spendingCategories.sumOf { it.amount }
    const val PREVIOUS_MONTH_SPENDING = 1496.95

    val transferPayees = listOf(
        TransferPayee(SAVINGS_ID, "Citi Accelerate Savings •••• 9037", "Arrives instantly", "S", "Today, instantly"),
        TransferPayee(CARD_ID, "Citi Double Cash® •••• 7752", "Card payment · balance \$1,152.40", "C", "Today"),
        TransferPayee("external", "External · Shore Credit Union", "•••• 3310 · 1–3 business days", "E", "Dec 4"),
    )

    val transferPresets = listOf(100.0, 500.0, 1000.0)

    val cardSettings = listOf(
        CardSetting("online", "Online purchases", "Shopping on websites and in apps", true),
        CardSetting("international", "International use", "Purchases and ATMs outside the US", false),
        CardSetting("contactless", "Tap to pay", "Contactless payments in stores", true),
    )
    const val CARD_FULL_NUMBER = "5424 1833 0946 7752"
    const val CARD_EXPIRY = "08/29"
    const val CARD_CVV = "318"
    const val CARD_MONTH_SPENT = 1152.0
    const val CARD_LIMIT_MIN = 500.0
    const val CARD_LIMIT_MAX = 5000.0
    const val CARD_LIMIT_DEFAULT = 2500.0
}
