package com.citi.mobile.feature.card

import com.citi.mobile.data.MockBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardControlsStateTest {
    private val online = MockBank.cardSettings.first { it.id == "online" }
    private val intl = MockBank.cardSettings.first { it.id == "international" }

    @Test fun defaultsComeFromMockBank() {
        val s = CardControlsState()
        assertTrue(s.isOn(online))
        assertFalse(s.isOn(intl))
        assertEquals(2500.0, s.limit, 0.0)
        assertEquals("•••• •••• •••• 7752", s.cardNumber)
        assertEquals("••/••", s.expiry)
        assertEquals("•••", s.cvv)
    }

    @Test fun showDetailsRevealsFullNumber() {
        val s = CardControlsState().toggleDetails()
        assertEquals(MockBank.CARD_FULL_NUMBER, s.cardNumber)
        assertEquals(MockBank.CARD_EXPIRY, s.expiry)
        assertEquals(MockBank.CARD_CVV, s.cvv)
        assertEquals("Hide details", s.detailsLabel)
        assertEquals("Show details", s.toggleDetails().detailsLabel)
    }

    @Test fun lockingDisablesSwitchesAndIgnoresFlips() {
        val locked = CardControlsState().toggleLock()
        assertEquals("Unlock card", locked.lockLabel)
        assertFalse(locked.isOn(online))
        assertEquals(locked, locked.flip("international"))
        val unlocked = locked.toggleLock()
        assertTrue(unlocked.isOn(online))
        assertEquals("Lock card", unlocked.lockLabel)
    }

    @Test fun flipTogglesSetting() {
        val s = CardControlsState().flip("international")
        assertTrue(s.isOn(intl))
        assertFalse(s.flip("international").isOn(intl))
    }

    @Test fun confirmReportLocksCardAndShowsConfirmation() {
        val s = CardControlsState().toggleDetails().openReport()
        assertTrue(s.reporting)
        val done = s.confirmReport()
        assertFalse(done.reporting)
        assertTrue(done.reported)
        assertTrue(done.locked)
        assertFalse(done.showDetails)
        assertFalse(done.dismissReported().reported)
        assertFalse(CardControlsState().openReport().closeReport().reporting)
    }

    @Test fun limitSnapsToHundredsWithinRange() {
        assertEquals(2600.0, CardControlsState().withLimit(2649.0).limit, 0.0)
        assertEquals(500.0, CardControlsState().withLimit(10.0).limit, 0.0)
        assertEquals(5000.0, CardControlsState().withLimit(9999.0).limit, 0.0)
        assertEquals(44, CardControlsState.sliderSteps)
    }

    @Test fun limitBelowSpentWarning() {
        assertFalse(CardControlsState().limitBelowSpent)
        assertTrue(CardControlsState().withLimit(1100.0).limitBelowSpent)
    }

    @Test fun wholeDollarsFormatting() {
        assertEquals("$2,500", CardControlsState.wholeDollars(2500.0))
        assertEquals("$1,152", CardControlsState.wholeDollars(MockBank.CARD_MONTH_SPENT))
    }

    @Test fun cancelledCardCannotBeUnlocked() {
        val cancelled = CardControlsState().openReport().confirmReport().dismissReported()
        assertTrue(cancelled.locked)
        assertTrue(cancelled.toggleLock().locked)
        assertEquals("Card cancelled", cancelled.lockLabel)
        assertEquals(cancelled.limit, cancelled.withLimit(MockBank.CARD_LIMIT_MAX).limit, 0.0)
    }
}
