package io.github.supermonster003.autojs6.plugin.mcp.server.tools

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/**
 * The switches of one plugin that describes its own tools (roadmap P12, decision D34), keyed by its short name: [enabled]
 * turns the whole group on or off, [writes] admits its tools whose risk is not `readonly`. Null keeps the default.
 */
data class PluginGroupSwitch(
    val enabled: Boolean? = null,
    val writes: Boolean? = null,
)

/**
 * The per-group switches (roadmap P2.3, decision D6). Groups the document does not mention keep
 * their default, so a build that adds a group never silently enables or disables it for the user.
 *
 * [pluginGroups] holds the switches of the self-described plugin tools (roadmap P12, decision D34): one group per short
 * name, on by default for official and trusted plugins and off for user-granted ones, plus a sub-switch for the tools
 * that write, destroy or reach the network, off by default. Only explicit choices are stored, because the set of
 * plugins changes and their defaults depend on the trust the host reports.
 */
data class ToolPermissions(
    val overrides: Map<ToolGroup, Boolean> = emptyMap(),
    val allowShellRoot: Boolean = false,
    /** Roadmap P11 D26: the read-only tools may read absolute paths in shared storage; off by default. */
    val allowSharedStorageRead: Boolean = false,
    val pluginGroups: Map<String, PluginGroupSwitch> = emptyMap(),
) {

    fun isEnabled(group: ToolGroup): Boolean = overrides[group] ?: group.defaultEnabled

    fun with(group: ToolGroup, enabled: Boolean): ToolPermissions = copy(overrides = overrides + (group to enabled))

    /** Whether the group of the plugin with [shortName] is on; [userGranted] plugins start off. */
    fun isPluginGroupEnabled(shortName: String, userGranted: Boolean): Boolean = pluginGroups[shortName]?.enabled ?: !userGranted

    /** Whether the plugin with [shortName] may offer its tools that are not read-only; off by default. */
    fun arePluginWritesEnabled(shortName: String): Boolean = pluginGroups[shortName]?.writes ?: DEFAULT_PLUGIN_WRITES

    /** Whether [tool] may be listed and called under these switches. */
    fun allows(tool: PluginToolInfo): Boolean =
        isPluginGroupEnabled(tool.shortName, tool.userGranted) && (tool.readOnly || arePluginWritesEnabled(tool.shortName))

    fun withPluginGroup(shortName: String, enabled: Boolean): ToolPermissions =
        copy(pluginGroups = pluginGroups + (shortName to (pluginGroups[shortName] ?: PluginGroupSwitch()).copy(enabled = enabled)))

    fun withPluginWrites(shortName: String, enabled: Boolean): ToolPermissions =
        copy(pluginGroups = pluginGroups + (shortName to (pluginGroups[shortName] ?: PluginGroupSwitch()).copy(writes = enabled)))

    /**
     * The "Allow all" button of the settings page (feedback-680 P26.4, Q156 = B): every built-in group on, the three
     * that are off by default ([RISKY_GROUPS]) included, plus the root and shared storage switches. The plugin groups
     * keep their own switches.
     */
    fun allowAll(): ToolPermissions = copy(
        overrides = overrides + ToolGroup.entries.associateWith { true },
        allowShellRoot = true,
        allowSharedStorageRead = true,
    )

    /** The "Restore defaults" button (P26.4): the built-in groups and the two extra switches back to [DEFAULT]; the plugin groups keep theirs. */
    fun restoreDefaults(): ToolPermissions = copy(
        overrides = emptyMap(),
        allowShellRoot = DEFAULT.allowShellRoot,
        allowSharedStorageRead = DEFAULT.allowSharedStorageRead,
    )

    /** True when [allowAll] would change nothing. */
    val isAllAllowed: Boolean
        get() = effective.values.all { it } && allowShellRoot && allowSharedStorageRead

    /** True when [restoreDefaults] would change nothing. */
    val hasDefaultBuiltIns: Boolean
        get() = effective == DEFAULT.effective && allowShellRoot == DEFAULT.allowShellRoot && allowSharedStorageRead == DEFAULT.allowSharedStorageRead

    /** Every group with its effective value. */
    val effective: Map<ToolGroup, Boolean>
        get() = ToolGroup.entries.associateWith(::isEnabled)

    fun encode(): String = buildJsonObject {
        put("format", FORMAT)
        put("allowShellRoot", allowShellRoot)
        put("allowSharedStorageRead", allowSharedStorageRead)
        putJsonObject("groups") {
            ToolGroup.entries.forEach { group -> put(group.id, isEnabled(group)) }
        }
        if (pluginGroups.isNotEmpty()) {
            putJsonObject("pluginGroups") {
                pluginGroups.toSortedMap().forEach { (shortName, switch) ->
                    putJsonObject(shortName) {
                        switch.enabled?.let { put("enabled", it) }
                        switch.writes?.let { put("writes", it) }
                    }
                }
            }
        }
    }.toString()

    companion object {

        const val FORMAT = 1

        /** The default of the write sub-switch of a plugin group without an explicit choice. */
        const val DEFAULT_PLUGIN_WRITES = false

        val DEFAULT = ToolPermissions()

        /** The built-in groups that are off by default and turn on only by an explicit choice (P26.4 lists their risks). */
        val RISKY_GROUPS: List<ToolGroup> = ToolGroup.entries.filterNot { it.defaultEnabled }

        /**
         * Tolerant: unknown groups and non-boolean values are ignored, and every key the document lacks keeps its
         * default from [DEFAULT] and [ToolGroup.defaultEnabled] (feedback-680 P26.3), so a document without a `groups`
         * object still keeps its other switches.
         */
        fun decode(text: String?): ToolPermissions {
            val root = text?.let { runCatching { Json.parseToJsonElement(it) }.getOrNull() } as? JsonObject ?: return DEFAULT
            val overrides = LinkedHashMap<ToolGroup, Boolean>()
            (root["groups"] as? JsonObject)?.forEach { (id, value) ->
                val group = ToolGroup.fromId(id) ?: return@forEach
                val enabled = (value as? JsonPrimitive)?.booleanOrNull ?: return@forEach
                overrides[group] = enabled
            }
            fun flag(name: String, default: Boolean) = (root[name] as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull ?: default
            fun JsonObject.choice(name: String) = (this[name] as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull
            val pluginGroups = LinkedHashMap<String, PluginGroupSwitch>()
            (root["pluginGroups"] as? JsonObject)?.forEach { (shortName, value) ->
                val record = value as? JsonObject ?: return@forEach
                val switch = PluginGroupSwitch(record.choice("enabled"), record.choice("writes"))
                if (switch != PluginGroupSwitch()) pluginGroups[shortName] = switch
            }
            return ToolPermissions(
                overrides,
                flag("allowShellRoot", DEFAULT.allowShellRoot),
                flag("allowSharedStorageRead", DEFAULT.allowSharedStorageRead),
                pluginGroups,
            )
        }
    }
}
