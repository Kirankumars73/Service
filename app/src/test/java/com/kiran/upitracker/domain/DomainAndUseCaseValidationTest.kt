package com.kiran.upitracker.domain

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.entity.MerchantRuleEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.MonthlyPlanRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.data.settings.AppSettings
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.model.ParsedTxn
import com.kiran.upitracker.domain.model.Source
import com.kiran.upitracker.domain.model.ThemeMode
import com.kiran.upitracker.domain.usecase.GetCategoryBreakdownUseCase
import com.kiran.upitracker.domain.usecase.GetDailySeriesUseCase
import com.kiran.upitracker.domain.usecase.GetMonthlyBudgetOverviewUseCase
import com.kiran.upitracker.domain.usecase.GetTopPayeesUseCase
import com.kiran.upitracker.domain.usecase.InsightRange
import com.kiran.upitracker.util.HashUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
class DomainAndUseCaseValidationTest {

    private lateinit var db: AppDatabase
    private lateinit var txnRepo: TransactionRepository
    private lateinit var metaRepo: MetadataRepository
    private lateinit var planRepo: MonthlyPlanRepository
    private val zone = ZoneId.of("Asia/Kolkata")

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
        txnRepo = TransactionRepository(db.transactionDao())
        metaRepo = MetadataRepository(
            db = db,
            categoryDao = db.categoryDao(),
            merchantRuleDao = db.merchantRuleDao(),
            bankSenderDao = db.bankSenderDao(),
            transactionDao = db.transactionDao(),
            rawMessageDao = db.rawMessageDao(),
            settingsStore = DummySettingsStore(),
            monthlyPlanDao = db.monthlyPlanDao(),
        )
        planRepo = MonthlyPlanRepository(db, db.monthlyPlanDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun moneyOperatorsAndBoundaryValues_workWithoutOverflowOrFloatLoss() {
        val a = Money(12_500L)
        val b = Money(2_500L)
        assertThat(a + b).isEqualTo(Money(15_000L))
        assertThat(a - b).isEqualTo(Money(10_000L))
        assertThat(a.compareTo(b)).isGreaterThan(0)
        assertThat(Money.parse("0")).isEqualTo(Money.ZERO)
        assertThat(Money(-12_345L).formatCsvDecimal()).isEqualTo("-123.45")
        assertThat(Money(Long.MIN_VALUE).format(showPaise = true)).startsWith("−₹")
    }

    @Test
    fun duplicateResolver_allowsSameAmountAndPayeeWithinSameMinuteWhenUpiRefsDiffer() = runBlocking {
        val now = 1_733_400_000_000L
        val resolver = DefaultDuplicateResolver(db.transactionDao())

        val txnA = ParsedTxn("111111111111", Money(5_000L), Direction.DEBIT, "Chai Point", null, "1234", now)
        val txnB = ParsedTxn("222222222222", Money(5_000L), Direction.DEBIT, "Chai Point", null, "1234", now + 10_000L)

        val keyA = HashUtil.computeDedupeKey("HDFCBK", "1234", 5_000L, now, "Chai Point", null, txnA.upiRef)
        val keyB = HashUtil.computeDedupeKey("HDFCBK", "1234", 5_000L, now + 10_000L, "Chai Point", null, txnB.upiRef)

        assertThat(
            db.transactionDao().insert(
                TransactionEntity(
                    upiRef = txnA.upiRef, dedupeKey = keyA, amountPaise = 5_000L,
                    direction = Direction.DEBIT, payeeName = "Chai Point", payeeVpa = null,
                    bankCode = "HDFCBK", accountLast4 = "1234", categoryId = 1L,
                    occurredAt = now, source = Source.SMS, rawMessageId = null, note = null,
                    createdAt = now, updatedAt = now,
                )
            )
        ).isGreaterThan(0L)

        // Different reference in the same minute must NOT be treated as duplicate and must insert cleanly!
        assertThat(resolver.isDuplicate(txnB, "HDFCBK")).isFalse()
        assertThat(
            db.transactionDao().insert(
                TransactionEntity(
                    upiRef = txnB.upiRef, dedupeKey = keyB, amountPaise = 5_000L,
                    direction = Direction.DEBIT, payeeName = "Chai Point", payeeVpa = null,
                    bankCode = "HDFCBK", accountLast4 = "1234", categoryId = 1L,
                    occurredAt = now + 10_000L, source = Source.SMS, rawMessageId = null, note = null,
                    createdAt = now, updatedAt = now,
                )
            )
        ).isGreaterThan(0L)
        assertThat(db.transactionDao().getAllSnapshot()).hasSize(2)
    }

    @Test
    fun categorizer_respectsPriorityOrderingAndIgnoresBlankLearn() = runBlocking {
        val categorizer = DefaultCategorizer(db.merchantRuleDao())
        // Two rules matching "cafe" -> higher priority wins
        db.merchantRuleDao().upsert(MerchantRuleEntity(pattern = "special", categoryId = 2L, priority = 200, isUserRule = false))
        db.merchantRuleDao().upsert(MerchantRuleEntity(pattern = "special", categoryId = 5L, priority = 400, isUserRule = false))
        assertThat(categorizer.categoryFor("SPECIAL CAFE", null)).isEqualTo(5L)

        // Blank learn is a no-op
        val beforeCount = db.merchantRuleDao().getAllOrdered().size
        categorizer.learn("   ", 1L)
        assertThat(db.merchantRuleDao().getAllOrdered()).hasSize(beforeCount)
    }

    @Test
    fun dailySeriesAndMonthlyPlanOverview_coverAllRangesBoundariesAndOverspend() = runBlocking {
        // Year boundary: 2026-12-31 and 2027-01-01
        val dec31 = LocalDate.of(2026, 12, 31).atTime(22, 30).atZone(zone).toInstant().toEpochMilli()
        val jan1 = LocalDate.of(2027, 1, 1).atTime(10, 15).atZone(zone).toInstant().toEpochMilli()

        db.transactionDao().insertAll(
            listOf(
                TransactionEntity(
                    upiRef = "9001", dedupeKey = "u-dec", amountPaise = 100_000L, direction = Direction.DEBIT,
                    payeeName = "Swiggy", payeeVpa = null, bankCode = "HDFCBK", accountLast4 = "1234",
                    categoryId = 1L, occurredAt = dec31, source = Source.SMS, rawMessageId = null, note = null,
                    createdAt = dec31, updatedAt = dec31,
                ),
                TransactionEntity(
                    upiRef = "9002", dedupeKey = "u-jan", amountPaise = 200_000L, direction = Direction.DEBIT,
                    payeeName = "Uber", payeeVpa = null, bankCode = "HDFCBK", accountLast4 = "1234",
                    categoryId = 2L, occurredAt = jan1, source = Source.SMS, rawMessageId = null, note = null,
                    createdAt = jan1, updatedAt = jan1,
                ),
            )
        )

        val seriesUc = GetDailySeriesUseCase(txnRepo)
        seriesUc(InsightRange.DAY, LocalDate.of(2026, 12, 31), zone).test {
            val day = awaitItem()
            assertThat(day).hasSize(24)
            assertThat(day[22].total).isEqualTo(Money(100_000L))
            cancelAndIgnoreRemainingEvents()
        }
        seriesUc(InsightRange.MONTH, LocalDate.of(2026, 12, 31), zone).test {
            val month = awaitItem()
            assertThat(month).hasSize(31)
            assertThat(month[30].total).isEqualTo(Money(100_000L))
            cancelAndIgnoreRemainingEvents()
        }
        seriesUc(InsightRange.YEAR, LocalDate.of(2027, 1, 1), zone).test {
            val year = awaitItem()
            assertThat(year).hasSize(12)
            assertThat(year[0].total).isEqualTo(Money(200_000L))
            assertThat(year.sumOf { it.total.paise }).isEqualTo(200_000L)
            cancelAndIgnoreRemainingEvents()
        }

        val (fromMs, toMs) = seriesUc.rangeBounds(InsightRange.WEEK, LocalDate.of(2027, 1, 1), zone)
        GetCategoryBreakdownUseCase(txnRepo, metaRepo)(fromMs, toMs).test {
            val cats = awaitItem()
            assertThat(cats).hasSize(2)
            assertThat(cats.sumOf { it.total.paise }).isEqualTo(300_000L)
            cancelAndIgnoreRemainingEvents()
        }
        GetTopPayeesUseCase(txnRepo)(fromMs, toMs, 1).test {
            val top = awaitItem()
            assertThat(top).hasSize(1)
            assertThat(top.first().name).isEqualTo("Uber")
            cancelAndIgnoreRemainingEvents()
        }

        // Monthly plan overspend case: initial ₹1,500, Food allocated ₹500, spent ₹1,000 + ₹2,000 => negative remaining
        planRepo.setMonthlyInitial("2026-12", Money(150_000L))
        planRepo.setCategoryAllocation("2026-12", 1L, Money(50_000L))
        GetMonthlyBudgetOverviewUseCase(planRepo, txnRepo)(monthProvider = { YearMonth.of(2026, 12) }, zoneId = zone).test {
            val overview = awaitItem()
            assertThat(overview.hasInitial).isTrue()
            val foodSlice = overview.slices.first { it.categoryId == 1L }
            assertThat(foodSlice.remaining).isEqualTo(Money.ZERO)
            assertThat(foodSlice.overspent).isEqualTo(Money(50_000L))
            cancelAndIgnoreRemainingEvents()
        }
    }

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
