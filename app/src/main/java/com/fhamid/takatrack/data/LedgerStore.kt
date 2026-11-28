package com.fhamid.takatrack.data

import android.content.Context
import com.fhamid.takatrack.domain.Budget
import com.fhamid.takatrack.domain.Category
import com.fhamid.takatrack.domain.Method
import com.fhamid.takatrack.domain.Transaction
import com.fhamid.takatrack.domain.TxType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

enum class AppLanguage { EN, BN }
enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Settings(val language: AppLanguage = AppLanguage.EN, val theme: ThemeMode = ThemeMode.SYSTEM)

data class Ledger(
    val transactions: List<Transaction> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    val settings: Settings = Settings(),
)

/**
 * Keeps everything in one private JSON file on the phone. Nothing leaves the device.
 * Writes go to a temp file first and are then renamed, so a crash mid-write can't corrupt the ledger.
 */
class LedgerStore(context: Context) {
    private val file = File(context.filesDir, "ledger.json")

    suspend fun load(): Ledger = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext Ledger()
        runCatching { decode(JSONObject(file.readText())) }.getOrElse { Ledger() }
    }

    suspend fun save(ledger: Ledger) = withContext(Dispatchers.IO) {
        val tmp = File(file.parentFile, "ledger.json.tmp")
        tmp.writeText(encode(ledger).toString())
        if (!tmp.renameTo(file)) {
            file.writeText(tmp.readText()); tmp.delete()
        }
    }

    companion object {
        private const val VERSION = 1

        fun encode(ledger: Ledger): JSONObject = JSONObject().apply {
            put("version", VERSION)
            put("transactions", JSONArray().apply {
                ledger.transactions.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id); put("type", t.type.name); put("amount", t.amount)
                        put("category", t.category.name); put("method", t.method.name)
                        put("date", t.date.toString()); put("note", t.note)
                        t.trxId?.let { put("trxId", it) }
                    })
                }
            })
            put("budgets", JSONArray().apply {
                ledger.budgets.forEach { b -> put(JSONObject().put("category", b.category.name).put("limit", b.limit)) }
            })
            put("settings", JSONObject().put("language", ledger.settings.language.name).put("theme", ledger.settings.theme.name))
        }

        fun decode(json: JSONObject): Ledger {
            val txs = json.optJSONArray("transactions")?.let { arr ->
                (0 until arr.length()).mapNotNull { i ->
                    val o = arr.getJSONObject(i)
                    runCatching {
                        Transaction(
                            id = o.getLong("id"),
                            type = TxType.valueOf(o.getString("type")),
                            amount = o.getLong("amount"),
                            category = Category.valueOf(o.getString("category")),
                            method = Method.valueOf(o.getString("method")),
                            date = LocalDate.parse(o.getString("date")),
                            note = o.optString("note", ""),
                            trxId = if (o.has("trxId")) o.getString("trxId") else null,
                        )
                    }.getOrNull()
                }
            }.orEmpty()
            val budgets = json.optJSONArray("budgets")?.let { arr ->
                (0 until arr.length()).mapNotNull { i ->
                    val o = arr.getJSONObject(i)
                    runCatching { Budget(Category.valueOf(o.getString("category")), o.getLong("limit")) }.getOrNull()
                }
            }.orEmpty()
            val s = json.optJSONObject("settings")
            val settings = Settings(
                language = runCatching { AppLanguage.valueOf(s!!.getString("language")) }.getOrDefault(AppLanguage.EN),
                theme = runCatching { ThemeMode.valueOf(s!!.getString("theme")) }.getOrDefault(ThemeMode.SYSTEM),
            )
            return Ledger(txs, budgets, settings)
        }
    }
}
