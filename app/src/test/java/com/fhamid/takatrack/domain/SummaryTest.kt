package com.fhamid.takatrack.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class SummaryTest {
    private val nov = YearMonth.of(2026, 11)
    private var nextId = 1L
    private fun tx(type: TxType, taka: Long, cat: Category, day: Int, month: Int = 11) =
        Transaction(nextId++, type, taka * 100, cat, Method.CASH, LocalDate.of(2026, month, day))

    private val txs = listOf(
        tx(TxType.INCOME, 50_000, Category.SALARY, 1),
        tx(TxType.EXPENSE, 12_000, Category.RENT, 2),
        tx(TxType.EXPENSE, 3_000, Category.FOOD, 2),
        tx(TxType.EXPENSE, 1_000, Category.FOOD, 15),
        tx(TxType.EXPENSE, 4_000, Category.TRANSPORT, 20),
        tx(TxType.EXPENSE, 9_999, Category.SHOPPING, 3, month = 10), // October, ignored
    )

    @Test fun monthTotals() {
        val s = Summaries.month(txs, nov)
        assertEquals(5_000_000L, s.income)
        assertEquals(2_000_000L, s.expense)
        assertEquals(3_000_000L, s.balance)
        assertEquals(0.6f, s.savingsRate!!, 0.0001f)
    }

    @Test fun categoriesSortedWithShares() {
        val s = Summaries.month(txs, nov)
        assertEquals(listOf(Category.RENT, Category.FOOD, Category.TRANSPORT), s.byCategory.map { it.category })
        assertEquals(0.6f, s.byCategory[0].share, 0.0001f)
        assertEquals(0.2f, s.byCategory[1].share, 0.0001f)
    }

    @Test fun noIncomeMeansNoSavingsRate() {
        assertNull(Summaries.month(txs.filter { it.type == TxType.EXPENSE }, nov).savingsRate)
    }

    @Test fun budgetStates() {
        val progress = Summaries.budgets(
            txs,
            listOf(Budget(Category.FOOD, 600_000), Budget(Category.TRANSPORT, 450_000), Budget(Category.RENT, 1_000_000)),
            nov,
        )
        val byCat = progress.associateBy { it.budget.category }
        assertEquals(BudgetState.OK, byCat[Category.FOOD]!!.state)              // 4,000 of 6,000
        assertEquals(BudgetState.NEAR_LIMIT, byCat[Category.TRANSPORT]!!.state) // 4,000 of 4,500
        assertEquals(BudgetState.OVER, byCat[Category.RENT]!!.state)            // 12,000 of 10,000
        assertEquals(Category.RENT, progress.first().budget.category)
    }

    @Test fun dailyExpense() {
        val daily = Summaries.dailyExpense(txs, nov)
        assertEquals(30, daily.size)
        assertEquals(1_500_000L, daily[1])
        assertEquals(400_000L, daily[19])
        assertEquals(0L, daily[0])
    }
}
