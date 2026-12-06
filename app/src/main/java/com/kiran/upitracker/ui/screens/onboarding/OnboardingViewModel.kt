package com.kiran.upitracker.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiran.upitracker.data.db.entity.BankSenderEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.ingestion.BackfillProgress
import com.kiran.upitracker.ingestion.BackfillScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class OnboardingStep {
    BANKS,
    PERMISSION,
    IMPORT,
}

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.BANKS,
    val banks: List<BankSenderEntity> = emptyList(),
    val permissionDenied: Boolean = false,
    val backfillProgress: BackfillProgress = BackfillProgress(),
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val metadataRepository: MetadataRepository,
    private val settingsStore: SettingsStore,
    private val backfillScheduler: BackfillScheduler,
) : ViewModel() {

    private val step = MutableStateFlow(OnboardingStep.BANKS)
    private val permissionDenied = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            settingsStore.settings
                .map { it.onboardingDone }
                .distinctUntilChanged()
                .collect { done ->
                    if (!done) {
                        step.value = OnboardingStep.BANKS
                        permissionDenied.value = false
                        metadataRepository.ensureDefaultsSeeded()
                    }
                }
        }
    }

    val uiState: StateFlow<OnboardingUiState> = combine(
        step,
        metadataRepository.observeBankSenders(),
        permissionDenied,
        backfillScheduler.observeProgress(),
    ) { currentStep, banks, denied, progress ->
        OnboardingUiState(
            step = currentStep,
            banks = banks,
            permissionDenied = denied,
            backfillProgress = progress,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OnboardingUiState(),
    )

    fun toggleBank(code: String, enabled: Boolean) {
        viewModelScope.launch {
            metadataRepository.setBankEnabled(code, enabled)
        }
    }

    fun proceedToPermission() {
        step.value = OnboardingStep.PERMISSION
    }

    fun onPermissionGranted() {
        permissionDenied.value = false
        step.value = OnboardingStep.IMPORT
        backfillScheduler.startBackfill(30)
    }

    fun onPermissionDenied() {
        permissionDenied.value = true
    }

    fun skipOrFinish() {
        viewModelScope.launch {
            settingsStore.setOnboardingDone(true)
        }
    }
}
