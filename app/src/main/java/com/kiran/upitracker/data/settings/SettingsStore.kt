package com.kiran.upitracker.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kiran.upitracker.domain.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "upi_tracker_settings")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val reduceTransparency: Boolean = false,
    val onboardingDone: Boolean = false,
    val lastBackfillAt: Long = 0L,
    val backfillDays: Int = 30,
    val showCredits: Boolean = true,
)

interface SettingsStore {
    val settings: Flow<AppSettings>
    suspend fun snapshot(): AppSettings
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setReduceTransparency(enabled: Boolean)
    suspend fun setOnboardingDone(done: Boolean)
    suspend fun setLastBackfillAt(epochMillis: Long)
    suspend fun setBackfillDays(days: Int)
    suspend fun setShowCredits(show: Boolean)
    suspend fun clearAll()
}

@Singleton
class DataStoreSettingsStore(
    private val dataStore: DataStore<Preferences>,
) : SettingsStore {

    @Inject
    constructor(@ApplicationContext context: Context) : this(context.settingsDataStore)

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REDUCE_TRANSPARENCY = booleanPreferencesKey("reduce_transparency")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LAST_BACKFILL_AT = longPreferencesKey("last_backfill_at")
        val BACKFILL_DAYS = intPreferencesKey("backfill_days")
        val SHOW_CREDITS = booleanPreferencesKey("show_credits")
    }

    override val settings: Flow<AppSettings> = dataStore.data.map { prefs ->
        val modeName = prefs[Keys.THEME_MODE]
        val themeMode = modeName?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.DARK
        AppSettings(
            themeMode = themeMode,
            reduceTransparency = prefs[Keys.REDUCE_TRANSPARENCY] ?: false,
            onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
            lastBackfillAt = prefs[Keys.LAST_BACKFILL_AT] ?: 0L,
            backfillDays = prefs[Keys.BACKFILL_DAYS] ?: 30,
            showCredits = prefs[Keys.SHOW_CREDITS] ?: true,
        )
    }

    override suspend fun snapshot(): AppSettings = settings.first()

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setReduceTransparency(enabled: Boolean) {
        dataStore.edit { it[Keys.REDUCE_TRANSPARENCY] = enabled }
    }

    override suspend fun setOnboardingDone(done: Boolean) {
        dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    override suspend fun setLastBackfillAt(epochMillis: Long) {
        dataStore.edit { it[Keys.LAST_BACKFILL_AT] = epochMillis }
    }

    override suspend fun setBackfillDays(days: Int) {
        dataStore.edit { it[Keys.BACKFILL_DAYS] = days }
    }

    override suspend fun setShowCredits(show: Boolean) {
        dataStore.edit { it[Keys.SHOW_CREDITS] = show }
    }

    override suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}
