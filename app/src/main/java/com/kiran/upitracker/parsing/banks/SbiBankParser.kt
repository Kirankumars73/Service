package com.kiran.upitracker.parsing.banks

import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.ParsedTxn
import com.kiran.upitracker.parsing.BankParser
import com.kiran.upitracker.parsing.FieldExtractors
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Parser for State Bank of India UPI alerts (SBIUPI, SBIINB, SBIPSG).
 * Handles "Dear UPI user A/C X1234 debited by 250.00 on date 05Dec26 trf to Swiggy Refno 123456789012"
 * and standard "Rs. X debited ... Ref No XXXXXXXXXXXX".
 */
@Singleton
class SbiBankParser @Inject constructor() : BankParser {
    override val bankCodes: Set<String> = setOf("SBIUPI", "SBIINB", "SBIPSG")

    private val sbiBareAmountRegex = Regex(
        """(?i)(?:debited|credited)\s+(?:by|with)\s+(?:rs\.?|inr|₹)?\s*([\d,]+(?:\.\d{1,2})?)"""
    )
    private val sbiTrfToRegex = Regex(
        """(?i)\btrf\s+(?:to|from)\s+([A-Za-z0-9&.'\- ]{2,48}?)(?=\s+(?:refno|ref\s*no|if\s+not|on\s+date)|\s*$|\.)"""
    )
    private val sbiRefNoRegex = Regex("""(?i)\brefno\s*[:.\-#]?\s*(\d{12})\b""")

    override fun parse(body: String, receivedAt: Long, direction: Direction): ParsedTxn? {
        val amount = FieldExtractors.extractAmount(body)
            ?: sbiBareAmountRegex.find(body)?.groupValues?.getOrNull(1)?.let {
                com.kiran.upitracker.domain.model.Money.parse(it.trimEnd('.'))
            }
            ?: return null
        if (amount.paise <= 0L) return null

        val upiRef = FieldExtractors.extractUpiRef(body)
            ?: sbiRefNoRegex.find(body)?.groupValues?.getOrNull(1)
        val accountLast4 = FieldExtractors.extractAccountLast4(body)
        val payeeVpa = FieldExtractors.extractPayeeVpa(body)
        val payeeName = sbiTrfToRegex.find(body)?.groupValues?.getOrNull(1)?.trim()
            ?: FieldExtractors.extractPayeeName(body, payeeVpa)
        val occurredAt = FieldExtractors.extractOccurredAt(body, receivedAt)

        return ParsedTxn(
            upiRef = upiRef,
            amount = amount,
            direction = direction,
            payeeName = payeeName,
            payeeVpa = payeeVpa,
            accountLast4 = accountLast4,
            occurredAt = occurredAt,
        )
    }
}
