package com.kiran.upitracker.parsing.banks

import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.ParsedTxn
import com.kiran.upitracker.parsing.BankParser
import com.kiran.upitracker.parsing.FieldExtractors
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Parser for HDFC Bank UPI SMS alerts (sender header HDFCBK).
 * Handles multi-line "Sent Rs.X From HDFC Bank A/C *XXXX To <Payee> On dd/MM/yy Ref XXXXXXXXXXXX"
 * as well as "Rs.X debited from a/c **XXXX to VPA <vpa> (<name>)" variants.
 */
@Singleton
class HdfcBankParser @Inject constructor() : BankParser {
    override val bankCodes: Set<String> = setOf("HDFCBK")

    private val toLineRegex = Regex("""(?im)^\s*to\s+(.+?)\s*$""")
    private val fromLineRegex = Regex("""(?im)^\s*from\s+(.+?)\s*$""")
    private val accountLineRegex = Regex("""(?i)^(?:hdfc\b|a/?c\b|acct\b|account\b|\*+\d)""")

    override fun parse(body: String, receivedAt: Long, direction: Direction): ParsedTxn? {
        val amount = FieldExtractors.extractAmount(body) ?: return null
        if (amount.paise <= 0L) return null
        val upiRef = FieldExtractors.extractUpiRef(body)
        val accountLast4 = FieldExtractors.extractAccountLast4(body)
        val payeeVpa = FieldExtractors.extractPayeeVpa(body)
        val lineRegex = if (direction == Direction.CREDIT) fromLineRegex else toLineRegex
        val linePayee = lineRegex.findAll(body)
            .map { it.groupValues[1].trim() }
            .firstOrNull { candidate ->
                candidate.isNotBlank() &&
                    !candidate.contains("@") &&
                    !accountLineRegex.containsMatchIn(candidate)
            }
        val payeeName = linePayee ?: FieldExtractors.extractPayeeName(body, payeeVpa)
        val occurredAt = FieldExtractors.extractOccurredAt(body, receivedAt)
        return ParsedTxn(
            upiRef = upiRef,
            amount = amount,
            direction = direction,
            payeeName = payeeName?.trim(),
            payeeVpa = payeeVpa,
            accountLast4 = accountLast4,
            occurredAt = occurredAt,
        )
    }
}
