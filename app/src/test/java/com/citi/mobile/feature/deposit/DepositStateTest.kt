package com.citi.mobile.feature.deposit

import com.citi.mobile.data.MockBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DepositStateTest {
    private val withPhotos = DepositState().toggleFront().toggleBack()

    @Test fun sanitizeKeepsDigitsAndOneDotWithTwoDecimals() {
        assertEquals("1234.56", DepositState.sanitizeAmount("$1,234.567"))
        assertEquals("12.34", DepositState.sanitizeAmount("12.3.4"))
        assertEquals(".5", DepositState.sanitizeAmount(".5"))
        assertEquals("", DepositState.sanitizeAmount("abc"))
        assertEquals("1234567", DepositState.sanitizeAmount("123456789"))
    }

    @Test fun photoCountAndToggle() {
        assertEquals(0, DepositState().photoCount)
        assertEquals(1, DepositState().toggleFront().photoCount)
        assertEquals(2, withPhotos.photoCount)
        assertEquals(1, withPhotos.toggleBack().photoCount)
    }

    @Test fun ctaLabelProgression() {
        assertEquals("Add both photos to continue", DepositState().withAmount("100").ctaLabel)
        assertEquals("Enter an amount", withPhotos.ctaLabel)
        assertEquals("Enter an amount", withPhotos.withAmount("0").ctaLabel)
        assertEquals("Deposit $450.00", withPhotos.withAmount("450").ctaLabel)
        assertEquals("Over daily limit", withPhotos.withAmount("5000.01").ctaLabel)
    }

    @Test fun canSubmitRequiresPhotosAmountAndLimit() {
        assertFalse(DepositState().withAmount("10").canSubmit)
        assertFalse(withPhotos.canSubmit)
        assertTrue(withPhotos.withAmount("5000").canSubmit)
        assertFalse(withPhotos.withAmount("5001").canSubmit)
        assertTrue(withPhotos.withAmount("5001").overLimit)
    }

    @Test fun submitGoesThroughProcessingToDone() {
        assertEquals(DepositPhase.FORM, withPhotos.submit().phase)
        val processing = withPhotos.withAmount("450").submit()
        assertEquals(DepositPhase.PROCESSING, processing.phase)
        assertEquals(DepositPhase.DONE, processing.complete().phase)
        assertEquals(DepositPhase.FORM, DepositState().complete().phase)
    }

    @Test fun availabilityHoldsAmountsOverFirstAvailable() {
        assertEquals("$225.00 today, rest Dec 2", withPhotos.withAmount("450").availability)
        assertEquals("$120.00 today", withPhotos.withAmount("120").availability)
    }

    @Test fun selectedAccount() {
        assertEquals(MockBank.checking, DepositState().account)
        assertEquals(MockBank.savings, DepositState().selectAccount(MockBank.SAVINGS_ID).account)
    }

    @Test fun draftExistsOncePhotoOrAmountIsAdded() {
        assertFalse(DepositState().hasDraft)
        assertTrue(DepositState().toggleFront().hasDraft)
        assertTrue(DepositState().withAmount("12").hasDraft)
    }
}
