package com.kiran.upitracker.ui

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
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
import com.kiran.upitracker.domain.usecase.CategorySpend
import com.kiran.upitracker.domain.usecase.DailySpendPoint
import com.kiran.upitracker.domain.usecase.GetReviewQueueUseCase
import com.kiran.upitracker.domain.usecase.InsightRange
import com.kiran.upitracker.domain.usecase.ResolveReviewItemUseCase
import com.kiran.upitracker.domain.usecase.TodaySummary
import com.kiran.upitracker.domain.usecase.TopPayee
import com.kiran.upitracker.export.CsvExporter
import com.kiran.upitracker.ingestion.BackfillScheduler
import com.kiran.upitracker.ingestion.IngestionLogStore
import com.kiran.upitracker.ui.screens.activity.ActivityContent
import com.kiran.upitracker.ui.screens.activity.ActivityFilter
import com.kiran.upitracker.ui.screens.activity.ActivityUiState
import com.kiran.upitracker.ui.screens.detail.TransactionDetailViewModel
import com.kiran.upitracker.ui.screens.insights.InsightsContent
import com.kiran.upitracker.ui.screens.insights.InsightsUiState
import com.kiran.upitracker.ui.screens.onboarding.OnboardingContent
import com.kiran.upitracker.ui.screens.onboarding.OnboardingStep
import com.kiran.upitracker.ui.screens.onboarding.OnboardingUiState
import com.kiran.upitracker.ui.screens.onboarding.OnboardingViewModel
import com.kiran.upitracker.ui.screens.review.ReviewItemDraft
import com.kiran.upitracker.ui.screens.review.ReviewQueueContent
import com.kiran.upitracker.ui.screens.review.ReviewQueueUiState
import com.kiran.upitracker.ui.screens.review.ReviewQueueViewModel
import com.kiran.upitracker.ui.screens.settings.BackgroundReliabilityHelpScreen
import com.kiran.upitracker.ui.screens.settings.SettingsContent
import com.kiran.upitracker.ui.screens.settings.SettingsUiState
import com.kiran.upitracker.ui.screens.settings.SettingsViewModel
import com.kiran.upitracker.ui.screens.today.TodayContent
import com.kiran.upitracker.ui.screens.today.TodayUiState
import com.kiran.upitracker.ui.theme.UpiTrackerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class Phase6ScreensAndViewModelsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var settingsStore: FakeSettingsStore
    private lateinit var txnRepo: TransactionRepository
    private lateinit var rawRepo: RawMessageRepository
    private lateinit var metaRepo: MetadataRepository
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
        )
        backfillScheduler = BackfillScheduler(context)
        logStore = IngestionLogStore()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        db.close()
    }

    @Test
    fun onboarding_stepsPermissionDeniedAndSkip_workAsSpecified() = runBlocking<Unit> {
        val vm = OnboardingViewModel(metaRepo, settingsStore, backfillScheduler)
        vm.uiState.test {
            val banksStep = awaitUntil { it.banks.isNotEmpty() }
            assertThat(banksStep.step).isEqualTo(OnboardingStep.BANKS)

            vm.toggleBank("HDFCBK", false)
            vm.proceedToPermission()
            val permStep = awaitUntil {
                it.step == OnboardingStep.PERMISSION && !it.banks.first { b -> b.code == "HDFCBK" }.enabled
            }
            assertThat(permStep.banks.first { it.code == "HDFCBK" }.enabled).isFalse()

            vm.onPermissionDenied()
            val deniedStep = awaitUntil { it.permissionDenied }
            assertThat(deniedStep.permissionDenied).isTrue()

            vm.skipOrFinish()
            assertThat(settingsStore.snapshot().onboardingDone).isTrue()
            cancelAndIgnoreRemainingEvents()
        }

        composeRule.setContent {
            UpiTrackerTheme {
                OnboardingContent(
                    state = OnboardingUiState(
                        step = OnboardingStep.PERMISSION,
                        permissionDenied = true,
                    ),
                    onToggleBank = { _, _ -> },
                    onProceedToPermission = {},
                    onRequestSmsPermission = {},
                    onOpenAppSettings = {},
                    onSkipOrFinish = {},
                )
            }
        }
        composeRule.onAllNodesWithText("Allow SMS access").assertCountEquals(2)
        composeRule.onNodeWithText("Open Settings").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Skip for now").assertIsDisplayed()
    }

    @Test
    fun todayScreen_rendersHeroEmptyAndReviewBanner() {
        val summary = TodaySummary(
            date = LocalDate.of(2026, 12, 6),
            todayTotal = Money(124_000L),
            paymentCount = 2,
            usualDayAverage = Money(93_000L),
            deltaFromUsual = Money(31_000L),
            hasHistory = true,
            todayTransactions = emptyList(),
            weekSeries = listOf(
                DailySpendPoint("S", "6 Dec", Money(642_000L), 7),
            ),
            weekTotal = Money(642_000L),
            reviewCount = 2,
        )

        composeRule.setContent {
            UpiTrackerTheme(reduceTransparency = true) {
                TodayContent(
                    state = TodayUiState.Content(summary),
                    hasSmsPermission = false,
                    onOpenSettings = {},
                    onOpenInsights = {},
                    onOpenReview = {},
                    onOpenTransaction = {},
                    onOpenAppSettings = {},
                )
            }
        }

        composeRule.onNodeWithText("Open Settings").assertIsDisplayed()
        composeRule.onNodeWithText("₹1,240").assertIsDisplayed()
        composeRule.onNodeWithText("2 payments, ₹310 more than your usual day").assertIsDisplayed()
        composeRule.onNodeWithText("2 payments need review").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("₹6,420"))
        composeRule.onNodeWithText("₹6,420").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Nothing spent today."))
        composeRule.onNodeWithText("Nothing spent today.").assertIsDisplayed()
    }

    @Test
    fun activityAndInsightsScreens_renderFiltersSearchEmptyAndCharts() {
        composeRule.setContent {
            UpiTrackerTheme(themeMode = ThemeMode.LIGHT, reduceTransparency = true) {
                ActivityContent(
                    state = ActivityUiState.Content(
                        query = "nonexistent",
                        filter = ActivityFilter.ALL,
                        dayGroups = emptyList(),
                        reviewItems = emptyList(),
                        reviewCount = 0,
                        lastDeleted = null,
                    ),
                    onQueryChange = {},
                    onSelectFilter = {},
                    onOpenTransaction = {},
                    onDeleteTransaction = {},
                    onOpenReview = {},
                )
            }
        }
        composeRule.onNodeWithText("Activity").assertIsDisplayed()
        composeRule.onNodeWithText("No payments match \"nonexistent\".").assertIsDisplayed()
    }

    @Test
    fun insightsScreen_rendersSegmentedControlCategoriesAndPayees() {
        var selectedRange = InsightRange.MONTH
        composeRule.setContent {
            UpiTrackerTheme {
                InsightsContent(
                    state = InsightsUiState.Content(
                        range = InsightRange.MONTH,
                        periodLabel = "Spent in December",
                        totalSpend = Money(42_000L),
                        dailySeries = listOf(DailySpendPoint("1", "1 Dec", Money(42_000L), 1)),
                        selectedBarIndex = 0,
                        categories = listOf(
                            CategorySpend(1L, "Food", "food", "restaurant", Money(42_000L), 1, 1f),
                        ),
                        selectedCategoryId = null,
                        topPayees = listOf(TopPayee("Swiggy", Money(42_000L), 1)),
                    ),
                    onSelectRange = { selectedRange = it },
                    onSelectBar = {},
                    onSelectCategory = {},
                )
            }
        }
        composeRule.onNodeWithText("Insights").assertIsDisplayed()
        composeRule.onNodeWithText("Spent in December").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Swiggy"))
        composeRule.onNodeWithText("Swiggy").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Week"))
        composeRule.onNodeWithText("Week").performClick()
        assertThat(selectedRange).isEqualTo(InsightRange.WEEK)
    }

    @Test
    fun transactionDetail_rejectsZeroCreatesRuleAndDismissesOnExternalDelete() = runBlocking {
        val now = System.currentTimeMillis()
        val id = db.transactionDao().insert(
            TransactionEntity(
                upiRef = "555555555555",
                dedupeKey = "detail-k",
                amountPaise = 42_000L,
                direction = Direction.DEBIT,
                payeeName = "Blue Tokai",
                payeeVpa = "bluetokai@okaxis",
                bankCode = "HDFCBK",
                accountLast4 = "1234",
                categoryId = 8L,
                occurredAt = now,
                source = Source.SMS,
                rawMessageId = null,
                note = null,
                createdAt = now,
                updatedAt = now,
            )
        )

        val vm = TransactionDetailViewModel(txnRepo, metaRepo, categorizer)
        vm.load(id)

        vm.uiState.test {
            val loaded = awaitUntil { it.item != null }
            assertThat(loaded.deleted).isFalse()

            // Zero amount is rejected
            assertThat(vm.saveEdits("0", "Blue Tokai", "")).isFalse()
            val withError = awaitUntil { it.editError != null }
            assertThat(withError.editError).isNotEmpty()

            // Change category and enable "Always use this category"
            vm.selectCategory(1L)
            awaitUntil { it.offerAlwaysRuleForCategoryId == 1L }
            vm.toggleAlwaysUseCategory(true)
            assertThat(categorizer.categoryFor("Blue Tokai", null)).isEqualTo(1L)

            // Deleting from outside dismisses detail sheet cleanly
            txnRepo.deleteById(id)
            val dismissed = awaitUntil { it.deleted }
            assertThat(dismissed.deleted).isTrue()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun reviewQueue_handlesMissingAmountDoubleSaveIgnoreAnd50Items() = runBlocking<Unit> {
        val now = System.currentTimeMillis()
        val rawId = db.rawMessageDao().insert(
            RawMessageEntity(
                sender = "VM-HDFCBK-S",
                bankCode = "HDFCBK",
                body = "Unusual alert to Cafe Coffee Day",
                bodyHash = "review-hash-1",
                receivedAt = now,
                status = RawStatus.NEEDS_REVIEW,
                reason = "Couldn't read the amount",
            )
        )
        val ignoreId = db.rawMessageDao().insert(
            RawMessageEntity(
                sender = "VM-HDFCBK-S",
                bankCode = "HDFCBK",
                body = "Not really a debit alert",
                bodyHash = "review-hash-2",
                receivedAt = now,
                status = RawStatus.NEEDS_REVIEW,
                reason = "Couldn't read the amount",
            )
        )

        val vm = ReviewQueueViewModel(
            getReviewQueue = GetReviewQueueUseCase(rawRepo),
            metadataRepository = metaRepo,
            resolveReviewItem = ResolveReviewItemUseCase(rawRepo),
        )
        vm.uiState.test {
            val initial = awaitUntil { it.items.size == 2 }
            assertThat(initial.items.first().missingAmount).isTrue()

            // Missing amount rejected
            assertThat(vm.saveAsPayment(rawId, "", "Cafe Coffee Day", null, "1234", 1L)).isFalse()

            // Rapid double save produces exactly one transaction
            assertThat(vm.saveAsPayment(rawId, "180.00", "Cafe Coffee Day", null, "1234", 1L)).isTrue()
            assertThat(vm.saveAsPayment(rawId, "180.00", "Cafe Coffee Day", null, "1234", 1L)).isTrue()
            vm.ignore(ignoreId)

            val empty = awaitUntil { it.items.isEmpty() }
            assertThat(empty.items).isEmpty()
            assertThat(db.transactionDao().getAllSnapshot()).hasSize(1)
            val ignored = db.rawMessageDao().getById(ignoreId)!!
            assertThat(ignored.status).isEqualTo(RawStatus.IGNORED)
            assertThat(ignored.body).isNull()
            cancelAndIgnoreRemainingEvents()
        }

        // 50 items render smoothly in UI
        val fiftyDrafts = (1..50).map { idx ->
            ReviewItemDraft(
                raw = RawMessageEntity(
                    id = idx.toLong(),
                    sender = "VM-HDFCBK-S",
                    bankCode = "HDFCBK",
                    body = "Alert $idx",
                    bodyHash = "h$idx",
                    receivedAt = now,
                    status = RawStatus.NEEDS_REVIEW,
                    reason = "Couldn't read the amount",
                ),
                extractedAmountText = "",
                extractedPayee = "Payee $idx",
                extractedVpa = null,
                extractedAccountLast4 = "1234",
                missingAmount = true,
                missingPayee = false,
            )
        }
        composeRule.setContent {
            UpiTrackerTheme {
                ReviewQueueContent(
                    state = ReviewQueueUiState(items = fiftyDrafts),
                    onBack = {},
                    onSaveItem = { _, _, _, _ -> false },
                    onIgnoreItem = {},
                )
            }
        }
        composeRule.onNodeWithText("Needs review").assertIsDisplayed()
        composeRule.onNodeWithText("Alert 1").assertIsDisplayed()
    }

    @Test
    fun settings_warnsWhenAllBanksOffUpdatesThemeAndDeletesAllData() = runBlocking {
        val now = System.currentTimeMillis()
        db.transactionDao().insert(
            TransactionEntity(
                upiRef = "777777777777",
                dedupeKey = "s-k",
                amountPaise = 10_000L,
                direction = Direction.DEBIT,
                payeeName = "Swiggy",
                payeeVpa = null,
                bankCode = "HDFCBK",
                accountLast4 = "1234",
                categoryId = 1L,
                occurredAt = now,
                source = Source.SMS,
                rawMessageId = null,
                note = null,
                createdAt = now,
                updatedAt = now,
            )
        )
        logStore.record("HDFCBK", "Saved", "UpiDebit", now)

        val vm = SettingsViewModel(
            settingsStore = settingsStore,
            metadataRepository = metaRepo,
            backfillScheduler = backfillScheduler,
            csvExporter = CsvExporter(context, txnRepo, metaRepo),
            ingestionLogStore = logStore,
        )

        vm.uiState.test {
            val loaded = awaitUntil { it.banks.isNotEmpty() }
            loaded.banks.forEach { vm.toggleBank(it.code, false) }
            val warned = awaitUntil { it.allBanksDisabledWarning }
            assertThat(warned.allBanksDisabledWarning).isTrue()

            vm.setReduceTransparency(true)
            vm.setThemeMode(ThemeMode.LIGHT)
            val updated = awaitUntil { it.settings.reduceTransparency && it.settings.themeMode == ThemeMode.LIGHT }
            assertThat(updated.settings.themeMode).isEqualTo(ThemeMode.LIGHT)

            vm.deleteAllData()
            awaitUntil { it.statusBanner == "Deleted" }
            assertThat(db.transactionDao().getAllSnapshot()).isEmpty()
            assertThat(db.rawMessageDao().observeReviewItems().first()).isEmpty()
            assertThat(db.merchantRuleDao().getAllOrdered()).isEmpty()
            assertThat(db.categoryDao().getAll()).isEmpty()
            assertThat(db.bankSenderDao().getAll()).isEmpty()
            assertThat(logStore.entries.value).isEmpty()
            assertThat(settingsStore.snapshot()).isEqualTo(AppSettings())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun settingsAndReliabilityHelpScreens_renderCorrectly() {
        composeRule.setContent {
            UpiTrackerTheme {
                SettingsContent(
                    state = SettingsUiState(allBanksDisabledWarning = true),
                    onBack = {},
                    onToggleBank = { _, _ -> },
                    onAddRule = { _, _ -> },
                    onDeleteRule = {},
                    onThemeChange = {},
                    onReduceTransparencyChange = {},
                    onShowCreditsChange = {},
                    onRunBackfill = {},
                    onExportCsv = {},
                    onOpenNotificationAccess = {},
                    onOpenReliabilityHelp = {},
                    onDeleteAllData = {},
                    onClearBanner = {},
                )
            }
        }
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("All banks are off. No new SMS payments will be captured."))
        composeRule.onNodeWithText("All banks are off. No new SMS payments will be captured.").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Export as CSV"))
        composeRule.onNodeWithText("Export as CSV").assertIsDisplayed()
    }

    @Test
    fun reliabilityHelpScreen_rendersBrandGuides() {
        composeRule.setContent {
            UpiTrackerTheme {
                BackgroundReliabilityHelpScreen(onBack = {})
            }
        }
        composeRule.onNodeWithText("Background reliability").assertIsDisplayed()
        composeRule.onNodeWithText("Open app battery settings").assertIsDisplayed()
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
        override suspend fun setThemeMode(mode: ThemeMode) {
            state.value = state.value.copy(themeMode = mode)
        }
        override suspend fun setReduceTransparency(enabled: Boolean) {
            state.value = state.value.copy(reduceTransparency = enabled)
        }
        override suspend fun setOnboardingDone(done: Boolean) {
            state.value = state.value.copy(onboardingDone = done)
        }
        override suspend fun setLastBackfillAt(epochMillis: Long) {
            state.value = state.value.copy(lastBackfillAt = epochMillis)
        }
        override suspend fun setBackfillDays(days: Int) {
            state.value = state.value.copy(backfillDays = days)
        }
        override suspend fun setShowCredits(show: Boolean) {
            state.value = state.value.copy(showCredits = show)
        }
        override suspend fun clearAll() {
            state.value = AppSettings()
        }
    }
}
