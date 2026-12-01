package com.citi.mobile.data

import androidx.compose.ui.graphics.Color

enum class AccountType { CHECKING, SAVINGS, CREDIT_CARD }

data class Account(
    val id: String,
    val type: AccountType,
    val name: String,
    val shortName: String,
    val last4: String,
    /** Available balance for deposit accounts; outstanding balance (positive) for cards. */
    val balance: Double,
    val currentBalance: Double = balance,
    val pendingCount: Int = 0,
    val apy: String? = null,
    val creditLimit: Double? = null,
)

enum class TransactionKind { DEPOSIT, WITHDRAWAL, CHECK }

data class Transaction(
    val id: String,
    val accountId: String,
    val dayLabel: String,
    val merchant: String,
    val meta: String,
    /** Signed amount: positive = money in, negative = money out. */
    val amount: Double,
    val kind: TransactionKind,
    val pending: Boolean = false,
)

data class SpendingCategory(
    val name: String,
    val amount: Double,
    val lastMonth: Double,
    val color: Color,
)

data class TransferPayee(
    val id: String,
    val name: String,
    val meta: String,
    val initial: String,
    val arrives: String,
)

data class BillReminder(
    val accountId: String,
    val message: String,
    val amount: Double,
)

data class CardSetting(
    val id: String,
    val label: String,
    val hint: String,
    val enabled: Boolean,
)

data class Customer(
    val firstName: String,
    val lastName: String,
    val userId: String,
    val phoneLast4: String,
) {
    val fullName get() = "$firstName $lastName"
}
