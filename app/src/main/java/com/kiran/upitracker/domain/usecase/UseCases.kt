package com.kiran.upitracker.domain.usecase

import com.kiran.upitracker.data.db.dao.TransactionWithCategory
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.MonthlyPlanRepository
import com.kiran.upitracker.data.repo.RawMessageRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import javax.inject.Inject

enum class InsightRange(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year"),
}

data class DailySpendPoint(
    val label: String,
    val tooltipTitle: String,
    val total: Money,
    val count: Int,
)

data class CategorySpend(
    val categoryId: Long?,
    val name: String,
    val colorKey: String,
    val iconKey: String,
    val total: Money,
    val count: Int,
    val share: Float,
)

data class TopPayee(
    val name: String,
    val total: Money,
    val count: Int,
)

data class TodaySummary(
    val date: LocalDate,
    val todayTotal: Money,
    val paymentCount: Int,
    val usualDayAverage: Money,
    val deltaFromUsual: Money,
    val hasHistory: Boolean,
    val todayTransactions: List<TransactionWithCategory>,
    val weekSeries: List<DailySpendPoint>,
    val weekTotal: Money,
    val reviewCount: Int,
)

/**
 * Computes today's spend summary, 7-day bar series, and 30-day usual-day average.
 *
 * Usual-day rule: sums DEBIT transactions in the last 30 days (inclusive of today).
 * When fewer than 30 days of data exist since the earliest debit transaction, divides by the
 * actual number of days elapsed since that earliest transaction (at least 1).
 */
class GetTodaySummaryUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val rawMessageRepository: RawMessageRepository,
) {
    operator fun invoke(
        todayProvider: () -> LocalDate = { LocalDate.now() },
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Flow<TodaySummary> {
        val today = todayProvider()
        val todayStartMs = today.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val todayEndMs = today.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L

        val thirtyDaysStart = today.minusDays(29)
        val thirtyDaysStartMs = thirtyDaysStart.atStartOfDay(zoneId).toInstant().toEpochMilli()

        val weekStart = today.minusDays(6)
        val weekStartMs = weekStart.atStartOfDay(zoneId).toInstant().toEpochMilli()

        return combine(
            transactionRepository.observeInRange(thirtyDaysStartMs, todayEndMs),
            transactionRepository.observeEarliestDebitTime(),
            rawMessageRepository.observeReviewCount(),
        ) { recentRows, earliestDebitMs, reviewCount ->
            val todayRows = recentRows.filter { it.transaction.occurredAt in todayStartMs..todayEndMs }
            val todayDebits = todayRows.filter { it.transaction.direction == Direction.DEBIT }
            val todayTotalPaise = todayDebits.sumOf { it.transaction.amountPaise }

            val thirtyDayDebits = recentRows.filter { it.transaction.direction == Direction.DEBIT }
            val thirtyDayTotalPaise = thirtyDayDebits.sumOf { it.transaction.amountPaise }

            val activeDays = if (earliestDebitMs == null) {
                0L
            } else {
                val earliestDate = Instant.ofEpochMilli(earliestDebitMs).atZone(zoneId).toLocalDate()
                val daysSinceFirst = (ChronoUnit.DAYS.between(earliestDate, today) + 1L).coerceAtLeast(1L)
                minOf(30L, daysSinceFirst)
            }

            val usualPaise = if (activeDays > 0L) thirtyDayTotalPaise / activeDays else 0L
            val deltaPaise = todayTotalPaise - usualPaise

            // Build 7-day rolling week series ending today, zero-filling missing days
            val dayLabelFmt = DateTimeFormatter.ofPattern("EEEEE", Locale.ENGLISH)
            val tooltipFmt = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
            val debitsByDate = thirtyDayDebits
                .filter { it.transaction.occurredAt >= weekStartMs }
                .groupBy { Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zoneId).toLocalDate() }

            val weekSeries = (0L..6L).map { offset ->
                val d = weekStart.plusDays(offset)
                val rows = debitsByDate[d].orEmpty()
                DailySpendPoint(
                    label = d.format(dayLabelFmt),
                    tooltipTitle = d.format(tooltipFmt),
                    total = Money(rows.sumOf { it.transaction.amountPaise }),
                    count = rows.size,
                )
            }
            val weekTotal = Money(weekSeries.sumOf { it.total.paise })

            TodaySummary(
                date = today,
                todayTotal = Money(todayTotalPaise),
                paymentCount = todayDebits.size,
                usualDayAverage = Money(usualPaise),
                deltaFromUsual = Money(deltaPaise),
                hasHistory = activeDays > 1L || (activeDays == 1L && thirtyDayDebits.isNotEmpty()),
                todayTransactions = todayRows,
                weekSeries = weekSeries,
                weekTotal = weekTotal,
                reviewCount = reviewCount,
            )
        }
    }
}

class GetDailySeriesUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    fun rangeBounds(
        range: InsightRange,
        anchorDate: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Pair<Long, Long> {
        val startDate = when (range) {
            InsightRange.DAY -> anchorDate
            InsightRange.WEEK -> anchorDate.minusDays(6)
            InsightRange.MONTH -> anchorDate.withDayOfMonth(1)
            InsightRange.YEAR -> anchorDate.withDayOfYear(1)
        }
        val endDate = when (range) {
            InsightRange.DAY -> anchorDate
            InsightRange.WEEK -> anchorDate
            InsightRange.MONTH -> YearMonth.from(anchorDate).atEndOfMonth()
            InsightRange.YEAR -> anchorDate.withMonth(12).withDayOfMonth(31)
        }
        val fromMs = startDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val toMs = endDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L
        return fromMs to toMs
    }

    operator fun invoke(
        range: InsightRange,
        anchorDate: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Flow<List<DailySpendPoint>> {
        val (fromMs, toMs) = rangeBounds(range, anchorDate, zoneId)
        return transactionRepository.observeInRange(fromMs, toMs).map { rows ->
            val debits = rows.filter { it.transaction.direction == Direction.DEBIT }
            when (range) {
                InsightRange.DAY -> {
                    val byHour = debits.groupBy {
                        Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zoneId).hour
                    }
                    (0..23).map { hour ->
                        val items = byHour[hour].orEmpty()
                        DailySpendPoint(
                            label = "%02d".format(hour),
                            tooltipTitle = "%02d:00".format(hour),
                            total = Money(items.sumOf { it.transaction.amountPaise }),
                            count = items.size,
                        )
                    }
                }
                InsightRange.WEEK -> {
                    val startDate = anchorDate.minusDays(6)
                    val byDate = debits.groupBy {
                        Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zoneId).toLocalDate()
                    }
                    val fmt = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)
                    val tipFmt = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
                    (0L..6L).map { offset ->
                        val d = startDate.plusDays(offset)
                        val items = byDate[d].orEmpty()
                        DailySpendPoint(
                            label = d.format(fmt),
                            tooltipTitle = d.format(tipFmt),
                            total = Money(items.sumOf { it.transaction.amountPaise }),
                            count = items.size,
                        )
                    }
                }
                InsightRange.MONTH -> {
                    val ym = YearMonth.from(anchorDate)
                    val byDate = debits.groupBy {
                        Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zoneId).toLocalDate()
                    }
                    val tipFmt = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
                    (1..ym.lengthOfMonth()).map { dayOfMonth ->
                        val d = ym.atDay(dayOfMonth)
                        val items = byDate[d].orEmpty()
                        DailySpendPoint(
                            label = dayOfMonth.toString(),
                            tooltipTitle = d.format(tipFmt),
                            total = Money(items.sumOf { it.transaction.amountPaise }),
                            count = items.size,
                        )
                    }
                }
                InsightRange.YEAR -> {
                    val byMonth = debits.groupBy {
                        Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zoneId).monthValue
                    }
                    val shortMonths = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                    (1..12).map { m ->
                        val items = byMonth[m].orEmpty()
                        DailySpendPoint(
                            label = shortMonths[m - 1],
                            tooltipTitle = "${shortMonths[m - 1]} ${anchorDate.year}",
                            total = Money(items.sumOf { it.transaction.amountPaise }),
                            count = items.size,
                        )
                    }
                }
            }
        }
    }
}

class GetCategoryBreakdownUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val metadataRepository: MetadataRepository,
) {
    operator fun invoke(fromMs: Long, toMs: Long): Flow<List<CategorySpend>> {
        return combine(
            transactionRepository.observeCategoryBreakdown(fromMs, toMs),
            metadataRepository.observeCategories(),
        ) { rows, categories ->
            val catMap: Map<Long, CategoryEntity> = categories.associateBy { it.id }
            val grandTotal = rows.sumOf { it.totalPaise }.coerceAtLeast(1L)
            rows.map { row ->
                val cat = row.categoryId?.let { catMap[it] }
                CategorySpend(
                    categoryId = row.categoryId,
                    name = cat?.name ?: "Other",
                    colorKey = cat?.colorKey ?: "other",
                    iconKey = cat?.iconKey ?: "category",
                    total = Money(row.totalPaise),
                    count = row.count,
                    share = row.totalPaise.toFloat() / grandTotal.toFloat(),
                )
            }
        }
    }
}

class GetTopPayeesUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(fromMs: Long, toMs: Long, limit: Int = 5): Flow<List<TopPayee>> {
        return transactionRepository.observeTopPayees(fromMs, toMs, limit).map { rows ->
            rows.map { row ->
                TopPayee(
                    name = row.payee,
                    total = Money(row.totalPaise),
                    count = row.count,
                )
            }
        }
    }
}

class GetReviewQueueUseCase @Inject constructor(
    private val rawMessageRepository: RawMessageRepository,
) {
    operator fun invoke(): Flow<List<RawMessageEntity>> = rawMessageRepository.observeReviewItems()
}

class ResolveReviewItemUseCase @Inject constructor(
    private val rawMessageRepository: RawMessageRepository,
) {
    suspend fun saveAsPayment(
        rawMessageId: Long,
        amount: Money,
        direction: Direction,
        payeeName: String?,
        payeeVpa: String?,
        accountLast4: String?,
        categoryId: Long?,
    ): Long? {
        return rawMessageRepository.resolveAsPayment(
            rawMessageId = rawMessageId,
            amount = amount,
            direction = direction,
            payeeName = payeeName,
            payeeVpa = payeeVpa,
            accountLast4 = accountLast4,
            categoryId = categoryId,
        )
    }

    suspend fun ignore(rawMessageId: Long) {
        rawMessageRepository.ignoreReviewItem(rawMessageId)
    }
}

data class CategoryRemainingSlice(
    val categoryId: Long?,
    val name: String,
    val colorKey: String,
    val allocated: Money,
    val spent: Money,
    val remaining: Money,
    val overspent: Money,
    val isUnallocatedPool: Boolean = false,
)

data class MonthlyBudgetOverview(
    val month: YearMonth = YearMonth.now(),
    val monthKey: String = "%04d-%02d".format(month.year, month.monthValue),
    val hasInitial: Boolean = false,
    val initialAmount: Money = Money.ZERO,
    val monthSpent: Money = Money.ZERO,
    val remainingBalance: Money = Money.ZERO,
    val allocatedTotal: Money = Money.ZERO,
    val unallocatedInitial: Money = Money.ZERO,
    val slices: List<CategoryRemainingSlice> = emptyList(),
)

class GetMonthlyBudgetOverviewUseCase @Inject constructor(
    private val monthlyPlanRepository: MonthlyPlanRepository,
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(
        monthProvider: () -> YearMonth = { YearMonth.now() },
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Flow<MonthlyBudgetOverview> {
        val ym = monthProvider()
        val monthKey = "%04d-%02d".format(ym.year, ym.monthValue)
        val monthStartMs = ym.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val monthEndMs = ym.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L

        return combine(
            monthlyPlanRepository.observeBudget(monthKey),
            monthlyPlanRepository.observeAllocations(monthKey),
            transactionRepository.observeCategoryBreakdown(monthStartMs, monthEndMs),
        ) { budget, allocations, breakdownRows ->
            val totalMonthSpentPaise = breakdownRows.sumOf { it.totalPaise }
            val initialPaise = budget?.initialPaise ?: 0L
            if (initialPaise <= 0L) {
                return@combine MonthlyBudgetOverview(
                    month = ym,
                    monthKey = monthKey,
                    hasInitial = false,
                    monthSpent = Money(totalMonthSpentPaise),
                )
            }

            val spentByCategory = breakdownRows.associate { it.categoryId to it.totalPaise }
            val allocatedSlices = allocations.map { row ->
                val cat = row.category
                val alloc = row.allocation.allocatedPaise
                val spent = spentByCategory[cat.id] ?: 0L
                val rem = (alloc - spent).coerceAtLeast(0L)
                val over = (spent - alloc).coerceAtLeast(0L)
                CategoryRemainingSlice(
                    categoryId = cat.id,
                    name = cat.name,
                    colorKey = cat.colorKey,
                    allocated = Money(alloc),
                    spent = Money(spent),
                    remaining = Money(rem),
                    overspent = Money(over),
                )
            }

            val allocatedTotalPaise = allocations.sumOf { it.allocation.allocatedPaise }
            val totalRemainingPaise = initialPaise - totalMonthSpentPaise
            val sumAllocatedRemaining = allocatedSlices.sumOf { it.remaining.paise }
            val otherLeftPaise = (totalRemainingPaise.coerceAtLeast(0L) - sumAllocatedRemaining).coerceAtLeast(0L)

            val allSlices = buildList {
                addAll(allocatedSlices)
                if (otherLeftPaise > 0L) {
                    add(
                        CategoryRemainingSlice(
                            categoryId = null,
                            name = if (allocatedSlices.isEmpty()) "Remaining" else "Unallocated",
                            colorKey = "other",
                            allocated = Money((initialPaise - allocatedTotalPaise).coerceAtLeast(0L)),
                            spent = Money.ZERO,
                            remaining = Money(otherLeftPaise),
                            overspent = Money.ZERO,
                            isUnallocatedPool = true,
                        )
                    )
                }
            }

            MonthlyBudgetOverview(
                month = ym,
                monthKey = monthKey,
                hasInitial = true,
                initialAmount = Money(initialPaise),
                monthSpent = Money(totalMonthSpentPaise),
                remainingBalance = Money(totalRemainingPaise),
                allocatedTotal = Money(allocatedTotalPaise),
                unallocatedInitial = Money(initialPaise - allocatedTotalPaise),
                slices = allSlices,
            )
        }
    }
}
