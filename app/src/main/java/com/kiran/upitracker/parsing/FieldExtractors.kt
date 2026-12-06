package com.kiran.upitracker.parsing

import com.kiran.upitracker.domain.model.Money
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object FieldExtractors {

    private val BALANCE_CLAUSE_REGEX = Regex(
        """(?i)(?:avl\.?\s*bal(?:ance)?|available\s+bal(?:ance)?|clear\s+bal(?:ance)?|bal(?:ance)?)\s*(?:is|:|\-)?\s*(?:rs\.?|inr|₹)?\s*[\d,]+(?:\.\d{1,2})?"""
    )

    private val DIRECTIONAL_AMOUNT_REGEX = Regex(
        """(?i)(?:(?:rs\.?|inr|₹)\s*([\d,]+(?:\.\d{1,2})?)\s*(?:has\s+been\s+|is\s+)?(?:debited|sent|paid|transferred|credited|received)|(?:debited|sent|paid|transferred|credited|received)\s*(?:by|with|for|of)?\s*(?:rs\.?|inr|₹)\s*([\d,]+(?:\.\d{1,2})?))"""
    )

    private val AMOUNT_PATTERN = Regex(
        """(?i)(?:rs\.?|inr|₹)\s*([\d,]+(?:\.\d{1,2})?)"""
    )

    private val LABELED_UPI_REF_REGEX = Regex(
        """(?i)(?:upi\s*ref(?:\s*no\.?)?|ref(?:\s*no\.?)?|rrn|utr|txn\s*ref)\s*[:.\-#]?\s*(\d{12})\b"""
    )

    private val ACCOUNT_LAST4_REGEX = Regex(
        """(?i)(?:a/?c|acct|account)\s*(?:no\.?)?\s*[xX*]*(\d{4})\b"""
    )

    private val VPA_REGEX = Regex("""\b([a-zA-Z0-9._\-]{2,}@[a-zA-Z0-9]{2,})\b""")

    private val PAYEE_PATTERNS = listOf(
        // "to VPA shop@upi (Swiggy)" or "to VPA swiggy@icici"
        Regex("""(?i)\bto\s+vpa\s+[a-zA-Z0-9._\-]+@[a-zA-Z0-9]+\s*\(([^)]+)\)"""),
        // "to Swiggy on" / "paid to Uber India." / "trf to Chai Point Ref"
        Regex("""(?i)\b(?:trf\s+to|paid\s+to|transferred\s+to|sent\s+to|to|towards)\s+(?!vpa\b)(?!a/c\b)([A-Za-z0-9&.'\- ]{2,48}?)(?=\s*(?:\b(?:on|at|via|upi|ref|rrn|avl|bal|not\s+you|from)\b|[.;,\n(]|$))"""),
        // "Info: UPI/123456789012/Swiggy" or "UPI/Swiggy/"
        Regex("""(?i)\binfo\s*:\s*upi/\d{6,16}/([A-Za-z0-9&.'\- ]{2,48}?)(?=[/\n.;,]|$)"""),
        // Credit "from <Name>"
        Regex("""(?i)\bfrom\s+(?!vpa\b)(?!a/c\b)([A-Za-z0-9&.'\- ]{2,48}?)(?=\s*(?:\b(?:on|via|upi|ref|rrn|avl|bal)\b|[.;,\n(]|$))"""),
    )

    private val FULL_DATE_TIME_REGEX = Regex(
        """(\d{2}[-/]\d{2}[-/]\d{2,4})\s+(?:at\s+)?(\d{2}:\d{2}(?::\d{2})?)"""
    )

    private val DATE_FORMATTERS = listOf(
        DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("dd-MM-yy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("dd/MM/yy", Locale.ENGLISH),
    )

    private val TIME_FORMATTERS = listOf(
        DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH),
    )

    fun extractAmount(body: String): Money? {
        // Strip balance phrases so "Avl Bal Rs 12,345.67" is never picked as the spend amount
        val withoutBalance = body.replace(BALANCE_CLAUSE_REGEX, " ")
        if (withoutBalance.isBlank()) return null

        val dirMatch = DIRECTIONAL_AMOUNT_REGEX.find(withoutBalance)
        if (dirMatch != null) {
            val raw = (dirMatch.groupValues[1].ifEmpty { dirMatch.groupValues[2] }).trimEnd('.')
            Money.parse(raw)?.let { return it }
        }

        val match = AMOUNT_PATTERN.find(withoutBalance) ?: return null
        val rawNumber = match.groupValues[1].trimEnd('.')
        return Money.parse(rawNumber)
    }

    fun extractUpiRef(body: String): String? {
        return LABELED_UPI_REF_REGEX.find(body)?.groupValues?.getOrNull(1)
    }

    fun extractAccountLast4(body: String): String? {
        return ACCOUNT_LAST4_REGEX.find(body)?.groupValues?.getOrNull(1)
    }

    fun extractPayeeVpa(body: String): String? {
        return VPA_REGEX.find(body)?.groupValues?.getOrNull(1)
    }

    fun extractPayeeName(body: String, payeeVpa: String?): String? {
        for (pattern in PAYEE_PATTERNS) {
            val candidate = pattern.find(body)?.groupValues?.getOrNull(1)?.trim()
            if (!candidate.isNullOrBlank() && !candidate.contains("@") && !candidate.all { it.isDigit() || it == 'X' || it == '*' }) {
                return candidate
            }
        }
        return payeeVpa?.substringBefore('@')?.takeIf { it.isNotBlank() }
    }

    fun extractOccurredAt(body: String, fallbackReceivedAt: Long, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        val match = FULL_DATE_TIME_REGEX.find(body) ?: return fallbackReceivedAt
        val dateStr = match.groupValues[1]
        val timeStr = match.groupValues[2]
        val date = DATE_FORMATTERS.firstNotNullOfOrNull { fmt ->
            runCatching { LocalDate.parse(dateStr, fmt) }.getOrNull()
        } ?: return fallbackReceivedAt
        val time = TIME_FORMATTERS.firstNotNullOfOrNull { fmt ->
            runCatching { LocalTime.parse(timeStr, fmt) }.getOrNull()
        } ?: return fallbackReceivedAt
        return LocalDateTime.of(date, time).atZone(zoneId).toInstant().toEpochMilli()
    }
}
