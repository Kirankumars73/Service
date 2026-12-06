package com.kiran.upitracker.ingestion

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.model.IngestResult
import com.kiran.upitracker.parsing.BankSenderFilter
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

data class SmsInboxItem(
    val sender: String,
    val body: String,
    val receivedAt: Long,
)

interface SmsInboxReader {
    fun countSince(sinceMillis: Long): Int
    fun readBatch(sinceMillis: Long, offset: Int, limit: Int): List<SmsInboxItem>
}

@Singleton
class ContentResolverSmsInboxReader @Inject constructor(
    @ApplicationContext private val context: Context,
) : SmsInboxReader {

    override fun countSince(sinceMillis: Long): Int {
        val cursor = context.contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(Telephony.Sms._ID),
            "${Telephony.Sms.DATE} >= ?",
            arrayOf(sinceMillis.toString()),
            null,
        ) ?: return 0
        return cursor.use { it.count }
    }

    override fun readBatch(sinceMillis: Long, offset: Int, limit: Int): List<SmsInboxItem> {
        val projection = arrayOf(
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
        )
        val cursor = context.contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            projection,
            "${Telephony.Sms.DATE} >= ?",
            arrayOf(sinceMillis.toString()),
            "${Telephony.Sms.DATE} ASC LIMIT $limit OFFSET $offset",
        ) ?: return emptyList()

        val items = mutableListOf<SmsInboxItem>()
        cursor.use { c ->
            val addrIdx = c.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIdx = c.getColumnIndex(Telephony.Sms.BODY)
            val dateIdx = c.getColumnIndex(Telephony.Sms.DATE)
            while (c.moveToNext()) {
                val sender = if (addrIdx >= 0) c.getString(addrIdx).orEmpty() else ""
                val body = if (bodyIdx >= 0) c.getString(bodyIdx).orEmpty() else ""
                val date = if (dateIdx >= 0) c.getLong(dateIdx) else 0L
                if (sender.isNotBlank() && body.isNotBlank()) {
                    items += SmsInboxItem(sender, body, date)
                }
            }
        }
        return items
    }
}

data class BackfillSummary(
    val scanned: Int,
    val saved: Int,
    val needsReview: Int,
    val permissionMissing: Boolean = false,
)

class BackfillProcessor @Inject constructor(
    private val smsInboxReader: SmsInboxReader,
    private val bankSenderFilter: BankSenderFilter,
    private val ingestionService: SmsIngestionService,
    private val settingsStore: SettingsStore,
) {
    suspend fun run(
        days: Int,
        nowMillis: Long,
        hasReadSmsPermission: Boolean,
        isCancelled: () -> Boolean = { false },
        onProgress: suspend (processed: Int, total: Int, saved: Int) -> Unit = { _, _, _ -> },
    ): BackfillSummary {
        if (!hasReadSmsPermission) {
            return BackfillSummary(scanned = 0, saved = 0, needsReview = 0, permissionMissing = true)
        }
        bankSenderFilter.refresh()
        val sinceMillis = nowMillis - TimeUnit.DAYS.toMillis(days.coerceAtLeast(1).toLong())
        val total = smsInboxReader.countSince(sinceMillis)
        var offset = 0
        var scanned = 0
        var saved = 0
        var needsReview = 0

        while (true) {
            if (isCancelled()) break
            val batch = smsInboxReader.readBatch(sinceMillis, offset, BATCH_SIZE)
            if (batch.isEmpty()) break

            for (item in batch) {
                if (isCancelled()) break
                scanned++
                if (bankSenderFilter.bankCodeOf(item.sender) != null) {
                    when (ingestionService.ingest(item.sender, item.body, item.receivedAt)) {
                        is IngestResult.Saved -> saved++
                        is IngestResult.NeedsReview -> needsReview++
                        else -> Unit
                    }
                }
            }

            offset += batch.size
            onProgress(scanned, maxOf(total, scanned), saved)
            if (batch.size < BATCH_SIZE) break
        }

        if (!isCancelled()) {
            settingsStore.setLastBackfillAt(nowMillis)
        }
        return BackfillSummary(scanned = scanned, saved = saved, needsReview = needsReview)
    }

    companion object {
        const val BATCH_SIZE = 200
    }
}

@HiltWorker
class InboxBackfillWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val processor: BackfillProcessor,
    private val settingsStore: SettingsStore,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val hasPermission = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.READ_SMS,
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            return Result.failure(workDataOf(KEY_ERROR to ERROR_PERMISSION_MISSING))
        }

        val defaultDays = settingsStore.snapshot().backfillDays
        val days = inputData.getInt(KEY_DAYS, defaultDays)
        val summary = processor.run(
            days = days,
            nowMillis = System.currentTimeMillis(),
            hasReadSmsPermission = true,
            isCancelled = { isStopped },
            onProgress = { processed, total, saved ->
                setProgress(
                    workDataOf(
                        KEY_PROCESSED to processed,
                        KEY_TOTAL to total,
                        KEY_SAVED to saved,
                    )
                )
            },
        )
        return Result.success(
            workDataOf(
                KEY_PROCESSED to summary.scanned,
                KEY_SAVED to summary.saved,
                KEY_NEEDS_REVIEW to summary.needsReview,
            )
        )
    }

    companion object {
        const val WORK_NAME = "inbox_backfill"
        const val KEY_DAYS = "days"
        const val KEY_PROCESSED = "processed"
        const val KEY_TOTAL = "total"
        const val KEY_SAVED = "saved"
        const val KEY_NEEDS_REVIEW = "needs_review"
        const val KEY_ERROR = "error"
        const val ERROR_PERMISSION_MISSING = "permission_missing"
    }
}

data class BackfillProgress(
    val isRunning: Boolean = false,
    val processed: Int = 0,
    val total: Int = 0,
    val saved: Int = 0,
    val finished: Boolean = false,
    val permissionMissing: Boolean = false,
)

@Singleton
class BackfillScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun startBackfill(days: Int = 30) {
        val req = OneTimeWorkRequestBuilder<InboxBackfillWorker>()
            .setInputData(workDataOf(InboxBackfillWorker.KEY_DAYS to days))
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(InboxBackfillWorker.WORK_NAME, ExistingWorkPolicy.REPLACE, req)
    }

    fun cancelBackfill() {
        WorkManager.getInstance(context).cancelUniqueWork(InboxBackfillWorker.WORK_NAME)
    }

    fun observeProgress(): Flow<BackfillProgress> {
        return WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow(InboxBackfillWorker.WORK_NAME)
            .map { infos ->
                val info = infos.firstOrNull() ?: return@map BackfillProgress()
                when (info.state) {
                    WorkInfo.State.ENQUEUED, WorkInfo.State.RUNNING, WorkInfo.State.BLOCKED -> {
                        BackfillProgress(
                            isRunning = true,
                            processed = info.progress.getInt(InboxBackfillWorker.KEY_PROCESSED, 0),
                            total = info.progress.getInt(InboxBackfillWorker.KEY_TOTAL, 0),
                            saved = info.progress.getInt(InboxBackfillWorker.KEY_SAVED, 0),
                        )
                    }
                    WorkInfo.State.SUCCEEDED -> {
                        BackfillProgress(
                            isRunning = false,
                            processed = info.outputData.getInt(InboxBackfillWorker.KEY_PROCESSED, 0),
                            saved = info.outputData.getInt(InboxBackfillWorker.KEY_SAVED, 0),
                            finished = true,
                        )
                    }
                    WorkInfo.State.FAILED -> {
                        val err = info.outputData.getString(InboxBackfillWorker.KEY_ERROR)
                        BackfillProgress(
                            isRunning = false,
                            finished = true,
                            permissionMissing = err == InboxBackfillWorker.ERROR_PERMISSION_MISSING,
                        )
                    }
                    WorkInfo.State.CANCELLED -> BackfillProgress(isRunning = false)
                }
            }
    }
}
