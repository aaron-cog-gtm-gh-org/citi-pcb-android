package com.citi.mobile.feature.verify

const val OTP_LENGTH = 6
const val RESEND_SECONDS = 30

sealed interface KeypadKey {
    data class Digit(val value: Char) : KeypadKey {
        init {
            require(value in '0'..'9') { "Not a digit: $value" }
        }
    }

    data object Clear : KeypadKey
    data object Delete : KeypadKey
}

enum class OtpBoxState { EMPTY, ACTIVE, FILLED, VERIFIED }

/** Pure state helpers for the 2-step verification code entry. */
object OtpCode {
    /** Keypad layout in reading order: 1-9, Clear, 0, Delete. */
    val keypad: List<KeypadKey> =
        ('1'..'9').map { KeypadKey.Digit(it) } + listOf(KeypadKey.Clear, KeypadKey.Digit('0'), KeypadKey.Delete)

    fun apply(code: String, key: KeypadKey): String = when (key) {
        is KeypadKey.Digit -> if (code.length < OTP_LENGTH) code + key.value else code
        KeypadKey.Clear -> ""
        KeypadKey.Delete -> code.dropLast(1)
    }

    fun isComplete(code: String): Boolean = code.length == OTP_LENGTH

    fun boxState(index: Int, code: String): OtpBoxState = when {
        isComplete(code) -> OtpBoxState.VERIFIED
        index < code.length -> OtpBoxState.FILLED
        index == code.length -> OtpBoxState.ACTIVE
        else -> OtpBoxState.EMPTY
    }

    fun formatCountdown(seconds: Int): String {
        val s = seconds.coerceAtLeast(0)
        return "%d:%02d".format(s / 60, s % 60)
    }

    fun maskedPhone(last4: String): String = "\u2022\u2022 $last4"
}
