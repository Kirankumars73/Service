package com.kiran.upitracker.domain.usecase

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.RawMessageRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.data.settings.AppSettings
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.DefaultCategorizer
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.model.RawStatus
import com.kiran.upitracker.domain.model.Source
import com.kiran.upitracker.domain.model.ThemeMode
import com.kiran.upitracker.ui.screens.activity.ActivityUiState
import com.kiran.upitracker.ui.screens.activity.ActivityViewModel
import com.kiran.upitracker.ui.screens.insights.InsightsUiState
import com.kiran.upitracker.ui.screens.insights.InsightsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class UseCasesAndViewModelsTest {

    private lateinit var db: AppDatabase
    private lateinit var txnRepo: TransactionRepository
    private lateinit var rawRepo: RawMessageRepository
    private lateinit var metaRepo: MetadataRepository
    private val testDispatcher = UnconfinedTestDispatcher()
    private val zone = ZoneId.of("Asia/Kolkata")

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
        txnRepo = TransactionRepository(db.transactionDao())
        rawRepo = RawMessageRepository(db, db.rawMessageDao(), db.transactionDao(), DefaultCategorizer(db.merchantRuleDao()))
        metaRepo = MetadataRepository(
            db = db,
            categoryDao = db.categoryDao(),
            merchantRuleDao = db.merchantRuleDao(),
            bankSenderDao = db.bankSenderDao(),
            transactionDao = db.transactionDao(),
            rawMessageDao = db.rawMessageDao(),
            settingsStore = DummySettingsStore(),
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        db.close()
    }

    @Test
    fun getTodaySummary_updatesLiveAndAppliesLessThan30DayAverageRule() = runBlocking {
        val today = LocalDate.of(2026, 12, 6)
        val todayNoon = today.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        val twoDaysAgoNoon = today.minusDays(2).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()

        val useCase = GetTodaySummaryUseCase(txnRepo, rawRepo)
        useCase(todayProvider = { today }, zoneId = zone).test {
            val empty = awaitItem()
            assertThat(empty.todayTotal).isEqualTo(Money.ZERO)
            assertThat(empty.weekSeries).hasSize(7)

            // Insert 2 days ago: ₹300, today: ₹600 -> 3 days span total ₹900 => usual = ₹300
            db.transactionDao().insert(txn("1", "k1", 30_000L, twoDaysAgoNoon, "Swiggy", 1L))
            db.transactionDao().insert(txn("2", "k2", 60_000L, todayNoon, "Uber", 2L))

            val updated = awaitUntil { it.todayTotal == Money(60_000L) && it.usualDayAverage == Money(30_000L) }
            assertThat(updated.paymentCount).isEqualTo(1)
            assertThat(updated.deltaFromUsual).isEqualTo(Money(30_000L))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun getDailySeriesAndInsightsViewModel_zeroFillsAndMatchesDbSums() = runBlocking {
        val today = LocalDate.now(zone)
        val todayNoon = today.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        db.transactionDao().insert(txn("10", "k10", 42_000L, todayNoon, "Swiggy", 1L))

        val seriesUseCase = GetDailySeriesUseCase(txnRepo)
        seriesUseCase(InsightRange.WEEK, today, zone).test {
            val week = awaitItem()
            assertThat(week).hasSize(7)
            assertThat(week.sumOf { it.total.paise }).isEqualTo(42_000L)
            cancelAndIgnoreRemainingEvents()
        }

        val vm = InsightsViewModel(
            transactionRepository = txnRepo,
            getDailySeries = seriesUseCase,
            getCategoryBreakdown = GetCategoryBreakdownUseCase(txnRepo, metaRepo),
            getTopPayees = GetTopPayeesUseCase(txnRepo),
        )
        vm.uiState.test {
            val content = awaitUntil {
                it is InsightsUiState.Content && it.totalSpend == Money(42_000L)
            } as InsightsUiState.Content
            assertThat(content.categories.first().name).isEqualTo("Food")
            assertThat(content.topPayees.first().name).isEqualTo("Swiggy")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun activityViewModel_deleteAndUndoRestoresSameTransaction() = runBlocking {
        val now = System.currentTimeMillis()
        val id = db.transactionDao().insert(txn("20", "k20", 15_000L, now, "Chai Point", 1L))
        val vm = ActivityViewModel(txnRepo, rawRepo)

        vm.uiState.test {
            val initial = awaitUntil {
                it is ActivityUiState.Content && it.dayGroups.isNotEmpty()
            } as ActivityUiState.Content
            assertThat(initial.dayGroups).hasSize(1)

            vm.deleteTransaction(id)
            val afterDelete = awaitUntil {
                it is ActivityUiState.Content && it.dayGroups.isEmpty() && it.lastDeleted != null
            } as ActivityUiState.Content
            assertThat(afterDelete.dayGroups).isEmpty()

            vm.undoDelete()
            val afterUndo = awaitUntil {
                it is ActivityUiState.Content && it.dayGroups.size == 1
            } as ActivityUiState.Content
            assertThat(afterUndo.dayGroups).hasSize(1)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun resolveReviewItem_createsTransactionAndClearsQueue() = runBlocking {
        val now = System.currentTimeMillis()
        val rawId = db.rawMessageDao().insert(
            RawMessageEntity(
                sender = "VM-HDFCBK-S",
                bankCode = "HDFCBK",
                body = "Unusual UPI alert to Chai Point",
                bodyHash = "h-review",
                receivedAt = now,
                status = RawStatus.NEEDS_REVIEW,
                reason = "Missing amount",
            )
        )
        val resolveUseCase = ResolveReviewItemUseCase(rawRepo)
        val txnId = resolveUseCase.saveAsPayment(
            rawMessageId = rawId,
            amount = Money(9_000L),
            direction = Direction.DEBIT,
            payeeName = "Chai Point",
            payeeVpa = null,
            accountLast4 = "1234",
            categoryId = 1L,
        )
        assertThat(txnId).isNotNull()
        assertThat(db.rawMessageDao().getById(rawId)!!.status).isEqualTo(RawStatus.PARSED)
        assertThat(db.transactionDao().getById(txnId!!)!!.amountPaise).isEqualTo(9_000L)
    }

    private suspend fun <T> ReceiveTurbine<T>.awaitUntil(predicate: (T) -> Boolean): T {
        while (true) {
            val item = awaitItem()
            if (predicate(item)) return item
        }
    }

    private fun txn(
        ref: String,
        key: String,
        paise: Long,
        at: Long,
        payee: String,
        catId: Long,
    ) = TransactionEntity(
        upiRef = ref,
        dedupeKey = key,
        amountPaise = paise,
        direction = Direction.DEBIT,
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
