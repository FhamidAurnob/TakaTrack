package com.fhamid.takatrack.domain

import java.time.LocalDate

/** Money is stored in paisa (1 Taka = 100 paisa) so sums never drift. */
typealias Paisa = Long

enum class TxType { EXPENSE, INCOME }

/** Where the money moved through. Mobile banking first, because that's how most people in Bangladesh pay. */
enum class Method { CASH, BKASH, NAGAD, ROCKET, BANK, CARD }

enum class Category(val type: TxType, val emoji: String) {
    FOOD(TxType.EXPENSE, "🍛"),
    TRANSPORT(TxType.EXPENSE, "🛺"),
    SHOPPING(TxType.EXPENSE, "🛍️"),
    BILLS(TxType.EXPENSE, "💡"),
    MOBILE_RECHARGE(TxType.EXPENSE, "📱"),
    RENT(TxType.EXPENSE, "🏠"),
    HEALTH(TxType.EXPENSE, "💊"),
    EDUCATION(TxType.EXPENSE, "📚"),
    FAMILY(TxType.EXPENSE, "👨‍👩‍👧"),
    ENTERTAINMENT(TxType.EXPENSE, "🎬"),
    SEND_MONEY(TxType.EXPENSE, "📤"),
    OTHER_EXPENSE(TxType.EXPENSE, "🧾"),
    SALARY(TxType.INCOME, "💼"),
    FREELANCE(TxType.INCOME, "💻"),
    RECEIVED(TxType.INCOME, "📥"),
    OTHER_INCOME(TxType.INCOME, "💰");

    companion object {
        fun forType(type: TxType) = entries.filter { it.type == type }
    }
}

data class Transaction(
    val id: Long,
    val type: TxType,
    val amount: Paisa,
    val category: Category,
    val method: Method,
    val date: LocalDate,
    val note: String = "",
    /** bKash/Nagad transaction ID when imported from an SMS; used to skip duplicates. */
    val trxId: String? = null,
) {
    init {
        require(amount > 0) { "Amount must be positive" }
        require(category.type == type) { "Category $category does not fit $type" }
    }
}

/** A monthly spending limit for one expense category. */
data class Budget(val category: Category, val limit: Paisa) {
    init {
        require(category.type == TxType.EXPENSE) { "Budgets are for expense categories" }
        require(limit > 0) { "Limit must be positive" }
    }
}
