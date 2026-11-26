package io.github.supermonster003.autojs6.plugin.mcp.server.ui

import android.Manifest
import android.app.AlertDialog
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.provider.Settings
import android.text.InputFilter
import android.text.InputType
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import io.github.supermonster003.autojs6.plugin.mcp.server.McpServerPlugin
import io.github.supermonster003.autojs6.plugin.mcp.server.hostVersionCode
import io.github.supermonster003.autojs6.plugin.mcp.server.LocalNetworkAccess
import io.github.supermonster003.autojs6.plugin.mcp.server.LocalNetworkPermissionActivity
import io.github.supermonster003.autojs6.plugin.mcp.server.mcpServerPluginRuntimeInfo
import io.github.supermonster003.autojs6.plugin.mcp.server.R
import io.github.supermonster003.autojs6.plugin.mcp.server.host.SessionStatus
import io.github.supermonster003.autojs6.plugin.mcp.server.server.AddressClass
import io.github.supermonster003.autojs6.plugin.mcp.server.server.BackgroundRestriction
import io.github.supermonster003.autojs6.plugin.mcp.server.server.LanAddressWatcher
import io.github.supermonster003.autojs6.plugin.mcp.server.server.McpHttpServer
import io.github.supermonster003.autojs6.plugin.mcp.server.server.PairedClient
import io.github.supermonster003.autojs6.plugin.mcp.server.server.PairingCoordinator
import io.github.supermonster003.autojs6.plugin.mcp.server.server.ServerStatus
import io.github.supermonster003.autojs6.plugin.mcp.server.store.*
import io.github.supermonster003.autojs6.plugin.mcp.server.tools.*
import org.autojs.plugin.mcp.server.api.McpServerContract as C
import java.util.concurrent.Executors
import java.util.Locale

/** Settings run in the main process; only the private receiver reaches the listener process. */
class McpServerSettingsActivity : SettingsPageActivity() {
    private val main = Handler(Looper.getMainLooper())
    private val io = Executors.newSingleThreadExecutor { Thread(it, "mcp-settings-store") }
    private val configStore by lazy { ServerConfigStore(this) }
    private val groups by lazy { ToolPermissionStore(this) }
    private val tokens by lazy { TokenStore(this) }
    private val clients by lazy { PairedClientStore(this) }
    private val statuses by lazy { ServerStatusStore(this) }
    private val pluginToolGroups by lazy { PluginToolsSnapshotStore(this) }
    private var config = ServerConfig()
    private var status = SessionStatus(C.STATE_STOPPED)
    private var paired = emptyList<PairedClient>()
    /** The LAN endpoints of every interface at the configured port, listed whether or not the LAN switch is on. */
    private var lanUrls = emptyList<String>()
    private var ready = false
    private var resumed = false
    private var reading = false
    private var rendering = false
    /** Set on resume: the first render with a running listener asks it to re-show a pending pairing prompt. */
    private var pairingNudge = false
    internal var dialog: AlertDialog? = null
        private set
    internal var secretDialog: AlertDialog? = null
        private set
    /** "Open general settings": shown only when the installed AutoJs6 has that page (6.8.1 and later). */
    private var generalSettingsItem: MenuItem? = null
    private lateinit var stateText: TextView
    private lateinit var endpointText: TextView
    private lateinit var portButton: Button
    private lateinit var stopButton: Button
    private lateinit var idleStopButton: Button
    private lateinit var restrictedHint: TextView
    private lateinit var batteryButton: Button
    private lateinit var notificationsHint: TextView
    private lateinit var tokenText: TextView
    private lateinit var requireToken: Switch
    private lateinit var allowAllButton: Button
    private lateinit var restoreDefaultsButton: Button
    private lateinit var lan: Switch
    private lateinit var lanAddressText: TextView
    private lateinit var lanHint: TextView
    private lateinit var lanReminder: Switch
    private lateinit var developer: Switch
    private lateinit var rootShell: Switch
    private lateinit var sharedStorage: Switch
    private lateinit var pairedRows: LinearLayout
    private lateinit var pluginRows: LinearLayout
    private val groupSwitches = linkedMapOf<ToolGroup, Switch>()
    /** The plugin groups the rows were built for; the rows are rebuilt only when this changes. */
    private var shownPluginGroups: List<PluginToolsGroup>? = null
    private val pluginGroupSwitches = linkedMapOf<String, Pair<Switch, Switch?>>()
    private val refresh = object : Runnable {
        override fun run() {
            if (resumed && !reading) work {}
            if (resumed) main.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page(getString(R.string.settings_title))
        generalSettingsItem = toolbar.menu.add(Menu.NONE, MENU_GENERAL_SETTINGS, Menu.NONE, R.string.settings_open_general_settings).apply {
            setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER)
            isVisible = false
        }
        toolbar.overflowIcon = toolbar.overflowIcon?.mutate()?.apply { setTint(toolbarForeground) }
        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId != MENU_GENERAL_SETTINGS) return@setOnMenuItemClickListener false
            openGeneralSettings()
            true
        }
        updateGeneralSettingsItem()
        // Feedback-680 P26.2: the LAN switch, the addresses a computer can use and a one-tap client config come first.
        card(R.string.settings_connection).also { box ->
            stateText = label(getString(R.string.settings_loading), box, 20f)
            endpointText = label("", box).apply { setTextIsSelectable(true) }
            lan = toggle(R.string.settings_lan, box) { enabled ->
                if (enabled) confirm(R.string.settings_lan, R.string.settings_lan_warning) {
                    if (LocalNetworkAccess.isGranted(this)) saveConfig { it.copy(bindScope = BindScope.LAN) }
                    else {
                        lan.isChecked = false
                        localNetworkPermission()
                    }
                } else saveConfig { it.copy(bindScope = BindScope.LOOPBACK) }
            }
            lanAddressText = label("", box).apply { setTextIsSelectable(true) }
            lanHint = label(getString(R.string.settings_lan_hint), box).apply { setTextColor(secondary); visibility = View.GONE }
            button(R.string.settings_copy_config, box, ::copyClientConfig)
            label(getString(R.string.settings_connection_hint), box).setTextColor(secondary)
            button(R.string.settings_copy_adb, box) { if (ready) copy(ClientConfigSnippet.adbForward(config.port), false) }
            stopButton = button(R.string.server_action_stop, box) { work { McpSettingsReceiver.send(this, McpSettingsReceiver.STOP) } }
            idleStopButton = button(R.string.settings_idle_stop_off, box, ::chooseIdleStop)
            label(getString(R.string.settings_idle_stop_hint), box).setTextColor(secondary)
            restrictedHint = label(getString(R.string.settings_background_restricted), box).apply { visibility = View.GONE }
            batteryButton = button(R.string.settings_battery_settings, box, ::batterySettings).apply { visibility = View.GONE }
            button(R.string.settings_open_host, box, ::openHost)
            val notificationsOff = if (McpServerPlugin.showsPairingOverHost(hostVersionCode())) R.string.settings_notifications_off_host else R.string.settings_notifications_off
            notificationsHint = label(getString(notificationsOff), box).apply { visibility = View.GONE }
            button(R.string.settings_notifications, box, ::notifications)
        }
        card(R.string.settings_network).also { box ->
            if (Build.VERSION.SDK_INT >= 37) {
                label(getString(R.string.local_network_explanation), box).setTextColor(secondary)
                button(R.string.local_network_allow, box, ::localNetworkPermission)
            }
            portButton = button(R.string.settings_port, box, ::editPort)
            lanReminder = toggle(R.string.settings_lan_reminder, box) { enabled -> saveConfig { it.copy(lanReminder = enabled) } }
            label(getString(R.string.settings_network_hint), box).setTextColor(secondary)
        }
        card(R.string.settings_token).also { box ->
            tokenText = label("", box)
            // Feedback-680 P26.5 (Q155 = A): only LAN sources may skip the token, each computer still pairs by its address.
            requireToken = toggle(R.string.settings_require_token, box) { enabled ->
                if (enabled) saveConfig { it.copy(requireToken = true) }
                else confirm(R.string.settings_require_token, R.string.settings_require_token_warning) { saveConfig { it.copy(requireToken = false) } }
            }
            label(getString(R.string.settings_require_token_hint), box).setTextColor(secondary)
            label(getString(R.string.settings_token_hint), box).setTextColor(secondary)
            button(R.string.settings_show_token, box) { work {
                val token = tokens.current()
                main.post { if (resumed) showSecret(getString(R.string.settings_token), token) }
            } }
            button(R.string.settings_rotate_token, box) { confirm(R.string.settings_rotate_token, R.string.settings_rotate_warning) {
                work {
                    val fresh = tokens.rotate()
                    check(tokens.current() == fresh)
                    McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH)
                }
            } }
        }
        card(R.string.settings_paired_clients).also { box ->
            pairedRows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            box.addView(pairedRows)
            button(R.string.settings_revoke_all, box) { confirm(R.string.settings_revoke_all, R.string.settings_revoke_warning) {
                work { clients.clear(); check(clients.all().isEmpty()); McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH) }
            } }
        }
        card(R.string.settings_tools).also { box ->
            label(getString(R.string.settings_tools_hint), box).setTextColor(secondary)
            // Feedback-680 P26.4 (Q156 = B): every built-in group plus root and shared storage, after a confirmation
            // that names each risk; nothing changes before it. "Restore defaults" leaves the plugin groups alone.
            allowAllButton = button(R.string.settings_allow_all, box) { confirm(getString(R.string.settings_allow_all), allowAllMessage()) {
                work { groups.update { it.allowAll() }; McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH) }
            } }
            restoreDefaultsButton = button(R.string.settings_restore_defaults, box) {
                confirm(R.string.settings_restore_defaults, R.string.settings_restore_defaults_warning) {
                    work { groups.update { it.restoreDefaults() }; McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH) }
                }
            }
            ToolGroup.entries.forEach { group ->
                if (group == ToolGroup.PLUGIN_FAMILIES.firstOrNull()) label(getString(R.string.settings_plugin_groups_hint), box).setTextColor(secondary)
                val title = groupTitle(group)
                groupSwitches[group] = toggle(title, box) { enabled ->
                    val save = { work { groups.update { it.with(group, enabled) }; McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH) } }
                    if (enabled && !group.defaultEnabled) confirm(getString(title), getString(R.string.settings_dangerous_group, getString(title)), save)
                    else save()
                }
            }
            rootShell = toggle(R.string.settings_shell_root, box) { enabled ->
                val save = { work { groups.update { it.copy(allowShellRoot = enabled) }; McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH) } }
                if (enabled) confirm(getString(R.string.settings_shell_root), getString(R.string.settings_root_warning), save) else save()
            }
            // Roadmap P11 D26: read-only access to shared storage for the recognition, media and list / stat tools.
            sharedStorage = toggle(R.string.settings_shared_storage, box) { enabled ->
                val save = { work { groups.update { it.copy(allowSharedStorageRead = enabled) }; McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH) } }
                if (enabled) confirm(getString(R.string.settings_shared_storage), getString(R.string.settings_shared_storage_warning), save) else save()
            }
            label(getString(R.string.settings_shared_storage_hint), box).setTextColor(secondary)
        }
        // Roadmap P12 D34 / D46: one group per plugin that describes its own tools, built from the listener's snapshot.
        card(R.string.settings_plugin_tools).also { box ->
            label(getString(R.string.settings_plugin_tools_hint), box).setTextColor(secondary)
            pluginRows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            box.addView(pluginRows)
        }
        card(R.string.settings_clients).also { box ->
            label(getString(R.string.settings_clients_hint), box).setTextColor(secondary)
            McpClient.entries.forEach { client -> button(clientTitle(client), box) { chooseEndpoint(client) } }
        }
        card(R.string.settings_more).also { box ->
            developer = toggle(R.string.settings_developer, box) { enabled ->
                if (enabled) confirm(R.string.settings_developer, R.string.settings_developer_warning) { saveConfig { it.copy(developerMode = true) } }
                else saveConfig { it.copy(developerMode = false) }
            }
            button(R.string.settings_release_history, box) { openReleaseHistory() }
            button(R.string.settings_about, box) {
                val info = mcpServerPluginRuntimeInfo()
                dialog = AlertDialog.Builder(this).setTitle(R.string.settings_about)
                    .setMessage(getString(R.string.settings_about_text, info.versionName, info.versionCode))
                    .setPositiveButton(android.R.string.ok, null).showThemed()
            }
        }
        showClients(emptyList(), force = true)
    }

    override fun onResume() {
        super.onResume()
        if (HostAppearance.read(this) != appearance) { recreate(); return }
        updateGeneralSettingsItem()
        resumed = true
        pairingNudge = true
        main.post(refresh)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // The general settings page of AutoJs6 brings this page back (CLEAR_TOP | SINGLE_TOP) instead of opening a
        // second one; the page reads nothing from the intent, so it keeps its state.
        setIntent(intent)
    }

    override fun onPause() {
        resumed = false
        main.removeCallbacks(refresh)
        secretDialog?.dismiss()
        secretDialog = null
        dialog?.dismiss()
        dialog = null
        super.onPause()
    }

    override fun onDestroy() {
        main.removeCallbacksAndMessages(null)
        io.shutdown()
        super.onDestroy()
    }

    private fun work(action: () -> Unit) {
        if (io.isShutdown) return
        reading = true
        io.execute {
            val result = runCatching {
                action()
                val config = configStore.load()
                // The LAN addresses come from the interfaces directly, so they show before the listener runs and while
                // the LAN switch is still off (P26.2).
                val lanUrls = McpHttpServer.endpointUrls(config.copy(bindScope = BindScope.LAN), LanAddressWatcher.currentAddresses()).drop(1)
                Snapshot(config, statuses.load(), groups.load(), clients.all(), tokens.tail(), lanUrls, BackgroundRestriction.isRestricted(this), pluginToolGroups.load())
            }
            main.post {
                reading = false
                if (!isDestroyed) result.onSuccess(::render).onFailure { toast(R.string.settings_save_failed) }
            }
        }
    }

    private data class Snapshot(
        val config: ServerConfig, val status: SessionStatus, val groups: ToolPermissions, val clients: List<PairedClient>, val tokenTail: String,
        val lanUrls: List<String>, val restricted: Boolean, val pluginGroups: List<PluginToolsGroup>,
    )

    private fun render(snapshot: Snapshot) {
        config = snapshot.config; status = snapshot.status; ready = true; rendering = true
        try {
            stateText.text = getString(when (status.state) {
                C.STATE_RUNNING -> if (status.hostAvailable) R.string.settings_running else R.string.server_host_disconnected
                C.STATE_STARTING -> R.string.server_state_starting
                C.STATE_STOPPING -> R.string.settings_stopping
                C.STATE_FAILED -> R.string.settings_failed
                C.STATE_STOPPED -> if (status.lastErrorCode == ServerStatus.REASON_IDLE_TIMEOUT) R.string.settings_stopped_idle else R.string.server_state_stopped
                else -> R.string.server_state_stopped
            })
            // The LAN addresses have their own line below the switch.
            endpointText.text = status.endpoints.filter(ClientConfigSnippet::isLoopback).joinToString("\n").ifEmpty { "http://127.0.0.1:${config.port}/mcp" }
            stopButton.isEnabled = status.state in setOf(C.STATE_RUNNING, C.STATE_STARTING)
            idleStopButton.text = if (config.idleStopMinutes > 0) getString(R.string.settings_idle_stop_value, config.idleStopMinutes) else getString(R.string.settings_idle_stop_off)
            restrictedHint.visibility = if (snapshot.restricted) View.VISIBLE else View.GONE
            batteryButton.visibility = restrictedHint.visibility
            notificationsHint.visibility = if (pairingNotificationsOff()) View.VISIBLE else View.GONE
            if (pairingNudge) {
                pairingNudge = false
                // A prompt the listener could not start from the background can be shown now that this page is visible.
                if (status.state == C.STATE_RUNNING) McpSettingsReceiver.send(this, McpSettingsReceiver.SHOW_PENDING_PAIRING)
            }
            portButton.text = getString(R.string.settings_port_value, config.port)
            val lanOn = config.bindScope == BindScope.LAN
            lan.isChecked = lanOn
            lanUrls = snapshot.lanUrls
            lanHint.visibility = if (lanOn) View.VISIBLE else View.GONE
            lanAddressText.text = when {
                lanUrls.isEmpty() -> getString(R.string.settings_lan_no_address)
                lanOn -> getString(R.string.settings_lan_addresses, lanUrls.joinToString("\n"))
                else -> getString(R.string.settings_lan_off_addresses, lanUrls.joinToString("\n"))
            }
            lanReminder.isChecked = config.lanReminder
            lanReminder.isEnabled = lanOn
            developer.isChecked = config.developerMode
            tokenText.text = getString(R.string.settings_token_masked, snapshot.tokenTail)
            requireToken.isChecked = config.requireToken
            allowAllButton.isEnabled = !snapshot.groups.isAllAllowed
            restoreDefaultsButton.isEnabled = !snapshot.groups.hasDefaultBuiltIns
            groupSwitches.forEach { (group, view) -> view.isChecked = snapshot.groups.isEnabled(group) }
            rootShell.isChecked = snapshot.groups.allowShellRoot
            sharedStorage.isChecked = snapshot.groups.allowSharedStorageRead
            rootShell.isEnabled = snapshot.groups.isEnabled(ToolGroup.SHELL)
            showPluginGroups(snapshot.pluginGroups, snapshot.groups)
            showClients(snapshot.clients)
        } finally { rendering = false }
    }

    /**
     * The plugin tool groups (roadmap P12): a switch per plugin, on by default for official and trusted plugins, plus a
     * second switch for its tools that write, delete or reach the network. Turning on a third-party plugin or the second
     * switch asks first, like the groups that are off by default.
     */
    private fun showPluginGroups(next: List<PluginToolsGroup>, permissions: ToolPermissions) {
        if (next != shownPluginGroups) {
            shownPluginGroups = next
            pluginRows.removeAllViews()
            pluginGroupSwitches.clear()
            if (next.isEmpty()) label(getString(R.string.settings_plugin_tools_empty), pluginRows).setTextColor(secondary)
            next.forEach { group ->
                val title = "${pluginLabel(group.packageName)} (${group.shortName})"
                val enabled = toggle(title, pluginRows) { on ->
                    val save = { work { groups.update { it.withPluginGroup(group.shortName, on) }; McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH) } }
                    if (on && group.userGranted) confirm(title, getString(R.string.settings_plugin_tools_third_party_warning, title), save) else save()
                }
                val writes = if (!group.hasWritingTools) null else toggle(getString(R.string.settings_plugin_tools_writes), pluginRows) { on ->
                    val save = { work { groups.update { it.withPluginWrites(group.shortName, on) }; McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH) } }
                    if (on) confirm(title, getString(R.string.settings_dangerous_group, getString(R.string.settings_plugin_tools_writes)), save) else save()
                }
                val details = buildList {
                    if (group.userGranted) add(getString(R.string.settings_plugin_tools_third_party))
                    if (group.status != "available") add(getString(R.string.settings_plugin_tools_unavailable, group.detail ?: group.status))
                    if (group.tools.isNotEmpty()) add(getString(R.string.settings_plugin_tools_summary, group.tools.keys.joinToString(", ")))
                }
                if (details.isNotEmpty()) label(details.joinToString("\n"), pluginRows).setTextColor(secondary)
                pluginGroupSwitches[group.shortName] = enabled to writes
            }
        }
        next.forEach { group ->
            val (enabled, writes) = pluginGroupSwitches[group.shortName] ?: return@forEach
            enabled.isChecked = permissions.isPluginGroupEnabled(group.shortName, group.userGranted)
            writes?.isChecked = permissions.arePluginWritesEnabled(group.shortName)
            writes?.isEnabled = enabled.isChecked
        }
    }

    /** The plugin's app name; the package name when the package is not visible to this app. */
    private fun pluginLabel(packageName: String): String = runCatching {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
    }.getOrDefault(packageName)

    private fun saveConfig(transform: (ServerConfig) -> ServerConfig) = work {
        configStore.update(transform)
        McpSettingsReceiver.send(this, McpSettingsReceiver.APPLY)
    }

    private fun editPort() {
        if (!ready) return
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(InputFilter.LengthFilter(5))
            setText(String.format(Locale.ROOT, "%d", config.port)); selectAll(); contentDescription = getString(R.string.settings_port)
        }
        val box = LinearLayout(this).apply { setPadding(dp(24), dp(8), dp(24), dp(8)); addView(input, LinearLayout.LayoutParams(-1, -2)) }
        dialog = AlertDialog.Builder(this).setTitle(R.string.settings_port).setMessage(R.string.settings_port_hint).setView(box)
            .setNegativeButton(android.R.string.cancel, null).setPositiveButton(R.string.settings_save, null).create().also { popup ->
                popup.setOnShowListener { popup.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    val port = input.text.toString().toIntOrNull()
                    if (port == null || port !in 1024..65535) input.error = getString(R.string.settings_port_hint)
                    else { saveConfig { it.copy(port = port) }; popup.dismiss() }
                } }
                popup.show()
                applyDialogTheme(popup)
            }
    }

    private fun chooseIdleStop() {
        if (!ready) return
        val labels = IDLE_STOP_CHOICES.map { minutes ->
            if (minutes == 0) getString(R.string.settings_idle_stop_choice_off) else getString(R.string.settings_idle_stop_choice, minutes)
        }.toTypedArray()
        dialog = AlertDialog.Builder(this).setTitle(R.string.settings_idle_stop)
            .setSingleChoiceItems(labels, IDLE_STOP_CHOICES.indexOf(config.idleStopMinutes)) { popup, which ->
                saveConfig { it.copy(idleStopMinutes = IDLE_STOP_CHOICES[which]) }
                popup.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null).showThemed()
    }

    private fun batterySettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        runCatching { startActivity(intent) }.onFailure { toast(R.string.settings_save_failed) }
    }

    private fun toggle(titleId: Int, parent: LinearLayout, change: (Boolean) -> Unit): Switch = toggle(getString(titleId), parent, change)

    private fun toggle(title: CharSequence, parent: LinearLayout, change: (Boolean) -> Unit): Switch = Switch(this).apply {
        text = title; textSize = 16f; setTextColor(textColor); minHeight = dp(56)
        setPadding(0, dp(8), 0, dp(8))
        tintSwitch(this)
        parent.addView(this, LinearLayout.LayoutParams(-1, -2))
        setOnCheckedChangeListener { _, enabled ->
            if (!rendering && ready) {
                // Show the committed value until confirmation and persistence complete.
                rendering = true; isChecked = !enabled; rendering = false
                change(enabled)
            }
        }
    }

    private fun showClients(next: List<PairedClient>, force: Boolean = false) {
        if (!force && paired == next) return
        paired = next
        pairedRows.removeAllViews()
        if (next.isEmpty()) label(getString(R.string.settings_no_clients), pairedRows)
        next.forEach { client ->
            val address = when {
                client.address != null -> getString(R.string.pairing_address_lan_ip, client.address)
                client.addressClass == AddressClass.LAN -> getString(R.string.pairing_address_lan)
                else -> getString(R.string.pairing_address_loopback)
            }
            label("${client.name}\n$address", pairedRows)
            button(R.string.settings_revoke, pairedRows) {
                confirm(getString(R.string.settings_revoke_client, client.name), getString(R.string.settings_revoke_warning)) {
                    work { clients.remove(client.fingerprint); check(clients.all().none { it.fingerprint == client.fingerprint }); McpSettingsReceiver.send(this, McpSettingsReceiver.REFRESH) }
                }
            }.contentDescription = getString(R.string.settings_revoke_client, client.name)
        }
    }

    /** "Copy client config" on the connection card (P26.2): pick a client, then the snippet goes to the clipboard at once. */
    private fun copyClientConfig() {
        if (!ready) return
        val choices = McpClient.entries
        dialog = AlertDialog.Builder(this).setTitle(R.string.settings_choose_client)
            .setItems(choices.map { getString(clientTitle(it)) }.toTypedArray()) { _, which -> chooseEndpoint(choices[which], quick = true) }
            .setNegativeButton(android.R.string.cancel, null).showThemed()
    }

    /**
     * Offers the loopback address, the served addresses, and the LAN addresses while the LAN switch is on. [quick]
     * (P26.2) lists the LAN addresses first and copies right away; otherwise the snippet shows in the secure dialog.
     * A LAN address while "require access token for LAN connections" is off gets a snippet without the token
     * (P26.5, Q155 = A); loopback addresses always carry it.
     */
    private fun chooseEndpoint(client: McpClient, quick: Boolean = false) {
        if (!ready) return
        val loopback = "http://127.0.0.1:${config.port}/mcp"
        val servedLan = if (config.bindScope == BindScope.LAN) lanUrls else emptyList()
        val all = (listOf(loopback) + status.endpoints + servedLan).distinct()
        val endpoints = if (quick) all.sortedBy(ClientConfigSnippet::isLoopback) else all
        val lanTokenless = config.lanTokenless
        val show: (String) -> Unit = { endpoint -> work {
            val token = if (ClientConfigSnippet.needsToken(endpoint, lanTokenless)) tokens.current() else null
            val snippet = ClientConfigSnippet.create(client, endpoint, token)
            // The Codex and VS Code files reference the token, so their extra copy button carries it.
            val extraCopy = snippet.environmentCommand?.let { R.string.settings_copy_environment to it }
                ?: snippet.token?.let { R.string.settings_copy_token to it }
            main.post {
                if (!resumed) return@post
                if (quick) showCopied(client, snippet, extraCopy)
                else showSecret(getString(clientTitle(client)), snippet.text, extraCopy, getString(clientHint(client, snippet.carriesToken)), snippet.carriesToken)
            }
        } }
        if (endpoints.size == 1) show(endpoints.single())
        else dialog = AlertDialog.Builder(this).setTitle(R.string.settings_choose_endpoint)
            .setItems(endpoints.toTypedArray()) { _, which -> show(endpoints[which]) }.setNegativeButton(android.R.string.cancel, null).showThemed()
    }

    /** Copies [snippet] and says what to do with it; a snippet with the token adds the "keep it safe" warning (P26.2). */
    private fun showCopied(client: McpClient, snippet: ClientConfigSnippet, extraCopy: Pair<Int, String>?) {
        copy(snippet.text, snippet.carriesToken)
        val note = getString(if (snippet.carriesToken) R.string.settings_copy_config_token_warning else R.string.settings_copy_config_tokenless)
        val builder = AlertDialog.Builder(this).setTitle(getString(R.string.settings_copied_client, getString(clientTitle(client))))
            .setMessage(getString(clientHint(client, snippet.carriesToken)) + "\n\n" + note)
            .setPositiveButton(android.R.string.ok, null)
        if (extraCopy != null) builder.setNeutralButton(extraCopy.first) { _, _ -> copy(extraCopy.second, true) }
        dialog = builder.showThemed()
    }

    /** The "Allow all" confirmation (P26.4): every group that is off by default and both extra switches, each with its risk. */
    private fun allowAllMessage(): String = buildString {
        append(getString(R.string.settings_allow_all_intro))
        ToolPermissions.RISKY_GROUPS.forEach { group -> append("\n\n- ").append(getString(groupTitle(group))).append(": ").append(getString(risk(group))) }
        append("\n\n- ").append(getString(R.string.settings_shell_root)).append(": ").append(getString(R.string.settings_risk_root))
        append("\n\n- ").append(getString(R.string.settings_shared_storage)).append(": ").append(getString(R.string.settings_risk_shared_storage))
        append("\n\n").append(getString(R.string.settings_allow_all_outro))
    }

    private fun showSecret(title: String, text: String, extraCopy: Pair<Int, String>? = null, hint: String? = null, sensitive: Boolean = true) {
        secretDialog?.dismiss()
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(8), dp(24), dp(8)) }
        if (hint != null) label(hint, box).setTextColor(secondary)
        val secret = label(text, box, 14f).apply {
            typeface = android.graphics.Typeface.MONOSPACE; isSaveEnabled = false
            if (Build.VERSION.SDK_INT >= 26) importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
            if (Build.VERSION.SDK_INT >= 30) importantForContentCapture = View.IMPORTANT_FOR_CONTENT_CAPTURE_NO_EXCLUDE_DESCENDANTS
        }
        // The QR code carries the same text; it is drawn only on request and cleared with the dialog.
        val qrImage = ImageView(this).apply {
            visibility = View.GONE
            adjustViewBounds = true
            contentDescription = getString(R.string.settings_qr_image)
            setPadding(0, dp(8), 0, 0)
        }
        val qrHint = label(getString(R.string.settings_qr_hint), box).apply { setTextColor(secondary); visibility = View.GONE }
        if (ClientConfigQr.fits(text)) {
            box.addView(qrImage, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            lateinit var toggle: Button
            toggle = button(R.string.settings_qr_show, box) {
                val showing = qrImage.visibility == View.VISIBLE
                if (showing) {
                    qrImage.setImageDrawable(null)
                } else {
                    val size = (minOf(resources.displayMetrics.widthPixels, resources.displayMetrics.heightPixels) * 0.7f).toInt()
                    qrImage.setImageBitmap(ClientConfigQr.bitmap(text, size))
                }
                qrImage.visibility = if (showing) View.GONE else View.VISIBLE
                qrHint.visibility = qrImage.visibility
                toggle.setText(if (showing) R.string.settings_qr_show else R.string.settings_qr_hide)
            }
        }
        val builder = AlertDialog.Builder(this).setTitle(title).setView(ScrollView(this).apply { addView(box) })
            .setNegativeButton(android.R.string.cancel, null).setPositiveButton(R.string.settings_copy) { _, _ -> copy(text, sensitive) }
        if (extraCopy != null) builder.setNeutralButton(extraCopy.first) { _, _ -> copy(extraCopy.second, true) }
        secretDialog = builder.create().also { popup ->
            popup.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            popup.setOnDismissListener { secret.text = ""; qrImage.setImageDrawable(null) }
            popup.show()
            applyDialogTheme(popup)
        }
    }

    private fun copy(text: String, sensitive: Boolean) {
        val clip = ClipData.newPlainText(getString(R.string.app_name), text)
        if (sensitive && Build.VERSION.SDK_INT >= 33) clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
        getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
        toast(R.string.settings_copied)
    }

    private fun confirm(titleId: Int, messageId: Int, action: () -> Unit) = confirm(getString(titleId), getString(messageId), action)

    private fun confirm(title: String, message: String, action: () -> Unit) {
        dialog = AlertDialog.Builder(this).setTitle(title).setMessage(message).setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ -> action() }.showThemed()
    }

    /** The general settings page that AutoJs6 shows for this plugin (plugin-center P17). */
    private fun generalSettingsIntent() = Intent(ACTION_HOST_PLUGIN_SETTINGS)
        .setPackage(McpServerPlugin.HOST_PACKAGE_NAME)
        .putExtra(EXTRA_HOST_PLUGIN_PACKAGE, packageName)

    /** AutoJs6 6.8.0 and earlier have no such page, so the item stays hidden; checked again on resume (host updated). */
    private fun updateGeneralSettingsItem() {
        val item = generalSettingsItem ?: return
        val visible = packageManager.resolveActivity(generalSettingsIntent(), 0) != null
        if (item.isVisible == visible) return
        item.isVisible = visible
        // The toolbar adds or removes its overflow button; keep Tab going back, overflow, page.
        toolbar.post { linkToolbarFocus() }
    }

    /**
     * Opens the general page in this task (no NEW_TASK), so Back returns here; when this page was opened from the
     * general page, AutoJs6 returns to that one instead of stacking another. AutoJs6 shows its own message when it
     * refuses the request; a build signed with another key resolves the page but the system refuses the start.
     */
    private fun openGeneralSettings() {
        try {
            startActivity(generalSettingsIntent())
        } catch (_: SecurityException) {
        } catch (_: ActivityNotFoundException) {
            updateGeneralSettingsItem()
        }
    }

    private fun openHost() {
        val intent = packageManager.getLaunchIntentForPackage(McpServerPlugin.HOST_PACKAGE_NAME)
        if (intent == null || runCatching { startActivity(intent); true }.getOrDefault(false).not()) toast(R.string.settings_host_unavailable)
    }

    /** True when pairing requests cannot reach the user as a notification (app or pairing channel switched off, or no permission). */
    private fun pairingNotificationsOff(): Boolean {
        val manager = getSystemService(NotificationManager::class.java) ?: return false
        if (!manager.areNotificationsEnabled()) return true
        return Build.VERSION.SDK_INT >= 26 &&
            manager.getNotificationChannel(PairingCoordinator.CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE
    }

    private fun notifications() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        } else {
            val intent = if (Build.VERSION.SDK_INT >= 26) Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
            runCatching { startActivity(intent) }.onFailure { toast(R.string.settings_save_failed) }
        }
    }

    private fun localNetworkPermission() {
        if (Build.VERSION.SDK_INT < 37) return
        if (LocalNetworkAccess.isGranted(this)) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        } else {
            startActivity(Intent(this, LocalNetworkPermissionActivity::class.java))
        }
    }

    private fun toast(id: Int) = Toast.makeText(this, id, Toast.LENGTH_SHORT).show()

    companion object {
        /** The action and extra of the AutoJs6 general plugin settings page, as literal values (plugin-center T65). */
        internal const val ACTION_HOST_PLUGIN_SETTINGS = "org.autojs.autojs6.action.PLUGIN_SETTINGS"
        internal const val EXTRA_HOST_PLUGIN_PACKAGE = "packageName"
        private const val MENU_GENERAL_SETTINGS = 1

        /** Minutes offered by the idle auto-stop dialog; 0 is off (the default). */
        internal val IDLE_STOP_CHOICES = listOf(0, 5, 15, 30, 60, 120)

        private fun groupTitle(group: ToolGroup): Int = when (group) {
            ToolGroup.SCRIPT -> R.string.settings_group_script
            ToolGroup.UI -> R.string.settings_group_ui
            ToolGroup.UI_GESTURE -> R.string.settings_group_gestures
            ToolGroup.SCREEN -> R.string.settings_group_screen
            ToolGroup.FILES -> R.string.settings_group_files
            ToolGroup.FILES_DELETE -> R.string.settings_group_delete
            ToolGroup.DEVICE -> R.string.settings_group_device
            ToolGroup.SHELL -> R.string.settings_group_shell
            ToolGroup.OCR -> R.string.settings_group_ocr
            ToolGroup.BARCODE -> R.string.settings_group_barcode
            ToolGroup.OPENCV -> R.string.settings_group_opencv
            ToolGroup.PINYIN -> R.string.settings_group_pinyin
            ToolGroup.PINYIN4J -> R.string.settings_group_pinyin4j
            ToolGroup.MEDIAINFO -> R.string.settings_group_mediainfo
        }
        private fun clientTitle(client: McpClient): Int = when (client) {
            McpClient.CLAUDE_CODE -> R.string.settings_client_claude
            McpClient.CURSOR -> R.string.settings_client_cursor
            McpClient.VS_CODE -> R.string.settings_client_vscode
            McpClient.CODEX -> R.string.settings_client_codex
            McpClient.GENERIC -> R.string.settings_client_generic
        }
        /** The hints of the Codex, VS Code and generic snippets mention the token, so a snippet without it has its own. */
        private fun clientHint(client: McpClient, carriesToken: Boolean = true): Int = when (client) {
            McpClient.CLAUDE_CODE -> R.string.settings_claude_hint
            McpClient.CURSOR -> R.string.settings_cursor_hint
            McpClient.VS_CODE -> if (carriesToken) R.string.settings_vscode_hint else R.string.settings_vscode_hint_tokenless
            McpClient.CODEX -> if (carriesToken) R.string.settings_codex_hint else R.string.settings_codex_hint_tokenless
            McpClient.GENERIC -> if (carriesToken) R.string.settings_generic_hint else R.string.settings_generic_hint_tokenless
        }
        private fun risk(group: ToolGroup): Int = when (group) {
            ToolGroup.UI_GESTURE -> R.string.settings_risk_gestures
            ToolGroup.FILES_DELETE -> R.string.settings_risk_delete
            ToolGroup.SHELL -> R.string.settings_risk_shell
            else -> error("no risk text for ${group.id}")
        }
    }
}
