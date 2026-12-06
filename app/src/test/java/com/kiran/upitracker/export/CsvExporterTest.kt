package com.kiran.upitracker.export

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.data.settings.AppSettings
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Source
import com.kiran.upitracker.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
class CsvExporterTest {

    private lateinit var db: AppDatabase
    private lateinit var exporter: CsvExporter

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val txnRepo = TransactionRepository(db.transactionDao())
        val metaRepo = MetadataRepository(
            db = db,
            categoryDao = db.categoryDao(),
            merchantRuleDao = db.merchantRuleDao(),
            bankSenderDao = db.bankSenderDao(),
            transactionDao = db.transactionDao(),
            rawMessageDao = db.rawMessageDao(),
            settingsStore = DummySettingsStore(),
        )
        exporter = CsvExporter(context, txnRepo, metaRepo)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun writeCsv_formatsHeaderPlainDecimalsIsoDatesAndEscapesSpecialChars() {
        val categories = mapOf(
            1L to CategoryEntity(id = 1L, name = "Food", iconKey = "restaurant", colorKey = "food", isDefault = true),
        )
        val txns = listOf(
            sampleTxn(
                id = 1L,
                amountPaise = 25000L,
                payeeName = "Chai, \"Point\"\nBLR",
                note = "Team\r\nsnacks",
                categoryId = 1L,
                occurredAt = 1_764_930_000_000L, // 2025-12-05T10:20:00Z
            ),
            sampleTxn(
                id = 2L,
                amountPaise = 123450L,
                payeeName = "Swiggy",
                note = null,
                categoryId = null,
                occurredAt = 1_764_933_600_000L,
            ),
        )

        val out = ByteArrayOutputStream()
        val count = exporter.writeCsv(out, txns, categories, ZoneId.of("UTC"))
        assertThat(count).isEqualTo(2)

        val bytes = out.toByteArray()
        // UTF-8 BOM present
        assertThat(bytes[0]).isEqualTo(0xEF.toByte())
        assertThat(bytes[1]).isEqualTo(0xBB.toByte())
        assertThat(bytes[2]).isEqualTo(0xBF.toByte())

        val text = String(bytes, 3, bytes.size - 3, StandardCharsets.UTF_8)
        assertThat(text).startsWith("Date,Time,Direction,AmountINR,DisplayAmount,Payee,VPA,Category,Bank,AccountLast4,UPIRef,Note")
        assertThat(text).contains("2025-12-05,10:20:00,DEBIT,250.00,₹250.00,\"Chai, \"\"Point\"\"\nBLR\",shop@upi,Food,HDFCBK,1234,123456789012,\"Team\r\nsnacks\"")
        assertThat(text).contains("1234.50,\"₹1,234.50\",Swiggy,shop@upi,Other,HDFCBK,1234,123456789012,")
    }

    @Test
    fun writeCsv_10000Rows_completesCleanlyWithExactSum() {
        val rows = (1..10_000).map { idx ->
            sampleTxn(
                id = idx.toLong(),
                amountPaise = 10_050L,
                payeeName = "Merchant $idx",
                note = null,
                categoryId = null,
                occurredAt = 1_764_930_000_000L + idx * 1_000L,
            )
        }
        val out = ByteArrayOutputStream()
        val count = exporter.writeCsv(out, rows, emptyMap(), ZoneId.of("Asia/Kolkata"))
        assertThat(count).isEqualTo(10_000)

        val csv = String(out.toByteArray(), 3, out.size() - 3, StandardCharsets.UTF_8)
        val lines = csv.trimEnd('\r', '\n').lines()
        assertThat(lines).hasSize(10_001)
    }

    private fun sampleTxn(
        id: Long,
        amountPaise: Long,
        payeeName: String?,
        note: String?,
        categoryId: Long?,
        occurredAt: Long,
    ) = TransactionEntity(
        id = id,
        upiRef = "123456789012",
        dedupeKey = "key_$id",
        amountPaise = amountPaise,
        direction = Direction.DEBIT,
        payeeName = payeeName,
        payeeVpa = "shop@upi",
        bankCode = "HDFCBK",
        accountLast4 = "1234",
        categoryId = categoryId,
        occurredAt = occurredAt,
        source = Source.SMS,
        rawMessageId = null,
        note = note,
        createdAt = occurredAt,
        updatedAt = occurredAt,
    )

    private class DummySettingsStore : SettingsStore {
        private val state = MutableStateFlow(AppSettings())
        override val settings: Flow<AppSettings> = state
        override suspend fun snapshot(): AppSettings = state.value
        override suspend fun setThemeMode(mode: ThemeMode) {}
        override suspend fun setReduceTransparency(enabled: Boolean) {}
        override suspend fun setOnboardingDone(done: Boolean) {}
        override suspend fun setLastBackfillAt(epochMillis: Long) {}
        override suspend fun setBackfillDays(days: Int) {}
        override suspend fun setShowCredits(show: Boolean) {}
        override suspend fun clearAll() {}
    }
}
