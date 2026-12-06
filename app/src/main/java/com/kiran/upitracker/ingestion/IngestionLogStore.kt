package com.kiran.upitracker.ingestion

import com.kiran.upitracker.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class IngestionLogEntry(
    val timestamp: Long,
    val bankCode: String,
    val outcome: String,
    val reason: String,
)

/**
 * Debug-only in-memory ring buffer holding the last 50 ingestion outcomes without message bodies or amounts.
 */
@Singleton
class IngestionLogStore @Inject constructor() {
    private val _entries = MutableStateFlow<List<IngestionLogEntry>>(emptyList())
    val entries: StateFlow<List<IngestionLogEntry>> = _entries.asStateFlow()

    fun record(bankCode: String, outcome: String, reason: String, timestamp: Long = System.currentTimeMillis()) {
        if (!BuildConfig.DEBUG) return
        val entry = IngestionLogEntry(
            timestamp = timestamp,
            bankCode = bankCode,
            outcome = outcome,
            reason = reason,
        )
        _entries.update { current ->
            (listOf(entry) + current).take(MAX_ENTRIES)
        }
    }

    fun clear() {
        _entries.value = emptyList()
    }

    companion object {
        private const val MAX_ENTRIES = 50
    }
}
