package com.wxn.reader.presentation.home

import android.app.Application
import com.wxn.reader.data.source.local.AppPreferencesUtil
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ShelfPreferencesTest {
    @Test
    fun savingLastBookWithAnOlderSnapshotKeepsTheSelectedShelf() = runBlocking {
        val prefs = AppPreferencesUtil(RuntimeEnvironment.getApplication())
        val beforeSelection = prefs.appPrefsFlow.first()
        prefs.updateLastOpenShelf(42L)
        prefs.updateAppPreferences(beforeSelection.copy(lastBookId = 7L, autoOpenLastRead = true))

        val restored = prefs.appPrefsFlow.first()
        assertEquals(42L, restored.lastOpenShelfId)
        assertEquals(7L, restored.lastBookId)
        assertEquals(true, restored.autoOpenLastRead)

        prefs.updateLastOpenShelf(null)
        prefs.updateAppPreferences(restored.copy(lastBookId = 9L))
        assertEquals(0L, prefs.appPrefsFlow.first().lastOpenShelfId)
    }
}
