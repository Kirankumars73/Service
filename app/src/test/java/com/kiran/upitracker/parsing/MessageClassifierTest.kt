package com.kiran.upitracker.parsing

import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.domain.model.MessageKind
import org.junit.Test

class MessageClassifierTest {

    private val classifier = DefaultMessageClassifier()

    @Test
    fun classify_pass1Cases_matchSpec() {
        assertThat(classifier.classify("123456 is your OTP. Do not share.")).isEqualTo(MessageKind.Otp)
        assertThat(
            classifier.classify("Rs 250.00 debited from A/c XX1234 to VPA shop@upi. UPI Ref 123456789012")
        ).isEqualTo(MessageKind.UpiDebit)
        assertThat(
            classifier.classify("Rs 500.00 credited to A/c XX1234 from VPA friend@upi. UPI Ref 123456789013")
        ).isEqualTo(MessageKind.UpiCredit)
        assertThat(
            classifier.classify("Your UPI mandate of Rs 199 will be debited on 07-12-26")
        ).isEqualTo(MessageKind.Mandate)
        assertThat(
            classifier.classify("UPI payment of Rs 250 failed. Amount not debited.")
        ).isEqualTo(MessageKind.Failed)
        assertThat(
            classifier.classify("Collect request of Rs 300 from abc@upi. Approve in your UPI app.")
        ).isEqualTo(MessageKind.Request)
        assertThat(
            classifier.classify("Get cashback of Rs 100 on your next UPI payment!")
        ).isEqualTo(MessageKind.Other)
        assertThat(
            classifier.classify("Rs 80 debited from A/c XX1234. Not you? Call 1800...")
        ).isEqualTo(MessageKind.Other)
    }

    @Test
    fun classify_breakList_handlesMixedSignalsCorrectly() {
        // Both debited from and credited to in the same sentence => UpiDebit
        assertThat(
            classifier.classify("Rs 250.00 debited from A/c XX1234 and credited to VPA shop@upi via UPI.")
        ).isEqualTo(MessageKind.UpiDebit)

        // Fraud warning mentioning "OTP" inside a completed UPI debit => still UpiDebit
        assertThat(
            classifier.classify("Rs 250.00 debited via UPI to shop@upi. Never share OTP or PIN with anyone.")
        ).isEqualTo(MessageKind.UpiDebit)

        // Actual OTP that also mentions UPI and amount => Otp
        assertThat(
            classifier.classify("482913 is your OTP for UPI transaction of Rs 500. Do not share.")
        ).isEqualTo(MessageKind.Otp)

        // "use XXXXXX to verify" => Otp
        assertThat(classifier.classify("use 482913 to verify")).isEqualTo(MessageKind.Otp)

        // Mixed case and extra whitespace + Avl Bal
        assertThat(
            classifier.classify("  INR   1,250.50   SENT  via   uPi   to   cafe@okaxis.   Avl Bal INR 9,000.00 ")
        ).isEqualTo(MessageKind.UpiDebit)
    }
}
