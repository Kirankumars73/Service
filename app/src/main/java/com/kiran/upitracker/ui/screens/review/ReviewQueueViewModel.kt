package com.kiran.upitracker.ui.screens.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.usecase.GetReviewQueueUseCase
import com.kiran.upitracker.domain.usecase.ResolveReviewItemUseCase
import com.kiran.upitracker.parsing.FieldExtractors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

data class ReviewItemDraft(
    val raw: RawMessageEntity,
    val extractedAmountText: String,
    val extractedPayee: String,
    val extractedVpa: String?,
    val extractedAccountLast4: String?,
    val missingAmount: Boolean,
    val missingPayee: Boolean,
)

data class ReviewQueueUiState(
    val items: List<ReviewItemDraft> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val message: String? = null,
)

@HiltViewModel
class ReviewQueueViewModel @Inject constructor(
    getReviewQueue: GetReviewQueueUseCase,
    metadataRepository: MetadataRepository,
    private val resolveReviewItem: ResolveReviewItemUseCase,
) : ViewModel() {

    private val saveMutex = Mutex()
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ReviewQueueUiState> = combine(
        getReviewQueue(),
        metadataRepository.observeCategories(),
        statusMessage,
    ) { raws, categories, msg ->
        val drafts = raws.map { raw ->
            val body = raw.body.orEmpty()
            val amount = FieldExtractors.extractAmount(body)
            val vpa = FieldExtractors.extractPayeeVpa(body)
            val payee = FieldExtractors.extractPayeeName(body, vpa).orEmpty()
            val acct = FieldExtractors.extractAccountLast4(body)
            ReviewItemDraft(
                raw = raw,
                extractedAmountText = amount?.formatCsvDecimal().orEmpty(),
                extractedPayee = payee,
                extractedVpa = vpa,
                extractedAccountLast4 = acct,
                missingAmount = amount == null || amount.paise <= 0L,
                missingPayee = payee.isBlank(),
            )
        }
        ReviewQueueUiState(
            items = drafts,
            categories = categories,
            message = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReviewQueueUiState(),
    )

    fun saveAsPayment(
        rawMessageId: Long,
        amountText: String,
        payeeText: String,
        vpaText: String?,
        accountLast4: String?,
        categoryId: Long?,
        direction: Direction = Direction.DEBIT,
    ): Boolean {
        val money = Money.parse(amountText)
        if (money == null || money.paise <= 0L) {
            statusMessage.value = "Couldn't read the amount. Add it to save this payment."
            return false
        }
        viewModelScope.launch {
            saveMutex.withLock {
                resolveReviewItem.saveAsPayment(
                    rawMessageId = rawMessageId,
                    amount = money,
                    direction = direction,
                    payeeName = payeeText,
                    payeeVpa = vpaText,
                    accountLast4 = accountLast4,
                    categoryId = categoryId,
                )
            }
            statusMessage.value = "Saved payment"
        }
        return true
    }

    fun ignore(rawMessageId: Long) {
        viewModelScope.launch {
            saveMutex.withLock {
                resolveReviewItem.ignore(rawMessageId)
            }
        }
    }

    fun clearMessage() {
        statusMessage.value = null
    }
}
