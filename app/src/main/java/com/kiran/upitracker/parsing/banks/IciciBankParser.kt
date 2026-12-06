package com.kiran.upitracker.parsing.banks

import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.ParsedTxn
import com.kiran.upitracker.parsing.BankParser
import com.kiran.upitracker.parsing.FieldExtractors
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Parser for ICICI Bank UPI alerts (ICICIB).
 * Handles "ICICI Bank Acct XX1234 debited for Rs 250.00 on 05-Dec-26; Swiggy credited. UPI:123456789012."
 */
@Singleton
class IciciBankParser @Inject constructor() : BankParser {
    override val bankCodes: Set<String> = setOf("ICICIB")

    private val iciciPayeeRegex = Regex(
        """(?i);\s*([A-Za-z0-9&.'\- ]{2,48}?)\s+(?:credited|debited)\b"""
    )
    private val iciciUpiColonRegex = Regex("""(?i)\bupi\s*:\s*(\d{12})\b""")

    override fun parse(body: String, receivedAt: Long, direction: Direction): ParsedTxn? {
        val amount = FieldExtractors.extractAmount(body) ?: return null
        if (amount.paise <= 0L) return null
        val upiRef = FieldExtractors.extractUpiRef(body)
            ?: iciciUpiColonRegex.find(body)?.groupValues?.getOrNull(1)
        val accountLast4 = FieldExtractors.extractAccountLast4(body)
        val payeeVpa = FieldExtractors.extractPayeeVpa(body)
        val payeeName = iciciPayeeRegex.find(body)?.groupValues?.getOrNull(1)?.trim()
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
