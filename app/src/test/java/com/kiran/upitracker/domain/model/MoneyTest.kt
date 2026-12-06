package com.kiran.upitracker.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MoneyTest {

    @Test
    fun parse_validStrings_returnsExpectedPaise() {
        assertThat(Money.parse("250")).isEqualTo(Money(25_000L))
        assertThat(Money.parse("1,234.50")).isEqualTo(Money(123_450L))
        assertThat(Money.parse("0.50")).isEqualTo(Money(50L))
        assertThat(Money.parse("1,00,000.00")).isEqualTo(Money(10_000_000L))
        assertThat(Money.parse("12.5")).isEqualTo(Money(1_250L))
        assertThat(Money.parse(" 250 ")).isEqualTo(Money(25_000L))
    }

    @Test
    fun format_indianGroupingAndPaiseFlag_matchesSpec() {
        assertThat(Money(124_000L).format()).isEqualTo("₹1,240")
        assertThat(Money(124_000L).format(showPaise = true)).isEqualTo("₹1,240.00")

        assertThat(Money(12_345_600L).format()).isEqualTo("₹1,23,456")
        assertThat(Money(12_345_600L).format(showPaise = true)).isEqualTo("₹1,23,456.00")

        assertThat(Money(5L).format()).isEqualTo("₹0")
        assertThat(Money(5L).format(showPaise = true)).isEqualTo("₹0.05")

        assertThat(Money(-42_000L).format()).isEqualTo("−₹420")
        assertThat(Money(42_050L).formatSmart()).isEqualTo("₹420.50")
        assertThat(Money(42_000L).formatSmart()).isEqualTo("₹420")
        assertThat(Money(25_000L).formatCsvDecimal()).isEqualTo("250.00")
    }

    @Test
    fun parse_breakList_handlesHostileAndEdgeInputsSafely() {
        assertThat(Money.parse("Rs.5")).isNull()
        assertThat(Money.parse("5.")).isNull()
        assertThat(Money.parse(".5")).isNull()
        assertThat(Money.parse("")).isNull()
        assertThat(Money.parse("   ")).isNull()
        assertThat(Money.parse("abc")).isNull()
        assertThat(Money.parse("1,2,3")).isNull()
        assertThat(Money.parse("-5")).isNull()
        assertThat(Money.parse("1.234")).isNull()
        // Large exact amount parses accurately without Double precision loss
        assertThat(Money.parse("99999999999.99")).isEqualTo(Money(9_999_999_999_999L))
        // Overflowing Long returns null instead of throwing
        assertThat(Money.parse("99999999999999999999.99")).isNull()
    }
}
