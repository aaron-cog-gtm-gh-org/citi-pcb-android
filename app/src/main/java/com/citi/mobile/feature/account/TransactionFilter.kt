package com.citi.mobile.feature.account

import com.citi.mobile.data.Account
import com.citi.mobile.data.Transaction
import com.citi.mobile.data.TransactionKind
import com.citi.mobile.data.money

enum class TransactionFilter(val label: String, val kind: TransactionKind?) {
    ALL("All", null),
    DEPOSITS("Deposits", TransactionKind.DEPOSIT),
    WITHDRAWALS("Withdrawals", TransactionKind.WITHDRAWAL),
    CHECKS("Checks", TransactionKind.CHECK),
}

data class TransactionGroup(val dayLabel: String, val rows: List<Transaction>)

/** Applies the chip filter and a case-insensitive search over merchant and meta. */
fun filterTransactions(
    transactions: List<Transaction>,
    filter: TransactionFilter,
    query: String,
): List<Transaction> {
    val q = query.trim()
    return transactions.filter { t ->
        (filter.kind == null || t.kind == filter.kind) &&
            (q.isEmpty() || t.merchant.contains(q, ignoreCase = true) || t.meta.contains(q, ignoreCase = true))
    }
}

/** Groups consecutive transactions by day label, preserving source order. */
fun groupByDay(transactions: List<Transaction>): List<TransactionGroup> =
    transactions.groupBy { it.dayLabel }.map { (day, rows) -> TransactionGroup(day, rows) }

/**
 * "$" for deposits (payroll, mobile deposit); the other account's initial for internal transfers
 * ("From Savings" -> "S"); otherwise the merchant's first letter.
 */
fun transactionInitial(t: Transaction): String {
    if (t.kind == TransactionKind.DEPOSIT && t.meta.contains("deposit", ignoreCase = true)) return "$"
    val name = t.merchant.removePrefix("From ").removePrefix("To ")
    return name.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "•"
}

/** "•••••• 4821" when masked; the full demo account number when revealed. */
fun accountNumberDisplay(last4: String, revealed: Boolean): String =
    (if (revealed) DEMO_ACCOUNT_PREFIX else "•".repeat(DEMO_ACCOUNT_PREFIX.length)) + " " + last4

private const val DEMO_ACCOUNT_PREFIX = "401762"

/** "Current balance $6,412.03 · 1 pending", falling back to the APY when nothing is pending. */
fun balanceSubtitle(account: Account): String {
    val extra = when {
        account.pendingCount > 0 -> "${account.pendingCount} pending"
        account.apy != null -> account.apy
        else -> null
    }
    return listOfNotNull("Current balance ${money(account.currentBalance)}", extra).joinToString(" · ")
}
