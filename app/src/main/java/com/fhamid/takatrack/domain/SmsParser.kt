package com.fhamid.takatrack.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** What we could read from a mobile-banking SMS. The user confirms it before it is saved. */
data class ParsedSms(
    val type: TxType,
    val amount: Paisa,
    val fee: Paisa,
    val category: Category,
    val method: Method,
    val trxId: String?,
    val date: LocalDate?,
    val counterparty: String?,
) {
    /** What it really cost you: fees count as spending. */
    val total: Paisa get() = if (type == TxType.EXPENSE) amount + fee else amount
}

/**
 * Reads bKash, Nagad and Rocket transaction messages that the user pastes or shares into the app.
 *
 * The app never asks for SMS permission: Play Store restricts it, and users trust an app more when
 * they choose what it sees. Message wording changes over time, so the parser looks for keywords and
 * labelled amounts rather than one fixed template, and the user can correct anything before saving.
 */
object SmsParser {

    private val AMOUNT = """(?:Tk|TK|BDT|৳)\.?\s*:?\s*([0-9০-৯][0-9০-৯,]*(?:\.[0-9০-৯]{1,2})?)"""
    private val feeRegex = Regex("""Fee\s*:?\s*$AMOUNT""", RegexOption.IGNORE_CASE)
    private val balanceRegex = Regex("""Balance\s*:?\s*$AMOUNT""", RegexOption.IGNORE_CASE)
    private val amountRegex = Regex(AMOUNT, RegexOption.IGNORE_CASE)
    private val trxRegex = Regex("""(TrxID|TxnID|TxnId|Trx\s*ID|Txn\s*ID)\s*:?\s*([A-Z0-9]{6,20})""", RegexOption.IGNORE_CASE)
    private val dateRegex = Regex("""\b(\d{1,2})[/-](\d{1,2})[/-](\d{2,4})\b""")
    private val phoneRegex = Regex("""\b(01[3-9]\d{8})\b""")

    private data class Rule(val keywords: List<String>, val type: TxType, val category: Category)

    /** Checked in order; the first match wins, so specific phrases come before general ones. */
    private val rules = listOf(
        Rule(listOf("cash in"), TxType.INCOME, Category.RECEIVED),
        Rule(listOf("money received", "you have received", "received tk", "received money"), TxType.INCOME, Category.RECEIVED),
        Rule(listOf("cash out"), TxType.EXPENSE, Category.OTHER_EXPENSE),
        Rule(listOf("send money", "sent money", "money sent"), TxType.EXPENSE, Category.SEND_MONEY),
        Rule(listOf("recharge", "top up", "topup"), TxType.EXPENSE, Category.MOBILE_RECHARGE),
        Rule(listOf("bill pay", "bill payment", "pay bill", "paybill", "electricity", "desco", "wasa", "titas"), TxType.EXPENSE, Category.BILLS),
        Rule(listOf("payment", "make payment", "merchant"), TxType.EXPENSE, Category.SHOPPING),
    )

    fun parse(sms: String): ParsedSms? {
        val text = sms.replace(Regex("\\s+"), " ").trim()
        if (text.isEmpty()) return null
        val lower = text.lowercase()

        val rule = rules.firstOrNull { r -> r.keywords.any { it in lower } } ?: return null

        // Read fee and balance first, then blank them out so the main amount is the first one left.
        val fee = feeRegex.find(text)?.groupValues?.get(1)?.let(Money::parse) ?: 0L
        val stripped = text.replace(feeRegex, " ").replace(balanceRegex, " ")
        val amount = amountRegex.find(stripped)?.groupValues?.get(1)?.let(Money::parse) ?: return null

        val trxMatch = trxRegex.find(text)
        val trxId = trxMatch?.groupValues?.get(2)?.uppercase()

        return ParsedSms(
            type = rule.type,
            amount = amount,
            fee = fee,
            category = rule.category,
            method = detectMethod(lower, trxMatch?.groupValues?.get(1)),
            trxId = trxId,
            date = parseDate(text),
            counterparty = phoneRegex.find(text)?.value,
        )
    }

    private fun detectMethod(lower: String, trxLabel: String?): Method = when {
        "nagad" in lower -> Method.NAGAD
        "rocket" in lower || "dbbl" in lower -> Method.ROCKET
        "bkash" in lower -> Method.BKASH
        trxLabel != null && trxLabel.lowercase().startsWith("txn") -> Method.NAGAD
        else -> Method.BKASH
    }

    private fun parseDate(text: String): LocalDate? {
        val m = dateRegex.find(text) ?: return null
        val (d, mo, y) = m.destructured
        val year = if (y.length == 2) "20$y" else y
        return runCatching {
            LocalDate.parse("%02d/%02d/%s".format(d.toInt(), mo.toInt(), year), DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }.getOrNull()
    }
}
