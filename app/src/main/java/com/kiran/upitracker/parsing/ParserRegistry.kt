package com.kiran.upitracker.parsing

import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.MessageKind
import com.kiran.upitracker.domain.model.ParsedTxn
import javax.inject.Inject
import javax.inject.Singleton

interface BankParser {
    val bankCodes: Set<String>
    fun parse(body: String, receivedAt: Long, direction: Direction): ParsedTxn?
}

interface ParserRegistry {
    fun parse(bankCode: String, body: String, receivedAt: Long, kind: MessageKind): ParsedTxn?
}

@Singleton
class GenericUpiParser @Inject constructor() {

    fun parse(body: String, receivedAt: Long, direction: Direction): ParsedTxn? {
        val amount = FieldExtractors.extractAmount(body) ?: return null
        if (amount.paise <= 0L) return null
        val upiRef = FieldExtractors.extractUpiRef(body)
        val accountLast4 = FieldExtractors.extractAccountLast4(body)
        val payeeVpa = FieldExtractors.extractPayeeVpa(body)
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

@Singleton
class DefaultParserRegistry @Inject constructor(
    private val bankParsers: Set<@JvmSuppressWildcards BankParser>,
    private val genericUpiParser: GenericUpiParser,
) : ParserRegistry {

    override fun parse(bankCode: String, body: String, receivedAt: Long, kind: MessageKind): ParsedTxn? {
        val direction = when (kind) {
            MessageKind.UpiDebit -> Direction.DEBIT
            MessageKind.UpiCredit -> Direction.CREDIT
            else -> return null
        }
        val normalizedCode = bankCode.uppercase()
        val specific = bankParsers.firstOrNull { normalizedCode in it.bankCodes }
        return specific?.parse(body, receivedAt, direction)
            ?: genericUpiParser.parse(body, receivedAt, direction)
    }
}
