package com.companycoin.wallet.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigInteger

class AmountsTest {

    @Test
    fun `whole coco balance formats correctly`() {
        assertEquals("1.000000", Amounts.formatBaseUnits("1000000000000", 12))
        assertEquals("10.000000", Amounts.formatBaseUnits("10000000000000", 12))
    }

    @Test
    fun `fractional coco balance formats correctly`() {
        assertEquals("10.500000", Amounts.formatBaseUnits("10500000000000", 12))
        assertEquals("0.000891", Amounts.formatBaseUnits("891842854", 12))
    }

    @Test
    fun `base unit parsing is exact`() {
        assertEquals(BigInteger.valueOf(1_000_000_000_000L), Amounts.parseToBaseUnits("1", 12))
        assertEquals(BigInteger.valueOf(10_500_000_000_000L), Amounts.parseToBaseUnits("10.5", 12))
        assertEquals(BigInteger.ONE, Amounts.parseToBaseUnits("0.000000000001", 12))
        assertEquals(BigInteger.ZERO, Amounts.parseToBaseUnits("0", 12))
    }

    @Test
    fun `invalid amounts are rejected`() {
        assertNull(Amounts.parseToBaseUnits("", 12))
        assertNull(Amounts.parseToBaseUnits("-1", 12))
        assertNull(Amounts.parseToBaseUnits("1.0000000000001", 12))
        assertNull(Amounts.parseToBaseUnits("1,5", 12))
        assertNull(Amounts.parseToBaseUnits("abc", 12))
        assertNull(Amounts.formatBaseUnits("not-a-number", 12))
    }

    @Test
    fun `other coin decimals work`() {
        assertEquals("0.000000", Amounts.formatBaseUnits("1", 8))
        assertEquals("0.00000001", Amounts.formatBaseUnits("1", 8, 8))
        assertEquals("0.000000000000000001", Amounts.formatBaseUnits("1", 18, 18))
        assertEquals(BigInteger.valueOf(100_000_000L), Amounts.parseToBaseUnits("1", 8))
    }
}
