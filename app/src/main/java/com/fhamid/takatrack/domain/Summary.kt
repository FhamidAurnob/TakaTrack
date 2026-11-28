package com.fhamid.takatrack.domain

import java.time.YearMonth

data class CategoryTotal(val category: Category, val total: Paisa, val share: Float)

data class MonthSummary(
    val month: YearMonth,
    val income: Paisa,
    val expense: Paisa,
    val byCategory: List<CategoryTotal>,
) {
    val balance: Paisa get() = income - expense
    /** Share of income left after spending, 0..1. Null when there was no income. */
    val savingsRate: Float? get() = if (income > 0) (balance.toFloat() / income).coerceIn(0f, 1f) else null
}

enum class BudgetState { OK, NEAR_LIMIT, OVER }

data class BudgetProgress(val budget: Budget, val spent: Paisa) {
    val fraction: Float get() = spent.toFloat() / budget.limit
    val remaining: Paisa get() = budget.limit - spent
    val state: BudgetState
        get() = when {
            spent > budget.limit -> BudgetState.OVER
            fraction >= NEAR_LIMIT -> BudgetState.NEAR_LIMIT
            else -> BudgetState.OK
        }

    companion object { const val NEAR_LIMIT = 0.8f }
}

object Summaries {

    fun month(transactions: List<Transaction>, month: YearMonth): MonthSummary {
        val inMonth = transactions.filter { YearMonth.from(it.date) == month }
        val income = inMonth.filter { it.type == TxType.INCOME }.sumOf { it.amount }
        val expenses = inMonth.filter { it.type == TxType.EXPENSE }
        val expense = expenses.sumOf { it.amount }
        val byCategory = expenses
            .groupBy { it.category }
            .map { (cat, txs) ->
                val total = txs.sumOf { it.amount }
                CategoryTotal(cat, total, if (expense > 0) total.toFloat() / expense else 0f)
            }
            .sortedByDescending { it.total }
        return MonthSummary(month, income, expense, byCategory)
    }

    fun budgets(transactions: List<Transaction>, budgets: List<Budget>, month: YearMonth): List<BudgetProgress> {
        val spent = transactions
            .filter { it.type == TxType.EXPENSE && YearMonth.from(it.date) == month }
            .groupBy { it.category }
            .mapValues { (_, txs) -> txs.sumOf { it.amount } }
        return budgets
            .map { BudgetProgress(it, spent[it.category] ?: 0L) }
            .sortedByDescending { it.fraction }
    }

    /** Daily expense totals for the month, index 0 = day 1. Used for the spending bar chart. */
    fun dailyExpense(transactions: List<Transaction>, month: YearMonth): List<Paisa> {
        val totals = LongArray(month.lengthOfMonth())
        transactions
            .filter { it.type == TxType.EXPENSE && YearMonth.from(it.date) == month }
            .forEach { totals[it.date.dayOfMonth - 1] += it.amount }
        return totals.toList()
    }
}
