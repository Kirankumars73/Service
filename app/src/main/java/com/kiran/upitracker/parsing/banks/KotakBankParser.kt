package com.kiran.upitracker.parsing.banks

import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.ParsedTxn
import com.kiran.upitracker.parsing.BankParser
import com.kiran.upitracker.parsing.FieldExtractors
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Parser for Kotak Mahindra Bank UPI alerts (KOTAKB).
 */
@Singleton
class KotakBankParser @Inject constructor() : BankParser {
    override val bankCodes: Set<String> = setOf("KOTAKB")

    private val kotakVpaRegex = Regex(
        """(?i)\b(?:to|from)\s+([a-zA-Z0-9._\-]{2,}@[a-zA-Z0-9]{2,})"""
    )

    override fun parse(body: String, receivedAt: Long, direction: Direction): ParsedTxn? {
        val amount = FieldExtractors.extractAmount(body) ?: return null
        if (amount.paise <= 0L) return null
        val upiRef = FieldExtractors.extractUpiRef(body)
        val accountLast4 = FieldExtractors.extractAccountLast4(body)
        val payeeVpa = kotakVpaRegex.find(body)?.groupValues?.getOrNull(1)
            ?: FieldExtractors.extractPayeeVpa(body)
        val payeeName = FieldExtractors.extractPayeeName(body, payeeVpa)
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
