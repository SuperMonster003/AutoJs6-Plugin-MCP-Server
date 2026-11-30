package io.github.supermonster003.autojs6.plugin.mcp.server.ui

import android.app.Activity
import android.app.UiModeManager
import android.content.ComponentCallbacks
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build

/**
 * The night mode handed to the system on API 31+: the system keeps it per package and draws the
 * starting window of the next cold start with it, so the splash screen looks like the screens
 * instead of the system.
 */
internal object ApplicationNightModePolicy {
    /**
     * A [UiModeManager] `MODE_NIGHT_*` value, or null to keep the recorded one: following AutoJs6
     * whose settings are not known for now ([host] null) must not reset the recorded mode to the
     * system's unless AutoJs6 is gone ([hostAbsent]). AutoJs6 following the system is recorded as
     * automatic: a recorded yes or no hides the system's from the next process.
     */
    fun mode(host: HostAppearance?, hostAbsent: Boolean): Int? = following(host, hostAbsent)

    private fun following(host: HostAppearance?, hostAbsent: Boolean): Int? = when {
        host == null -> if (hostAbsent) UiModeManager.MODE_NIGHT_AUTO else null
        host.followsSystem -> UiModeManager.MODE_NIGHT_AUTO
        host.dark -> UiModeManager.MODE_NIGHT_YES
        else -> UiModeManager.MODE_NIGHT_NO
    }
}

internal object ApplicationNightModeSync {
    @Volatile
    private var applied: Int? = null

    /** The mode last handed to the system by this process; null before the first one. */
    internal val appliedForTest: Int?
        get() = applied

    /**
     * Records the night mode of the screens with the system, once per process and on every change.
     * An unchanged mode is not sent again; a changed one makes the system relaunch the screens like
     * any other night mode change.
     */
    fun sync(context: Context, host: HostAppearance?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val mode = ApplicationNightModePolicy.mode(host, host == null && hostAbsent(context))
        if (mode == null || mode == applied) return
        val manager = context.getSystemService(UiModeManager::class.java) ?: return
        runCatching { manager.setApplicationNightMode(mode) }
        applied = mode
    }

    /** AutoJs6 is not installed or is disabled; any other failure counts as present. */
    private fun hostAbsent(context: Context): Boolean = try {
        !context.packageManager.getApplicationInfo("org.autojs.autojs6", 0).enabled
    } catch (_: PackageManager.NameNotFoundException) {
        true
    } catch (_: RuntimeException) {
        false
    }
}

/**
 * The appearance of one page: AutoJs6 is read before the page is created and again whenever the page is
 * resumed. [context] is the base context of the page.
 */
internal class PageAppearance(private val page: Activity, context: Context) : ComponentCallbacks {
    val current: HostAppearance

    init {
        val host = HostAppearance.reader(context)
        ApplicationNightModeSync.sync(context, host)
        current = host ?: HostAppearance.fallback(context)
    }

    fun created() = page.applicationContext.registerComponentCallbacks(this)

    fun destroyed() = page.applicationContext.unregisterComponentCallbacks(this)

    /**
     * Whether the language, night mode or theme colors of AutoJs6 changed, so that the page has to be
     * recreated. The night mode is recorded first, so that both land together.
     */
    fun changed(): Boolean {
        val host = HostAppearance.reader(page)
        if ((host ?: HostAppearance.fallback(page)) == current) return false
        ApplicationNightModeSync.sync(page, host)
        return true
    }

    /**
     * The process can get its new night mode after a page was recreated for it, with no further callback
     * to the page; only the appearance without AutoJs6 depends on it.
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        if (current.dark != systemDark() && changed()) page.recreate()
    }

    @Deprecated("Deprecated in Java")
    override fun onLowMemory() = Unit
}
