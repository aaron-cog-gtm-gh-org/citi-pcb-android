package com.citi.mobile.feature.verify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OtpCodeTest {
    private fun type(digits: String) =
        digits.fold("") { code, c -> OtpCode.apply(code, KeypadKey.Digit(c)) }

    @Test
    fun digitsAppendUpToSix() {
        assertEquals("428193", type("428193"))
        assertEquals("428193", type("4281937"))
    }

    @Test
    fun deleteAndClear() {
        assertEquals("42819", OtpCode.apply("428193", KeypadKey.Delete))
        assertEquals("", OtpCode.apply("", KeypadKey.Delete))
        assertEquals("", OtpCode.apply("4281", KeypadKey.Clear))
    }

    @Test
    fun completeOnlyAtSixDigits() {
        assertFalse(OtpCode.isComplete("42819"))
        assertTrue(OtpCode.isComplete("000000"))
    }

    @Test
    fun boxStatesTrackCursor() {
        assertEquals(OtpBoxState.ACTIVE, OtpCode.boxState(0, ""))
        assertEquals(OtpBoxState.EMPTY, OtpCode.boxState(1, ""))
        assertEquals(OtpBoxState.FILLED, OtpCode.boxState(1, "42"))
        assertEquals(OtpBoxState.ACTIVE, OtpCode.boxState(2, "42"))
        assertEquals(OtpBoxState.EMPTY, OtpCode.boxState(5, "42"))
        assertEquals(OtpBoxState.VERIFIED, OtpCode.boxState(5, "428193"))
    }

    @Test
    fun keypadLayout() {
        assertEquals(12, OtpCode.keypad.size)
        assertEquals(KeypadKey.Digit('1'), OtpCode.keypad.first())
        assertEquals(KeypadKey.Clear, OtpCode.keypad[9])
        assertEquals(KeypadKey.Digit('0'), OtpCode.keypad[10])
        assertEquals(KeypadKey.Delete, OtpCode.keypad[11])
    }

    @Test(expected = IllegalArgumentException::class)
    fun nonDigitRejected() {
        KeypadKey.Digit('x')
    }

    @Test
    fun countdownFormat() {
        assertEquals("0:30", OtpCode.formatCountdown(30))
        assertEquals("0:05", OtpCode.formatCountdown(5))
        assertEquals("1:00", OtpCode.formatCountdown(60))
        assertEquals("0:00", OtpCode.formatCountdown(-3))
    }

    @Test
    fun maskedPhone() {
        assertEquals("\u2022\u2022 0142", OtpCode.maskedPhone("0142"))
    }
}
