package com.kiran.upitracker.ingestion

import androidx.room.withTransaction
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.dao.RawMessageDao
import com.kiran.upitracker.data.db.dao.TransactionDao
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.Categorizer
import com.kiran.upitracker.domain.DuplicateResolver
import com.kiran.upitracker.domain.model.IngestResult
import com.kiran.upitracker.domain.model.MessageKind
import com.kiran.upitracker.domain.model.RawStatus
import com.kiran.upitracker.domain.model.Source
import com.kiran.upitracker.parsing.BankSenderFilter
import com.kiran.upitracker.parsing.MessageClassifier
import com.kiran.upitracker.parsing.ParserRegistry
import com.kiran.upitracker.util.HashUtil
import com.kiran.upitracker.util.SafeLogger
import javax.inject.Inject
import javax.inject.Singleton

interface SmsIngestionService {
    suspend fun ingest(sender: String, body: String, receivedAt: Long): IngestResult
}

@Singleton
class DefaultSmsIngestionService @Inject constructor(
    private val db: AppDatabase,
    private val transactionDao: TransactionDao,
    private val rawMessageDao: RawMessageDao,
    private val bankSenderFilter: BankSenderFilter,
    private val messageClassifier: MessageClassifier,
    private val parserRegistry: ParserRegistry,
    private val duplicateResolver: DuplicateResolver,
    private val categorizer: Categorizer,
    private val settingsStore: SettingsStore,
    private val ingestionLogStore: IngestionLogStore,
) : SmsIngestionService {

    private class DuplicateRaceException : RuntimeException()

    override suspend fun ingest(sender: String, body: String, receivedAt: Long): IngestResult {
        val normalized = HashUtil.normalizeBody(body)
        if (normalized.isEmpty()) {
            ingestionLogStore.record("NONE", "NotBank", "Empty body", receivedAt)
            return IngestResult.NotBank
        }

        val bankCode = bankSenderFilter.resolveBankCode(sender)
        if (bankCode == null) {
            ingestionLogStore.record("NONE", "NotBank", "Sender not allowlisted", receivedAt)
            return IngestResult.NotBank
        }

        val bodyHash = HashUtil.bodyHash(sender, receivedAt, normalized)
        if (rawMessageDao.existsByBodyHash(bodyHash)) {
            ingestionLogStore.record(bankCode, "Duplicate", "Body hash already seen", receivedAt)
            return IngestResult.Duplicate
        }

        val kind = messageClassifier.classify(normalized)
        val ignoredReason: String? = when (kind) {
            MessageKind.Otp -> "OTP"
            MessageKind.Mandate -> "Mandate"
            MessageKind.Failed -> "Failed"
            MessageKind.Request -> "Request"
            MessageKind.Other -> "Other"
            MessageKind.UpiCredit -> {
                val showCredits = settingsStore.snapshot().showCredits
                if (showCredits) null else "Credit (disabled)"
            }
            MessageKind.UpiDebit -> null
        }

        if (ignoredReason != null) {
            // Privacy invariant: IGNORED raw messages store hash only, never message text.
            val rowId = rawMessageDao.insert(
                RawMessageEntity(
                    sender = sender.trim(),
                    bankCode = bankCode,
                    body = null,
                    bodyHash = bodyHash,
                    receivedAt = receivedAt,
                    status = RawStatus.IGNORED,
                    reason = ignoredReason,
                )
            )
            if (rowId == -1L) {
                ingestionLogStore.record(bankCode, "Duplicate", "Concurrent hash insert", receivedAt)
                return IngestResult.Duplicate
            }
            ingestionLogStore.record(bankCode, "Ignored", ignoredReason, receivedAt)
            return IngestResult.Ignored(ignoredReason)
        }

        val parsed = try {
            parserRegistry.parse(bankCode, normalized, receivedAt, kind)
        } catch (t: Throwable) {
            SafeLogger.w(TAG) { "Parser threw for $bankCode: ${t.javaClass.simpleName}" }
            val reviewId = saveNeedsReview(sender, bankCode, normalized, bodyHash, receivedAt, "Parser error")
            return if (reviewId == -1L) {
                IngestResult.Duplicate
            } else {
                ingestionLogStore.record(bankCode, "NeedsReview", "Parser error", receivedAt)
                IngestResult.NeedsReview(reviewId, "Parser error")
            }
        }

        if (parsed == null) {
            val reason = "Couldn't read the amount"
            val reviewId = saveNeedsReview(sender, bankCode, normalized, bodyHash, receivedAt, reason)
            return if (reviewId == -1L) {
                IngestResult.Duplicate
            } else {
                ingestionLogStore.record(bankCode, "NeedsReview", reason, receivedAt)
                IngestResult.NeedsReview(reviewId, reason)
            }
        }

        if (duplicateResolver.isDuplicate(parsed, bankCode)) {
            ingestionLogStore.record(bankCode, "Duplicate", "Matched existing transaction", receivedAt)
            return IngestResult.Duplicate
        }

        val categoryId = categorizer.categoryFor(parsed.payeeName, parsed.payeeVpa)
        val dedupeKey = HashUtil.computeDedupeKey(
            bankCode = bankCode,
            accountLast4 = parsed.accountLast4,
            amountPaise = parsed.amount.paise,
            occurredAt = parsed.occurredAt,
            payeeName = parsed.payeeName,
            payeeVpa = parsed.payeeVpa,
            upiRef = parsed.upiRef,
        )
        val now = System.currentTimeMillis()

        return try {
            val savedTxnId = db.withTransaction {
                val rawId = rawMessageDao.insert(
                    RawMessageEntity(
                        sender = sender.trim(),
                        bankCode = bankCode,
                        body = normalized,
                        bodyHash = bodyHash,
                        receivedAt = receivedAt,
                        status = RawStatus.PARSED,
                        reason = null,
                    )
                )
                if (rawId == -1L) throw DuplicateRaceException()

                val txnId = transactionDao.insert(
                    TransactionEntity(
                        upiRef = parsed.upiRef,
                        dedupeKey = dedupeKey,
                        amountPaise = parsed.amount.paise,
                        direction = parsed.direction,
                        payeeName = parsed.payeeName,
                        payeeVpa = parsed.payeeVpa,
                        bankCode = bankCode,
                        accountLast4 = parsed.accountLast4,
                        categoryId = categoryId,
                        occurredAt = parsed.occurredAt,
                        source = Source.SMS,
                        rawMessageId = rawId,
                        note = null,
                        userEdited = false,
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                if (txnId == -1L) throw DuplicateRaceException()
                txnId
            }
            ingestionLogStore.record(bankCode, "Saved", kind::class.simpleName.orEmpty(), receivedAt)
            IngestResult.Saved(savedTxnId)
        } catch (_: DuplicateRaceException) {
            ingestionLogStore.record(bankCode, "Duplicate", "Concurrent transaction insert", receivedAt)
            IngestResult.Duplicate
        }
    }

    private suspend fun saveNeedsReview(
        sender: String,
        bankCode: String,
        normalized: String,
        bodyHash: String,
        receivedAt: Long,
        reason: String,
    ): Long {
        return rawMessageDao.insert(
            RawMessageEntity(
                sender = sender.trim(),
                bankCode = bankCode,
                body = normalized,
                bodyHash = bodyHash,
                receivedAt = receivedAt,
                status = RawStatus.NEEDS_REVIEW,
                reason = reason,
            )
        )
    }

    companion object {
        private const val TAG = "SmsIngestionService"
    }
}
