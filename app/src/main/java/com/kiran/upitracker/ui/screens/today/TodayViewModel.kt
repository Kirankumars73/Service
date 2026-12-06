package com.kiran.upitracker.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiran.upitracker.data.db.dao.TransactionWithCategory
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.MonthlyPlanRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.usecase.GetMonthlyBudgetOverviewUseCase
import com.kiran.upitracker.domain.usecase.GetTodaySummaryUseCase
import com.kiran.upitracker.domain.usecase.MonthlyBudgetOverview
import com.kiran.upitracker.domain.usecase.TodaySummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZonedDateTime
import javax.inject.Inject

sealed interface TodayUiState {
    data object Loading : TodayUiState
    data class Content(
        val summary: TodaySummary,
        val budgetOverview: MonthlyBudgetOverview = MonthlyBudgetOverview(),
        val categories: List<CategoryEntity> = emptyList(),
        val untaggedTransactions: List<TransactionWithCategory> = emptyList(),
    ) : TodayUiState
    data class Error(val message: String) : TodayUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TodayViewModel @Inject constructor(
    private val getTodaySummary: GetTodaySummaryUseCase,
    private val getMonthlyBudgetOverview: GetMonthlyBudgetOverviewUseCase,
    private val monthlyPlanRepository: MonthlyPlanRepository,
    private val metadataRepository: MetadataRepository,
    private val transactionRepository: TransactionRepository,
) : ViewModel() {

    private val currentDateFlow = flow {
        while (true) {
            val today = LocalDate.now()
            emit(today)
            val now = ZonedDateTime.now()
            val nextMidnight = today.plusDays(1).atStartOfDay(now.zone)
            val millisUntilMidnight = Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L)
            delay(millisUntilMidnight + 500L)
        }
    }

    private val smsPermissionGranted = MutableStateFlow(true)
    val hasSmsPermission: StateFlow<Boolean> = smsPermissionGranted

    val uiState: StateFlow<TodayUiState> = currentDateFlow
        .flatMapLatest { date ->
            val ym = YearMonth.from(date)
            combine(
                getTodaySummary(todayProvider = { date }),
                getMonthlyBudgetOverview(monthProvider = { ym }),
                metadataRepository.observeCategories(),
                transactionRepository.observeUntaggedDebits(limit = 10),
            ) { summary, budgetOverview, categories, untagged ->
                TodayUiState.Content(
                    summary = summary,
                    budgetOverview = budgetOverview,
                    categories = categories,
                    untaggedTransactions = untagged,
                ) as TodayUiState
            }.catch { emit(TodayUiState.Error(it.message ?: "Unable to load today's spending")) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TodayUiState.Loading,
        )

    fun updateSmsPermission(granted: Boolean) {
        smsPermissionGranted.value = granted
    }

    fun setMonthlyInitial(monthKey: String, amountText: String): Boolean {
        val trimmed = amountText.trim()
        if (trimmed.isEmpty()) {
            viewModelScope.launch {
                monthlyPlanRepository.setMonthlyInitial(monthKey, null)
            }
            return true
        }
        val parsed = Money.parse(trimmed) ?: return false
        if (parsed.paise <= 0L) {
            viewModelScope.launch {
                monthlyPlanRepository.setMonthlyInitial(monthKey, null)
            }
            return true
        }
        viewModelScope.launch {
            monthlyPlanRepository.setMonthlyInitial(monthKey, parsed)
        }
        return true
    }

    fun clearMonthlyPlan(monthKey: String) {
        viewModelScope.launch {
            monthlyPlanRepository.setMonthlyInitial(monthKey, null)
        }
    }

    fun setCategoryAllocation(monthKey: String, categoryId: Long, amountText: String): Boolean {
        val parsed = Money.parse(amountText.trim()) ?: return false
        if (parsed.paise <= 0L) return false
        viewModelScope.launch {
            monthlyPlanRepository.setCategoryAllocation(monthKey, categoryId, parsed)
        }
        return true
    }

    fun removeCategoryAllocation(monthKey: String, categoryId: Long) {
        viewModelScope.launch {
            monthlyPlanRepository.removeCategoryAllocation(monthKey, categoryId)
        }
    }

    fun createCategoryAndAllocate(monthKey: String, name: String, amountText: String?): Boolean {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return false
        val parsedAmount = amountText?.trim()?.takeIf { it.isNotEmpty() }?.let { Money.parse(it) }
        if (amountText != null && amountText.isNotBlank() && (parsedAmount == null || parsedAmount.paise <= 0L)) {
            return false
        }
        viewModelScope.launch {
            val catId = metadataRepository.createCategory(trimmed) ?: return@launch
            if (parsedAmount != null && parsedAmount.paise > 0L) {
                monthlyPlanRepository.setCategoryAllocation(monthKey, catId, parsedAmount)
            }
        }
        return true
    }

    fun quickTagTransaction(transactionId: Long, categoryId: Long) {
        viewModelScope.launch {
            transactionRepository.updateCategory(transactionId, categoryId)
        }
    }

    fun createCategoryAndTagTransaction(transactionId: Long, categoryName: String): Boolean {
        val trimmed = categoryName.trim()
        if (trimmed.isBlank()) return false
        viewModelScope.launch {
            val catId = metadataRepository.createCategory(trimmed) ?: return@launch
            transactionRepository.updateCategory(transactionId, catId)
        }
        return true
    }
}
