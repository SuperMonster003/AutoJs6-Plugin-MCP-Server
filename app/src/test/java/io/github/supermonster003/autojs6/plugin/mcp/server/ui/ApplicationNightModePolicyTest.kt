package io.github.supermonster003.autojs6.plugin.mcp.server.ui

import android.app.UiModeManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApplicationNightModePolicyTest {
    @Test
    fun followingAutoJs6RecordsItsAppearance() {
        listOf(true, false).forEach { absent ->
            assertEquals(UiModeManager.MODE_NIGHT_YES, follow(host(dark = true), absent))
            assertEquals(UiModeManager.MODE_NIGHT_NO, follow(host(dark = false), absent))
        }
    }

    @Test
    fun anAutoJs6ThatFollowsTheSystemIsAutomatic() {
        listOf(true, false).forEach { dark ->
            assertEquals(UiModeManager.MODE_NIGHT_AUTO, follow(host(dark, followsSystem = true), absent = false))
        }
    }

    @Test
    fun anAutoJs6ThatIsNotReadableForNowKeepsTheRecordedMode() {
        assertNull(follow(null, absent = false))
    }

    @Test
    fun aMissingOrDisabledAutoJs6IsAutomatic() {
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, follow(null, absent = true))
    }

    private fun follow(host: HostAppearance?, absent: Boolean) = ApplicationNightModePolicy.mode(host, absent)

    private fun host(dark: Boolean, followsSystem: Boolean = false) = HostAppearance("en", dark, -1, -1, followsSystem)
}
