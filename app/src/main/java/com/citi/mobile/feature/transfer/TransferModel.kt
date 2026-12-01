package com.citi.mobile.feature.transfer

import com.citi.mobile.data.MockBank
import com.citi.mobile.data.TransferPayee

enum class TransferStep { SELECT, REVIEW, DONE }

enum class TransferFrequency(val label: String) {
    ONE_TIME("One time"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
}

enum class AmountError { ZERO, OVER_BALANCE }

const val DEFAULT_AMOUNT_TEXT = "500.00"
private const val MAX_WHOLE_DIGITS = 7
private const val CONFIRMATION_BASE = 28410937L

/** Keeps digits and a single decimal point, at most 2 decimal places and 7 whole digits. */
fun sanitizeAmountInput(raw: String): String {
    val sb = StringBuilder()
    var seenDot = false
    var decimals = 0
    var whole = 0
    for (ch in raw) {
        when {
            ch == '.' && !seenDot -> {
                seenDot = true
                if (sb.isEmpty()) sb.append('0')
                sb.append('.')
            }
            ch.isDigit() && seenDot -> if (decimals < 2) { sb.append(ch); decimals++ }
            ch.isDigit() -> {
                if (whole == 1 && sb[0] == '0') { sb.setLength(0); whole = 0 }
                if (whole < MAX_WHOLE_DIGITS) { sb.append(ch); whole++ }
            }
        }
    }
    return sb.toString()
}

fun parseAmount(text: String): Double = text.toDoubleOrNull() ?: 0.0

fun presetText(value: Double): String = "%.2f".format(java.util.Locale.US, value)

fun validateAmount(amount: Double, available: Double): AmountError? = when {
    amount <= 0.0 -> AmountError.ZERO
    amount > available + 1e-9 -> AmountError.OVER_BALANCE
    else -> null
}

fun confirmationNumber(sequence: Int): String = "CT-" + (CONFIRMATION_BASE + sequence)

data class TransferState(
    val step: TransferStep = TransferStep.SELECT,
    val payeeId: String = MockBank.SAVINGS_ID,
    val amountText: String = DEFAULT_AMOUNT_TEXT,
    val frequency: TransferFrequency = TransferFrequency.ONE_TIME,
    val submitting: Boolean = false,
    val completedCount: Int = 0,
    val available: Double = MockBank.checking.balance,
) {
    val amount: Double get() = parseAmount(amountText)
    val error: AmountError? get() = validateAmount(amount, available)
    val canReview: Boolean get() = error == null
    val stepLabel: String get() = if (step == TransferStep.REVIEW) "Step 2 of 2" else "Step 1 of 2"
    val confirmation: String get() = confirmationNumber(completedCount - 1)

    fun payee(payees: List<TransferPayee> = MockBank.transferPayees): TransferPayee =
        payees.firstOrNull { it.id == payeeId } ?: payees.first()

    fun selectPayee(id: String) = copy(payeeId = id)
    fun enterAmount(raw: String) = copy(amountText = sanitizeAmountInput(raw))
    fun pickPreset(value: Double) = copy(amountText = presetText(value))
    fun selectFrequency(f: TransferFrequency) = copy(frequency = f)
    fun isPresetSelected(value: Double) = amountText.isNotEmpty() && amount == value

    fun review() = if (canReview && step == TransferStep.SELECT) copy(step = TransferStep.REVIEW) else this
    fun edit() = copy(step = TransferStep.SELECT, submitting = false)
    fun confirm() = if (step == TransferStep.REVIEW) copy(submitting = true) else this
    fun complete() = if (submitting) copy(step = TransferStep.DONE, submitting = false, completedCount = completedCount + 1) else this

    /** Fresh form for another transfer, keeping the confirmation sequence. */
    fun reset(initialPayeeId: String? = null) = initial(initialPayeeId).copy(completedCount = completedCount)

    companion object {
        fun initial(initialPayeeId: String?, payees: List<TransferPayee> = MockBank.transferPayees): TransferState {
            val id = payees.firstOrNull { it.id == initialPayeeId }?.id ?: MockBank.SAVINGS_ID
            return TransferState(payeeId = id)
        }
    }
}
