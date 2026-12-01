package com.citi.mobile.feature.home

import com.citi.mobile.data.MockBank
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeLogicTest {
    @Test
    fun utilizationIsBalanceOverLimit() {
        assertEquals(0.23048f, creditUtilization(MockBank.card), 0.0001f)
    }

    @Test
    fun utilizationClampsAndHandlesMissingLimit() {
        assertEquals(1f, creditUtilization(MockBank.card.copy(balance = 9000.0)), 0f)
        assertEquals(0f, creditUtilization(MockBank.checking), 0f)
        assertEquals(0f, creditUtilization(MockBank.card.copy(creditLimit = 0.0)), 0f)
    }

    @Test
    fun limitLineDropsWholeDollarCents() {
        assertEquals("\$1,152.40 of \$5,000 limit", creditLimitLine(MockBank.card))
        assertEquals("\$1,152.40 of \$5,000.50 limit", creditLimitLine(MockBank.card.copy(creditLimit = 5000.5)))
    }
}
