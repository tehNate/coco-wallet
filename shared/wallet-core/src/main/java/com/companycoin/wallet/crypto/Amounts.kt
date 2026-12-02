package com.companycoin.wallet.crypto

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Exact decimal/base-unit conversion shared by the app UI and transfer
 * preflight.  Using BigDecimal avoids the old double/BigInteger path that
 * displayed a whole-number COCO balance as 0.000000.
 */
object Amounts {

    /**
     * Convert a human decimal string to integer base units.
     * Returns null for malformed input, negative values, or more fractional
     * digits than [decimals] can represent.
     */
    fun parseToBaseUnits(value: String, decimals: Int): java.math.BigInteger? {
        if (decimals < 0) return null
        val text = value.trim()
        if (text.isEmpty()) return null
        if (!Regex("^\\d+(?:\\.\\d+)?$").matches(text)) return null
        return try {
            val bd = BigDecimal(text)
            if (bd.signum() < 0) return null
            bd.movePointRight(decimals).toBigIntegerExact()
        } catch (e: ArithmeticException) {
            null
        } catch (e: NumberFormatException) {
            null
        }
    }

    /**
     * Format integer base units as a human decimal string with at most
     * [displayDecimals] fractional digits, truncating rather than rounding so
     * the UI never claims more balance than the account has.
     */
    fun formatBaseUnits(baseUnits: String, decimals: Int, displayDecimals: Int = 6): String? {
        if (decimals < 0) return null
        val text = baseUnits.trim()
        if (text.isEmpty()) return null
        return try {
            val bd = BigDecimal(text).movePointLeft(decimals)
            val scale = minOf(displayDecimals.coerceAtLeast(0), decimals)
            bd.setScale(scale, RoundingMode.DOWN).toPlainString()
        } catch (e: NumberFormatException) {
            null
        }
    }
}
