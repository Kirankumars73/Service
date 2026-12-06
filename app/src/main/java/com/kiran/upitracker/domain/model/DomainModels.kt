package com.kiran.upitracker.domain.model

enum class Direction {
    DEBIT,
    CREDIT,
}

enum class Source {
    SMS,
    NOTIFICATION,
    MANUAL,
}

enum class RawStatus {
    PARSED,
    NEEDS_REVIEW,
    IGNORED,
}

data class ParsedTxn(
    val upiRef: String?,
    val amount: Money,
    val direction: Direction,
    val payeeName: String?,
    val payeeVpa: String?,
    val accountLast4: String?,
    val occurredAt: Long,
)

sealed interface MessageKind {
    data object UpiDebit : MessageKind
    data object UpiCredit : MessageKind
    data object Otp : MessageKind
    data object Mandate : MessageKind
    data object Failed : MessageKind
    data object Request : MessageKind
    data object Other : MessageKind
}

sealed interface IngestResult {
    data class Saved(val transactionId: Long) : IngestResult
    data object Duplicate : IngestResult
    data class Ignored(val reason: String) : IngestResult
    data class NeedsReview(val rawMessageId: Long, val reason: String) : IngestResult
    data object NotBank : IngestResult
}

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT,
}
