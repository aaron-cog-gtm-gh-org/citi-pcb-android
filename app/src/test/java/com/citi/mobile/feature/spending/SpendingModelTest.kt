package com.citi.mobile.feature.spending

import com.citi.mobile.data.MockBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpendingModelTest {
    @Test
    fun novemberTotalsMatchMockData() {
        val s = spendingSummary(SpendingMonth.NOVEMBER)
        assertEquals(1284.60, s.total, 0.001)
        assertEquals(MockBank.PREVIOUS_MONTH_SPENDING, s.previousTotal, 0.001)
        assertTrue(s.spentLess)
        assertEquals("\$212.35 less than October", s.differenceLabel)
    }

    @Test
    fun novemberSharesMatchMockup() {
        val shares = spendingSummary(SpendingMonth.NOVEMBER).rows.map { it.sharePercent }
        assertEquals(listOf(51, 22, 12, 8, 5, 3), shares)
    }

    @Test
    fun sharesSumToOne() {
        SpendingMonth.entries.forEach { m ->
            assertEquals(1.0, spendingSummary(m).rows.sumOf { it.share.toDouble() }, 0.0001)
        }
    }

    @Test
    fun octoberUsesLastMonthValuesAndComparesToSeptember() {
        val s = spendingSummary(SpendingMonth.OCTOBER)
        assertEquals(MockBank.PREVIOUS_MONTH_SPENDING, s.total, 0.001)
        assertEquals(1380.40, s.previousTotal, 0.001)
        assertFalse(s.spentLess)
        assertEquals("\$116.55 more than September", s.differenceLabel)
        assertEquals(312.44, s.rows.first { it.name == "Groceries" }.amount, 0.001)
    }

    @Test
    fun categoryChangePercent() {
        val groceries = spendingSummary(SpendingMonth.NOVEMBER).rows.first { it.name == "Groceries" }
        assertEquals(-28.34, groceries.change, 0.001)
        assertEquals(-9, groceries.changePercent)
        val housing = spendingSummary(SpendingMonth.NOVEMBER).rows.first { it.name == "Housing" }
        assertEquals(0, housing.changePercent)
    }

    @Test
    fun emptyCategoriesDoNotDivideByZero() {
        val s = spendingSummary(SpendingMonth.NOVEMBER, emptyList())
        assertEquals(0.0, s.total, 0.0)
        assertEquals("Same as October", s.differenceLabel)
    }
}
