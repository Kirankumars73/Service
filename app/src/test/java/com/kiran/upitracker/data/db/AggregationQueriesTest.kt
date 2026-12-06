package com.kiran.upitracker.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.RawStatus
import com.kiran.upitracker.domain.model.Source
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
class AggregationQueriesTest {

    private lateinit var db: AppDatabase
    private lateinit var previousTimeZone: TimeZone

    @Before
    fun setUp() {
        previousTimeZone = TimeZone.getDefault()
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(previousTimeZone)
        db.close()
    }

    @Test
    fun aggregations_excludeCreditsAndMatchKnownSums() = runBlocking {
        val zone = ZoneId.of("Asia/Kolkata")
        val day1Noon = ZonedDateTime.of(2026, 12, 5, 12, 0, 0, 0, zone).toInstant().toEpochMilli()
        val day2Noon = ZonedDateTime.of(2026, 12, 6, 12, 0, 0, 0, zone).toInstant().toEpochMilli()

        db.transactionDao().insertAll(
            listOf(
                txn(upiRef = "100000000001", dedupeKey = "d1", amount = 42000L, dir = Direction.DEBIT, payee = "Swiggy", catId = 1L, at = day1Noon),
                txn(upiRef = "100000000002", dedupeKey = "d2", amount = 18600L, dir = Direction.DEBIT, payee = "Uber", catId = 2L, at = day1Noon + 1000L),
                txn(upiRef = "100000000003", dedupeKey = "d3", amount = 50000L, dir = Direction.CREDIT, payee = "Friend", catId = 8L, at = day1Noon + 2000L),
                txn(upiRef = "100000000004", dedupeKey = "d4", amount = 10000L, dir = Direction.DEBIT, payee = "Swiggy", catId = 1L, at = day2Noon),
            )
        )
        db.rawMessageDao().insert(
            RawMessageEntity(
                sender = "VM-HDFCBK-S",
                bankCode = "HDFCBK",
                body = "Unparsed text",
                bodyHash = "hash-review-1",
                receivedAt = day1Noon,
                status = RawStatus.NEEDS_REVIEW,
                reason = "Missing amount",
            )
        )

        val from = ZonedDateTime.of(2026, 12, 5, 0, 0, 0, 0, zone).toInstant().toEpochMilli()
        val to = ZonedDateTime.of(2026, 12, 6, 23, 59, 59, 999_000_000, zone).toInstant().toEpochMilli()

        db.transactionDao().observeDebitSum(from, to).test {
            assertThat(awaitItem()).isEqualTo(70600L)
            cancelAndIgnoreRemainingEvents()
        }

        db.transactionDao().observeCategoryBreakdown(from, to).test {
            val rows = awaitItem()
            assertThat(rows).hasSize(2)
            assertThat(rows[0].categoryId).isEqualTo(1L)
            assertThat(rows[0].totalPaise).isEqualTo(52000L)
            assertThat(rows[1].categoryId).isEqualTo(2L)
            assertThat(rows[1].totalPaise).isEqualTo(18600L)
            cancelAndIgnoreRemainingEvents()
        }

        db.transactionDao().observeTopPayees(from, to, 5).test {
            val payees = awaitItem()
            assertThat(payees).hasSize(2)
            assertThat(payees[0].payee).isEqualTo("Swiggy")
            assertThat(payees[0].totalPaise).isEqualTo(52000L)
            assertThat(payees[0].count).isEqualTo(2)
            cancelAndIgnoreRemainingEvents()
        }

        db.rawMessageDao().observeReviewCount().test {
            assertThat(awaitItem()).isEqualTo(1)
            cancelAndIgnoreRemainingEvents()
        }

        // Empty range returns empty list
        val emptyTotals = db.transactionDao().getDailyTotals(day2Noon + 86_400_000L, day2Noon + 172_800_000L)
        assertThat(emptyTotals).isEmpty()
    }

    @Test
    fun dayBoundaryAndTimeZoneSwitch_neverCrashesAndGroupsSafely() = runBlocking {
        val ist = ZoneId.of("Asia/Kolkata")
        val beforeMidnightIst = ZonedDateTime.of(2026, 12, 5, 23, 59, 59, 0, ist).toInstant().toEpochMilli()
        val afterMidnightIst = ZonedDateTime.of(2026, 12, 6, 0, 0, 0, 0, ist).toInstant().toEpochMilli()

        db.transactionDao().insertAll(
            listOf(
                txn(upiRef = "200000000001", dedupeKey = "b1", amount = 1000L, dir = Direction.DEBIT, payee = "A", catId = 1L, at = beforeMidnightIst),
                txn(upiRef = "200000000002", dedupeKey = "b2", amount = 2000L, dir = Direction.DEBIT, payee = "B", catId = 1L, at = afterMidnightIst),
            )
        )

        // Verify local timezone day boundaries via java.time (IST)
        val dec5Start = ZonedDateTime.of(2026, 12, 5, 0, 0, 0, 0, ist).toInstant().toEpochMilli()
        val dec5End = ZonedDateTime.of(2026, 12, 5, 23, 59, 59, 999_000_000, ist).toInstant().toEpochMilli()
        val dec6Start = ZonedDateTime.of(2026, 12, 6, 0, 0, 0, 0, ist).toInstant().toEpochMilli()
        val dec6End = ZonedDateTime.of(2026, 12, 6, 23, 59, 59, 999_000_000, ist).toInstant().toEpochMilli()

        db.transactionDao().observeDebitSum(dec5Start, dec5End).test {
            assertThat(awaitItem()).isEqualTo(1000L)
            cancelAndIgnoreRemainingEvents()
        }
        db.transactionDao().observeDebitSum(dec6Start, dec6End).test {
            assertThat(awaitItem()).isEqualTo(2000L)
            cancelAndIgnoreRemainingEvents()
        }

        // Switching Java default timezone does not crash SQLite queries
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        val totalsUtc = db.transactionDao().getDailyTotals(dec5Start, dec6End)
        assertThat(totalsUtc.sumOf { it.totalPaise }).isEqualTo(3000L)
    }

    private fun txn(
        upiRef: String,
        dedupeKey: String,
        amount: Long,
        dir: Direction,
        payee: String,
        catId: Long,
        at: Long,
    ) = TransactionEntity(
        upiRef = upiRef,
        dedupeKey = dedupeKey,
        amountPaise = amount,
        direction = dir,
        payeeName = payee,
        payeeVpa = null,
        bankCode = "HDFCBK",
        accountLast4 = "1234",
        categoryId = catId,
        occurredAt = at,
        source = Source.SMS,
        rawMessageId = null,
        note = null,
        createdAt = at,
        updatedAt = at,
    )
}
