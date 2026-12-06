package com.kiran.upitracker.domain.model

import java.math.BigInteger

/**
 * Exact monetary amount stored in integer paise (1 INR = 100 paise).
 * Never uses floating-point arithmetic.
 */
@JvmInline
value class Money(val paise: Long) : Comparable<Money> {

    override fun compareTo(other: Money): Int = paise.compareTo(other.paise)

    operator fun plus(other: Money): Money = Money(paise + other.paise)

    operator fun minus(other: Money): Money = Money(paise - other.paise)

    /**
     * Formats using Indian number grouping (₹1,23,456) without floating point.
     * Negative values render with a true minus sign (−₹1,234).
     */
    fun format(showPaise: Boolean = false): String {
        val isNegative = paise < 0L
        val absPaise = if (paise == Long.MIN_VALUE) BigInteger.valueOf(paise).abs() else BigInteger.valueOf(kotlin.math.abs(paise))
        val hundred = BigInteger.valueOf(100L)
        val rupees = absPaise.divide(hundred)
        val remainder = absPaise.mod(hundred).toInt()
        val groupedRupees = formatIndianGrouping(rupees.toString())
        val prefix = if (isNegative) "−₹" else "₹"
        return if (showPaise) {
            "$prefix$groupedRupees.${remainder.toString().padStart(2, '0')}"
        } else {
            "$prefix$groupedRupees"
        }
    }

    /**
     * Lists show decimals only when paise are non-zero.
     */
    fun formatSmart(): String {
        val hasPaise = (paise % 100L) != 0L
        return format(showPaise = hasPaise)
    }

    /**
     * Plain decimal string for CSV export (e.g. "250.00").
     */
    fun formatCsvDecimal(): String {
        val isNegative = paise < 0L
        val absPaise = BigInteger.valueOf(paise).abs()
        val hundred = BigInteger.valueOf(100L)
        val rupees = absPaise.divide(hundred)
        val remainder = absPaise.mod(hundred).toInt()
        val sign = if (isNegative) "-" else ""
        return "$sign$rupees.${remainder.toString().padStart(2, '0')}"
    }

    companion object {
        val ZERO = Money(0L)

        // Supports plain digits ("250", "99999999999.99"), international grouping ("1,234.50"),
        // or Indian grouping ("1,00,000.00"), with optional 1 or 2 decimal digits.
        private val VALID_MONEY_REGEX = Regex(
            """^(?:\d+|\d{1,3}(?:,\d{3})+|\d{1,2}(?:,\d{2})*,\d{3})(?:\.\d{1,2})?$"""
        )

        /**
         * Parses a clean numeric rupee string into [Money] paise.
         * Returns null on any invalid, negative, prefixed, or overflowing input.
         */
        fun parse(text: String): Money? {
            val trimmed = text.trim()
            if (trimmed.isEmpty() || !VALID_MONEY_REGEX.matches(trimmed)) return null
            val clean = trimmed.replace(",", "")
            val dotIndex = clean.indexOf('.')
            val rupeeStr: String
            val paisePart: Long
            if (dotIndex == -1) {
                rupeeStr = clean
                paisePart = 0L
            } else {
                rupeeStr = clean.substring(0, dotIndex)
                val decStr = clean.substring(dotIndex + 1)
                paisePart = when (decStr.length) {
                    1 -> (decStr[0] - '0') * 10L
                    2 -> decStr.toLongOrNull() ?: return null
                    else -> return null
                }
            }
            val rupees = rupeeStr.toLongOrNull() ?: return null
            return try {
                val totalPaise = Math.addExact(Math.multiplyExact(rupees, 100L), paisePart)
                Money(totalPaise)
            } catch (_: ArithmeticException) {
                null
            }
        }

        internal fun formatIndianGrouping(digits: String): String {
            if (digits.length <= 3) return digits
            val lastThree = digits.substring(digits.length - 3)
            val rest = digits.substring(0, digits.length - 3)
            val sb = StringBuilder()
            var count = 0
            for (i in rest.length - 1 downTo 0) {
                sb.append(rest[i])
                count++
                if (count == 2 && i > 0) {
                    sb.append(',')
                    count = 0
                }
            }
            return sb.reverse().append(',').append(lastThree).toString()
        }
    }
}
