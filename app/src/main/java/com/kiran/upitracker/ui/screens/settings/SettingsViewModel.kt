package com.kiran.upitracker.ui.screens.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiran.upitracker.data.db.entity.BankSenderEntity
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.MerchantRuleEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.settings.AppSettings
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.model.ThemeMode
import com.kiran.upitracker.export.CsvExporter
import com.kiran.upitracker.ingestion.BackfillProgress
import com.kiran.upitracker.ingestion.BackfillScheduler
import com.kiran.upitracker.ingestion.IngestionLogEntry
import com.kiran.upitracker.ingestion.IngestionLogStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val banks: List<BankSenderEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val rules: List<MerchantRuleEntity> = emptyList(),
    val backfillProgress: BackfillProgress = BackfillProgress(),
    val debugLogs: List<IngestionLogEntry> = emptyList(),
    val allBanksDisabledWarning: Boolean = false,
    val statusBanner: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsStore: SettingsStore,
    private val metadataRepository: MetadataRepository,
    private val backfillScheduler: BackfillScheduler,
    private val csvExporter: CsvExporter,
    private val ingestionLogStore: IngestionLogStore,
) : ViewModel() {

    private val statusBanner = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsStore.settings,
        metadataRepository.observeBankSenders(),
        metadataRepository.observeCategories(),
        metadataRepository.observeMerchantRules(),
        backfillScheduler.observeProgress(),
        ingestionLogStore.entries,
        statusBanner,
    ) { args ->
        val settings = args[0] as AppSettings
        @Suppress("UNCHECKED_CAST")
        val banks = args[1] as List<BankSenderEntity>
        @Suppress("UNCHECKED_CAST")
        val categories = args[2] as List<CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val rules = args[3] as List<MerchantRuleEntity>
        val progress = args[4] as BackfillProgress
        @Suppress("UNCHECKED_CAST")
        val logs = args[5] as List<IngestionLogEntry>
        val banner = args[6] as String?

        SettingsUiState(
            settings = settings,
            banks = banks,
            categories = categories,
            rules = rules,
            backfillProgress = progress,
            debugLogs = logs,
            allBanksDisabledWarning = banks.isNotEmpty() && banks.none { it.enabled },
            statusBanner = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun setReduceTransparency(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setReduceTransparency(enabled) }
    }

    fun setShowCredits(show: Boolean) {
        viewModelScope.launch { settingsStore.setShowCredits(show) }
    }

    fun toggleBank(code: String, enabled: Boolean) {
        viewModelScope.launch { metadataRepository.setBankEnabled(code, enabled) }
    }

    fun addRule(pattern: String, categoryId: Long) {
        viewModelScope.launch { metadataRepository.addUserRule(pattern, categoryId) }
    }

    fun deleteRule(id: Long) {
        viewModelScope.launch { metadataRepository.deleteRule(id) }
    }

    fun runBackfillNow() {
        backfillScheduler.startBackfill(uiState.value.settings.backfillDays)
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            val result = csvExporter.exportToUri(uri)
            statusBanner.value = result.fold(
                onSuccess = { count -> "Exported $count payments to CSV" },
                onFailure = { "Export failed. Please try again." },
            )
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            backfillScheduler.cancelBackfill()
            metadataRepository.deleteAllData()
            ingestionLogStore.clear()
            statusBanner.value = "Deleted"
        }
    }

    fun clearBanner() {
        statusBanner.value = null
    }
}
