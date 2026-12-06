package com.kiran.upitracker.ui.screens.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiran.upitracker.data.db.dao.TransactionWithCategory
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.repo.RawMessageRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

enum class ActivityFilter(val label: String) {
    ALL("All"),
    DEBITS("Debits"),
    CREDITS("Credits"),
    NEEDS_REVIEW("Needs review"),
}

data class DayGroup(
    val date: LocalDate,
    val dayDebitTotal: Money,
    val items: List<TransactionWithCategory>,
)

sealed interface ActivityUiState {
    data object Loading : ActivityUiState
    data class Content(
        val query: String,
        val filter: ActivityFilter,
        val dayGroups: List<DayGroup>,
        val reviewItems: List<RawMessageEntity>,
        val reviewCount: Int,
        val lastDeleted: TransactionEntity?,
    ) : ActivityUiState
    data class Error(val message: String) : ActivityUiState
}

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val rawMessageRepository: RawMessageRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val activeFilter = MutableStateFlow(ActivityFilter.ALL)
    private val lastDeleted = MutableStateFlow<TransactionEntity?>(null)

    val uiState: StateFlow<ActivityUiState> = combine(
        transactionRepository.observeAll(),
        rawMessageRepository.observeReviewItems(),
        searchQuery,
        activeFilter,
        lastDeleted,
    ) { allRows, reviewItems, query, filter, deleted ->
        val trimmedQuery = query.trim().lowercase()
        val zone = ZoneId.systemDefault()

        val filteredTxns = if (filter == ActivityFilter.NEEDS_REVIEW) {
            emptyList()
        } else {
            allRows.filter { row ->
                val matchesFilter = when (filter) {
                    ActivityFilter.ALL -> true
                    ActivityFilter.DEBITS -> row.transaction.direction == Direction.DEBIT
                    ActivityFilter.CREDITS -> row.transaction.direction == Direction.CREDIT
                    ActivityFilter.NEEDS_REVIEW -> false
                }
                val matchesQuery = trimmedQuery.isEmpty() ||
                    (row.transaction.payeeName?.lowercase()?.contains(trimmedQuery) == true) ||
                    (row.transaction.payeeVpa?.lowercase()?.contains(trimmedQuery) == true) ||
                    (row.transaction.note?.lowercase()?.contains(trimmedQuery) == true) ||
                    (row.category?.name?.lowercase()?.contains(trimmedQuery) == true) ||
                    (row.transaction.upiRef?.contains(trimmedQuery) == true)
                matchesFilter && matchesQuery
            }
        }

        val groups = filteredTxns
            .groupBy { Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zone).toLocalDate() }
            .entries
            .sortedByDescending { it.key }
            .map { (date, items) ->
                val debitSum = items
                    .filter { it.transaction.direction == Direction.DEBIT }
                    .sumOf { it.transaction.amountPaise }
                DayGroup(
                    date = date,
                    dayDebitTotal = Money(debitSum),
                    items = items,
                )
            }

        val filteredReviews = if (trimmedQuery.isEmpty()) {
            reviewItems
        } else {
            reviewItems.filter {
                (it.body?.lowercase()?.contains(trimmedQuery) == true) ||
                    it.bankCode.lowercase().contains(trimmedQuery)
            }
        }

        ActivityUiState.Content(
            query = query,
            filter = filter,
            dayGroups = groups,
            reviewItems = filteredReviews,
            reviewCount = reviewItems.size,
            lastDeleted = deleted,
        ) as ActivityUiState
    }
        .catch { emit(ActivityUiState.Error(it.message ?: "Unable to load activity")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ActivityUiState.Loading,
        )

    fun setQuery(q: String) {
        searchQuery.value = q
    }

    fun setFilter(filter: ActivityFilter) {
        activeFilter.value = filter
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            val deleted = transactionRepository.deleteById(id)
            if (deleted != null) {
                lastDeleted.value = deleted
            }
        }
    }

    fun undoDelete() {
        val pending = lastDeleted.value ?: return
        lastDeleted.value = null
        viewModelScope.launch {
            transactionRepository.restore(pending)
        }
    }

    fun clearDeletedBanner() {
        lastDeleted.value = null
    }
}
