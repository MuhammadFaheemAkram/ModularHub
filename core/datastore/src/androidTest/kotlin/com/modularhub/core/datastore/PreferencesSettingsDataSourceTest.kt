package com.modularhub.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PreferencesSettingsDataSourceTest {
    private val dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val file = File(
        ApplicationProvider.getApplicationContext<Context>().cacheDir,
        "settings-${UUID.randomUUID()}.preferences_pb",
    )
    private val dataSource = PreferencesSettingsDataSource(
        PreferenceDataStoreFactory.create(
            scope = dataStoreScope,
            produceFile = { file },
        ),
    )

    @After
    fun tearDown() {
        dataStoreScope.cancel()
        file.delete()
    }

    @Test
    fun defaults_matchProductSettings() = runTest {
        val settings = dataSource.settings.first()

        assertFalse(settings.darkMode)
        assertTrue(settings.dynamicColor)
        assertTrue(settings.isFirstLaunch)
    }

    @Test
    fun writes_arePersistedAndObserved() = runTest {
        dataSource.setDarkMode(true)
        dataSource.setDynamicColor(false)
        dataSource.setFirstLaunchComplete()

        val settings = dataSource.settings.first()
        assertTrue(settings.darkMode)
        assertFalse(settings.dynamicColor)
        assertFalse(settings.isFirstLaunch)
    }
}
