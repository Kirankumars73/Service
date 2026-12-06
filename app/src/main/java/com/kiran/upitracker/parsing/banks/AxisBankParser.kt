package com.kiran.upitracker.parsing.banks

import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.ParsedTxn
import com.kiran.upitracker.parsing.BankParser
import com.kiran.upitracker.parsing.FieldExtractors
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Parser for Axis Bank UPI alerts (AXISBK).
 * Handles multi-line "INR 250.00 debited from A/c no. XX1234 ... Info-UPI/123456789012/Swiggy"
 */
@Singleton
class AxisBankParser @Inject constructor() : BankParser {
    override val bankCodes: Set<String> = setOf("AXISBK")

    private val axisInfoRegex = Regex(
        """(?i)\b(?:info[-:\s]+)?upi/p2[am]/(\d{12})/([A-Za-z0-9&'\- ]{2,48}?)(?=\s*(?:[.;/\n]|$))|\b(?:info[-:\s]+)?upi/(\d{12})/([A-Za-z0-9&'\- ]{2,48}?)(?=\s*(?:[.;/\n]|$))"""
    )

    override fun parse(body: String, receivedAt: Long, direction: Direction): ParsedTxn? {
        val amount = FieldExtractors.extractAmount(body) ?: return null
        if (amount.paise <= 0L) return null
        val infoMatch = axisInfoRegex.find(body)
        val infoRef = infoMatch?.let { it.groupValues[1].ifEmpty { it.groupValues[3] } }?.takeIf { it.isNotBlank() }
        val infoPayee = infoMatch?.let { it.groupValues[2].ifEmpty { it.groupValues[4] } }?.trim()?.takeIf { it.isNotBlank() }
        val upiRef = FieldExtractors.extractUpiRef(body) ?: infoRef
        val accountLast4 = FieldExtractors.extractAccountLast4(body)
        val payeeVpa = FieldExtractors.extractPayeeVpa(body)
        val payeeName = infoPayee ?: FieldExtractors.extractPayeeName(body, payeeVpa)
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
