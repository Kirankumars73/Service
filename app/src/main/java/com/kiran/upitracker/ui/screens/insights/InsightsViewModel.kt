package com.kiran.upitracker.ui.screens.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.usecase.CategorySpend
import com.kiran.upitracker.domain.usecase.DailySpendPoint
import com.kiran.upitracker.domain.usecase.GetCategoryBreakdownUseCase
import com.kiran.upitracker.domain.usecase.GetDailySeriesUseCase
import com.kiran.upitracker.domain.usecase.GetTopPayeesUseCase
import com.kiran.upitracker.domain.usecase.InsightRange
import com.kiran.upitracker.domain.usecase.TopPayee
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

sealed interface InsightsUiState {
    data object Loading : InsightsUiState
    data class Content(
        val range: InsightRange,
        val periodLabel: String,
        val totalSpend: Money,
        val dailySeries: List<DailySpendPoint>,
        val categories: List<CategorySpend>,
        val topPayees: List<TopPayee>,
        val selectedBarIndex: Int?,
        val selectedCategoryId: Long?,
    ) : InsightsUiState
    data class Error(val message: String) : InsightsUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val getDailySeries: GetDailySeriesUseCase,
    private val getCategoryBreakdown: GetCategoryBreakdownUseCase,
    private val getTopPayees: GetTopPayeesUseCase,
) : ViewModel() {

    private val selectedRange = MutableStateFlow(InsightRange.MONTH)
    private val selectedBarIndex = MutableStateFlow<Int?>(null)
    private val selectedCategoryId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<InsightsUiState> = selectedRange
        .flatMapLatest { range ->
            val anchor = LocalDate.now()
            val (fromMs, toMs) = getDailySeries.rangeBounds(range, anchor)
            combine(
                transactionRepository.observeDebitSum(fromMs, toMs),
                getDailySeries(range, anchor),
                getCategoryBreakdown(fromMs, toMs),
                getTopPayees(fromMs, toMs, limit = 6),
                selectedBarIndex,
                selectedCategoryId,
            ) { args ->
                val totalPaise = args[0] as Long
                @Suppress("UNCHECKED_CAST")
                val series = args[1] as List<DailySpendPoint>
                @Suppress("UNCHECKED_CAST")
                val categories = args[2] as List<CategorySpend>
                @Suppress("UNCHECKED_CAST")
                val payees = args[3] as List<TopPayee>
                val barIdx = args[4] as Int?
                val catId = args[5] as Long?

                InsightsUiState.Content(
                    range = range,
                    periodLabel = formatPeriodLabel(range, anchor),
                    totalSpend = Money(totalPaise),
                    dailySeries = series,
                    categories = categories,
                    topPayees = payees,
                    selectedBarIndex = barIdx?.takeIf { it in series.indices },
                    selectedCategoryId = catId,
                ) as InsightsUiState
            }
        }
        .catch { emit(InsightsUiState.Error(it.message ?: "Unable to load insights")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = InsightsUiState.Loading,
        )

    fun selectRange(range: InsightRange) {
        selectedRange.value = range
        selectedBarIndex.value = null
        selectedCategoryId.value = null
    }

    fun selectBar(index: Int?) {
        selectedBarIndex.value = if (selectedBarIndex.value == index) null else index
    }

    fun selectCategory(categoryId: Long?) {
        selectedCategoryId.value = if (selectedCategoryId.value == categoryId) null else categoryId
    }

    private fun formatPeriodLabel(range: InsightRange, anchor: LocalDate): String {
        return when (range) {
            InsightRange.DAY -> "Spent today"
            InsightRange.WEEK -> "Spent in the last 7 days"
            InsightRange.MONTH -> "Spent in ${anchor.format(DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH))}"
            InsightRange.YEAR -> "Spent in ${anchor.year}"
        }
    }
}
