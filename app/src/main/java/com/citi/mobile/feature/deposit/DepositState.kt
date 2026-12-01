package com.citi.mobile.feature.deposit

import com.citi.mobile.data.Account
import com.citi.mobile.data.MockBank
import com.citi.mobile.data.money

enum class DepositPhase { FORM, PROCESSING, DONE }

/** Screen-local state for mobile check deposit. Pure so it can be unit tested. */
data class DepositState(
    val front: Boolean = false,
    val back: Boolean = false,
    val amountText: String = "",
    val accountId: String = MockBank.CHECKING_ID,
    val phase: DepositPhase = DepositPhase.FORM,
) {
    val photoCount: Int get() = (if (front) 1 else 0) + (if (back) 1 else 0)
    val amount: Double get() = amountText.toDoubleOrNull() ?: 0.0
    val overLimit: Boolean get() = amount > MockBank.DAILY_DEPOSIT_LIMIT
    val canSubmit: Boolean get() = photoCount == 2 && amount > 0 && !overLimit
    val account: Account get() = MockBank.account(accountId)
    val hasDraft: Boolean get() = phase == DepositPhase.FORM && (photoCount > 0 || amountText.isNotEmpty())

    val ctaLabel: String
        get() = when {
            photoCount < 2 -> "Add both photos to continue"
            amount <= 0 -> "Enter an amount"
            overLimit -> "Over daily limit"
            else -> "Deposit ${money(amount)}"
        }

    /** Funds availability: the first $225 is available today, the rest next business day. */
    val availability: String
        get() = if (amount <= FIRST_AVAILABLE) "${money(amount)} today"
        else "${money(FIRST_AVAILABLE)} today, rest $NEXT_BUSINESS_DAY"

    fun toggleFront(): DepositState = copy(front = !front)
    fun toggleBack(): DepositState = copy(back = !back)
    fun withAmount(input: String): DepositState = copy(amountText = sanitizeAmount(input))
    fun selectAccount(id: String): DepositState = copy(accountId = id)
    fun submit(): DepositState = if (canSubmit) copy(phase = DepositPhase.PROCESSING) else this
    fun complete(): DepositState = if (phase == DepositPhase.PROCESSING) copy(phase = DepositPhase.DONE) else this

    companion object {
        const val FIRST_AVAILABLE = 225.0
        const val NEXT_BUSINESS_DAY = "Dec 2"
        const val REFERENCE = "MD-55120874"
        private const val MAX_WHOLE_DIGITS = 7

        /** Keeps digits and a single decimal point, at most two decimals. */
        fun sanitizeAmount(input: String): String {
            val sb = StringBuilder()
            var seenDot = false
            var decimals = 0
            var whole = 0
            for (c in input) {
                when {
                    c == '.' && !seenDot -> { seenDot = true; sb.append(c) }
                    c.isDigit() && seenDot && decimals < 2 -> { decimals++; sb.append(c) }
                    c.isDigit() && !seenDot && whole < MAX_WHOLE_DIGITS -> { whole++; sb.append(c) }
                }
            }
            return sb.toString()
        }
    }
}
