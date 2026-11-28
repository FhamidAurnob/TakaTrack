package com.fhamid.takatrack.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test fun parsesCommonInputs() {
        assertEquals(125_000L, Money.parse("1,250"))
        assertEquals(125_050L, Money.parse("1250.5"))
        assertEquals(125_000L, Money.parse("৳ ১,২৫০"))
        assertEquals(1L, Money.parse("0.01"))
    }

    @Test fun rejectsBadInputs() {
        assertNull(Money.parse(""))
        assertNull(Money.parse("abc"))
        assertNull(Money.parse("0"))
        assertNull(Money.parse("-5"))
        assertNull(Money.parse("1.234"))
    }

    @Test fun formatsWithSouthAsianGrouping() {
        assertEquals("৳999", Money.format(99_900))
        assertEquals("৳1,250", Money.format(125_000))
        assertEquals("৳1,00,000", Money.format(10_000_000))
        assertEquals("৳12,34,567.50", Money.format(123_456_750))
        assertEquals("-৳500", Money.format(-50_000))
    }

    @Test fun formatsInBangla() {
        assertEquals("৳১,২৫০", Money.format(125_000, bangla = true))
    }
}
