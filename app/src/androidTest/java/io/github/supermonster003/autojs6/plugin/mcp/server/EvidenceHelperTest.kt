package io.github.supermonster003.autojs6.plugin.mcp.server

import android.os.Bundle
import android.util.Base64
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.supermonster003.autojs6.plugin.mcp.server.server.AddressClass
import io.github.supermonster003.autojs6.plugin.mcp.server.server.PairedClient
import io.github.supermonster003.autojs6.plugin.mcp.server.server.PairingGate
import io.github.supermonster003.autojs6.plugin.mcp.server.store.BindScope
import io.github.supermonster003.autojs6.plugin.mcp.server.store.PairedClientStore
import io.github.supermonster003.autojs6.plugin.mcp.server.store.ServerConfigStore
import io.github.supermonster003.autojs6.plugin.mcp.server.store.TokenStore
import io.github.supermonster003.autojs6.plugin.mcp.server.tools.PluginGroupSwitch
import io.github.supermonster003.autojs6.plugin.mcp.server.tools.ToolPermissionStore
import io.github.supermonster003.autojs6.plugin.mcp.server.ui.ClientConfigSnippet
import io.github.supermonster003.autojs6.plugin.mcp.server.ui.McpSettingsReceiver
import io.github.supermonster003.autojs6.plugin.mcp.server.ui.McpClient
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Opt-in device helpers for the committed evidence tools (`tools/evidence`). Every test is skipped
 * unless its instrumentation argument is given, so ordinary runs only report skips.
 *
 * - `-e mcpEvidenceToken true` reports the current token through the instrumentation status bundle
 *   (`am instrument -r`), so the PC tool keeps it in memory without a file on either side.
 * - `-e mcpEvidencePair <client name>` records that client as paired over loopback (the fingerprint the
 *   gate derives from the name, reported in the status bundle), so a scenario that is not about pairing
 *   runs without a phone-side prompt; `-e mcpEvidencePairClass lan` records a pairing made over the local
 *   network with the token instead. A pending prompt cannot be answered from here: `am instrument`
 *   force-stops the whole package when it starts and ends, listener process included.
 * - `-e mcpEvidenceRevoke <fingerprint>` removes a paired client the way the settings page does;
 *   `-e mcpEvidenceRevokeClient <name>[,<name>...]` removes every pairing of those client names (any
 *   address class or source address) and reports how many it removed.
 * - `-e mcpEvidenceLan <loopback|lan>:<true|false>` sets the listener scope and the "require access token
 *   for LAN connections" switch (roadmap P26.5) and reports the previous `<scope>:<requireToken>`.
 * - `-e mcpEvidenceClientConfig <endpoint>` reports, Base64 encoded, the generic client configuration the
 *   settings page copies for that endpoint (roadmap P26.2), token included when the page would include it.
 * - `-e mcpEvidenceSharedRead true|false` sets the "Allow reading shared storage" switch (roadmap P11 D26) and
 *   reports the previous value, so a scenario can restore it afterwards.
 *
 * Only an adb operator with an instrumentation APK signed by the same key reaches these paths; the
 * threat model already treats adb as trusted (developer-mode `dumpsys` prints the token as well).
 */
@RunWith(AndroidJUnit4::class)
class EvidenceHelperTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val arguments = InstrumentationRegistry.getArguments()

    @Test fun reportToken() {
        assumeTrue("pass -e mcpEvidenceToken true", arguments.getString(ARG_TOKEN) == "true")
        instrumentation.sendStatus(STATUS_CODE, Bundle().apply { putString(ARG_TOKEN, TokenStore(context).current()) })
    }

    @Test fun pairClient() {
        val name = arguments.getString(ARG_PAIR)
        assumeTrue("pass -e mcpEvidencePair <client name>", name != null)
        assertTrue("client name must be 1 to 64 characters", name!!.isNotBlank() && name.length <= 64)
        val addressClass = when (arguments.getString(ARG_PAIR_CLASS)) {
            null, "loopback" -> AddressClass.LOOPBACK
            "lan" -> AddressClass.LAN
            else -> throw AssertionError("$ARG_PAIR_CLASS must be loopback or lan")
        }
        val fingerprint = PairingGate.fingerprintOf(name, addressClass)
        val now = System.currentTimeMillis()
        val clients = PairedClientStore(context)
        clients.put(PairedClient(fingerprint, name, "evidence", addressClass, now, now))
        assertTrue(clients.all().any { it.fingerprint == fingerprint })
        McpSettingsReceiver.send(context, McpSettingsReceiver.REFRESH)
        instrumentation.sendStatus(STATUS_CODE, Bundle().apply { putString(ARG_PAIR, fingerprint) })
    }

    @Test fun revokePairing() {
        val fingerprint = arguments.getString(ARG_REVOKE)
        assumeTrue("pass -e mcpEvidenceRevoke <fingerprint>", fingerprint != null)
        assertTrue("malformed fingerprint", FINGERPRINT.matches(fingerprint!!))
        val clients = PairedClientStore(context)
        clients.remove(fingerprint)
        assertTrue(clients.all().none { it.fingerprint == fingerprint })
        McpSettingsReceiver.send(context, McpSettingsReceiver.REFRESH)
    }

    @Test fun revokeClients() {
        val names = arguments.getString(ARG_REVOKE_CLIENT)?.split(',')
        assumeTrue("pass -e mcpEvidenceRevokeClient <name>[,<name>...]", names != null)
        assertTrue("client names must be 1 to 64 characters", names!!.all { it.isNotBlank() && it.length <= 64 })
        val clients = PairedClientStore(context)
        val matching = clients.all().filter { it.name in names }
        matching.forEach { clients.remove(it.fingerprint) }
        assertTrue(clients.all().none { it.name in names })
        McpSettingsReceiver.send(context, McpSettingsReceiver.REFRESH)
        instrumentation.sendStatus(STATUS_CODE, Bundle().apply { putString(ARG_REVOKE_CLIENT, matching.size.toString()) })
    }

    @Test fun setLanAccess() {
        val value = arguments.getString(ARG_LAN)
        assumeTrue("pass -e mcpEvidenceLan <loopback|lan>:<true|false>", value != null)
        val parts = value!!.split(':')
        val scope = BindScope.fromId(parts.first())
        assertTrue("expected <loopback|lan>:<true|false>", parts.size == 2 && scope != null && parts[1] in BOOLEANS)
        val requireToken = parts[1] == "true"
        val store = ServerConfigStore(context)
        val previous = store.load()
        val stored = store.update { it.copy(bindScope = scope!!, requireToken = requireToken) }
        assertTrue(stored.bindScope == scope && stored.requireToken == requireToken)
        McpSettingsReceiver.send(context, McpSettingsReceiver.REFRESH)
        instrumentation.sendStatus(STATUS_CODE, Bundle().apply { putString(ARG_LAN, "${previous.bindScope.id}:${previous.requireToken}") })
    }

    /** The same choice as the settings page's "Copy client config": the token only where [ClientConfigSnippet.needsToken] asks for it. */
    @Test fun clientConfig() {
        val endpoint = arguments.getString(ARG_CLIENT_CONFIG)
        assumeTrue("pass -e mcpEvidenceClientConfig <endpoint>", endpoint != null)
        val config = ServerConfigStore(context).load()
        val token = if (ClientConfigSnippet.needsToken(endpoint!!, config.lanTokenless)) TokenStore(context).current() else null
        val snippet = ClientConfigSnippet.create(McpClient.GENERIC, endpoint, token)
        val encoded = Base64.encodeToString(snippet.text.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        instrumentation.sendStatus(STATUS_CODE, Bundle().apply { putString(ARG_CLIENT_CONFIG, encoded) })
    }

    @Test fun setSharedStorageRead() {
        val value = arguments.getString(ARG_SHARED_READ)
        assumeTrue("pass -e mcpEvidenceSharedRead true|false", value != null)
        assertTrue("value must be true or false", value == "true" || value == "false")
        val store = ToolPermissionStore(context)
        val previous = store.load().allowSharedStorageRead
        store.update { it.copy(allowSharedStorageRead = value == "true") }
        assertTrue(store.load().allowSharedStorageRead == (value == "true"))
        McpSettingsReceiver.send(context, McpSettingsReceiver.REFRESH)
        instrumentation.sendStatus(STATUS_CODE, Bundle().apply { putString(ARG_SHARED_READ, previous.toString()) })
    }

    /**
     * Sets the switches of one plugin tool group (roadmap P12): `-e mcpEvidencePluginGroup <shortName>:<enabled>:<writes>` with
     * `true`, `false` or `default` for each; reports the previous `<enabled>:<writes>` so the scenario can restore it.
     */
    @Test fun setPluginGroup() {
        val value = arguments.getString(ARG_PLUGIN_GROUP)
        assumeTrue("pass -e mcpEvidencePluginGroup <shortName>:<enabled>:<writes>", value != null)
        val parts = value!!.split(':')
        assertTrue("expected <shortName>:<enabled>:<writes>", parts.size == 3 && parts[1] in CHOICES && parts[2] in CHOICES)
        fun choice(text: String): Boolean? = if (text == "default") null else text == "true"
        val shortName = parts[0]
        val store = ToolPermissionStore(context)
        val previous = store.load().pluginGroups[shortName]
        val next = PluginGroupSwitch(choice(parts[1]), choice(parts[2]))
        store.update { permissions ->
            permissions.copy(pluginGroups = if (next == PluginGroupSwitch()) permissions.pluginGroups - shortName else permissions.pluginGroups + (shortName to next))
        }
        assertTrue((store.load().pluginGroups[shortName] ?: PluginGroupSwitch()) == next)
        McpSettingsReceiver.send(context, McpSettingsReceiver.REFRESH)
        fun text(choice: Boolean?) = choice?.toString() ?: "default"
        instrumentation.sendStatus(STATUS_CODE, Bundle().apply { putString(ARG_PLUGIN_GROUP, "${text(previous?.enabled)}:${text(previous?.writes)}") })
    }

    private companion object {
        const val ARG_PLUGIN_GROUP = "mcpEvidencePluginGroup"
        val CHOICES = setOf("true", "false", "default")
        const val ARG_TOKEN = "mcpEvidenceToken"
        const val ARG_PAIR = "mcpEvidencePair"
        const val ARG_PAIR_CLASS = "mcpEvidencePairClass"
        const val ARG_REVOKE = "mcpEvidenceRevoke"
        const val ARG_REVOKE_CLIENT = "mcpEvidenceRevokeClient"
        const val ARG_LAN = "mcpEvidenceLan"
        const val ARG_CLIENT_CONFIG = "mcpEvidenceClientConfig"
        val BOOLEANS = setOf("true", "false")
        const val ARG_SHARED_READ = "mcpEvidenceSharedRead"
        const val STATUS_CODE = 2
        val FINGERPRINT = Regex("[0-9a-f]{24}")
    }
}
