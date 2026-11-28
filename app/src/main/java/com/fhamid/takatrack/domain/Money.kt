package com.fhamid.takatrack.domain

import java.math.BigDecimal
import java.math.RoundingMode

object Money {
    private const val BANGLA_DIGITS = "০১২৩৪৫৬৭৮৯"

    /** Parses user or SMS text like "1,250", "1250.5", "৳ ১,২৫০" into paisa. Returns null if it isn't a positive amount. */
    fun parse(text: String): Paisa? {
        val ascii = toAsciiDigits(text).replace(",", "").replace("৳", "").trim()
        if (ascii.isEmpty()) return null
        val value = ascii.toBigDecimalOrNull() ?: return null
        if (value.signum() <= 0 || value.scale() > 2) return null
        return value.movePointRight(2).setScale(0, RoundingMode.UNNECESSARY).toLong()
    }

    /**
     * Formats paisa as Taka using South Asian grouping (1,00,000), dropping ".00".
     * With [bangla] the digits are Bangla: ৳১,২৫০.
     */
    fun format(amount: Paisa, bangla: Boolean = false): String {
        val negative = amount < 0
        val abs = BigDecimal.valueOf(kotlin.math.abs(amount)).movePointLeft(2)
        val whole = abs.toBigInteger().toString()
        val fraction = abs.remainder(BigDecimal.ONE).movePointRight(2).toInt()
        val body = groupIndian(whole) + if (fraction != 0) ".%02d".format(fraction) else ""
        val text = (if (negative) "-৳" else "৳") + body
        return if (bangla) toBanglaDigits(text) else text
    }

    fun groupIndian(digits: String): String {
        if (digits.length <= 3) return digits
        val last3 = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val pairs = rest.reversed().chunked(2).joinToString(",").reversed()
        return "$pairs,$last3"
    }

    fun toBanglaDigits(text: String): String =
        text.map { c -> if (c in '0'..'9') BANGLA_DIGITS[c - '0'] else c }.joinToString("")

    fun toAsciiDigits(text: String): String =
        text.map { c -> BANGLA_DIGITS.indexOf(c).let { i -> if (i >= 0) '0' + i else c } }.joinToString("")
}
