package com.citi.mobile.feature.account

import com.citi.mobile.data.MockBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionFilterTest {
    private val checking = MockBank.transactionsFor(MockBank.CHECKING_ID)

    @Test
    fun allWithEmptyQueryReturnsEverything() {
        assertEquals(checking, filterTransactions(checking, TransactionFilter.ALL, ""))
    }

    @Test
    fun chipFiltersByKind() {
        val deposits = filterTransactions(checking, TransactionFilter.DEPOSITS, "")
        assertEquals(listOf("t3", "t6", "t8"), deposits.map { it.id })
        val checks = filterTransactions(checking, TransactionFilter.CHECKS, "")
        assertEquals(listOf("t7"), checks.map { it.id })
        assertTrue(filterTransactions(checking, TransactionFilter.WITHDRAWALS, "").all { it.amount < 0 })
    }

    @Test
    fun searchIsCaseInsensitiveTrimmedAndMatchesMeta() {
        assertEquals(listOf("t2"), filterTransactions(checking, TransactionFilter.ALL, "  COFFEE ").map { it.id })
        assertEquals(
            listOf("t1", "t2", "t5"),
            filterTransactions(checking, TransactionFilter.ALL, "debit card").map { it.id },
        )
    }

    @Test
    fun searchCombinesWithChip() {
        assertEquals(listOf("t8"), filterTransactions(checking, TransactionFilter.DEPOSITS, "mobile").map { it.id })
        assertTrue(filterTransactions(checking, TransactionFilter.CHECKS, "coffee").isEmpty())
    }

    @Test
    fun groupsByDayInOrder() {
        val groups = groupByDay(checking.take(6))
        assertEquals(listOf("Today", "Nov 30", "Nov 29"), groups.map { it.dayLabel })
        assertEquals(listOf(2, 3, 1), groups.map { it.rows.size })
    }

    @Test
    fun initials() {
        val byId = MockBank.transactions.associateBy { it.id }
        assertEquals("G", transactionInitial(byId.getValue("t1")))
        assertEquals("$", transactionInitial(byId.getValue("t3")))
        assertEquals("S", transactionInitial(byId.getValue("t6")))
        assertEquals("C", transactionInitial(byId.getValue("t11")))
        assertEquals("C", transactionInitial(byId.getValue("t7")))
    }

    @Test
    fun accountNumberMaskAndReveal() {
        assertEquals("•••••• 4821", accountNumberDisplay("4821", revealed = false))
        assertEquals("401762 4821", accountNumberDisplay("4821", revealed = true))
    }

    @Test
    fun balanceSubtitleShowsPendingOrApy() {
        assertEquals("Current balance \$6,412.03 · 1 pending", balanceSubtitle(MockBank.checking))
        assertEquals("Current balance \$12,121.68 · 4.10% APY", balanceSubtitle(MockBank.savings))
    }
}
