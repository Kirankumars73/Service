package com.kiran.upitracker.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiran.upitracker.data.db.dao.TransactionWithCategory
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.domain.Categorizer
import com.kiran.upitracker.domain.model.Money
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionDetailUiState(
    val item: TransactionWithCategory? = null,
    val categories: List<CategoryEntity> = emptyList(),
    val offerAlwaysRuleForCategoryId: Long? = null,
    val alwaysUseRuleChecked: Boolean = false,
    val deleted: Boolean = false,
    val editError: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val metadataRepository: MetadataRepository,
    private val categorizer: Categorizer,
) : ViewModel() {

    private val transactionId = MutableStateFlow<Long?>(null)
    private val offerRuleCategoryId = MutableStateFlow<Long?>(null)
    private val alwaysUseChecked = MutableStateFlow(false)
    private val deletedFlag = MutableStateFlow(false)
    private val editError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TransactionDetailUiState> = transactionId
        .filterNotNull()
        .flatMapLatest { id ->
            combine(
                transactionRepository.observeWithCategoryById(id),
                metadataRepository.observeCategories(),
                offerRuleCategoryId,
                alwaysUseChecked,
                deletedFlag,
                editError,
            ) { args ->
                val item = args[0] as TransactionWithCategory?
                @Suppress("UNCHECKED_CAST")
                val categories = args[1] as List<CategoryEntity>
                val offerCat = args[2] as Long?
                val alwaysChecked = args[3] as Boolean
                val deleted = args[4] as Boolean
                val err = args[5] as String?
                TransactionDetailUiState(
                    item = item,
                    categories = categories,
                    offerAlwaysRuleForCategoryId = offerCat,
                    alwaysUseRuleChecked = alwaysChecked,
                    deleted = deleted || item == null,
                    editError = err,
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TransactionDetailUiState(),
        )

    fun load(id: Long) {
        if (transactionId.value != id || deletedFlag.value) {
            deletedFlag.value = false
            offerRuleCategoryId.value = null
            alwaysUseChecked.value = false
            editError.value = null
            transactionId.value = id
        }
    }

    fun clearEditError() {
        editError.value = null
    }

    fun selectCategory(categoryId: Long) {
        val current = uiState.value.item ?: return
        viewModelScope.launch {
            transactionRepository.updateCategory(current.transaction.id, categoryId)
            val payee = current.transaction.payeeName ?: current.transaction.payeeVpa
            if (!payee.isNullOrBlank()) {
                offerRuleCategoryId.value = categoryId
                alwaysUseChecked.value = false
            }
        }
    }

    fun createAndSelectCategory(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return false
        val current = uiState.value.item ?: return false
        viewModelScope.launch {
            val catId = metadataRepository.createCategory(trimmed) ?: return@launch
            transactionRepository.updateCategory(current.transaction.id, catId)
            val payee = current.transaction.payeeName ?: current.transaction.payeeVpa
            if (!payee.isNullOrBlank()) {
                offerRuleCategoryId.value = catId
                alwaysUseChecked.value = false
            }
        }
        return true
    }

    fun toggleAlwaysUseCategory(checked: Boolean) {
        val item = uiState.value.item ?: return
        val catId = offerRuleCategoryId.value ?: item.transaction.categoryId ?: return
        val payee = item.transaction.payeeName ?: item.transaction.payeeVpa ?: return
        alwaysUseChecked.value = checked
        if (checked) {
            viewModelScope.launch {
                categorizer.learn(payee, catId)
            }
        }
    }

    fun saveEdits(amountText: String, payeeText: String, noteText: String): Boolean {
        val item = uiState.value.item ?: return false
        val parsed = Money.parse(amountText)
        if (parsed == null || parsed.paise <= 0L) {
            editError.value = "Enter a valid amount greater than zero."
            return false
        }
        editError.value = null
        viewModelScope.launch {
            transactionRepository.updateDetails(
                id = item.transaction.id,
                amount = parsed,
                payeeName = payeeText,
                note = noteText,
                categoryId = item.transaction.categoryId,
            )
        }
        return true
    }

    fun delete() {
        val id = transactionId.value ?: return
        viewModelScope.launch {
            transactionRepository.deleteById(id)
            deletedFlag.value = true
        }
    }
}
