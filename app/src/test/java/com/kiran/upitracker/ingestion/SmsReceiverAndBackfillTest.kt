package com.kiran.upitracker.ingestion

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.settings.AppSettings
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.DefaultCategorizer
import com.kiran.upitracker.domain.DefaultDuplicateResolver
import com.kiran.upitracker.domain.model.ThemeMode
import com.kiran.upitracker.parsing.AllowlistBankSenderFilter
import com.kiran.upitracker.parsing.DefaultMessageClassifier
import com.kiran.upitracker.parsing.DefaultParserRegistry
import com.kiran.upitracker.parsing.GenericUpiParser
import com.kiran.upitracker.parsing.banks.AxisBankParser
import com.kiran.upitracker.parsing.banks.HdfcBankParser
import com.kiran.upitracker.parsing.banks.IciciBankParser
import com.kiran.upitracker.parsing.banks.KotakBankParser
import com.kiran.upitracker.parsing.banks.SbiBankParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
class SmsReceiverAndBackfillTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var settings: InMemorySettingsStore
    private lateinit var ingestionService: DefaultSmsIngestionService

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
        settings = InMemorySettingsStore()
        ingestionService = DefaultSmsIngestionService(
            db = db,
            transactionDao = db.transactionDao(),
            rawMessageDao = db.rawMessageDao(),
            bankSenderFilter = AllowlistBankSenderFilter(db.bankSenderDao()),
            messageClassifier = DefaultMessageClassifier(),
            parserRegistry = DefaultParserRegistry(
                setOf(HdfcBankParser(), SbiBankParser(), IciciBankParser(), AxisBankParser(), KotakBankParser()),
                GenericUpiParser(),
            ),
            duplicateResolver = DefaultDuplicateResolver(db.transactionDao()),
            categorizer = DefaultCategorizer(db.merchantRuleDao()),
            settingsStore = settings,
            ingestionLogStore = IngestionLogStore(),
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun ingestWorker_savesFallbackMessageSuccessfully() = runBlocking {
        val worker = TestListenableWorkerBuilder<IngestWorker>(context)
            .setInputData(
                workDataOf(
                    IngestWorker.KEY_SENDER to "VM-HDFCBK-S",
                    IngestWorker.KEY_BODY to "Rs 310.00 debited from A/c XX1234 via UPI to swiggy@icici. UPI Ref 123123123123",
                    IngestWorker.KEY_RECEIVED_AT to 1_733_400_000_000L,
                )
            )
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ): ListenableWorker {
                    return IngestWorker(
                        appContext = appContext,
                        workerParams = workerParameters,
                        ingestion = ingestionService,
                        paymentTagNotifier = PaymentTagNotifier(appContext, db.transactionDao()),
                    )
                }
            })
            .build()

        val result = worker.doWork()
        assertThat(result).isEqualTo(ListenableWorker.Result.success())
        assertThat(db.transactionDao().getAllSnapshot()).hasSize(1)
    }

    @Test
    fun backfillProcessor_handlesIdempotencyPermissionCancelAndLargeVolume() = runBlocking {
        val now = 1_733_400_000_000L
        val thirtyOneDaysAgo = now - TimeUnit.DAYS.toMillis(31)

        val messages = mutableListOf<SmsInboxItem>()
        // Old message (> 30 days) - must be filtered out by sinceMillis
        messages += SmsInboxItem("VM-HDFCBK-S", "Rs 999.00 debited via UPI. UPI Ref 999999999999", thirtyOneDaysAgo)
        // Non-bank messages
        messages += SmsInboxItem("+919876543210", "Hey want dinner?", now - 1000)
        // Bank OTP
        messages += SmsInboxItem("VM-HDFCBK-S", "123456 is your OTP. Do not share.", now - 2000)
        // 500 valid bank debits
        for (i in 1..500) {
            val ref = (200_000_000_000L + i).toString()
            messages += SmsInboxItem(
                sender = "VM-HDFCBK-S",
                body = "Rs $i.00 debited from A/c XX1234 via UPI to shop$i@upi. UPI Ref $ref",
                receivedAt = now - i * 10_000L,
            )
        }

        val fakeReader = FakeSmsInboxReader(messages)
        val processor = BackfillProcessor(
            smsInboxReader = fakeReader,
            bankSenderFilter = AllowlistBankSenderFilter(db.bankSenderDao()),
            ingestionService = ingestionService,
            settingsStore = settings,
        )

        // Permission denied -> graceful flag, 0 rows
        val denied = processor.run(days = 30, nowMillis = now, hasReadSmsPermission = false)
        assertThat(denied.permissionMissing).isTrue()
        assertThat(db.transactionDao().getAllSnapshot()).isEmpty()

        // Interrupted after 150 items
        var seen = 0
        processor.run(
            days = 30,
            nowMillis = now,
            hasReadSmsPermission = true,
            isCancelled = { seen++ >= 150 },
        )
        val afterPartial = db.transactionDao().getAllSnapshot().size
        assertThat(afterPartial).isGreaterThan(0)
        assertThat(afterPartial).isLessThan(500)

        // Restart uninterrupted -> ends with exact 500 transactions
        val full = processor.run(days = 30, nowMillis = now, hasReadSmsPermission = true)
        assertThat(db.transactionDao().getAllSnapshot()).hasSize(500)
        assertThat(full.permissionMissing).isFalse()

        // Second run adds zero rows (idempotent)
        val secondRun = processor.run(days = 30, nowMillis = now, hasReadSmsPermission = true)
        assertThat(secondRun.saved).isEqualTo(0)
        assertThat(db.transactionDao().getAllSnapshot()).hasSize(500)
    }

    @Test
    fun backfillProcessor_processes10000MessagesInBatchesWithoutOom() = runBlocking {
        val now = 1_733_400_000_000L
        val bulk = (1..10_000).map { i ->
            if (i % 20 == 0) {
                val ref = (300_000_000_000L + i).toString()
                SmsInboxItem("VM-HDFCBK-S", "Rs $i.00 debited via UPI to shop@upi. UPI Ref $ref", now - i * 1000L)
            } else {
                SmsInboxItem("JD-PROMO-P", "Promo message $i", now - i * 1000L)
            }
        }
        val processor = BackfillProcessor(
            smsInboxReader = FakeSmsInboxReader(bulk),
            bankSenderFilter = AllowlistBankSenderFilter(db.bankSenderDao()),
            ingestionService = ingestionService,
            settingsStore = settings,
        )
        val summary = processor.run(days = 30, nowMillis = now, hasReadSmsPermission = true)
        assertThat(summary.scanned).isEqualTo(10_000)
        assertThat(summary.saved).isEqualTo(500)
    }

    private class FakeSmsInboxReader(private val all: List<SmsInboxItem>) : SmsInboxReader {
        override fun countSince(sinceMillis: Long): Int = all.count { it.receivedAt >= sinceMillis }
        override fun readBatch(sinceMillis: Long, offset: Int, limit: Int): List<SmsInboxItem> {
            return all.filter { it.receivedAt >= sinceMillis }
                .sortedBy { it.receivedAt }
                .drop(offset)
                .take(limit)
        }
    }

    private class InMemorySettingsStore : SettingsStore {
        private val state = MutableStateFlow(AppSettings())
        override val settings: Flow<AppSettings> = state
        override suspend fun snapshot(): AppSettings = state.value
        override suspend fun setThemeMode(mode: ThemeMode) { state.value = state.value.copy(themeMode = mode) }
        override suspend fun setReduceTransparency(enabled: Boolean) { state.value = state.value.copy(reduceTransparency = enabled) }
        override suspend fun setOnboardingDone(done: Boolean) { state.value = state.value.copy(onboardingDone = done) }
        override suspend fun setLastBackfillAt(epochMillis: Long) { state.value = state.value.copy(lastBackfillAt = epochMillis) }
        override suspend fun setBackfillDays(days: Int) { state.value = state.value.copy(backfillDays = days) }
        override suspend fun setShowCredits(show: Boolean) { state.value = state.value.copy(showCredits = show) }
        override suspend fun clearAll() { state.value = AppSettings() }
    }
}
