package io.github.supermonster003.autojs6.plugin.mcp.server.ui

import android.content.Context
import android.annotation.SuppressLint
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.os.LocaleList
import org.autojs.plugin.common.api.AutoJs6HostSettingsContract as HostSettings
import java.util.Locale

/** Optional host snapshot. A missing, old, or inaccessible provider uses Android's configuration. */
data class HostAppearance(
    val languageTag: String,
    val dark: Boolean,
    val primary: Int,
    val accent: Int,
    /** The night mode policy of AutoJs6 is to follow the system. */
    val followsSystem: Boolean = false,
) {
    @SuppressLint("AppBundleLocaleChanges") // The single APK contains every locale; no language split is distributed.
    fun wrap(context: Context): Context {
        val config = Configuration(context.resources.configuration)
        config.setLocales(LocaleList(Locale.forLanguageTag(languageTag)))
        config.uiMode = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
            if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        return context.createConfigurationContext(config)
    }

    /** The platform theme the plugin's pages start from. */
    val themeResource: Int
        get() = if (dark) android.R.style.Theme_Material_NoActionBar else android.R.style.Theme_Material_Light_NoActionBar

    companion object {
        /** Replaced by instrumentation only. */
        @Volatile
        internal var reader: (Context) -> HostAppearance? = ::ask

        /** What a page uses without AutoJs6: the language of [context] and the night mode of the process. */
        internal fun fallback(context: Context) = HostAppearance(context.resources.configuration.locales[0].toLanguageTag(),
            systemDark(), 0xff00695c.toInt(), 0xff008577.toInt())

        /** The settings of AutoJs6, or null while it does not answer. */
        private fun ask(context: Context): HostAppearance? {
            val fallback = fallback(context)
            return runCatching {
                val settings = context.contentResolver.call(Uri.parse(HostSettings.CONTENT_URI), HostSettings.METHOD_GET_SETTINGS, null, null)
                    ?: return null
                if (settings.getInt(HostSettings.KEY_PROTOCOL_VERSION) != HostSettings.PROTOCOL_VERSION) return null
                val tag = settings.getString(HostSettings.KEY_RESOLVED_LANGUAGE_TAG)?.takeIf { Locale.forLanguageTag(it).language.isNotEmpty() }
                    ?: fallback.languageTag
                fallback.copy(languageTag = tag, dark = settings.getBoolean(HostSettings.KEY_DARK_MODE_ACTIVE, fallback.dark),
                    primary = settings.getInt(HostSettings.KEY_THEME_COLOR_PRIMARY, fallback.primary),
                    accent = settings.getInt(HostSettings.KEY_THEME_COLOR_ACCENT, fallback.accent),
                    followsSystem = settings.getString(HostSettings.KEY_DARK_MODE_POLICY) == HostSettings.DARK_MODE_FOLLOW_SYSTEM)
            }.getOrNull()
        }
    }
}

/**
 * The night mode of the process: the system's, or the recorded one while there is one. The
 * configuration of an Activity can still carry the old mode while a recorded one is being replaced.
 */
internal fun systemDark(): Boolean =
    Resources.getSystem().configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
