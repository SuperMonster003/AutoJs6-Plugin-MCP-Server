package io.github.supermonster003.autojs6.plugin.mcp.server

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.supermonster003.autojs6.plugin.mcp.server.server.*
import io.github.supermonster003.autojs6.plugin.mcp.server.store.*
import io.github.supermonster003.autojs6.plugin.mcp.server.tools.*
import io.github.supermonster003.autojs6.plugin.mcp.server.ui.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.TimeUnit

/**
 * The quick setup controls of the settings page (feedback-680 P26.2, P26.4, P26.5): the LAN switch and the addresses
 * below it, "Copy client config", "Allow all" / "Restore defaults" and "Require access token for LAN connections".
 * The listener is never started on purpose; every private file the page writes is restored. Assertion messages never
 * contain the token or a snippet that carries it.
 */
@RunWith(AndroidJUnit4::class)
class McpServerSettingsQuickSetupTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val saved = linkedMapOf<String, String?>()
    private var activity: McpServerSettingsActivity? = null
    private val port = 18457
    private var token = ""

    @Before fun prepare() {
        FILES.forEach { saved[it] = ProcessSharedFile(context, it).read() }
        ServerConfigStore(context).save(ServerConfig(port = port))
        ToolPermissionStore(context).reset()
        PairedClientStore(context).clear()
        token = TokenStore(context).current()
    }

    @After fun restore() {
        activity?.let { current -> instrumentation.runOnMainSync { current.finish() } }
        if (Build.VERSION.SDK_INT >= 28) runCatching { onMain { clipboard().clearPrimaryClip() } }
        // The page sends APPLY / REFRESH only; stop a listener in case another test left one running on this port.
        if (listening(port)) {
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(McpServerService.stopIntent(context))
            else context.startService(McpServerService.stopIntent(context))
            await("listener stopped") { !listening(port) }
        }
        FILES.forEach { ProcessSharedFile(context, it).write(saved[it]) }
    }

    @Test fun theLanSwitchAsksFirstAndTheAddressesFollowIt() {
        val settings = launch()
        val expected = lanUrls()
        val addresses = { onMain { addressText(settings) } }
        val hintShown = { onMain { views(settings.window.decorView).filterIsInstance<TextView>().single { it.text.toString() == settings.getString(R.string.settings_lan_hint) }.visibility == View.VISIBLE } }
        val offText = if (expected.isEmpty()) settings.getString(R.string.settings_lan_no_address) else settings.getString(R.string.settings_lan_off_addresses, expected.joinToString(NL))
        val onText = if (expected.isEmpty()) settings.getString(R.string.settings_lan_no_address) else settings.getString(R.string.settings_lan_addresses, expected.joinToString(NL))
        await("addresses listed while the switch is off") { addresses() == offText }
        assertFalse("the LAN hint stays hidden while the switch is off", hintShown())
        val lan = switch(settings, R.string.settings_lan)
        assertFalse(onMain { lan.isChecked })

        onMain { lan.performClick() }
        val warning = awaitDialog(settings)
        assertEquals(settings.getString(R.string.settings_lan_warning), onMain { message(warning) })
        assertFalse("the switch shows the committed value while asking", onMain { lan.isChecked })
        onMain { warning.getButton(AlertDialog.BUTTON_NEGATIVE).performClick() }
        Thread.sleep(500)
        assertEquals("cancel keeps the listener on this phone only", BindScope.LOOPBACK, ServerConfigStore(context).load().bindScope)
        assertFalse(onMain { lan.isChecked })

        onMain { lan.performClick() }
        confirmDialog(settings)
        await("LAN scope persisted") { ServerConfigStore(context).load().bindScope == BindScope.LAN }
        await("switch on, addresses and hint shown") { onMain { lan.isChecked } && addresses() == onText && hintShown() }

        // Turning it off needs no confirmation.
        onMain { lan.performClick() }
        await("loopback scope persisted") { ServerConfigStore(context).load().bindScope == BindScope.LOOPBACK }
        await("switch off, addresses back to the off text") { onMain { !lan.isChecked } && addresses() == offText && !hintShown() }
        println("P26.2 LAN addresses on this device: ${expected.size}")
    }

    @Test fun copyClientConfigPutsTheChosenSnippetOnTheClipboardAndWarnsAboutTheToken() {
        // Loopback only: a single endpoint, so choosing the client copies at once and the snippet carries the token.
        var settings = launch()
        copyConfig(settings, McpClient.CLAUDE_CODE, endpoint = null)
        var copied = awaitCopied(settings, ClientConfigSnippet.create(McpClient.CLAUDE_CODE, loopback(), token).text, sensitive = true)
        assertTrue("the copied dialog warns about the token", onMain { message(copied) }.contains(settings.getString(R.string.settings_copy_config_token_warning)))
        onMain { copied.dismiss() }
        finish(settings)

        val lan = lanUrls()
        Assume.assumeTrue("the device has a local network address", lan.isNotEmpty())
        for (requireToken in listOf(true, false)) {
            ServerConfigStore(context).save(ServerConfig(port = port, bindScope = BindScope.LAN, requireToken = requireToken))
            settings = launch()
            val lanSwitch = switch(settings, R.string.settings_lan)
            await("LAN switch shown on") { onMain { lanSwitch.isChecked } }

            // A LAN address: the token only while the switch is on.
            copyConfig(settings, McpClient.GENERIC, endpoint = lan.first())
            val lanSnippet = ClientConfigSnippet.create(McpClient.GENERIC, lan.first(), if (requireToken) token else null)
            assertEquals(requireToken, lanSnippet.carriesToken)
            copied = awaitCopied(settings, lanSnippet.text, sensitive = requireToken)
            val note = onMain { message(copied) }
            if (requireToken) {
                assertTrue(note.contains(settings.getString(R.string.settings_copy_config_token_warning)))
                assertTrue(note.contains(settings.getString(R.string.settings_generic_hint)))
            } else {
                assertTrue(note.contains(settings.getString(R.string.settings_copy_config_tokenless)))
                assertTrue(note.contains(settings.getString(R.string.settings_generic_hint_tokenless)))
                assertFalse("no token in a tokenless snippet", clipText().contains(token))
            }
            onMain { copied.dismiss() }

            // The loopback address always carries the token (Q155 = A).
            copyConfig(settings, McpClient.GENERIC, endpoint = loopback())
            copied = awaitCopied(settings, ClientConfigSnippet.create(McpClient.GENERIC, loopback(), token).text, sensitive = true)
            onMain { copied.dismiss() }
            finish(settings)
        }
    }

    @Test fun allowAllListsEachRiskAndChangesNothingBeforeConfirmation() {
        val store = ToolPermissionStore(context)
        // A plugin group with explicit choices: neither button may touch it (Q156 = B).
        store.save(ToolPermissions.DEFAULT.withPluginGroup(SAMPLE_PLUGIN, false).withPluginWrites(SAMPLE_PLUGIN, true))
        val before = store.load()
        val pluginGroups = before.pluginGroups
        val settings = launch()
        val allowAll = button(settings, R.string.settings_allow_all)
        val restore = button(settings, R.string.settings_restore_defaults)
        await("buttons reflect the defaults") { onMain { allowAll.isEnabled && !restore.isEnabled } }

        assertEquals(setOf(ToolGroup.UI_GESTURE, ToolGroup.FILES_DELETE, ToolGroup.SHELL), ToolPermissions.RISKY_GROUPS.toSet())
        onMain { allowAll.performClick() }
        var dialog = awaitDialog(settings)
        val text = onMain { message(dialog) }
        assertTrue(text.startsWith(settings.getString(R.string.settings_allow_all_intro)))
        assertTrue(text.endsWith(settings.getString(R.string.settings_allow_all_outro)))
        val lines = listOf(
            R.string.settings_group_gestures to R.string.settings_risk_gestures,
            R.string.settings_group_delete to R.string.settings_risk_delete,
            R.string.settings_group_shell to R.string.settings_risk_shell,
            R.string.settings_shell_root to R.string.settings_risk_root,
            R.string.settings_shared_storage to R.string.settings_risk_shared_storage,
        )
        lines.forEach { (title, risk) ->
            val line = "- " + settings.getString(title) + ": " + settings.getString(risk)
            assertTrue("the confirmation lists $line", text.contains(line))
        }
        onMain { dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick() }
        Thread.sleep(500)
        assertEquals("cancel changes nothing", before, store.load())

        onMain { allowAll.performClick() }
        confirmDialog(settings)
        await("everything allowed") { store.load().isAllAllowed }
        val allowed = store.load()
        assertTrue(ToolGroup.entries.all(allowed::isEnabled))
        assertTrue(allowed.allowShellRoot && allowed.allowSharedStorageRead)
        assertEquals("plugin groups untouched by Allow all", pluginGroups, allowed.pluginGroups)
        await("Allow all disabled, Restore defaults enabled") { onMain { !allowAll.isEnabled && restore.isEnabled } }
        await("risky switches shown on") { onMain { ToolPermissions.RISKY_GROUPS.all { group -> groupSwitch(settings, group).isChecked } } }

        onMain { restore.performClick() }
        dialog = awaitDialog(settings)
        assertEquals(settings.getString(R.string.settings_restore_defaults_warning), onMain { message(dialog) })
        onMain { dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick() }
        Thread.sleep(500)
        assertEquals("cancel changes nothing", allowed, store.load())
        onMain { restore.performClick() }
        confirmDialog(settings)
        await("built-in defaults restored") { store.load().hasDefaultBuiltIns }
        assertEquals("plugin groups untouched by Restore defaults", pluginGroups, store.load().pluginGroups)
        assertEquals(ToolPermissions.DEFAULT.effective, store.load().effective)
        assertEquals(before, store.load())
        await("Allow all enabled, Restore defaults disabled") { onMain { allowAll.isEnabled && !restore.isEnabled } }
        await("risky switches shown off") { onMain { ToolPermissions.RISKY_GROUPS.none { group -> groupSwitch(settings, group).isChecked } } }
    }

    @Test fun turningTheTokenOffAsksTwiceAndTurningItBackOnKeepsTheOldToken() {
        val settings = launch()
        val requireToken = switch(settings, R.string.settings_require_token)
        await("on by default") { onMain { requireToken.isChecked } }
        assertTrue(ServerConfigStore(context).load().requireToken)

        onMain { requireToken.performClick() }
        var dialog = awaitDialog(settings)
        assertEquals(settings.getString(R.string.settings_require_token_warning), onMain { message(dialog) })
        assertTrue("the switch shows the committed value while asking", onMain { requireToken.isChecked })
        onMain { dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick() }
        Thread.sleep(500)
        assertTrue("cancel keeps the token required", ServerConfigStore(context).load().requireToken)
        assertTrue(onMain { requireToken.isChecked })

        onMain { requireToken.performClick() }
        dialog = awaitDialog(settings)
        onMain { dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick() }
        await("token no longer required") { !ServerConfigStore(context).load().requireToken }
        await("switch shown off") { onMain { !requireToken.isChecked } }
        assertFalse("loopback scope never skips the token", ServerConfigStore(context).load().lanTokenless)

        // Turning it back on applies at once and reuses the same token.
        onMain { requireToken.performClick() }
        await("token required again") { ServerConfigStore(context).load().requireToken }
        await("switch shown on") { onMain { requireToken.isChecked } }
        assertFalse("no confirmation when turning the token back on", onMain { settings.dialog?.isShowing == true && settings.dialog !== dialog })
        assertTrue("the old token is reused", TokenStore(context).current() == token)
    }

    private fun copyConfig(settings: McpServerSettingsActivity, client: McpClient, endpoint: String?) {
        if (Build.VERSION.SDK_INT >= 28) onMain { clipboard().clearPrimaryClip() }
        val copy = button(settings, R.string.settings_copy_config)
        onMain { copy.performClick() }
        val clients = awaitDialog(settings)
        assertEquals(McpClient.entries.size, onMain { clients.listView.adapter.count })
        onMain { clients.listView.performItemClick(null, client.ordinal, client.ordinal.toLong()) }
        if (endpoint == null) return
        await("endpoint chooser") { onMain { settings.dialog.let { it != null && it !== clients && it.isShowing && it.listView != null } } }
        val chooser = onMain { settings.dialog!! }
        val items = onMain { (0 until chooser.listView.adapter.count).map { chooser.listView.adapter.getItem(it).toString() } }
        assertFalse("LAN addresses are listed first", ClientConfigSnippet.isLoopback(items.first()))
        val index = items.indexOf(endpoint)
        assertTrue("the chooser offers $endpoint (offered: $items)", index >= 0)
        onMain { chooser.listView.performItemClick(null, index, index.toLong()) }
    }

    /** Waits for the "copied" dialog and the clipboard; compares without printing either text. */
    private fun awaitCopied(settings: McpServerSettingsActivity, expected: String, sensitive: Boolean): AlertDialog {
        await("clipboard holds the generated snippet") { clipText() == expected }
        if (Build.VERSION.SDK_INT >= 33) {
            val flagged = onMain { clipboard().primaryClip?.description?.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE) == true }
            assertEquals("EXTRA_IS_SENSITIVE only for a snippet with the token", sensitive, flagged)
        }
        await("copied dialog") { onMain { settings.dialog?.let { it.isShowing && it.listView == null } == true } }
        return onMain { settings.dialog!! }
    }

    private fun confirmDialog(settings: McpServerSettingsActivity) {
        val dialog = awaitDialog(settings)
        onMain { dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick() }
    }

    private fun awaitDialog(settings: McpServerSettingsActivity): AlertDialog {
        await("dialog shown") { onMain { settings.dialog?.isShowing == true } }
        return onMain { settings.dialog!! }
    }

    private fun lanUrls(): List<String> =
        McpHttpServer.endpointUrls(ServerConfig(port = port, bindScope = BindScope.LAN), LanAddressWatcher.currentAddresses()).drop(1)

    private fun loopback() = "http://127.0.0.1:$port/mcp"

    private fun clipboard(): ClipboardManager = context.getSystemService(ClipboardManager::class.java)
    private fun clipText(): String = onMain { clipboard().primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString().orEmpty() }

    private fun message(dialog: AlertDialog): String = dialog.findViewById<TextView>(android.R.id.message)?.text?.toString().orEmpty()

    /** The text below the LAN switch: the "no address" line or one of the two address lists. */
    private fun addressText(settings: McpServerSettingsActivity): String {
        val prefixes = listOf(R.string.settings_lan_no_address, R.string.settings_lan_off_addresses, R.string.settings_lan_addresses)
            .map { settings.getString(it, "").trim() }
        return views(settings.window.decorView).filterIsInstance<TextView>().filter { it !is Button }
            .map { it.text.toString() }.firstOrNull { text -> prefixes.any { it.isNotEmpty() && text.startsWith(it) } }.orEmpty()
    }

    private fun switch(settings: Activity, title: Int): Switch = onMain {
        views(settings.window.decorView).filterIsInstance<Switch>().single { it.text.toString() == settings.getString(title) }
    }

    private fun groupSwitch(settings: Activity, group: ToolGroup): Switch {
        val title = when (group) {
            ToolGroup.UI_GESTURE -> R.string.settings_group_gestures
            ToolGroup.FILES_DELETE -> R.string.settings_group_delete
            ToolGroup.SHELL -> R.string.settings_group_shell
            else -> error("unexpected group ${group.id}")
        }
        return views(settings.window.decorView).filterIsInstance<Switch>().single { it.text.toString() == settings.getString(title) }
    }

    private fun button(settings: Activity, title: Int): Button = onMain {
        views(settings.window.decorView).filterIsInstance<Button>().filter { it !is Switch }.single { it.text.toString() == settings.getString(title) }
    }

    private fun launch(): McpServerSettingsActivity {
        val settings = instrumentation.startActivitySync(Intent(context, McpServerSettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as McpServerSettingsActivity
        activity = settings
        await("settings loaded") { onMain { views(settings.window.decorView).filterIsInstance<TextView>().any { it.text.toString() == settings.getString(R.string.settings_port_value, port) } } }
        await("settings focused") { onMain { settings.hasWindowFocus() } }
        return settings
    }

    private fun finish(settings: Activity) {
        onMain { settings.finish() }
        await("settings closed") { onMain { settings.isDestroyed } }
        activity = null
    }

    private fun listening(port: Int): Boolean = runCatching { Socket().use { it.connect(InetSocketAddress("127.0.0.1", port), 200) }; true }.getOrDefault(false)

    private fun await(description: String, condition: () -> Boolean) {
        val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)
        while (!condition()) { if (System.nanoTime() >= until) fail("Timeout: $description"); Thread.sleep(100) }
    }

    private fun <T> onMain(action: () -> T): T {
        var result: Result<T>? = null
        instrumentation.runOnMainSync { result = runCatching(action) }
        return result!!.getOrThrow()
    }

    private fun views(root: View): List<View> = listOf(root) + if (root is ViewGroup) (0 until root.childCount).flatMap { views(root.getChildAt(it)) } else emptyList()

    private companion object {
        val FILES = listOf("config.json", "tool_groups.json", "paired_clients.json", "token.json", "lifecycle.json", "status.json")
        const val SAMPLE_PLUGIN = "p26-sample"
        val NL = Char(10).toString()
    }
}
