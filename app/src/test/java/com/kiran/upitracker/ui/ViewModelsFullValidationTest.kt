package com.kiran.upitracker.ui

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.MonthlyPlanRepository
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
import com.kiran.upitracker.domain.usecase.GetCategoryBreakdownUseCase
import com.kiran.upitracker.domain.usecase.GetDailySeriesUseCase
import com.kiran.upitracker.domain.usecase.GetMonthlyBudgetOverviewUseCase
import com.kiran.upitracker.domain.usecase.GetTodaySummaryUseCase
import com.kiran.upitracker.domain.usecase.GetTopPayeesUseCase
import com.kiran.upitracker.domain.usecase.InsightRange
import com.kiran.upitracker.export.CsvExporter
import com.kiran.upitracker.ingestion.BackfillScheduler
import com.kiran.upitracker.ingestion.IngestionLogStore
import com.kiran.upitracker.ui.screens.activity.ActivityFilter
import com.kiran.upitracker.ui.screens.activity.ActivityUiState
import com.kiran.upitracker.ui.screens.activity.ActivityViewModel
import com.kiran.upitracker.ui.screens.detail.TransactionDetailViewModel
import com.kiran.upitracker.ui.screens.insights.InsightsUiState
import com.kiran.upitracker.ui.screens.insights.InsightsViewModel
import com.kiran.upitracker.ui.screens.onboarding.OnboardingStep
import com.kiran.upitracker.ui.screens.onboarding.OnboardingViewModel
import com.kiran.upitracker.ui.screens.settings.SettingsViewModel
import com.kiran.upitracker.ui.screens.today.TodayUiState
import com.kiran.upitracker.ui.screens.today.TodayViewModel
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
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ViewModelsFullValidationTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var settingsStore: FakeSettingsStore
    private lateinit var txnRepo: TransactionRepository
    private lateinit var rawRepo: RawMessageRepository
    private lateinit var metaRepo: MetadataRepository
    private lateinit var planRepo: MonthlyPlanRepository
    private lateinit var categorizer: DefaultCategorizer
    private lateinit var backfillScheduler: BackfillScheduler
    private lateinit var logStore: IngestionLogStore
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
        settingsStore = FakeSettingsStore()
        categorizer = DefaultCategorizer(db.merchantRuleDao())
        txnRepo = TransactionRepository(db.transactionDao())
        rawRepo = RawMessageRepository(db, db.rawMessageDao(), db.transactionDao(), categorizer)
        metaRepo = MetadataRepository(
            db = db,
            categoryDao = db.categoryDao(),
            merchantRuleDao = db.merchantRuleDao(),
            bankSenderDao = db.bankSenderDao(),
            transactionDao = db.transactionDao(),
            rawMessageDao = db.rawMessageDao(),
            settingsStore = settingsStore,
            monthlyPlanDao = db.monthlyPlanDao(),
        )
        planRepo = MonthlyPlanRepository(db, db.monthlyPlanDao())
        backfillScheduler = BackfillScheduler(context)
        logStore = IngestionLogStore()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        db.close()
    }

    @Test
    fun todayViewModel_coversMonthlyPlanAllocationsAndQuickTagging() = runBlocking {
        val now = System.currentTimeMillis()
        val txnId = db.transactionDao().insert(
            txn("111", "t-vm-1", 45_000L, now, "Zepto", Direction.DEBIT, 8L)
        )
        val ym = YearMonth.now()
        val monthKey = "%04d-%02d".format(ym.year, ym.monthValue)

        val vm = TodayViewModel(
            getTodaySummary = GetTodaySummaryUseCase(txnRepo, rawRepo),
            getMonthlyBudgetOverview = GetMonthlyBudgetOverviewUseCase(planRepo, txnRepo),
            monthlyPlanRepository = planRepo,
            metadataRepository = metaRepo,
            transactionRepository = txnRepo,
        )

        vm.updateSmsPermission(false)
        assertThat(vm.hasSmsPermission.value).isFalse()

        // Invalid initial / allocation inputs return false
        assertThat(vm.setMonthlyInitial(monthKey, "abc")).isFalse()
        assertThat(vm.setCategoryAllocation(monthKey, 1L, "0")).isFalse()
        assertThat(vm.createCategoryAndAllocate(monthKey, "   ", "500")).isFalse()
        assertThat(vm.createCategoryAndAllocate(monthKey, "Rent", "bad")).isFalse()
        assertThat(vm.createCategoryAndTagTransaction(txnId, "  ")).isFalse()

        vm.uiState.test {
            awaitUntil { it is TodayUiState.Content }

            assertThat(vm.setMonthlyInitial(monthKey, "50000")).isTrue()
            assertThat(vm.setCategoryAllocation(monthKey, 1L, "5000")).isTrue()
            assertThat(vm.createCategoryAndAllocate(monthKey, "Rent", "12000")).isTrue()

            val withPlan = awaitUntil {
                it is TodayUiState.Content &&
                    it.budgetOverview.hasInitial &&
                    it.budgetOverview.allocatedTotal == Money(1_700_000L)
            } as TodayUiState.Content
            assertThat(withPlan.untaggedTransactions).hasSize(1)

            // Quick tag with existing category
            vm.quickTagTransaction(txnId, 7L)
            awaitUntil { it is TodayUiState.Content && it.untaggedTransactions.isEmpty() }

            // Create category & tag another transaction
            val txnId2 = db.transactionDao().insert(
                txn("112", "t-vm-2", 10_000L, now, "PVR", Direction.DEBIT, 8L)
            )
            assertThat(vm.createCategoryAndTagTransaction(txnId2, "Enjoyment")).isTrue()
            awaitUntil {
                it is TodayUiState.Content &&
                    it.categories.any { c -> c.name == "Enjoyment" } &&
                    it.untaggedTransactions.isEmpty()
            }

            // Remove allocation & clear plan
            vm.removeCategoryAllocation(monthKey, 1L)
            awaitUntil { it is TodayUiState.Content && it.budgetOverview.allocatedTotal == Money(1_200_000L) }
            vm.clearMonthlyPlan(monthKey)
            awaitUntil { it is TodayUiState.Content && !it.budgetOverview.hasInitial }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun activityAndInsightsViewModels_coverAllFiltersSearchAndToggles() = runBlocking {
        val now = System.currentTimeMillis()
        db.transactionDao().insertAll(
            listOf(
                txn("201", "a1", 20_000L, now, "Swiggy", Direction.DEBIT, 1L, note = "Lunch box"),
                txn("202", "a2", 50_000L, now, "Alice", Direction.CREDIT, 8L, vpa = "alice@okaxis"),
            )
        )
        db.rawMessageDao().insert(
            RawMessageEntity(
                sender = "VM-HDFCBK-S", bankCode = "HDFCBK", body = "Manual alert for cafe",
                bodyHash = "act-rev-1", receivedAt = now, status = RawStatus.NEEDS_REVIEW, reason = "Missing",
            )
        )

        val actVm = ActivityViewModel(txnRepo, rawRepo)
        actVm.uiState.test {
            val all = awaitUntil { it is ActivityUiState.Content && it.dayGroups.isNotEmpty() } as ActivityUiState.Content
            assertThat(all.dayGroups.first().items).hasSize(2)

            actVm.setFilter(ActivityFilter.DEBITS)
            val debits = awaitUntil {
                it is ActivityUiState.Content && it.filter == ActivityFilter.DEBITS &&
                    it.dayGroups.first().items.size == 1
            } as ActivityUiState.Content
            assertThat(debits.dayGroups.first().items.first().transaction.payeeName).isEqualTo("Swiggy")

            actVm.setFilter(ActivityFilter.CREDITS)
            val credits = awaitUntil {
                it is ActivityUiState.Content && it.filter == ActivityFilter.CREDITS &&
                    it.dayGroups.first().items.size == 1
            } as ActivityUiState.Content
            assertThat(credits.dayGroups.first().items.first().transaction.payeeName).isEqualTo("Alice")

            actVm.setFilter(ActivityFilter.ALL)
            actVm.setQuery("lunch")
            val byNote = awaitUntil {
                it is ActivityUiState.Content && it.query == "lunch" && it.dayGroups.size == 1
            } as ActivityUiState.Content
            assertThat(byNote.dayGroups.first().items.first().transaction.upiRef).isEqualTo("201")

            actVm.setFilter(ActivityFilter.NEEDS_REVIEW)
            actVm.setQuery("cafe")
            val rev = awaitUntil {
                it is ActivityUiState.Content &&
                    it.filter == ActivityFilter.NEEDS_REVIEW &&
                    it.query == "cafe" &&
                    it.reviewItems.size == 1
            } as ActivityUiState.Content
            assertThat(rev.reviewItems).hasSize(1)
            cancelAndIgnoreRemainingEvents()
        }

        val seriesUc = GetDailySeriesUseCase(txnRepo)
        val insVm = InsightsViewModel(
            txnRepo, seriesUc, GetCategoryBreakdownUseCase(txnRepo, metaRepo), GetTopPayeesUseCase(txnRepo)
        )
        insVm.uiState.test {
            awaitUntil { it is InsightsUiState.Content }
            insVm.selectRange(InsightRange.DAY)
            awaitUntil { it is InsightsUiState.Content && it.range == InsightRange.DAY }
            insVm.selectRange(InsightRange.YEAR)
            awaitUntil { it is InsightsUiState.Content && it.range == InsightRange.YEAR }
            insVm.selectBar(0)
            awaitUntil { it is InsightsUiState.Content && it.selectedBarIndex == 0 }
            insVm.selectBar(0) // toggles off
            awaitUntil { it is InsightsUiState.Content && it.selectedBarIndex == null }
            insVm.selectCategory(1L)
            awaitUntil { it is InsightsUiState.Content && it.selectedCategoryId == 1L }
            insVm.selectCategory(1L) // toggles off
            awaitUntil { it is InsightsUiState.Content && it.selectedCategoryId == null }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun transactionDetail_andOnboardingResetAfterDeleteAllData_workCleanly() = runBlocking {
        val now = System.currentTimeMillis()
        val txnEntity = txn("301", "det-k", 30_000L, now, "Chai Point", Direction.DEBIT, 1L)
        val id = db.transactionDao().insert(txnEntity)

        val detailVm = TransactionDetailViewModel(txnRepo, metaRepo, categorizer)
        detailVm.load(id)
        detailVm.uiState.test {
            awaitUntil { it.item != null && !it.deleted }
            assertThat(detailVm.saveEdits("0", "Chai Point", "")).isFalse()
            awaitUntil { it.editError != null }
            detailVm.clearEditError()
            awaitUntil { it.editError == null }

            assertThat(detailVm.saveEdits("350.00", "Chai Point BLR", "Evening chai")).isTrue()
            awaitUntil { it.item?.transaction?.amountPaise == 35_000L }

            assertThat(detailVm.createAndSelectCategory("Tea")).isTrue()
            awaitUntil { it.categories.any { c -> c.name == "Tea" } }

            // Delete & restore with same ID, then reload same ID -> must NOT stay stuck as deleted
            detailVm.delete()
            awaitUntil { it.deleted }
            txnRepo.restore(txnEntity.copy(id = id))
            detailVm.load(id)
            val reloaded = awaitUntil { !it.deleted && it.item != null }
            assertThat(reloaded.item!!.transaction.id).isEqualTo(id)
            cancelAndIgnoreRemainingEvents()
        }

        // OnboardingViewModel resets to BANKS and re-seeds when deleteAllData() flips onboardingDone -> false
        val onboardingVm = OnboardingViewModel(metaRepo, settingsStore, backfillScheduler)
        val settingsVm = SettingsViewModel(
            settingsStore, metaRepo, backfillScheduler, CsvExporter(context, txnRepo, metaRepo), logStore
        )

        onboardingVm.uiState.test {
            awaitUntil { it.step == OnboardingStep.BANKS && it.banks.isNotEmpty() }
            onboardingVm.proceedToPermission()
            onboardingVm.onPermissionGranted()
            awaitUntil { it.step == OnboardingStep.IMPORT }
            onboardingVm.skipOrFinish()
            assertThat(settingsStore.snapshot().onboardingDone).isTrue()

            // Wipe everything in the same session -> onboardingVm must reset to BANKS and re-seed!
            settingsVm.deleteAllData()
            val resetState = awaitUntil { it.step == OnboardingStep.BANKS && it.banks.isNotEmpty() }
            assertThat(resetState.permissionDenied).isFalse()
            cancelAndIgnoreRemainingEvents()
        }

        // SettingsViewModel remaining methods: addRule, deleteRule, setShowCredits, exportCsv, clearBanner
        settingsVm.uiState.test {
            awaitUntil { it.categories.isNotEmpty() }
            settingsVm.setShowCredits(false)
            awaitUntil { !it.settings.showCredits }
            settingsVm.addRule("blue tokai", 1L)
            val withRule = awaitUntil { it.rules.any { r -> r.isUserRule && r.pattern == "blue tokai" } }
            val ruleId = withRule.rules.first { r -> r.isUserRule && r.pattern == "blue tokai" }.id
            settingsVm.deleteRule(ruleId)
            awaitUntil { it.rules.none { r -> r.id == ruleId } }

            val csvFile = File(tempFolder.root, "settings_export.csv")
            settingsVm.exportCsv(Uri.fromFile(csvFile))
            awaitUntil { it.statusBanner?.startsWith("Exported") == true }
            settingsVm.clearBanner()
            awaitUntil { it.statusBanner == null }
            cancelAndIgnoreRemainingEvents()
        }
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
        dir: Direction,
        catId: Long,
        vpa: String? = null,
        note: String? = null,
    ) = TransactionEntity(
        upiRef = ref,
        dedupeKey = key,
        amountPaise = paise,
        direction = dir,
        payeeName = payee,
        payeeVpa = vpa,
        bankCode = "HDFCBK",
        accountLast4 = "1234",
        categoryId = catId,
        occurredAt = at,
        source = Source.SMS,
        rawMessageId = null,
        note = note,
        createdAt = at,
        updatedAt = at,
    )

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
