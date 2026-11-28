package com.fhamid.takatrack.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** Sample messages are representative of real wording, with made-up numbers and IDs. */
class SmsParserTest {

    @Test fun bkashReceived() {
        val p = SmsParser.parse(
            "You have received Tk 1,500.00 from 01712345678. Ref lunch. Fee Tk 0.00. Balance Tk 3,240.50. TrxID BK7Q2M9XZ1 at 27/11/2026 14:05"
        )!!
        assertEquals(TxType.INCOME, p.type)
        assertEquals(150_000L, p.amount)
        assertEquals(Category.RECEIVED, p.category)
        assertEquals(Method.BKASH, p.method)
        assertEquals("BK7Q2M9XZ1", p.trxId)
        assertEquals(LocalDate.of(2026, 11, 27), p.date)
        assertEquals("01712345678", p.counterparty)
    }

    @Test fun bkashCashOutIncludesFee() {
        val p = SmsParser.parse(
            "Cash Out Tk 2,000.00 to Agent 01811111111 successful. Fee Tk 37.00. Balance Tk 1,203.50. TrxID BK8A1B2C3D at 28/11/2026 09:12"
        )!!
        assertEquals(TxType.EXPENSE, p.type)
        assertEquals(200_000L, p.amount)
        assertEquals(3_700L, p.fee)
        assertEquals(203_700L, p.total)
    }

    @Test fun bkashSendMoney() {
        val p = SmsParser.parse("Send Money Tk 500.00 to 01912345678 successful. Ref rent. Fee Tk 5.00. Balance Tk 700.00. TrxID BK1234ABCD at 01/12/2026 20:30")!!
        assertEquals(Category.SEND_MONEY, p.category)
        assertEquals(50_000L, p.amount)
        assertEquals(500L, p.fee)
    }

    @Test fun bkashPayment() {
        val p = SmsParser.parse("Payment Tk 850.00 to Shwapno successful. Balance Tk 2,150.00. TrxID BK9PAY1234 at 28/11/2026 18:45")!!
        assertEquals(Category.SHOPPING, p.category)
        assertEquals(85_000L, p.amount)
        assertEquals(0L, p.fee)
    }

    @Test fun recharge() {
        val p = SmsParser.parse("Recharge Tk 50.00 to 01712345678 successful. Balance Tk 650.00. TrxID BKRC123456 at 28/11/2026 10:00")!!
        assertEquals(Category.MOBILE_RECHARGE, p.category)
        assertEquals(5_000L, p.amount)
    }

    @Test fun nagadMoneyReceivedByTxnId() {
        val p = SmsParser.parse("Money Received. Amount: Tk 1200 Sender: 01612345678 Ref: N/A TxnID: 7AB12CD3 Balance: Tk 1,850.00 28/11/2026 11:20")!!
        assertEquals(TxType.INCOME, p.type)
        assertEquals(120_000L, p.amount)
        assertEquals(Method.NAGAD, p.method)
        assertEquals("7AB12CD3", p.trxId)
    }

    @Test fun nagadCashOutNamed() {
        val p = SmsParser.parse("Nagad: Cash Out Successful. Amount: Tk 3000 Charge Fee: Tk 37.48 Balance: Tk 520.00 TxnID: 7XY98ZQ1")!!
        assertEquals(Method.NAGAD, p.method)
        assertEquals(300_000L, p.amount)
        assertEquals(3_748L, p.fee)
    }

    @Test fun bangla_digits() {
        val p = SmsParser.parse("Cash In Tk ১,০০০.০০ from 01700000000 successful. Balance Tk ২,০০০.০০ TrxID BKCASHIN01")!!
        assertEquals(TxType.INCOME, p.type)
        assertEquals(100_000L, p.amount)
    }

    @Test fun unrelatedMessageIsIgnored() {
        assertNull(SmsParser.parse("Your OTP is 482913. Do not share it with anyone."))
        assertNull(SmsParser.parse(""))
    }
}
