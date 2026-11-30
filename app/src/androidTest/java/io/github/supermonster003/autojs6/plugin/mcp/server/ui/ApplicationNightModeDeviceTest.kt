package io.github.supermonster003.autojs6.plugin.mcp.server.ui

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

/**
 * The night mode recorded with the system on API 31+. AutoJs6 is replaced at the reader; what is
 * recorded for the real one is recorded again afterwards. The case that ends in following the system
 * matters in a process that started under a recorded mode: run `-e held DARK|LIGHT -e class ...#hold`
 * before it, in its own process.
 */
class ApplicationNightModeDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val held = InstrumentationRegistry.getArguments().getString("held")
    private lateinit var reader: (Context) -> HostAppearance?

    @Before
    fun remember() {
        assumeTrue("UiModeManager.setApplicationNightMode needs API 31", Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        reader = HostAppearance.reader
    }

    @After
    fun restore() {
        if (!::reader.isInitialized || held != null) return
        HostAppearance.reader = reader
        open()
    }

    @Test
    fun followingAutoJs6RecordsItsAppearanceAndKeepsItWhileItIsNotReadable() {
        assumeTrue(held == null)
        host(dark = true)
        assertTrue(open())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)

        // The official AutoJs6 of the device is installed, so this one is only not readable for now.
        if (hostInstalled()) {
            HostAppearance.reader = { null }
            open()
            assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)
        }

        host(dark = false)
        assertFalse(open())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)

        hostFollowingTheSystem()
        assertSystem(open())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun aHostThatChangedSinceTheLastReadIsFollowed() {
        assumeTrue(held == null)
        host(dark = true)
        HostAppearance.reader = { result(dark = false) }
        assertFalse(open())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun aHostThatBeginsToFollowTheSystemDrawsTheSystem() {
        assumeTrue(held == null)
        HostAppearance.reader = { result(systemNight(), followsSystem = true) }
        assertSystem(open())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    /** Records [held] as the appearance of AutoJs6 for the next process (device scripts only). */
    @Test
    fun hold() {
        assumeTrue("only with -e held", held != null)
        host(dark = held == "DARK")
        assertEquals(held == "DARK", open())
    }

    private fun host(dark: Boolean) {
        HostAppearance.reader = { result(dark) }
    }

    private fun hostFollowingTheSystem() {
        HostAppearance.reader = { result(systemNight(), followsSystem = true) }
    }

    private fun result(dark: Boolean, followsSystem: Boolean = false) = HostAppearance("en", dark, -8_531, -8_531, followsSystem)

    private fun hostInstalled() = runCatching { context.packageManager.getApplicationInfo("org.autojs.autojs6", 0).enabled }.getOrDefault(false)

    /** What an AutoJs6 that follows the system reports as its night mode. */
    private fun systemNight() = context.getSystemService(UiModeManager::class.java).nightMode == UiModeManager.MODE_NIGHT_YES

    private fun assertSystem(dark: Boolean) {
        // Automatic schedules depend on the time of day; only the fixed system modes are compared.
        when (context.getSystemService(UiModeManager::class.java).nightMode) {
            UiModeManager.MODE_NIGHT_YES -> assertTrue("system dark", dark)
            UiModeManager.MODE_NIGHT_NO -> assertFalse("system light", dark)
            else -> Unit
        }
    }

    /** Opens the screen, lets the host refresh settle; whether the screen is drawn dark. */
    private fun open(): Boolean {
        var dark = false
        ActivityScenario.launch<McpServerSettingsActivity>(Intent(context, McpServerSettingsActivity::class.java)).use { scenario ->
            SystemClock.sleep(SETTLE_MILLIS)
            scenario.onActivity {
                dark = it.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
            }
        }
        return dark
    }

    private companion object {
        const val SETTLE_MILLIS = 1_500L
    }
}
