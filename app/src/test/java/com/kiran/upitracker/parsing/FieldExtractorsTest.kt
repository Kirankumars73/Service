package com.kiran.upitracker.parsing

import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.domain.model.Money
import org.junit.Test

class FieldExtractorsTest {

    @Test
    fun extractFields_pass1Cases_extractCorrectly() {
        val m1 = "Rs 250.00 debited from A/c XX1234 to VPA shop@upi. UPI Ref 123456789012"
        assertThat(FieldExtractors.extractAmount(m1)).isEqualTo(Money(25_000L))
        assertThat(FieldExtractors.extractUpiRef(m1)).isEqualTo("123456789012")
        assertThat(FieldExtractors.extractAccountLast4(m1)).isEqualTo("1234")
        assertThat(FieldExtractors.extractPayeeVpa(m1)).isEqualTo("shop@upi")

        val m2 = "INR 1,250.50 sent from A/c **9876 to uber@icici. Ref No 987654321098"
        assertThat(FieldExtractors.extractAmount(m2)).isEqualTo(Money(125_050L))
        assertThat(FieldExtractors.extractUpiRef(m2)).isEqualTo("987654321098")
        assertThat(FieldExtractors.extractAccountLast4(m2)).isEqualTo("9876")

        val m3 = "Rs 80 debited via UPI. Avl Bal Rs 12,345.67"
        assertThat(FieldExtractors.extractAmount(m3)).isEqualTo(Money(8_000L))
        assertThat(FieldExtractors.extractUpiRef(m3)).isNull()
    }

    @Test
    fun extractFields_breakList_handlesTrickyFormats() {
        // Two 12-digit numbers: pick the one next to the UPI Ref label
        val twoNumbers = "Customer ID 998877665544 Rs 450 debited via UPI. UPI Ref 112233445566."
        assertThat(FieldExtractors.extractUpiRef(twoNumbers)).isEqualTo("112233445566")

        // Trailing period on amount ("Rs 250.")
        val trailingDot = "Paid Rs 250. via UPI to tea@upi"
        assertThat(FieldExtractors.extractAmount(trailingDot)).isEqualTo(Money(25_000L))

        // Rupee symbol ₹ and balance BEFORE spend amount
        val balBefore = "Avl Bal ₹99,000.00; ₹120.50 debited via UPI to metro@upi"
        assertThat(FieldExtractors.extractAmount(balBefore)).isEqualTo(Money(12_050L))

        // Missing reference and missing account number
        val minimal = "Paid ₹75 via UPI to chai@okicici"
        assertThat(FieldExtractors.extractAmount(minimal)).isEqualTo(Money(7_500L))
        assertThat(FieldExtractors.extractUpiRef(minimal)).isNull()
        assertThat(FieldExtractors.extractAccountLast4(minimal)).isNull()
    }
}
