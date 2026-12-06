package com.kiran.upitracker.data.repo

import androidx.room.withTransaction
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.SeedData
import com.kiran.upitracker.data.db.dao.BankSenderDao
import com.kiran.upitracker.data.db.dao.CategoryBreakdownRow
import com.kiran.upitracker.data.db.dao.CategoryDao
import com.kiran.upitracker.data.db.dao.MerchantRuleDao
import com.kiran.upitracker.data.db.dao.MonthlyAllocationWithCategory
import com.kiran.upitracker.data.db.dao.MonthlyPlanDao
import com.kiran.upitracker.data.db.dao.RawMessageDao
import com.kiran.upitracker.data.db.dao.TopPayeeRow
import com.kiran.upitracker.data.db.dao.TransactionDao
import com.kiran.upitracker.data.db.dao.TransactionWithCategory
import com.kiran.upitracker.data.db.entity.BankSenderEntity
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.MerchantRuleEntity
import com.kiran.upitracker.data.db.entity.MonthlyAllocationEntity
import com.kiran.upitracker.data.db.entity.MonthlyBudgetEntity
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.Categorizer
import com.kiran.upitracker.domain.DefaultCategorizer
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.model.RawStatus
import com.kiran.upitracker.domain.model.Source
import com.kiran.upitracker.util.HashUtil
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
) {
    fun observeAll(): Flow<List<TransactionWithCategory>> = transactionDao.observeAll()

    fun observeInRange(fromMs: Long, toMs: Long): Flow<List<TransactionWithCategory>> =
        transactionDao.observeInRange(fromMs, toMs)

    fun observeWithCategoryById(id: Long): Flow<TransactionWithCategory?> =
        transactionDao.observeWithCategoryById(id)

    fun observeDebitSum(fromMs: Long, toMs: Long): Flow<Long> =
        transactionDao.observeDebitSum(fromMs, toMs)

    fun observeEarliestDebitTime(): Flow<Long?> = transactionDao.observeEarliestDebitTime()

    fun observeCategoryBreakdown(fromMs: Long, toMs: Long): Flow<List<CategoryBreakdownRow>> =
        transactionDao.observeCategoryBreakdown(fromMs, toMs)

    fun observeTopPayees(fromMs: Long, toMs: Long, limit: Int): Flow<List<TopPayeeRow>> =
        transactionDao.observeTopPayees(fromMs, toMs, limit)

    fun observeUntaggedDebits(limit: Int = 10): Flow<List<TransactionWithCategory>> =
        transactionDao.observeUntaggedDebits(limit)

    suspend fun getAllSnapshot(): List<TransactionEntity> = transactionDao.getAllSnapshot()

    suspend fun getById(id: Long): TransactionEntity? = transactionDao.getById(id)

    suspend fun updateCategory(id: Long, categoryId: Long?) {
        transactionDao.updateCategory(id, categoryId, System.currentTimeMillis())
    }

    suspend fun updateDetails(
        id: Long,
        amount: Money,
        payeeName: String?,
        note: String?,
        categoryId: Long?,
    ): Boolean {
        if (amount.paise <= 0L) return false
        val existing = transactionDao.getById(id) ?: return false
        transactionDao.update(
            existing.copy(
                amountPaise = amount.paise,
                payeeName = payeeName?.trim()?.takeIf { it.isNotEmpty() },
                note = note?.trim()?.takeIf { it.isNotEmpty() },
                categoryId = categoryId,
                userEdited = true,
                updatedAt = System.currentTimeMillis(),
            )
        )
        return true
    }

    suspend fun deleteById(id: Long): TransactionEntity? {
        val existing = transactionDao.getById(id) ?: return null
        transactionDao.deleteById(id)
        return existing
    }

    suspend fun restore(entity: TransactionEntity): Long = transactionDao.insert(entity)
}

@Singleton
class RawMessageRepository @Inject constructor(
    private val db: AppDatabase,
    private val rawMessageDao: RawMessageDao,
    private val transactionDao: TransactionDao,
    private val categorizer: Categorizer,
) {
    fun observeReviewCount(): Flow<Int> = rawMessageDao.observeReviewCount()

    fun observeReviewItems(): Flow<List<RawMessageEntity>> = rawMessageDao.observeReviewItems()

    suspend fun resolveAsPayment(
        rawMessageId: Long,
        amount: Money,
        direction: Direction,
        payeeName: String?,
        payeeVpa: String?,
        accountLast4: String?,
        categoryId: Long?,
    ): Long? {
        if (amount.paise <= 0L) return null
        return db.withTransaction {
            val raw = rawMessageDao.getById(rawMessageId) ?: return@withTransaction null
            if (raw.status != RawStatus.NEEDS_REVIEW) return@withTransaction null

            val resolvedCatId = categoryId ?: categorizer.categoryFor(payeeName, payeeVpa)
            val dedupeKey = HashUtil.computeDedupeKey(
                bankCode = raw.bankCode,
                accountLast4 = accountLast4,
                amountPaise = amount.paise,
                occurredAt = raw.receivedAt,
                payeeName = payeeName,
                payeeVpa = payeeVpa,
            )
            val now = System.currentTimeMillis()
            val txnId = transactionDao.insert(
                TransactionEntity(
                    upiRef = null,
                    dedupeKey = dedupeKey,
                    amountPaise = amount.paise,
                    direction = direction,
                    payeeName = payeeName?.trim()?.takeIf { it.isNotEmpty() },
                    payeeVpa = payeeVpa?.trim()?.takeIf { it.isNotEmpty() },
                    bankCode = raw.bankCode,
                    accountLast4 = accountLast4?.trim()?.takeIf { it.isNotEmpty() },
                    categoryId = resolvedCatId,
                    occurredAt = raw.receivedAt,
                    source = Source.SMS,
                    rawMessageId = raw.id,
                    note = null,
                    userEdited = true,
                    createdAt = now,
                    updatedAt = now,
                )
            )
            if (txnId <= 0L) return@withTransaction null
            rawMessageDao.updateResolution(
                id = rawMessageId,
                status = RawStatus.PARSED,
                body = raw.body,
                reason = null,
            )
            txnId
        }
    }

    suspend fun ignoreReviewItem(rawMessageId: Long) {
        // Privacy invariant: IGNORED raw messages must have null body
        rawMessageDao.updateResolution(
            id = rawMessageId,
            status = RawStatus.IGNORED,
            body = null,
            reason = "Not a payment",
        )
    }
}

@Singleton
class MetadataRepository @Inject constructor(
    private val db: AppDatabase,
    private val categoryDao: CategoryDao,
    private val merchantRuleDao: MerchantRuleDao,
    private val bankSenderDao: BankSenderDao,
    private val transactionDao: TransactionDao,
    private val rawMessageDao: RawMessageDao,
    private val settingsStore: SettingsStore,
    private val monthlyPlanDao: MonthlyPlanDao? = null,
) {
    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAll()

    fun observeMerchantRules(): Flow<List<MerchantRuleEntity>> = merchantRuleDao.observeAllOrdered()

    fun observeBankSenders(): Flow<List<BankSenderEntity>> = bankSenderDao.observeAll()

    suspend fun setBankEnabled(code: String, enabled: Boolean) {
        bankSenderDao.setEnabled(code, enabled)
    }

    suspend fun createCategory(name: String): Long? {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return null
        val existing = categoryDao.getAll().firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
        if (existing != null) return existing.id
        val colorKeys = listOf("food", "transport", "shopping", "bills", "entertainment", "health", "groceries", "other")
        val nextKey = colorKeys[categoryDao.getAll().size % colorKeys.size]
        val inserted = categoryDao.insert(
            CategoryEntity(
                name = trimmed,
                iconKey = "category",
                colorKey = nextKey,
                isDefault = false,
            )
        )
        return if (inserted > 0L) inserted else categoryDao.getByName(trimmed)?.id
    }

    suspend fun addUserRule(pattern: String, categoryId: Long) {
        val cleaned = HashUtil.normalizePayeeKey(pattern, null)
            .ifBlank { pattern.trim().lowercase() }
        if (cleaned.isBlank()) return
        merchantRuleDao.upsert(
            MerchantRuleEntity(
                pattern = cleaned,
                categoryId = categoryId,
                priority = DefaultCategorizer.USER_RULE_PRIORITY,
                isUserRule = true,
            )
        )
    }

    suspend fun deleteRule(id: Long) {
        merchantRuleDao.deleteById(id)
    }

    suspend fun ensureDefaultsSeeded() {
        db.withTransaction {
            if (categoryDao.getAll().isEmpty()) {
                categoryDao.insertAll(SeedData.defaultCategories)
            }
            if (bankSenderDao.getAll().isEmpty()) {
                bankSenderDao.insertAll(SeedData.defaultBankSenders)
            }
            if (merchantRuleDao.getAllOrdered().isEmpty()) {
                val rules = SeedData.builtInKeywordMap.mapIndexed { idx, (pattern, catId) ->
                    MerchantRuleEntity(
                        pattern = pattern,
                        categoryId = catId,
                        priority = 100 - idx.coerceAtMost(99),
                        isUserRule = false,
                    )
                }
                merchantRuleDao.insertAll(rules)
            }
        }
    }

    suspend fun deleteAllData() {
        db.withTransaction {
            monthlyPlanDao?.deleteAllAllocations()
            monthlyPlanDao?.deleteAllBudgets()
            transactionDao.deleteAll()
            rawMessageDao.deleteAll()
            merchantRuleDao.deleteAll()
            categoryDao.deleteAll()
            bankSenderDao.deleteAll()
        }
        settingsStore.clearAll()
    }
}

@Singleton
class MonthlyPlanRepository @Inject constructor(
    private val db: AppDatabase,
    private val monthlyPlanDao: MonthlyPlanDao,
) {
    fun observeBudget(monthKey: String): Flow<MonthlyBudgetEntity?> = monthlyPlanDao.observeBudget(monthKey)

    fun observeAllocations(monthKey: String): Flow<List<MonthlyAllocationWithCategory>> =
        monthlyPlanDao.observeAllocationsWithCategory(monthKey)

    suspend fun setMonthlyInitial(monthKey: String, amount: Money?) {
        val paise = amount?.paise ?: 0L
        db.withTransaction {
            if (paise <= 0L) {
                monthlyPlanDao.deleteAllocationsForMonth(monthKey)
                monthlyPlanDao.deleteBudget(monthKey)
            } else {
                monthlyPlanDao.upsertBudget(
                    MonthlyBudgetEntity(
                        monthKey = monthKey,
                        initialPaise = paise,
                        updatedAt = System.currentTimeMillis(),
                    )
                )
            }
        }
    }

    suspend fun setCategoryAllocation(monthKey: String, categoryId: Long, amount: Money) {
        db.withTransaction {
            if (amount.paise <= 0L) {
                monthlyPlanDao.deleteAllocation(monthKey, categoryId)
            } else {
                val existing = monthlyPlanDao.getAllocation(monthKey, categoryId)
                if (existing != null) {
                    monthlyPlanDao.updateAllocationAmount(existing.id, amount.paise)
                } else {
                    monthlyPlanDao.insertAllocation(
                        MonthlyAllocationEntity(
                            monthKey = monthKey,
                            categoryId = categoryId,
                            allocatedPaise = amount.paise,
                        )
                    )
                }
            }
        }
    }

    suspend fun removeCategoryAllocation(monthKey: String, categoryId: Long) {
        monthlyPlanDao.deleteAllocation(monthKey, categoryId)
    }
}
