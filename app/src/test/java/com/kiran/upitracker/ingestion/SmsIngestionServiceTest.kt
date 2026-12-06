package com.kiran.upitracker.ingestion

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.settings.AppSettings
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.DefaultCategorizer
import com.kiran.upitracker.domain.DefaultDuplicateResolver
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.IngestResult
import com.kiran.upitracker.domain.model.MessageKind
import com.kiran.upitracker.domain.model.ParsedTxn
import com.kiran.upitracker.domain.model.RawStatus
import com.kiran.upitracker.domain.model.ThemeMode
import com.kiran.upitracker.parsing.AllowlistBankSenderFilter
import com.kiran.upitracker.parsing.DefaultMessageClassifier
import com.kiran.upitracker.parsing.DefaultParserRegistry
import com.kiran.upitracker.parsing.GenericUpiParser
import com.kiran.upitracker.parsing.ParserRegistry
import com.kiran.upitracker.parsing.banks.AxisBankParser
import com.kiran.upitracker.parsing.banks.HdfcBankParser
import com.kiran.upitracker.parsing.banks.IciciBankParser
import com.kiran.upitracker.parsing.banks.KotakBankParser
import com.kiran.upitracker.parsing.banks.SbiBankParser
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SmsIngestionServiceTest {

    private lateinit var db: AppDatabase
    private lateinit var settings: FakeSettingsStore
    private lateinit var service: DefaultSmsIngestionService

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
        settings = FakeSettingsStore()
        service = buildService(
            DefaultParserRegistry(
                setOf(HdfcBankParser(), SbiBankParser(), IciciBankParser(), AxisBankParser(), KotakBankParser()),
                GenericUpiParser(),
            )
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun buildService(registry: ParserRegistry): DefaultSmsIngestionService {
        return DefaultSmsIngestionService(
            db = db,
            transactionDao = db.transactionDao(),
            rawMessageDao = db.rawMessageDao(),
            bankSenderFilter = AllowlistBankSenderFilter(db.bankSenderDao()),
            messageClassifier = DefaultMessageClassifier(),
            parserRegistry = registry,
            duplicateResolver = DefaultDuplicateResolver(db.transactionDao()),
            categorizer = DefaultCategorizer(db.merchantRuleDao()),
            settingsStore = settings,
            ingestionLogStore = IngestionLogStore(),
        )
    }

    @Test
    fun allIngestResultPaths_behaveAsSpecified() = runBlocking {
        val ts = 1_733_400_000_000L

        // NotBank
        assertThat(service.ingest("+919999999999", "Rs 100 debited via UPI", ts))
            .isEqualTo(IngestResult.NotBank)

        // Ignored OTP - body NEVER stored
        val otpRes = service.ingest("VM-HDFCBK-S", "482913 is your OTP. Do not share.", ts + 1)
        assertThat(otpRes).isEqualTo(IngestResult.Ignored("OTP"))
        val reviewCountAfterOtp = db.openHelper.readableDatabase
            .query("SELECT body FROM raw_messages WHERE status = 'IGNORED'")
        reviewCountAfterOtp.use { c ->
            assertThat(c.moveToFirst()).isTrue()
            assertThat(c.isNull(0)).isTrue()
        }

        // Ignored Mandate / Failed / Request / Other
        assertThat(service.ingest("VM-HDFCBK-S", "Your UPI mandate of Rs 199 will be debited", ts + 2))
            .isEqualTo(IngestResult.Ignored("Mandate"))
        assertThat(service.ingest("VM-HDFCBK-S", "UPI payment of Rs 199 failed", ts + 3))
            .isEqualTo(IngestResult.Ignored("Failed"))
        assertThat(service.ingest("VM-HDFCBK-S", "Collect request of Rs 300 from a@upi", ts + 4))
            .isEqualTo(IngestResult.Ignored("Request"))
        assertThat(service.ingest("VM-HDFCBK-S", "Cashback Rs 50 on UPI!", ts + 5))
            .isEqualTo(IngestResult.Ignored("Other"))

        // Credit enabled vs disabled
        settings.setShowCredits(false)
        assertThat(
            service.ingest("VM-HDFCBK-S", "Rs 500.00 credited to A/c XX1234 via UPI from friend@upi. UPI Ref 111122223333", ts + 6)
        ).isEqualTo(IngestResult.Ignored("Credit (disabled)"))

        settings.setShowCredits(true)
        val creditSaved = service.ingest(
            "VM-HDFCBK-S",
            "Rs 500.00 credited to A/c XX1234 via UPI from friend@upi. UPI Ref 222233334444",
            ts + 7,
        )
        assertThat(creditSaved).isInstanceOf(IngestResult.Saved::class.java)
        val creditEntity = db.transactionDao().getById((creditSaved as IngestResult.Saved).transactionId)!!
        assertThat(creditEntity.direction).isEqualTo(Direction.CREDIT)

        // NeedsReview when parser returns null
        val reviewRes = service.ingest(
            "VM-HDFCBK-S",
            "Rs XX debited via UPI to unknown", // classifier sees no number? Wait: use unparseable amount wording
            ts + 8,
        )
        // Ensure a message classified as UpiDebit with missing/unparseable amount goes to NeedsReview
        val nullParser = mockk<ParserRegistry>()
        coEvery { nullParser.parse(any(), any(), any(), any()) } returns null
        val reviewSvc = buildService(nullParser)
        val nr = reviewSvc.ingest(
            "VM-HDFCBK-S",
            "Rs 250.00 debited from A/c XX1234 via UPI. UPI Ref 333344445555",
            ts + 9,
        )
        assertThat(nr).isInstanceOf(IngestResult.NeedsReview::class.java)
        val rawItem = db.rawMessageDao().getById((nr as IngestResult.NeedsReview).rawMessageId)
        assertThat(rawItem!!.status).isEqualTo(RawStatus.NEEDS_REVIEW)

        // Saved debit and Duplicate on second attempt
        val debitBody = "Rs 420.00 debited from A/c XX1234 to VPA swiggy@icici via UPI. UPI Ref 444455556666"
        val saved = service.ingest("VM-HDFCBK-S", debitBody, ts + 10)
        assertThat(saved).isInstanceOf(IngestResult.Saved::class.java)
        assertThat(service.ingest("VM-HDFCBK-S", debitBody, ts + 10)).isEqualTo(IngestResult.Duplicate)
        // Same UPI ref arriving with a slightly different timestamp => still Duplicate
        assertThat(service.ingest("VM-HDFCBK-S", debitBody, ts + 11_000L)).isEqualTo(IngestResult.Duplicate)
    }

    @Test
    fun parserThrows_goesToNeedsReviewAndDoesNotCrash() = runBlocking {
        val throwingParser = object : ParserRegistry {
            override fun parse(bankCode: String, body: String, receivedAt: Long, kind: MessageKind): ParsedTxn? {
                throw IllegalStateException("boom")
            }
        }
        val svc = buildService(throwingParser)
        val result = svc.ingest(
            "VM-HDFCBK-S",
            "Rs 100.00 debited via UPI to a@b. UPI Ref 555566667777",
            1_733_400_000_000L,
        )
        assertThat(result).isInstanceOf(IngestResult.NeedsReview::class.java)
    }

    @Test
    fun ingest500MessagesConcurrently_producesNoDuplicatesOrCrashes() = runBlocking {
        val base = 1_733_400_000_000L
        val results = (1..500).map { i ->
            async {
                val ref = (100_000_000_000L + (i % 250)).toString() // 250 unique messages, each sent twice concurrently
                service.ingest(
                    "VM-HDFCBK-S",
                    "Rs ${100 + (i % 250)}.00 debited from A/c XX1234 via UPI to swiggy@icici. UPI Ref $ref",
                    base + (i % 250) * 60_000L,
                )
            }
        }.awaitAll()

        val savedCount = results.count { it is IngestResult.Saved }
        assertThat(savedCount).isEqualTo(250)
        assertThat(db.transactionDao().getAllSnapshot()).hasSize(250)
    }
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
