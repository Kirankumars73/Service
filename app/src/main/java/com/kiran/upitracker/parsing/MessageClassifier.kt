package com.kiran.upitracker.parsing

import com.kiran.upitracker.domain.model.MessageKind
import javax.inject.Inject
import javax.inject.Singleton

interface MessageClassifier {
    fun classify(body: String): MessageKind
}

@Singleton
class DefaultMessageClassifier @Inject constructor() : MessageClassifier {

    override fun classify(body: String): MessageKind {
        val normalized = body.trim().replace(Regex("\\s+"), " ")
        if (normalized.isEmpty()) return MessageKind.Other
        val lower = normalized.lowercase()

        // 1. Mandate, Failed, and Request notices take precedence even if they mention UPI + amount + "debited"
        if (MANDATE_KEYWORDS.any { lower.contains(it) }) return MessageKind.Mandate
        if (FAILED_KEYWORDS.any { lower.contains(it) }) return MessageKind.Failed
        if (REQUEST_KEYWORDS.any { lower.contains(it) }) return MessageKind.Request

        // 2. Strong OTP phrasing (always OTP, even if it mentions an amount and UPI)
        val hasStrongOtp = STRONG_OTP_REGEX.containsMatchIn(lower)
        if (hasStrongOtp) return MessageKind.Otp

        val hasAmount = AMOUNT_REGEX.containsMatchIn(normalized)
        val hasUpi = UPI_WORD_REGEX.containsMatchIn(lower)
        val hasDebitWord = DEBIT_WORD_REGEX.containsMatchIn(lower)
        val hasCreditWord = CREDIT_WORD_REGEX.containsMatchIn(lower)

        // 3. Completed UPI Debit / Credit beats generic fraud warnings like "Never share OTP"
        if (hasAmount && hasUpi && hasDebitWord) {
            return MessageKind.UpiDebit
        }
        if (hasAmount && hasUpi && hasCreditWord) {
            return MessageKind.UpiCredit
        }

        // 4. Generic OTP keywords when not a completed UPI transaction
        if (OTP_KEYWORDS.any { lower.contains(it) }) return MessageKind.Otp

        return MessageKind.Other
    }

    companion object {
        private val MANDATE_KEYWORDS = listOf(
            "will be debited",
            "mandate",
            "autopay",
            "standing instruction",
            "auto-debit",
            "e-mandate",
        )
        private val FAILED_KEYWORDS = listOf(
            "failed",
            "declined",
            "unsuccessful",
            "reversed",
            "reversal",
            "not debited",
        )
        private val REQUEST_KEYWORDS = listOf(
            "collect request",
            "requested money",
            "payment request",
            "has requested",
        )
        private val OTP_KEYWORDS = listOf(
            "otp",
            "one time password",
            "one-time password",
            "do not share",
        )
        private val STRONG_OTP_REGEX = Regex(
            """\b(?:is\s+your\s+otp|otp\s+(?:is|for)|one[\s-]time\s+password|use\s+\d{4,8}\s+to\s+verify)\b""",
            RegexOption.IGNORE_CASE,
        )
        private val AMOUNT_REGEX = Regex(
            """(?:(?:rs\.?|inr|₹)\s*[\d,]+(?:\.\d{1,2})?|\b(?:debited|credited|sent|paid|transferred|received)\s+(?:by|with|for|of)\s+(?:rs\.?|inr|₹)?\s*[\d,]+(?:\.\d{1,2})?)""",
            RegexOption.IGNORE_CASE,
        )
        private val UPI_WORD_REGEX = Regex("""\bupi\b""", RegexOption.IGNORE_CASE)
        private val DEBIT_WORD_REGEX = Regex(
            """\b(?:debited|sent|paid|transferred)\b""",
            RegexOption.IGNORE_CASE,
        )
        private val CREDIT_WORD_REGEX = Regex(
            """\b(?:credited|received)\b""",
            RegexOption.IGNORE_CASE,
        )
    }
}
