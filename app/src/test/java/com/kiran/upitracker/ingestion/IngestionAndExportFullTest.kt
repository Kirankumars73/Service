package com.kiran.upitracker.ingestion

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Telephony
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.dao.TransactionDao
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.data.settings.AppSettings
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.DefaultCategorizer
import com.kiran.upitracker.domain.DefaultDuplicateResolver
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.IngestResult
import com.kiran.upitracker.domain.model.Source
import com.kiran.upitracker.domain.model.ThemeMode
import com.kiran.upitracker.export.CsvExporter
import com.kiran.upitracker.parsing.AllowlistBankSenderFilter
import com.kiran.upitracker.parsing.DefaultMessageClassifier
import com.kiran.upitracker.parsing.DefaultParserRegistry
import com.kiran.upitracker.parsing.GenericUpiParser
import com.kiran.upitracker.parsing.banks.AxisBankParser
import com.kiran.upitracker.parsing.banks.HdfcBankParser
import com.kiran.upitracker.parsing.banks.IciciBankParser
import com.kiran.upitracker.parsing.banks.KotakBankParser
import com.kiran.upitracker.parsing.banks.SbiBankParser
import io.mockk.coEvery
import io.mockk.spyk
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
class IngestionAndExportFullTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var context: Application
    private lateinit var db: AppDatabase
    private lateinit var settings: FakeSettingsStore
    private lateinit var logStore: IngestionLogStore
    private lateinit var service: DefaultSmsIngestionService

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
        settings = FakeSettingsStore()
        logStore = IngestionLogStore()
        service = DefaultSmsIngestionService(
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
            ingestionLogStore = logStore,
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun smsIngestionService_rollsBackRawMessageWhenTransactionInsertThrows() = runBlocking {
        val failingTxnDao: TransactionDao = spyk(db.transactionDao())
        coEvery { failingTxnDao.insert(any()) } throws IllegalStateException("disk full")

        val svc = DefaultSmsIngestionService(
            db = db,
            transactionDao = failingTxnDao,
            rawMessageDao = db.rawMessageDao(),
            bankSenderFilter = AllowlistBankSenderFilter(db.bankSenderDao()),
            messageClassifier = DefaultMessageClassifier(),
            parserRegistry = DefaultParserRegistry(setOf(HdfcBankParser()), GenericUpiParser()),
            duplicateResolver = DefaultDuplicateResolver(db.transactionDao()),
            categorizer = DefaultCategorizer(db.merchantRuleDao()),
            settingsStore = settings,
            ingestionLogStore = logStore,
        )

        var threw = false
        try {
            svc.ingest(
                "VM-HDFCBK-S",
                "Rs 250.00 debited from A/c XX1234 via UPI to swiggy@icici. UPI Ref 111122223333",
                1_733_400_000_000L,
            )
        } catch (_: IllegalStateException) {
            threw = true
        }
        assertThat(threw).isTrue()
        // Nothing half-saved in raw_messages or transactions
        val c = db.openHelper.readableDatabase.query("SELECT COUNT(*) FROM raw_messages")
        c.use {
            assertThat(it.moveToFirst()).isTrue()
            assertThat(it.getInt(0)).isEqualTo(0)
        }
        assertThat(db.transactionDao().getAllSnapshot()).isEmpty()
    }

    @Test
    fun ingestionLogStore_capsAt50EntriesAndClears() {
        repeat(60) { i ->
            logStore.record("HDFCBK", "Saved", "reason $i", 1000L + i)
        }
        assertThat(logStore.entries.value).hasSize(50)
        assertThat(logStore.entries.value.first().reason).isEqualTo("reason 59")
        logStore.clear()
        assertThat(logStore.entries.value).isEmpty()
    }

    @Test
    fun smsReceiver_handlesMultipartPduNonBankAndErrorFallback() = runBlocking {
        val scheduled = mutableListOf<Triple<String, String, Long>>()
        val fakeScheduler = object : IngestWorkScheduler {
            override fun enqueue(sender: String, body: String, receivedAt: Long) {
                scheduled += Triple(sender, body, receivedAt)
            }
        }
        val notifier = PaymentTagNotifier(context, db.transactionDao())

        val receiver = SmsReceiver().apply {
            ingestion = service
            workScheduler = fakeScheduler
            paymentTagNotifier = notifier
        }

        // Hilt onReceive runs cleanly on non-SMS intent without touching DB
        receiver.onReceive(context, Intent("com.example.OTHER"))

        // Re-bind test dependencies after Hilt injection to validate receiver logic against in-memory DB
        receiver.ingestion = service
        receiver.workScheduler = fakeScheduler
        receiver.paymentTagNotifier = notifier

        // Multi-part bank SMS (2 PDUs) produces exactly 1 transaction
        val pduPart1 = buildGsmDeliverPdu("VM-HDFCBK-S", "Rs 275.00 debited from A/c XX1234 ")
        val pduPart2 = buildGsmDeliverPdu("VM-HDFCBK-S", "to VPA swiggy@icici via UPI. UPI Ref 777788889999")
        val bankIntent = Intent(Telephony.Sms.Intents.SMS_RECEIVED_ACTION).apply {
            putExtra("format", "3gpp")
            putExtra("pdus", arrayOf(pduPart1, pduPart2))
        }
        val decoded = Telephony.Sms.Intents.getMessagesFromIntent(bankIntent)
        assertThat(decoded).hasLength(2)
        assertThat(decoded[0].originatingAddress).isEqualTo("VM-HDFCBK-S")
        assertThat(decoded[0].messageBody + decoded[1].messageBody)
            .isEqualTo("Rs 275.00 debited from A/c XX1234 to VPA swiggy@icici via UPI. UPI Ref 777788889999")

        receiver.processIntent(bankIntent, pending = null, targetScope = this)
        // Wait briefly for coroutine
        var attempts = 0
        while (logStore.entries.value.isEmpty() && scheduled.isEmpty() && attempts++ < 150) {
            delay(20)
        }
        assertThat(scheduled).isEmpty()
        assertThat(logStore.entries.value.map { "${it.bankCode}:${it.outcome}:${it.reason}" })
            .contains("HDFCBK:Saved:UpiDebit")
        val saved = db.transactionDao().getAllSnapshot()
        assertThat(saved).hasSize(1)
        assertThat(saved.first().amountPaise).isEqualTo(27_500L)
        assertThat(saved.first().upiRef).isEqualTo("777788889999")

        // Non-bank sender creates nothing
        val nonBankPdu = buildGsmDeliverPdu("JD-AMAZON-P", "Your package has shipped!")
        receiver.processIntent(
            Intent(Telephony.Sms.Intents.SMS_RECEIVED_ACTION).apply {
                putExtra("format", "3gpp")
                putExtra("pdus", arrayOf(nonBankPdu))
            },
            pending = null,
            targetScope = this,
        )
        delay(50)
        assertThat(db.transactionDao().getAllSnapshot()).hasSize(1)

        // When ingestion throws, SmsReceiver queues IngestWorker via workScheduler
        val throwingReceiver = SmsReceiver().apply {
            ingestion = object : SmsIngestionService {
                override suspend fun ingest(sender: String, body: String, receivedAt: Long): IngestResult {
                    throw RuntimeException("db locked")
                }
            }
            workScheduler = fakeScheduler
            paymentTagNotifier = notifier
        }
        val errPdu = buildGsmDeliverPdu("VM-HDFCBK-S", "Rs 50.00 debited via UPI Ref 101010101010")
        throwingReceiver.processIntent(
            Intent(Telephony.Sms.Intents.SMS_RECEIVED_ACTION).apply {
                putExtra("format", "3gpp")
                putExtra("pdus", arrayOf(errPdu))
            },
            pending = null,
            targetScope = this,
        )
        var schedAttempts = 0
        while (scheduled.isEmpty() && schedAttempts++ < 50) {
            delay(20)
        }
        assertThat(scheduled).hasSize(1)
    }

    @Test
    fun ingestWorkerAndInboxBackfillWorker_handleMissingInputRetriesAndPermissions() = runBlocking {
        // Missing input data -> failure
        val missingInputWorker = TestListenableWorkerBuilder<IngestWorker>(context)
            .setInputData(workDataOf(IngestWorker.KEY_SENDER to "VM-HDFCBK-S"))
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ): ListenableWorker = IngestWorker(
                    appContext,
                    workerParameters,
                    service,
                    PaymentTagNotifier(appContext, db.transactionDao()),
                )
            })
            .build()
        assertThat(missingInputWorker.doWork()).isEqualTo(ListenableWorker.Result.failure())

        // Throwing ingestion -> retry when runAttemptCount < 5, failure at >= 5
        val failingService = object : SmsIngestionService {
            override suspend fun ingest(sender: String, body: String, receivedAt: Long): IngestResult {
                throw IllegalStateException("transient")
            }
        }
        val retryWorker = TestListenableWorkerBuilder<IngestWorker>(context)
            .setInputData(workDataOf(IngestWorker.KEY_SENDER to "HDFCBK", IngestWorker.KEY_BODY to "x"))
            .setRunAttemptCount(1)
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ): ListenableWorker = IngestWorker(
                    appContext,
                    workerParameters,
                    failingService,
                    PaymentTagNotifier(appContext, db.transactionDao()),
                )
            })
            .build()
        assertThat(retryWorker.doWork()).isEqualTo(ListenableWorker.Result.retry())

        val exhaustedWorker = TestListenableWorkerBuilder<IngestWorker>(context)
            .setInputData(workDataOf(IngestWorker.KEY_SENDER to "HDFCBK", IngestWorker.KEY_BODY to "x"))
            .setRunAttemptCount(5)
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ): ListenableWorker = IngestWorker(
                    appContext,
                    workerParameters,
                    failingService,
                    PaymentTagNotifier(appContext, db.transactionDao()),
                )
            })
            .build()
        assertThat(exhaustedWorker.doWork()).isEqualTo(ListenableWorker.Result.failure())

        // InboxBackfillWorker without READ_SMS -> failure with ERROR_PERMISSION_MISSING
        val fakeReader = object : SmsInboxReader {
            override fun countSince(sinceMillis: Long): Int = 1
            override fun readBatch(sinceMillis: Long, offset: Int, limit: Int): List<SmsInboxItem> = listOf(
                SmsInboxItem("VM-HDFCBK-S", "Rs 120.00 debited via UPI to swiggy@icici Ref 888899990000", System.currentTimeMillis() - 1000L)
            )
        }
        val processor = BackfillProcessor(
            smsInboxReader = fakeReader,
            bankSenderFilter = AllowlistBankSenderFilter(db.bankSenderDao()),
            ingestionService = service,
            settingsStore = settings,
        )
        val backfillFactory = object : WorkerFactory() {
            override fun createWorker(
                appContext: Context,
                workerClassName: String,
                workerParameters: WorkerParameters,
            ): ListenableWorker = InboxBackfillWorker(appContext, workerParameters, processor, settings)
        }

        val deniedWorker = TestListenableWorkerBuilder<InboxBackfillWorker>(context)
            .setWorkerFactory(backfillFactory)
            .build()
        val deniedResult = deniedWorker.doWork()
        assertThat(deniedResult).isInstanceOf(ListenableWorker.Result.Failure::class.java)

        // Grant READ_SMS -> InboxBackfillWorker succeeds and saves item
        shadowOf(context).grantPermissions(Manifest.permission.READ_SMS)
        val grantedWorker = TestListenableWorkerBuilder<InboxBackfillWorker>(context)
            .setWorkerFactory(backfillFactory)
            .build()
        val grantedResult = grantedWorker.doWork()
        assertThat(grantedResult).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertThat(db.transactionDao().getAllSnapshot()).hasSize(1)
    }

    @Test
    fun paymentTagNotifier_andCsvExporterExportToUri_workAsSpecified() = runBlocking {
        shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val now = 1_733_400_000_000L
        val debitId = db.transactionDao().insert(
            TransactionEntity(
                upiRef = "121212121212", dedupeKey = "notif-1", amountPaise = 42_000L,
                direction = Direction.DEBIT, payeeName = "Swiggy", payeeVpa = null,
                bankCode = "HDFCBK", accountLast4 = "1234", categoryId = 1L,
                occurredAt = now, source = Source.SMS, rawMessageId = null, note = null,
                createdAt = now, updatedAt = now,
            )
        )
        val creditId = db.transactionDao().insert(
            TransactionEntity(
                upiRef = "131313131313", dedupeKey = "notif-2", amountPaise = 50_000L,
                direction = Direction.CREDIT, payeeName = "Friend", payeeVpa = null,
                bankCode = "HDFCBK", accountLast4 = "1234", categoryId = 8L,
                occurredAt = now, source = Source.SMS, rawMessageId = null, note = null,
                createdAt = now, updatedAt = now,
            )
        )

        val notifier = PaymentTagNotifier(context, db.transactionDao())
        notifier.notifyIfDebitSaved(creditId) // ignored for credit
        notifier.notifyIfDebitSaved(99999L) // ignored for missing
        notifier.notifyIfDebitSaved(debitId) // posts notification

        val nm = context.getSystemService(NotificationManager::class.java)
        val posted = shadowOf(nm).allNotifications
        assertThat(posted).hasSize(1)
        assertThat(posted.first().extras.getString("android.title")).contains("Swiggy")

        // CsvExporter.exportToUri to real temp file URI
        val txnRepo = TransactionRepository(db.transactionDao())
        val metaRepo = MetadataRepository(
            db, db.categoryDao(), db.merchantRuleDao(), db.bankSenderDao(),
            db.transactionDao(), db.rawMessageDao(), settings, db.monthlyPlanDao(),
        )
        val exporter = CsvExporter(context, txnRepo, metaRepo)
        val outFile = File(tempFolder.root, "export.csv")
        val result = exporter.exportToUri(Uri.fromFile(outFile))
        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEqualTo(2)
        assertThat(outFile.readText()).contains("Swiggy")
        assertThat(exporter.exportToUri(Uri.parse("content://nonexistent/bad")).isFailure).isTrue()
    }

    /**
     * Builds a valid GSM 03.40 SMS-DELIVER PDU (7-bit alphanumeric OA + UCS-2 body) so
     * Robolectric's SmsMessage.createFromPdu parses exact originatingAddress + messageBody.
     */
    private fun buildGsmDeliverPdu(sender: String, body: String): ByteArray {
        val out = ByteArrayOutputStream()
        // 1. Service center address length = 0
        out.write(0x00)
        // 2. First octet: SMS-DELIVER (0x04)
        out.write(0x04)
        // 3. Originating address (alphanumeric 0xD0)
        val packedSender = packGsm7Bit(sender)
        val senderSemiOctets = (sender.length * 7 + 3) / 4
        out.write(senderSemiOctets)
        out.write(0xD0)
        out.write(packedSender)
        // 4. Protocol identifier (0x00) + Data coding scheme (0x08 = UCS-2)
        out.write(0x00)
        out.write(0x08)
        // 5. Timestamp (7 octets BCD: 26-12-06 12:00:00 +00)
        out.write(byteArrayOf(0x62, 0x21, 0x60, 0x21, 0x00, 0x00, 0x00))
        // 6. User data length (octets) + UTF-16BE body
        val bodyBytes = body.toByteArray(Charsets.UTF_16BE)
        out.write(bodyBytes.size)
        out.write(bodyBytes)
        return out.toByteArray()
    }

    private fun packGsm7Bit(text: String): ByteArray {
        val septets = text.map { it.code and 0x7F }
        val out = ByteArrayOutputStream()
        var carry = 0
        var carryBits = 0
        for (s in septets) {
            val combined = s shl carryBits
            carry = carry or combined
            carryBits += 7
            if (carryBits >= 8) {
                out.write(carry and 0xFF)
                carry = carry ushr 8
                carryBits -= 8
            }
        }
        if (carryBits > 0) {
            out.write(carry and 0xFF)
        }
        return out.toByteArray()
    }

    private class FakeSettingsStore : SettingsStore {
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
