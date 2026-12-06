package com.kiran.upitracker

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.dao.TransactionWithCategory
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.MonthlyPlanRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.data.settings.AppSettings
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.model.Source
import com.kiran.upitracker.domain.model.ThemeMode
import com.kiran.upitracker.domain.usecase.CategoryRemainingSlice
import com.kiran.upitracker.domain.usecase.GetMonthlyBudgetOverviewUseCase
import com.kiran.upitracker.domain.usecase.MonthlyBudgetOverview
import com.kiran.upitracker.domain.usecase.TodaySummary
import com.kiran.upitracker.ui.screens.today.TodayContent
import com.kiran.upitracker.ui.screens.today.TodayUiState
import com.kiran.upitracker.ui.theme.UpiTrackerTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
class MonthlyPlanAndTaggingTest {

    @get:Rule
    val composeRule = createComposeRule()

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
            settingsStore = FakeSettingsStore(),
            monthlyPlanDao = db.monthlyPlanDao(),
        )
        planRepo = MonthlyPlanRepository(db, db.monthlyPlanDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun monthlyPlan_initialAndCategoryAllocationsTrackRemainingBalanceAndPieSlices() = runBlocking {
        val ym = YearMonth.of(2026, 12)
        val monthKey = "2026-12"
        val useCase = GetMonthlyBudgetOverviewUseCase(planRepo, txnRepo)

        val savingId = metaRepo.createCategory("Saving")!!
        val rentId = metaRepo.createCategory("Rent")!!
        val groceriesId = 7L // Default Groceries

        useCase(monthProvider = { ym }, zoneId = zone).test {
            val empty = awaitItem()
            assertThat(empty.hasInitial).isFalse()

            // Set monthly initial salary ₹50,000
            planRepo.setMonthlyInitial(monthKey, Money(5_000_000L))
            planRepo.setCategoryAllocation(monthKey, savingId, Money(1_500_000L))
            planRepo.setCategoryAllocation(monthKey, rentId, Money(1_200_000L))
            planRepo.setCategoryAllocation(monthKey, groceriesId, Money(800_000L))

            val planned = awaitUntil { it.hasInitial && it.slices.size == 4 }
            assertThat(planned.remainingBalance).isEqualTo(Money(5_000_000L))
            assertThat(planned.unallocatedInitial).isEqualTo(Money(1_500_000L))

            // Spend ₹2,500 on Groceries and ₹12,000 on Rent
            val noon = ym.atDay(6).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
            db.transactionDao().insert(
                TransactionEntity(
                    upiRef = "1001",
                    dedupeKey = "k-groc",
                    amountPaise = 250_000L,
                    direction = Direction.DEBIT,
                    payeeName = "Blinkit",
                    payeeVpa = null,
                    bankCode = "HDFCBK",
                    accountLast4 = "1234",
                    categoryId = groceriesId,
                    occurredAt = noon,
                    source = Source.SMS,
                    rawMessageId = null,
                    note = null,
                    createdAt = noon,
                    updatedAt = noon,
                )
            )
            db.transactionDao().insert(
                TransactionEntity(
                    upiRef = "1002",
                    dedupeKey = "k-rent",
                    amountPaise = 1_200_000L,
                    direction = Direction.DEBIT,
                    payeeName = "Landlord",
                    payeeVpa = null,
                    bankCode = "HDFCBK",
                    accountLast4 = "1234",
                    categoryId = rentId,
                    occurredAt = noon,
                    source = Source.SMS,
                    rawMessageId = null,
                    note = null,
                    createdAt = noon,
                    updatedAt = noon,
                )
            )

            val updated = awaitUntil { it.monthSpent == Money(1_450_000L) }
            assertThat(updated.remainingBalance).isEqualTo(Money(3_550_000L))
            val groceriesSlice = updated.slices.first { it.categoryId == groceriesId }
            assertThat(groceriesSlice.remaining).isEqualTo(Money(550_000L))
            val savingSlice = updated.slices.first { it.categoryId == savingId }
            assertThat(savingSlice.remaining).isEqualTo(Money(1_500_000L))
            val unallocatedSlice = updated.slices.first { it.isUnallocatedPool }
            assertThat(unallocatedSlice.remaining).isEqualTo(Money(1_500_000L))

            // Clear optional plan
            planRepo.setMonthlyInitial(monthKey, null)
            val cleared = awaitUntil { !it.hasInitial }
            assertThat(cleared.slices).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun autoReadDebit_appearsAsUntaggedUntilUserTagsIt() = runBlocking {
        val now = System.currentTimeMillis()
        val id = db.transactionDao().insert(
            TransactionEntity(
                upiRef = "999900001111",
                dedupeKey = "auto-tag-1",
                amountPaise = 35_000L,
                direction = Direction.DEBIT,
                payeeName = "Swiggy",
                payeeVpa = null,
                bankCode = "HDFCBK",
                accountLast4 = "1234",
                categoryId = 8L,
                occurredAt = now,
                source = Source.SMS,
                rawMessageId = null,
                note = null,
                userEdited = false,
                createdAt = now,
                updatedAt = now,
            )
        )

        val untaggedBefore = txnRepo.observeUntaggedDebits(limit = 10).first()
        assertThat(untaggedBefore.map { it.transaction.id }).contains(id)

        val enjoymentId = metaRepo.createCategory("Enjoyment")!!
        txnRepo.updateCategory(id, enjoymentId)

        val untaggedAfter = txnRepo.observeUntaggedDebits(limit = 10).first()
        assertThat(untaggedAfter).isEmpty()
        assertThat(txnRepo.getById(id)!!.userEdited).isTrue()
        assertThat(txnRepo.getById(id)!!.categoryId).isEqualTo(enjoymentId)
    }

    @Test
    fun homeScreen_rendersMonthlyBalancePieChartAndQuickTagChipClick() {
        var taggedCatId: Long? = null
        val today = LocalDate.of(2026, 12, 6)
        val summary = TodaySummary(
            date = today,
            todayTotal = Money(50_000L),
            paymentCount = 1,
            usualDayAverage = Money(40_000L),
            deltaFromUsual = Money(10_000L),
            hasHistory = true,
            todayTransactions = emptyList(),
            weekSeries = emptyList(),
            weekTotal = Money(50_000L),
            reviewCount = 0,
        )
        val budget = MonthlyBudgetOverview(
            month = YearMonth.of(2026, 12),
            monthKey = "2026-12",
            hasInitial = true,
            initialAmount = Money(5_000_000L),
            monthSpent = Money(1_500_000L),
            remainingBalance = Money(3_500_000L),
            allocatedTotal = Money(3_000_000L),
            unallocatedInitial = Money(2_000_000L),
            slices = listOf(
                CategoryRemainingSlice(1L, "Saving", "food", Money(2_000_000L), Money.ZERO, Money(2_000_000L), Money.ZERO),
                CategoryRemainingSlice(null, "Unallocated", "other", Money(2_000_000L), Money.ZERO, Money(1_500_000L), Money.ZERO, isUnallocatedPool = true),
            ),
        )
        val untaggedTxn = TransactionWithCategory(
            transaction = TransactionEntity(
                id = 77L,
                upiRef = "77",
                dedupeKey = "u77",
                amountPaise = 50_000L,
                direction = Direction.DEBIT,
                payeeName = "Zepto",
                payeeVpa = null,
                bankCode = "HDFCBK",
                accountLast4 = "1234",
                categoryId = 8L,
                occurredAt = 1_733_400_000_000L,
                source = Source.SMS,
                rawMessageId = null,
                note = null,
                userEdited = false,
                createdAt = 1L,
                updatedAt = 1L,
            ),
            category = null,
        )
        val cats = listOf(
            CategoryEntity(7L, "Groceries", "shopping_cart", "groceries", true),
            CategoryEntity(10L, "Enjoyment", "category", "entertainment", false),
        )

        composeRule.setContent {
            UpiTrackerTheme(themeMode = ThemeMode.DARK) {
                TodayContent(
                    state = TodayUiState.Content(
                        summary = summary,
                        budgetOverview = budget,
                        categories = cats,
                        untaggedTransactions = listOf(untaggedTxn),
                    ),
                    hasSmsPermission = true,
                    onOpenSettings = {},
                    onOpenInsights = {},
                    onOpenReview = {},
                    onOpenTransaction = {},
                    onOpenAppSettings = {},
                    onQuickTag = { _, catId -> taggedCatId = catId },
                )
            }
        }

        composeRule.onNodeWithText("December balance").assertIsDisplayed()
        composeRule.onNodeWithText("₹35,000").assertIsDisplayed()
        composeRule.onNodeWithText("Saving").assertIsDisplayed()
        composeRule.onAllNodes(hasScrollAction()).onFirst().performScrollToIndex(3)
        composeRule.onNodeWithText("Tag payment").assertIsDisplayed()
        composeRule.onNodeWithText("Zepto").assertIsDisplayed()
        composeRule.onNodeWithText("Enjoyment").assertIsDisplayed().performClick()
        assertThat(taggedCatId).isEqualTo(10L)
    }

    private suspend fun <T> ReceiveTurbine<T>.awaitUntil(predicate: (T) -> Boolean): T {
        while (true) {
            val item = awaitItem()
            if (predicate(item)) return item
        }
    }

    private class FakeSettingsStore : SettingsStore {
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
