package com.kiran.upitracker.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.entity.MonthlyAllocationEntity
import com.kiran.upitracker.data.db.entity.MonthlyBudgetEntity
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MigrationAndRepoTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var settings: FakeSettingsStore
    private lateinit var txnRepo: TransactionRepository
    private lateinit var rawRepo: RawMessageRepository
    private lateinit var metaRepo: MetadataRepository
    private lateinit var planRepo: MonthlyPlanRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
        settings = FakeSettingsStore()
        txnRepo = TransactionRepository(db.transactionDao())
        rawRepo = RawMessageRepository(db, db.rawMessageDao(), db.transactionDao(), DefaultCategorizer(db.merchantRuleDao()))
        metaRepo = MetadataRepository(
            db = db,
            categoryDao = db.categoryDao(),
            merchantRuleDao = db.merchantRuleDao(),
            bankSenderDao = db.bankSenderDao(),
            transactionDao = db.transactionDao(),
            rawMessageDao = db.rawMessageDao(),
            settingsStore = settings,
            monthlyPlanDao = db.monthlyPlanDao(),
        )
        planRepo = MonthlyPlanRepository(db, db.monthlyPlanDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun migration1To2_createsMonthlyBudgetAndAllocationTablesCleanly() {
        val dbName = "migration_test.db"
        context.deleteDatabase(dbName)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `categories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `iconKey` TEXT NOT NULL, `colorKey` TEXT NOT NULL, `isDefault` INTEGER NOT NULL)"
                        )
                        db.execSQL("INSERT INTO `categories` (`id`, `name`, `iconKey`, `colorKey`, `isDefault`) VALUES (1, 'Food', 'restaurant', 'food', 1)")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        val v1Db = helper.writableDatabase
        AppDatabase.MIGRATION_1_2.migrate(v1Db)

        v1Db.execSQL("INSERT INTO `monthly_budgets` (`monthKey`, `initialPaise`, `updatedAt`) VALUES ('2026-12', 5000000, 1000)")
        v1Db.execSQL("INSERT INTO `monthly_allocations` (`monthKey`, `categoryId`, `allocatedPaise`) VALUES ('2026-12', 1, 1000000)")

        v1Db.query("SELECT initialPaise FROM monthly_budgets WHERE monthKey = '2026-12'").use { c ->
            assertThat(c.moveToFirst()).isTrue()
            assertThat(c.getLong(0)).isEqualTo(5_000_000L)
        }
        // Foreign key cascade when category deleted (enable foreign keys to verify)
        v1Db.execSQL("PRAGMA foreign_keys=ON")
        v1Db.execSQL("DELETE FROM categories WHERE id = 1")
        v1Db.query("SELECT COUNT(*) FROM monthly_allocations").use { c ->
            assertThat(c.moveToFirst()).isTrue()
            assertThat(c.getInt(0)).isEqualTo(0)
        }
        v1Db.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun transactionRepository_coversUpdateDetailsDeleteAndRestore() = runBlocking {
        val now = 1_733_400_000_000L
        val id = db.transactionDao().insert(
            TransactionEntity(
                upiRef = "123456789012",
                dedupeKey = "repo-k1",
                amountPaise = 20_000L,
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

        // Zero amount rejected
        assertThat(txnRepo.updateDetails(id, Money.ZERO, "Swiggy", "Lunch", 1L)).isFalse()
        // Missing ID rejected
        assertThat(txnRepo.updateDetails(9999L, Money(10_000L), "Swiggy", "Lunch", 1L)).isFalse()
        // Valid update trims blank fields to null and sets userEdited
        assertThat(txnRepo.updateDetails(id, Money(35_000L), "  Swiggy Instamart  ", "   ", 7L)).isTrue()

        val updated = txnRepo.getById(id)!!
        assertThat(updated.amountPaise).isEqualTo(35_000L)
        assertThat(updated.payeeName).isEqualTo("Swiggy Instamart")
        assertThat(updated.note).isNull()
        assertThat(updated.categoryId).isEqualTo(7L)
        assertThat(updated.userEdited).isTrue()

        // Delete & restore
        assertThat(txnRepo.deleteById(9999L)).isNull()
        val deleted = txnRepo.deleteById(id)
        assertThat(deleted).isNotNull()
        assertThat(txnRepo.getById(id)).isNull()

        val restoredId = txnRepo.restore(deleted!!)
        assertThat(restoredId).isEqualTo(id)
        assertThat(txnRepo.getById(id)).isNotNull()
    }

    @Test
    fun rawMessageAndMetadataAndPlanRepositories_coverAllMethods() = runBlocking {
        val now = 1_733_400_000_000L
        val rawId = db.rawMessageDao().insert(
            RawMessageEntity(
                sender = "VM-HDFCBK-S",
                bankCode = "HDFCBK",
                body = "Unparsed alert",
                bodyHash = "raw-repo-1",
                receivedAt = now,
                status = RawStatus.NEEDS_REVIEW,
                reason = "Missing amount",
            )
        )

        // Zero amount rejected
        assertThat(rawRepo.resolveAsPayment(rawId, Money.ZERO, Direction.DEBIT, "Shop", null, "1234", 1L)).isNull()
        // Non-existent raw id rejected
        assertThat(rawRepo.resolveAsPayment(9999L, Money(5_000L), Direction.DEBIT, "Shop", null, "1234", 1L)).isNull()
        // Valid resolution creates transaction and marks PARSED
        val txnId = rawRepo.resolveAsPayment(rawId, Money(5_000L), Direction.DEBIT, "  Shop  ", "shop@upi", "1234", null)
        assertThat(txnId).isNotNull()
        assertThat(db.rawMessageDao().getById(rawId)!!.status).isEqualTo(RawStatus.PARSED)
        // Re-resolving already PARSED item is rejected
        assertThat(rawRepo.resolveAsPayment(rawId, Money(5_000L), Direction.DEBIT, "Shop", null, "1234", 1L)).isNull()

        // Category creation deduplicates case-insensitively and ignores blanks
        assertThat(metaRepo.createCategory("   ")).isNull()
        val foodId = metaRepo.createCategory("food")
        assertThat(foodId).isEqualTo(1L)
        val travelId = metaRepo.createCategory("Travel")!!
        assertThat(travelId).isGreaterThan(8L)

        // Add & delete user rule
        metaRepo.addUserRule("  Blue Tokai 24 ", foodId!!)
        val customRule = db.merchantRuleDao().getAllOrdered().first { it.isUserRule && it.pattern == "blue tokai" }
        metaRepo.deleteRule(customRule.id)
        assertThat(db.merchantRuleDao().getAllOrdered().none { it.id == customRule.id }).isTrue()

        // Monthly plan: set, update allocation, zero removes allocation, removeCategoryAllocation, deleteAllData
        planRepo.setMonthlyInitial("2026-12", Money(5_000_000L))
        planRepo.setCategoryAllocation("2026-12", foodId, Money(500_000L))
        planRepo.setCategoryAllocation("2026-12", foodId, Money(750_000L))
        assertThat(db.monthlyPlanDao().getAllocation("2026-12", foodId)!!.allocatedPaise).isEqualTo(750_000L)
        planRepo.setCategoryAllocation("2026-12", foodId, Money.ZERO)
        assertThat(db.monthlyPlanDao().getAllocation("2026-12", foodId)).isNull()
        planRepo.setCategoryAllocation("2026-12", travelId, Money(300_000L))
        planRepo.removeCategoryAllocation("2026-12", travelId)
        assertThat(db.monthlyPlanDao().getAllocation("2026-12", travelId)).isNull()

        // Delete all data wipes monthly plans too, then ensureDefaultsSeeded restores defaults
        metaRepo.deleteAllData()
        assertThat(db.monthlyPlanDao().getBudget("2026-12")).isNull()
        assertThat(db.categoryDao().getAll()).isEmpty()
        metaRepo.ensureDefaultsSeeded()
        assertThat(db.categoryDao().getAll()).hasSize(8)
        assertThat(db.bankSenderDao().getAll()).isNotEmpty()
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
