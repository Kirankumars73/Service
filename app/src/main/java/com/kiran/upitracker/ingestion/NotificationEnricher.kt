package com.kiran.upitracker.ingestion

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.kiran.upitracker.data.db.dao.TransactionDao
import com.kiran.upitracker.domain.Categorizer
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.util.SafeLogger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class EnrichedNotificationPayee(
    val amount: Money,
    val payeeName: String,
)

object GPayNotificationParser {
    const val GPAY_PACKAGE = "com.google.android.apps.nbu.paisa.user"

    private val PAYMENT_PATTERN = Regex(
        """(?is)\b(?:you\s+)?(?:paid|sent)\s+(?:₹|Rs\.?|INR)\s*([\d,]+(?:\.\d{1,2})?)\s+to\s+([^\r\n•|]+?)(?:\s+(?:via|using|from|on)\b|[.\-!(]|$)"""
    )

    fun parse(title: String?, text: String?): EnrichedNotificationPayee? {
        val candidates = listOfNotNull(
            title?.trim()?.takeIf { it.isNotEmpty() },
            text?.trim()?.takeIf { it.isNotEmpty() },
            listOfNotNull(title?.trim(), text?.trim())
                .filter { it.isNotEmpty() }
                .joinToString(" ")
                .takeIf { it.isNotEmpty() },
        )
        for (candidate in candidates) {
            val match = PAYMENT_PATTERN.find(candidate) ?: continue
            val amount = Money.parse(match.groupValues[1]) ?: continue
            if (amount.paise <= 0L) continue
            val payee = match.groupValues[2].trim().trimEnd('.', ',', ':', ';')
            if (payee.length < 2 || payee.equals("you", ignoreCase = true)) continue
            return EnrichedNotificationPayee(amount = amount, payeeName = payee)
        }
        return null
    }
}

@Singleton
class NotificationEnrichmentProcessor @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categorizer: Categorizer,
) {
    /**
     * Matches a GPay payment notification to an existing SMS-derived transaction with the same
     * amount within +/-5 minutes and fills in missing payeeName (and category if uncategorized).
     * Never creates a transaction on its own.
     */
    suspend fun enrichFromNotification(
        packageName: String,
        title: String?,
        text: String?,
        postedAtMs: Long,
    ): Long? {
        if (packageName != GPayNotificationParser.GPAY_PACKAGE) return null
        val parsed = GPayNotificationParser.parse(title, text) ?: return null

        val candidate = transactionDao.findCandidateForEnrichment(
            amountPaise = parsed.amount.paise,
            fromMs = postedAtMs - MATCH_WINDOW_MS,
            toMs = postedAtMs + MATCH_WINDOW_MS,
            targetMs = postedAtMs,
        ) ?: return null

        val resolvedCategoryId = candidate.categoryId
            ?: categorizer.categoryFor(parsed.payeeName, candidate.payeeVpa)

        transactionDao.update(
            candidate.copy(
                payeeName = parsed.payeeName,
                categoryId = resolvedCategoryId,
                updatedAt = System.currentTimeMillis(),
            )
        )
        SafeLogger.d(TAG) { "Enriched transaction id=${candidate.id}" }
        return candidate.id
    }

    companion object {
        const val MATCH_WINDOW_MS = 5 * 60_000L
        private const val TAG = "NotificationEnricher"
    }
}

@AndroidEntryPoint
class NotificationEnricher : NotificationListenerService() {

    @Inject
    lateinit var processor: NotificationEnrichmentProcessor

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        val packageName = sbn.packageName ?: return
        if (packageName != GPayNotificationParser.GPAY_PACKAGE) return

        val extras = notification.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val postTime = sbn.postTime

        scope.launch {
            runCatching {
                processor.enrichFromNotification(
                    packageName = packageName,
                    title = title,
                    text = text,
                    postedAtMs = postTime,
                )
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
