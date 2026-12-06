package com.kiran.upitracker.parsing

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BankSenderFilterTest {

    private val enabled = setOf("HDFCBK", "SBIUPI")
    private val filter = StaticBankSenderFilter(enabled)

    @Test
    fun bankCodeOf_pass1Cases_matchExpected() {
        assertThat(filter.bankCodeOf("VM-HDFCBK-S")).isEqualTo("HDFCBK")
        assertThat(filter.bankCodeOf("AX-SBIUPI-T")).isEqualTo("SBIUPI")
        assertThat(filter.bankCodeOf("HDFCBK")).isEqualTo("HDFCBK")
        assertThat(filter.bankCodeOf("vm-hdfcbk-s")).isEqualTo("HDFCBK")
        assertThat(filter.bankCodeOf("+919876543210")).isNull()
        assertThat(filter.bankCodeOf("JD-AMAZON-P")).isNull()
        assertThat(filter.bankCodeOf("VM-HDFCBKX-S")).isNull()

        val disabledFilter = StaticBankSenderFilter(setOf("SBIUPI"))
        assertThat(disabledFilter.bankCodeOf("VM-HDFCBK-S")).isNull()
    }

    @Test
    fun bankCodeOf_breakList_rejectsMalformedSenders() {
        assertThat(filter.bankCodeOf("")).isNull()
        assertThat(filter.bankCodeOf("   ")).isNull()
        assertThat(filter.bankCodeOf("A-HDFCBK-B-C-D")).isNull()
        assertThat(filter.bankCodeOf("VM-HDFCBK\u200B-S")).isNull()
        assertThat(filter.bankCodeOf("A".repeat(128))).isNull()
        assertThat(filter.bankCodeOf("9876543210")).isNull()
    }
}
