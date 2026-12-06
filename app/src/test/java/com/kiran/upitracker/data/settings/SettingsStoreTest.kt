package com.kiran.upitracker.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.domain.model.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SettingsStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun defaultsAndPersistence_workAcrossStoreInstances() = runBlocking {
        val file = File(tempFolder.root, "test_settings.preferences_pb")
        val scope1 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val ds1 = PreferenceDataStoreFactory.create(scope = scope1) { file }
        val store1 = DataStoreSettingsStore(ds1)

        val initial = store1.snapshot()
        assertThat(initial.themeMode).isEqualTo(ThemeMode.DARK)
        assertThat(initial.reduceTransparency).isFalse()
        assertThat(initial.onboardingDone).isFalse()
        assertThat(initial.backfillDays).isEqualTo(30)
        assertThat(initial.showCredits).isTrue()

        store1.setThemeMode(ThemeMode.LIGHT)
        store1.setReduceTransparency(true)
        store1.setOnboardingDone(true)
        store1.setBackfillDays(60)
        store1.setShowCredits(false)
        store1.setLastBackfillAt(1_700_000_000_000L)
        scope1.cancel()

        val scope2 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val ds2 = PreferenceDataStoreFactory.create(scope = scope2) { file }
        val store2 = DataStoreSettingsStore(ds2)

        val restored = store2.snapshot()
        assertThat(restored.themeMode).isEqualTo(ThemeMode.LIGHT)
        assertThat(restored.reduceTransparency).isTrue()
        assertThat(restored.onboardingDone).isTrue()
        assertThat(restored.backfillDays).isEqualTo(60)
        assertThat(restored.showCredits).isFalse()
        assertThat(restored.lastBackfillAt).isEqualTo(1_700_000_000_000L)

        store2.clearAll()
        assertThat(store2.snapshot()).isEqualTo(AppSettings())
        scope2.cancel()
    }
}
