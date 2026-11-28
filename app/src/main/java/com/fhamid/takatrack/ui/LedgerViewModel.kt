package com.fhamid.takatrack.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fhamid.takatrack.data.AppLanguage
import com.fhamid.takatrack.data.Ledger
import com.fhamid.takatrack.data.LedgerStore
import com.fhamid.takatrack.data.ThemeMode
import com.fhamid.takatrack.domain.Budget
import com.fhamid.takatrack.domain.Category
import com.fhamid.takatrack.domain.Method
import com.fhamid.takatrack.domain.Transaction
import com.fhamid.takatrack.domain.TxType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class LedgerViewModel(app: Application) : AndroidViewModel(app) {
    private val store = LedgerStore(app)

    private val _ledger = MutableStateFlow(Ledger())
    val ledger: StateFlow<Ledger> = _ledger.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val _month = MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = _month.asStateFlow()

    init {
        viewModelScope.launch {
            _ledger.value = store.load()
            _loaded.value = true
        }
    }

    private fun change(transform: (Ledger) -> Ledger) {
        _ledger.update(transform)
        val snapshot = _ledger.value
        viewModelScope.launch { store.save(snapshot) }
    }

    fun shiftMonth(by: Long) = _month.update { it.plusMonths(by) }

    fun upsert(tx: Transaction) = change { l ->
        val others = l.transactions.filterNot { it.id == tx.id }
        l.copy(transactions = (others + tx).sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.id }))
    }

    fun newId(): Long = (ledger.value.transactions.maxOfOrNull { it.id } ?: 0L) + 1

    fun delete(id: Long) = change { l -> l.copy(transactions = l.transactions.filterNot { it.id == id }) }

    fun hasTrxId(trxId: String?): Boolean = trxId != null && ledger.value.transactions.any { it.trxId == trxId }

    fun setBudget(category: Category, limit: Long) = change { l ->
        l.copy(budgets = l.budgets.filterNot { it.category == category } + Budget(category, limit))
    }

    fun removeBudget(category: Category) = change { l -> l.copy(budgets = l.budgets.filterNot { it.category == category }) }

    fun setLanguage(lang: AppLanguage) = change { it.copy(settings = it.settings.copy(language = lang)) }
    fun setTheme(mode: ThemeMode) = change { it.copy(settings = it.settings.copy(theme = mode)) }
    fun clearAll() = change { Ledger(settings = it.settings) }

    /** A realistic month for a salaried person in Dhaka, so the app can be explored before real use. */
    fun loadSample() = change { l ->
        val m = YearMonth.now()
        fun d(day: Int): LocalDate = m.atDay(day.coerceAtMost(LocalDate.now().dayOfMonth.coerceAtLeast(1)))
        var id = (l.transactions.maxOfOrNull { it.id } ?: 0L)
        fun tx(type: TxType, taka: Long, c: Category, method: Method, day: Int, note: String) =
            Transaction(++id, type, taka * 100, c, method, d(day), note)
        val sample = listOf(
            tx(TxType.INCOME, 65_000, Category.SALARY, Method.BANK, 1, "Salary"),
            tx(TxType.INCOME, 12_000, Category.FREELANCE, Method.BKASH, 9, "Logo design client"),
            tx(TxType.EXPENSE, 18_000, Category.RENT, Method.BKASH, 2, "Flat rent, Mohammadpur"),
            tx(TxType.EXPENSE, 2_350, Category.BILLS, Method.NAGAD, 3, "DESCO electricity"),
            tx(TxType.EXPENSE, 1_200, Category.BILLS, Method.BKASH, 3, "Internet"),
            tx(TxType.EXPENSE, 499, Category.MOBILE_RECHARGE, Method.BKASH, 4, "GP pack"),
            tx(TxType.EXPENSE, 3_850, Category.FOOD, Method.CASH, 5, "Bazar, Karwan Bazar"),
            tx(TxType.EXPENSE, 640, Category.FOOD, Method.BKASH, 7, "Foodpanda"),
            tx(TxType.EXPENSE, 320, Category.TRANSPORT, Method.CASH, 7, "CNG to office"),
            tx(TxType.EXPENSE, 1_450, Category.TRANSPORT, Method.BKASH, 10, "Uber rides"),
            tx(TxType.EXPENSE, 4_200, Category.SHOPPING, Method.CARD, 12, "Shirt, Aarong"),
            tx(TxType.EXPENSE, 5_000, Category.FAMILY, Method.BKASH, 13, "Sent to Ammu"),
            tx(TxType.EXPENSE, 900, Category.HEALTH, Method.CASH, 15, "Pharmacy"),
            tx(TxType.EXPENSE, 2_100, Category.FOOD, Method.CASH, 18, "Weekly bazar"),
            tx(TxType.EXPENSE, 750, Category.ENTERTAINMENT, Method.CARD, 20, "Star Cineplex"),
            tx(TxType.EXPENSE, 1_800, Category.EDUCATION, Method.CARD, 22, "Online course"),
        )
        l.copy(
            transactions = (l.transactions + sample).sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.id }),
            budgets = l.budgets.ifEmpty {
                listOf(Budget(Category.FOOD, 800_000), Budget(Category.TRANSPORT, 200_000), Budget(Category.SHOPPING, 400_000), Budget(Category.BILLS, 400_000))
            },
        )
    }
}
