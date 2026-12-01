package com.citi.mobile.feature.transfer

import com.citi.mobile.data.MockBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransferModelTest {
    @Test
    fun sanitizeKeepsDigitsAndOneDot() {
        assertEquals("1234.56", sanitizeAmountInput("$1,234.56"))
        assertEquals("12.34", sanitizeAmountInput("12.3.4"))
        assertEquals("0.5", sanitizeAmountInput(".5"))
        assertEquals("10.99", sanitizeAmountInput("10.999"))
        assertEquals("5", sanitizeAmountInput("05"))
        assertEquals("0.05", sanitizeAmountInput("0.05"))
        assertEquals("1234567", sanitizeAmountInput("123456789"))
        assertEquals("", sanitizeAmountInput("abc"))
    }

    @Test
    fun validation() {
        assertEquals(AmountError.ZERO, validateAmount(0.0, 100.0))
        assertEquals(AmountError.OVER_BALANCE, validateAmount(100.01, 100.0))
        assertNull(validateAmount(100.0, 100.0))
    }

    @Test
    fun defaultsAndInitialPayee() {
        val s = TransferState.initial(null)
        assertEquals(MockBank.SAVINGS_ID, s.payeeId)
        assertEquals(500.0, s.amount, 0.0)
        assertEquals(TransferFrequency.ONE_TIME, s.frequency)
        assertTrue(s.canReview)
        assertEquals(MockBank.CARD_ID, TransferState.initial(MockBank.CARD_ID).payeeId)
        assertEquals(MockBank.SAVINGS_ID, TransferState.initial("unknown").payeeId)
    }

    @Test
    fun overBalanceAndEmptyBlockReview() {
        val over = TransferState.initial(null).enterAmount("7000")
        assertEquals(AmountError.OVER_BALANCE, over.error)
        assertEquals(TransferStep.SELECT, over.review().step)
        val empty = TransferState.initial(null).enterAmount("")
        assertEquals(AmountError.ZERO, empty.error)
        assertFalse(empty.canReview)
    }

    @Test
    fun presets() {
        val s = TransferState.initial(null).pickPreset(1000.0)
        assertEquals("1000.00", s.amountText)
        assertTrue(s.isPresetSelected(1000.0))
        assertFalse(s.isPresetSelected(500.0))
    }

    @Test
    fun fullFlowAndReset() {
        var s = TransferState.initial(null).selectPayee("external").selectFrequency(TransferFrequency.MONTHLY)
        s = s.review()
        assertEquals(TransferStep.REVIEW, s.step)
        assertEquals("Step 2 of 2", s.stepLabel)
        assertEquals(TransferStep.SELECT, s.edit().step)
        s = s.confirm()
        assertTrue(s.submitting)
        s = s.complete()
        assertEquals(TransferStep.DONE, s.step)
        assertEquals("CT-28410937", s.confirmation)
        assertEquals("External · Shore Credit Union", s.payee().name)

        val again = s.reset(null)
        assertEquals(TransferStep.SELECT, again.step)
        assertEquals(MockBank.SAVINGS_ID, again.payeeId)
        assertEquals(TransferFrequency.ONE_TIME, again.frequency)
        assertEquals("500.00", again.amountText)
        assertEquals("CT-28410938", again.review().confirm().complete().confirmation)
    }

    @Test
    fun completeIgnoredWhenNotSubmitting() {
        val s = TransferState.initial(null).review()
        assertEquals(s, s.complete())
    }
}
