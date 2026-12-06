package com.kiran.upitracker.ingestion

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.kiran.upitracker.domain.model.IngestResult
import com.kiran.upitracker.util.SafeLogger
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

interface IngestWorkScheduler {
    fun enqueue(sender: String, body: String, receivedAt: Long)
}

@Singleton
class WorkManagerIngestScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : IngestWorkScheduler {
    override fun enqueue(sender: String, body: String, receivedAt: Long) {
        val data = workDataOf(
            IngestWorker.KEY_SENDER to sender,
            IngestWorker.KEY_BODY to body,
            IngestWorker.KEY_RECEIVED_AT to receivedAt,
        )
        val request = OneTimeWorkRequestBuilder<IngestWorker>()
            .setInputData(data)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "ingest_${sender.hashCode()}_${receivedAt}",
                ExistingWorkPolicy.KEEP,
                request,
            )
    }
}

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var ingestion: SmsIngestionService

    @Inject
    lateinit var workScheduler: IngestWorkScheduler

    @Inject
    lateinit var paymentTagNotifier: PaymentTagNotifier

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        processIntent(intent, goAsync())
    }

    internal fun processIntent(
        intent: Intent,
        pending: PendingResult?,
        targetScope: CoroutineScope = scope,
    ) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            pending?.finish()
            return
        }
        val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (parts.isNullOrEmpty()) {
            pending?.finish()
            return
        }
        val sender = parts.firstOrNull()?.originatingAddress ?: run {
            pending?.finish()
            return
        }
        val body = parts.joinToString("") { it.messageBody.orEmpty() }
        val receivedAt = parts.first().timestampMillis

        targetScope.launch {
            val startMs = System.currentTimeMillis()
            try {
                withTimeout(8_000L) {
                    val result = ingestion.ingest(sender, body, receivedAt)
                    if (result is IngestResult.Saved) {
                        paymentTagNotifier.notifyIfDebitSaved(result.transactionId)
                    }
                }
                SafeLogger.d(TAG) { "SMS ingested in ${System.currentTimeMillis() - startMs}ms" }
            } catch (t: Throwable) {
                SafeLogger.w(TAG) { "Direct ingestion failed (${t.javaClass.simpleName}), queuing worker" }
                workScheduler.enqueue(sender, body, receivedAt)
            } finally {
                pending?.finish()
            }
        }
    }

    companion object {
        private const val TAG = "SmsReceiver"
    }
}

@HiltWorker
class IngestWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val ingestion: SmsIngestionService,
    private val paymentTagNotifier: PaymentTagNotifier,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val sender = inputData.getString(KEY_SENDER) ?: return Result.failure()
        val body = inputData.getString(KEY_BODY) ?: return Result.failure()
        val receivedAt = inputData.getLong(KEY_RECEIVED_AT, System.currentTimeMillis())

        return try {
            val result = ingestion.ingest(sender, body, receivedAt)
            if (result is IngestResult.Saved) {
                paymentTagNotifier.notifyIfDebitSaved(result.transactionId)
            }
            Result.success()
        } catch (t: Throwable) {
            if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val KEY_SENDER = "sender"
        const val KEY_BODY = "body"
        const val KEY_RECEIVED_AT = "received_at"
        private const val MAX_ATTEMPTS = 5
    }
}
