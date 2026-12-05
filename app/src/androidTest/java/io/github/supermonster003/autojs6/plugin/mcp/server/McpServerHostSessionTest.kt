package io.github.supermonster003.autojs6.plugin.mcp.server

import android.content.Context
import android.os.Bundle
import android.os.Process
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.supermonster003.autojs6.plugin.mcp.server.host.HostContractVersion
import io.github.supermonster003.autojs6.plugin.mcp.server.host.McpServerRuntime
import io.github.supermonster003.autojs6.plugin.mcp.server.server.McpErrors
import io.github.supermonster003.autojs6.plugin.mcp.server.server.McpHttpServer
import io.github.supermonster003.autojs6.plugin.mcp.server.store.PairedClientStore
import io.github.supermonster003.autojs6.plugin.mcp.server.store.ServerConfig
import io.github.supermonster003.autojs6.plugin.mcp.server.store.TokenStore
import io.github.supermonster003.autojs6.plugin.mcp.server.tools.ToolCatalog
import io.github.supermonster003.autojs6.plugin.mcp.server.tools.ToolGroup
import io.github.supermonster003.autojs6.plugin.mcp.server.tools.ToolPermissionStore
import io.github.supermonster003.autojs6.plugin.mcp.server.tools.ToolPermissions
import org.autojs.plugin.host.capability.api.IHostCapabilityBroker
import org.autojs.plugin.host.capability.api.IHostCapabilityCallback
import org.autojs.plugin.mcp.server.api.IMcpHostCapabilityBroker
import org.autojs.plugin.mcp.server.api.IMcpHostCapabilityCallback
import org.autojs.plugin.mcp.server.api.IMcpServerCallback
import org.autojs.plugin.mcp.server.api.McpServerContract
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.util.concurrent.CopyOnWriteArrayList

/**
 * On-device evidence for roadmap P2.3: drives [McpServerRuntime] the way the host does through
 * `IMcpServerPlugin.openServer` and the session Binder, with a fake capability broker standing
 * in for AutoJs6, and then exercises the resulting listener like a PC client.
 *
 * The sequence covers: `openServer` -> status `running` with the host attached and the endpoint
 * list -> `tools/list` shows the catalog -> pairing -> `device_info` and `script_run` reach the
 * broker with the documented envelope -> host failures map onto plugin codes -> a switched-off
 * group hides its tools and answers `TOOL_DISABLED` -> `stop` / `close` end the listener; plus
 * `already_open`, `invalid_config`, and tools without a host session answering `HOST_UNAVAILABLE`.
 * Roadmap P3.2 adds the `ui` group: `ui_dump` -> the host's compact text and snapshot, `ui_click` by
 * reference (`{nodeRef, snapshotId}` to the host, roadmap P10), a stale reference, `ui_set_text`, `ui_scroll`,
 * `ui_press_key` on the `keys` module, `ui_current_window`, and the `ui_gesture` switch (D22).
 */
@RunWith(AndroidJUnit4::class)
class McpServerHostSessionTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private lateinit var runtime: McpServerRuntime
    private lateinit var token: String

    private var lastRequestId = 0

    @Before
    fun setUp() {
        PairedClientStore(context).clear()
        ToolPermissionStore(context).reset()
        runtime = McpServerRuntime.get(context)
        runtime.stop(McpServerContract.REASON_USER_REQUEST)
        awaitPort(open = false)
        token = TokenStore(context).current()
    }

    @After
    fun tearDown() {
        runtime.hostSession?.close()
        runtime.stop(McpServerContract.REASON_USER_REQUEST)
        awaitPort(open = false)
        PairedClientStore(context).clear()
        ToolPermissionStore(context).reset()
    }

    @Test
    fun openServerServesTheCatalogThroughTheHostBroker() {
        val broker = FakeBroker()
        val callback = RecordingCallback()
        val session = runtime.openSession(configBundle(PORT), broker, callback, Process.myUid())

        val running = awaitStatus(session) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        assertEquals(listOf(McpHttpServer.endpointUrl(PORT)), running.getStringArray(McpServerContract.KEY_STATUS_ENDPOINTS)?.toList())
        assertEquals(PORT, running.getInt(McpServerContract.KEY_STATUS_PORT))
        assertEquals(McpServerContract.BIND_SCOPE_LOOPBACK, running.getString(McpServerContract.KEY_STATUS_BIND_SCOPE))
        assertEquals(McpServerContract.PROTOCOL_MODE_STATEFUL, running.getString(McpServerContract.KEY_STATUS_PROTOCOL_MODE))
        assertEquals(HostContractVersion.V1, running.getInt(McpServerContract.KEY_CONTRACT_VERSION))
        assertTrue(running.getBoolean(McpServerContract.KEY_STATUS_HOST_AVAILABLE))
        assertTrue(running.getLong(McpServerContract.KEY_STATUS_STARTED_AT) > 0L)
        assertTrue("the host callback must have seen a running status", callback.statuses.any { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING })
        awaitCondition("host probe") { broker.requests.any { it.getString("method") == "info" } }
        Log.i(TAG, "openServer -> running: ${running.getStringArray(McpServerContract.KEY_STATUS_ENDPOINTS)?.toList()}, probe ${broker.requests.first().getString("module")}.${broker.requests.first().getString("method")}")

        val init = post(initializeRequest(), sessionId = null)
        assertEquals(200, init.status)
        val sessionId = init.header("mcp-session-id")
        post(initializedNotification(), sessionId)
        val names = toolNames(post(toolsListRequest(), sessionId))
        assertEquals(ToolCatalog.enabled(ToolPermissions.DEFAULT).map { it.name }, names)
        val listed = post(toolsListRequest(), sessionId).result().getJSONArray("tools")
        val scriptRun = (0 until listed.length()).map { listed.getJSONObject(it) }.first { it.getString("name") == ToolCatalog.SCRIPT_RUN }
        assertEquals("object", scriptRun.getJSONObject("inputSchema").getString("type"))
        assertEquals("source", scriptRun.getJSONObject("inputSchema").getJSONArray("required").getString(0))
        assertTrue(scriptRun.getJSONObject("inputSchema").getJSONObject("properties").has("maxConsoleLines"))
        assertTrue(scriptRun.getJSONObject("annotations").getBoolean("openWorldHint"))

        val held = post(toolsCallRequest(ToolCatalog.DEVICE_INFO), sessionId)
        val error = held.json().getJSONObject("error")
        assertEquals(McpErrors.PAIRING_REQUIRED, error.getInt("code"))
        val fingerprint = error.getJSONObject("data").getString("fingerprint")
        assertTrue(runtime.server.pairingGate!!.approve(fingerprint))
        awaitCondition("client_paired event") { callback.events.any { it.getString(McpServerContract.KEY_EVENT_TYPE) == McpServerContract.EVENT_CLIENT_PAIRED } }
        assertTrue(callback.events.any { it.getString(McpServerContract.KEY_EVENT_TYPE) == McpServerContract.EVENT_PAIRING_REQUESTED && it.getString(McpServerContract.KEY_EVENT_CLIENT_NAME) == CLIENT_NAME })

        val info = post(toolsCallRequest(ToolCatalog.DEVICE_INFO), sessionId).result()
        assertFalse(info.optBoolean("isError"))
        val infoText = JSONObject(info.getJSONArray("content").getJSONObject(0).getString("text"))
        assertEquals("autojs6-bridge-device-info-v1", infoText.getString("schema"))
        assertEquals("autojs6-bridge-device-info-v1", info.getJSONObject("structuredContent").getString("schema"))
        val infoRequest = broker.requests.last()
        assertEquals("device", infoRequest.getString("module"))
        assertEquals("info", infoRequest.getString("method"))
        assertEquals(listOf("device"), infoRequest.getJSONArray("permissions").toStringList())
        assertEquals(CLIENT_NAME, broker.clientNames.last())
        // Without app.pluginCapabilities in the grant (an older host) there is no plugins section (roadmap P11 D27).
        assertFalse(info.getJSONObject("structuredContent").has("plugins"))
        Log.i(TAG, "device_info through the broker: ${infoText.getJSONObject("host")}")

        val run = post(toolsCallRequest(ToolCatalog.SCRIPT_RUN, """{"source":"toast('hi')","name":"demo","timeoutMs":5000,"maxConsoleLines":1}"""), sessionId)
            .result()
        assertFalse(run.toString(), run.optBoolean("isError"))
        val runResult = run.getJSONObject("structuredContent")
        assertEquals("finished", runResult.getString("status"))
        assertEquals(3, runResult.getInt("executionId"))
        assertEquals("demo", runResult.getString("name"))
        assertEquals(12L, runResult.getLong("durationMs"))
        assertEquals(1, runResult.getJSONArray("console").length())
        assertEquals(2, runResult.getInt("consoleCount"))
        assertTrue(runResult.getBoolean("consoleTruncated"))
        assertFalse(runResult.has("hint"))
        val runRequest = broker.requests.last()
        assertEquals("engines", runRequest.getString("module"))
        assertEquals("execScript", runRequest.getString("method"))
        val args = runRequest.getJSONArray("args")
        assertEquals("demo", args.getString(0))
        assertEquals("toast('hi')", args.getString(1))
        assertEquals(5000L, args.getJSONObject(2).getLong("timeoutMs"))
        assertEquals(5000L, args.getJSONObject(2).getLong("waitMs"))
        assertTrue(args.getJSONObject(2).getBoolean("captureConsole"))
        assertEquals(15_000L, runRequest.getLong("timeoutMs"))
        assertEquals(listOf("engines", "engines.exec"), runRequest.getJSONArray("permissions").toStringList())
        Log.i(TAG, "script_run envelope: $runRequest")

        // A slow run with a progress token: the 2 s heartbeat travels on the request's own response
        // stream (related request id) and carries the newest console line of the fake host.
        val progress = post(
            rpcRequest("tools/call", """{"name":"${ToolCatalog.SCRIPT_RUN}","arguments":{"source":"slow script","timeoutMs":5000},"_meta":{"progressToken":"hb1"}}"""),
            sessionId,
        )
        val heartbeats = progress.events.map { JSONObject(it) }.filter { it.optString("method") == "notifications/progress" }
        Log.i(TAG, "slow script_run: ${progress.events.size} stream events, ${heartbeats.size} heartbeats")
        assertTrue("a slow script_run sends its heartbeat on the request stream: ${progress.events}", heartbeats.isNotEmpty())
        val heartbeat = heartbeats.first().getJSONObject("params")
        assertEquals("hb1", heartbeat.getString("progressToken"))
        val heartbeatMessage = heartbeat.getString("message")
        assertTrue(heartbeatMessage, heartbeatMessage.startsWith("waiting for AutoJs6 (") && heartbeatMessage.endsWith("; last output: e1"))
        assertTrue(heartbeat.getDouble("total") >= 5000.0)
        assertEquals("finished", progress.result().getJSONObject("structuredContent").getString("status"))

        val failed = post(toolsCallRequest(ToolCatalog.SCRIPT_RUN, """{"source":"fail please"}"""), sessionId).result()
        assertTrue(failed.getBoolean("isError"))
        val failedText = failed.getJSONArray("content").getJSONObject(0).getString("text")
        assertTrue(failedText, failedText.startsWith("HOST_ERROR: ScriptError: fail please"))
        // script_run declares an output schema, so its errors carry the text only (roadmap P9).
        assertFalse(failed.toString(), failed.has("structuredContent"))

        val invalid = post(toolsCallRequest(ToolCatalog.SCRIPT_RUN, """{"source":"x","timeoutMs":5}"""), sessionId).result()
        assertTrue(invalid.getBoolean("isError"))
        assertTrue(invalid.getJSONArray("content").getJSONObject(0).getString("text").startsWith("INVALID_ARGUMENTS: script_run: timeoutMs must be at least 1000"))

        val thrown = post(toolsCallRequest(ToolCatalog.SCRIPT_RUN, """{"source":"throw new Error('boom')","timeoutMs":5000}"""), sessionId).result()
        assertFalse(thrown.toString(), thrown.optBoolean("isError"))
        val thrownResult = thrown.getJSONObject("structuredContent")
        assertEquals("error", thrownResult.getString("status"))
        assertEquals(4, thrownResult.getInt("executionId"))
        assertEquals(2, thrownResult.getJSONObject("exception").getInt("line"))
        assertTrue(thrownResult.getJSONObject("exception").getString("message").startsWith("Error: boom"))

        val runFile = post(toolsCallRequest(ToolCatalog.SCRIPT_RUN_FILE, """{"path":"demo/run.js","timeoutMs":5000,"waitForCompletion":false}"""), sessionId).result()
        assertFalse(runFile.toString(), runFile.optBoolean("isError"))
        val runFileResult = runFile.getJSONObject("structuredContent")
        assertEquals("running", runFileResult.getString("status"))
        assertEquals(7, runFileResult.getInt("executionId"))
        assertFalse(runFileResult.getBoolean("waited"))
        assertTrue(runFileResult.getString("hint").contains("script_stop with executionId 7"))
        val fileRequest = broker.requests.last()
        assertEquals("execScriptFile", fileRequest.getString("method"))
        assertEquals("demo/run.js", fileRequest.getJSONArray("args").getString(0))
        assertEquals(0L, fileRequest.getJSONArray("args").getJSONObject(1).getLong("waitMs"))

        val scripts = post(toolsCallRequest(ToolCatalog.SCRIPT_LIST), sessionId).result().getJSONObject("structuredContent")
        assertEquals(1, scripts.getInt("count"))
        assertEquals(7, scripts.getJSONArray("executions").getJSONObject(0).getInt("executionId"))
        assertEquals("run.js", scripts.getJSONArray("executions").getJSONObject(0).getString("name"))
        assertEquals("list", broker.requests.last().getString("method"))
        assertEquals(0, broker.requests.last().getJSONArray("args").length())

        val tail = post(toolsCallRequest(ToolCatalog.CONSOLE_TAIL, """{"lines":2,"level":"warn"}"""), sessionId).result().getJSONObject("structuredContent")
        assertEquals(2, tail.getInt("count"))
        assertEquals(2, tail.getJSONArray("entries").length())
        assertEquals(9, tail.getInt("nextSinceId"))
        assertFalse(tail.has("schema"))
        val tailRequest = broker.requests.last()
        assertEquals("console", tailRequest.getString("module"))
        assertEquals("tail", tailRequest.getString("method"))
        assertEquals(2, tailRequest.getJSONArray("args").getJSONObject(0).getInt("lines"))
        assertEquals("warn", tailRequest.getJSONArray("args").getJSONObject(0).getString("level"))
        assertEquals(listOf("console"), tailRequest.getJSONArray("permissions").toStringList())

        val stopped7 = post(toolsCallRequest(ToolCatalog.SCRIPT_STOP, """{"executionId":7}"""), sessionId).result().getJSONObject("structuredContent")
        assertEquals(7, stopped7.getInt("executionId"))
        assertTrue(stopped7.getBoolean("stopped"))
        assertEquals("finished", stopped7.getString("state"))
        assertEquals(7, broker.requests.last().getJSONArray("args").getInt(0))

        val stoppedAll = post(toolsCallRequest(ToolCatalog.SCRIPT_STOP_ALL), sessionId).result().getJSONObject("structuredContent")
        assertEquals(2, stoppedAll.getInt("stopped"))
        assertEquals("host", broker.requests.last().getJSONArray("args").getJSONObject(0).getString("scope"))
        Log.i(TAG, "script tools through the broker: run (finished / error), run_file, list, tail, stop, stop_all answered")

        awaitCondition("tool_call events") {
            callback.events.count { it.getString(McpServerContract.KEY_EVENT_TYPE) == McpServerContract.EVENT_TOOL_CALL && it.getString(McpServerContract.KEY_EVENT_CLIENT_NAME) == CLIENT_NAME } >= 9
        }
        assertTrue(callback.events.any { it.getString(McpServerContract.KEY_EVENT_TOOL_NAME) == ToolCatalog.SCRIPT_RUN })

        ToolPermissionStore(context).save(ToolPermissions.DEFAULT.with(ToolGroup.SCRIPT, false))
        assertEquals(ToolCatalog.enabled(ToolPermissions.DEFAULT.with(ToolGroup.SCRIPT, false)).map { it.name }, toolNames(post(toolsListRequest(), sessionId)))
        val disabled = post(toolsCallRequest(ToolCatalog.SCRIPT_RUN, """{"source":"x"}"""), sessionId).result()
        assertTrue(disabled.getBoolean("isError"))
        assertTrue(disabled.getJSONArray("content").getJSONObject(0).getString("text").startsWith("TOOL_DISABLED: tool script_run is switched off by the script group"))
        ToolPermissionStore(context).save(ToolPermissions.DEFAULT)
        assertEquals(ToolCatalog.enabled(ToolPermissions.DEFAULT).map { it.name }, toolNames(post(toolsListRequest(), sessionId)))

        session.stop(reasonBundle(McpServerContract.REASON_USER_REQUEST))
        val stopped = session.status
        assertEquals(McpServerContract.STATE_STOPPED, stopped.getString(McpServerContract.KEY_STATUS_STATE))
        assertEquals(0, stopped.getInt(McpServerContract.KEY_STATUS_PORT))
        assertTrue(stopped.getBoolean(McpServerContract.KEY_STATUS_HOST_AVAILABLE))
        awaitPort(open = false)
        session.close()
        assertNull(runtime.bridge)
        assertFalse(runtime.hostAvailable)
        Log.i(TAG, "session stopped and closed; ${broker.requests.size} broker requests, ${callback.events.size} events")
    }

    @Test
    fun uiToolsReachTheBrokerWithNodeReferencesAndTheGestureSwitch() {
        val broker = FakeBroker()
        val session = runtime.openSession(configBundle(PORT), broker, RecordingCallback(), Process.myUid())
        awaitStatus(session) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        val init = post(initializeRequest(), sessionId = null)
        val sessionId = init.header("mcp-session-id")
        post(initializedNotification(), sessionId)
        val held = post(toolsCallRequest(ToolCatalog.UI_DUMP), sessionId)
        assertTrue(runtime.server.pairingGate!!.approve(held.json().getJSONObject("error").getJSONObject("data").getString("fingerprint")))

        // ui_dump: the host's compact dump and the snapshot that keeps its #n references.
        val dump = post(toolsCallRequest(ToolCatalog.UI_DUMP, """{"maxNodes":50}"""), sessionId).result()
        assertFalse(dump.toString(), dump.optBoolean("isError"))
        val dumpText = dump.getJSONArray("content").getJSONObject(0).getString("text")
        assertEquals("window: com.android.settings/.Settings  bounds=[0,0][1080,2400]  nodes=3", dumpText.lines()[0])
        assertEquals("#n2  RecyclerView scrollable id=com.android.settings:id/list [0,200][1080,2400]", dumpText.lines()[2])
        assertEquals("#n3   TextView clickable \"Wi-Fi\" c=(540,250)", dumpText.lines()[3])
        val dumpResult = dump.getJSONObject("structuredContent")
        assertEquals(FAKE_SNAPSHOT_ID, dumpResult.getString("snapshotId"))
        assertEquals(3, dumpResult.getInt("nodeCount"))
        assertEquals("com.android.settings", dumpResult.getJSONObject("window").getString("packageName"))
        val dumpRequest = broker.requests.last()
        assertEquals("accessibility", dumpRequest.getString("module"))
        assertEquals("dump", dumpRequest.getString("method"))
        assertEquals("compact", dumpRequest.getJSONArray("args").getJSONObject(0).getString("format"))
        assertEquals(50, dumpRequest.getJSONArray("args").getJSONObject(0).getInt("maxNodes"))
        assertEquals(listOf("accessibility"), dumpRequest.getJSONArray("permissions").toStringList())
        assertEquals(20_000L, dumpRequest.getLong("timeoutMs"))
        Log.i(TAG, "ui_dump through the broker:\n$dumpText")

        // ui_click by nodeRef: one host call with the reference and the snapshot of the newest dump; the host relocates the node.
        val click = post(toolsCallRequest(ToolCatalog.UI_CLICK, """{"nodeRef":"#n3"}"""), sessionId).result()
        assertFalse(click.toString(), click.optBoolean("isError"))
        val clickResult = click.getJSONObject("structuredContent")
        assertEquals("click", clickResult.getString("action"))
        assertEquals("nodeRef", clickResult.getString("via"))
        assertEquals("#n3", clickResult.getJSONObject("target").getString("ref"))
        assertEquals(FAKE_SNAPSHOT_ID, clickResult.getJSONObject("target").getString("snapshotId"))
        val clickRequest = broker.requests.last()
        assertEquals("click", clickRequest.getString("method"))
        val target = clickRequest.getJSONArray("args").getJSONObject(0)
        assertEquals("#n3", target.getString("nodeRef"))
        assertEquals(FAKE_SNAPSHOT_ID, target.getString("snapshotId"))
        assertEquals(1, clickRequest.getJSONArray("args").length())
        Log.i(TAG, "ui_click #n3: host target $target")

        val stale = post(toolsCallRequest(ToolCatalog.UI_CLICK, """{"nodeRef":"#n9"}"""), sessionId).result()
        assertTrue(stale.getBoolean("isError"))
        val staleText = stale.getJSONArray("content").getJSONObject(0).getString("text")
        assertTrue(staleText, staleText.startsWith("NODE_REF_STALE: #n9 is stale: unknown node"))
        assertEquals("NODE_REF_STALE", stale.getJSONObject("structuredContent").getJSONObject("error").getString("code"))

        val setText = post(toolsCallRequest(ToolCatalog.UI_SET_TEXT, """{"selector":{"id":"search"},"text":" more","append":true}"""), sessionId).result()
        assertFalse(setText.toString(), setText.optBoolean("isError"))
        assertEquals("old more", setText.getJSONObject("structuredContent").getString("text"))
        assertEquals("selector", setText.getJSONObject("structuredContent").getString("via"))
        val setTextRequest = broker.requests.last()
        assertEquals("setText", setTextRequest.getString("method"))
        assertEquals("old more", setTextRequest.getJSONArray("args").getString(1))
        assertTrue(setTextRequest.getJSONArray("args").getJSONObject(0).getString("idMatches").contains("search"))

        val scroll = post(toolsCallRequest(ToolCatalog.UI_SCROLL, """{"direction":"down","times":3}"""), sessionId).result().getJSONObject("structuredContent")
        assertEquals(1, scroll.getInt("performed"))
        assertEquals(3, scroll.getInt("requested"))
        assertTrue(scroll.getBoolean("atEnd"))
        assertEquals("scrollable", scroll.getString("via"))
        assertEquals(2, broker.requests.count { it.getString("method") == "scrollForward" })

        val key = post(toolsCallRequest(ToolCatalog.UI_PRESS_KEY, """{"key":"notifications"}"""), sessionId).result().getJSONObject("structuredContent")
        assertTrue(key.getBoolean("performed"))
        assertEquals("keys", broker.requests.last().getString("module"))
        assertEquals("notifications", broker.requests.last().getString("method"))
        assertEquals(listOf("keys"), broker.requests.last().getJSONArray("permissions").toStringList())

        val window = post(toolsCallRequest(ToolCatalog.UI_CURRENT_WINDOW), sessionId).result().getJSONObject("structuredContent")
        assertEquals("com.android.settings", window.getString("packageName"))
        assertFalse(window.has("schema"))
        assertEquals(listOf("app.query", "accessibility"), broker.requests.last().getJSONArray("permissions").toStringList())

        // Decision D22: the coordinate form and the ui_gesture tools follow the ui_gesture switch.
        val coordinates = post(toolsCallRequest(ToolCatalog.UI_CLICK, """{"x":10,"y":20}"""), sessionId).result()
        assertTrue(coordinates.getBoolean("isError"))
        assertTrue(coordinates.getJSONArray("content").getJSONObject(0).getString("text").startsWith("TOOL_DISABLED: ui_click with x and y is a coordinate gesture"))
        val swipeOff = post(toolsCallRequest(ToolCatalog.UI_SWIPE, """{"x1":1,"y1":2,"x2":3,"y2":4}"""), sessionId).result()
        assertTrue(swipeOff.getJSONArray("content").getJSONObject(0).getString("text").startsWith("TOOL_DISABLED: tool ui_swipe is switched off by the ui_gesture group"))
        assertFalse(toolNames(post(toolsListRequest(), sessionId)).contains(ToolCatalog.UI_SWIPE))
        val requestsBeforeGate = broker.requests.size

        ToolPermissionStore(context).save(ToolPermissions.DEFAULT.with(ToolGroup.UI_GESTURE, true))
        assertEquals(ToolCatalog.enabled(ToolPermissions.DEFAULT.with(ToolGroup.UI_GESTURE, true)).map { it.name }, toolNames(post(toolsListRequest(), sessionId)))
        val tap = post(toolsCallRequest(ToolCatalog.UI_CLICK, """{"x":10,"y":20}"""), sessionId).result()
        assertFalse(tap.toString(), tap.optBoolean("isError"))
        assertEquals("coordinates", tap.getJSONObject("structuredContent").getString("via"))
        val tapRequest = broker.requests.last()
        assertEquals("swipe", tapRequest.getString("method"))
        assertEquals(listOf(10, 20, 10, 20, 100), (0 until 5).map { tapRequest.getJSONArray("args").getInt(it) })
        assertEquals(listOf("accessibility", "accessibility.gesture"), tapRequest.getJSONArray("permissions").toStringList())
        val swipe = post(toolsCallRequest(ToolCatalog.UI_SWIPE, """{"x1":100,"y1":1500,"x2":100,"y2":500}"""), sessionId).result().getJSONObject("structuredContent")
        assertTrue(swipe.getBoolean("performed"))
        assertEquals(300, swipe.getInt("durationMs"))
        assertEquals(100, broker.requests.last().getJSONArray("args").getInt(0))
        Log.i(TAG, "ui group through the broker: dump, click (nodeRef), stale ref, set_text, scroll, press_key, current_window, gate ($requestsBeforeGate requests before it), tap, swipe; ${broker.requests.size} broker requests")

        session.stop(reasonBundle(McpServerContract.REASON_USER_REQUEST))
        awaitPort(open = false)
        session.close()
    }

    @Test
    fun aSecondOpenIsRefusedWhileTheFirstHostIsAlive() {
        val first = runtime.openSession(configBundle(PORT), FakeBroker(), RecordingCallback(), Process.myUid())
        awaitStatus(first) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        try {
            runtime.openSession(configBundle(PORT), FakeBroker(), RecordingCallback(), Process.myUid())
            fail("a second openServer must be refused while the first host is alive")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty(), expected.message.orEmpty().startsWith(McpServerContract.ERROR_ALREADY_OPEN))
        }
        first.close()
        val second = runtime.openSession(configBundle(PORT), FakeBroker(), RecordingCallback(), Process.myUid())
        awaitStatus(second) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        second.stop(reasonBundle(McpServerContract.REASON_HOST_SHUTDOWN))
        second.close()
    }

    @Test
    fun invalidConfigurationsAreRefusedBeforeAnythingStarts() {
        try {
            runtime.openSession(configBundle(80), FakeBroker(), RecordingCallback(), Process.myUid())
            fail("port 80 must be refused")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty(), expected.message.orEmpty().startsWith(McpServerContract.ERROR_INVALID_CONFIG))
        }
        try {
            runtime.openSession(configBundle(PORT).apply { putString(McpServerContract.KEY_SERVER_CONFIG_PROTOCOL_MODE, McpServerContract.PROTOCOL_MODE_DUAL) }, FakeBroker(), RecordingCallback(), Process.myUid())
            fail("the dual protocol mode must be refused")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty(), expected.message.orEmpty().startsWith(McpServerContract.ERROR_INVALID_CONFIG))
        }
        assertFalse(runtime.isListening)
        assertNull(runtime.bridge)
    }

    @Test
    fun hostBackedToolsAnswerHostUnavailableWithoutASession() {
        val status = runtime.start(ServerConfig(port = PORT))
        assertTrue(status.isRunning)
        awaitPort(open = true)
        val init = post(initializeRequest(), sessionId = null)
        val sessionId = init.header("mcp-session-id")
        post(initializedNotification(), sessionId)
        val held = post(toolsCallRequest(ToolCatalog.DEVICE_PING), sessionId)
        val fingerprint = held.json().getJSONObject("error").getJSONObject("data").getString("fingerprint")
        assertTrue(runtime.server.pairingGate!!.approve(fingerprint))

        val ping = post(toolsCallRequest(ToolCatalog.DEVICE_PING), sessionId).result()
        assertFalse(ping.optBoolean("isError"))
        assertEquals(context.mcpServerPluginRuntimeInfo().versionName, ping.getJSONObject("structuredContent").getString("versionName"))

        val info = post(toolsCallRequest(ToolCatalog.DEVICE_INFO), sessionId).result()
        assertTrue(info.getBoolean("isError"))
        val text = info.getJSONArray("content").getJSONObject(0).getString("text")
        assertTrue(text, text.startsWith("HOST_UNAVAILABLE: AutoJs6 is not connected to the MCP server"))
        assertFalse(info.toString(), info.has("structuredContent"))
        assertFalse(runtime.statusSnapshot().hostAvailable)
        Log.i(TAG, "without a host session: $text")
    }

    // ------------------------------------------------------------------ fakes

    @Test
    fun screenToolsReturnImagesThroughDescriptorsAndHonorTheGroupSwitch() {
        val broker = FakeBroker()
        val session = runtime.openSession(configBundle(PORT), broker, RecordingCallback(), Process.myUid())
        awaitStatus(session) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        val sessionId = post(initializeRequest(), sessionId = null).header("mcp-session-id")
        post(initializedNotification(), sessionId)
        val held = post(toolsCallRequest(ToolCatalog.SCREEN_CAPTURE), sessionId)
        assertTrue(runtime.server.pairingGate!!.approve(held.json().getJSONObject("error").getJSONObject("data").getString("fingerprint")))
        repeat(3) { index ->
            broker.screenFallback = index > 0
            val result = post(toolsCallRequest(ToolCatalog.SCREEN_CAPTURE), sessionId).result()
            assertFalse(result.toString(), result.optBoolean("isError"))
            val meta = result.getJSONObject("structuredContent")
            assertEquals(if (index == 0) "accessibility" else "media_projection", meta.getString("source"))
            val image = result.getJSONArray("content").getJSONObject(1)
            assertEquals("image", image.getString("type"))
            assertEquals("image/jpeg", image.getString("mimeType"))
            val bytes = android.util.Base64.decode(image.getString("data"), android.util.Base64.DEFAULT)
            val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            assertEquals(20, bitmap.width)
            assertEquals(30, bitmap.height)
            bitmap.recycle()
            assertEquals(bytes.size, meta.getInt("bytes"))
            assertFalse(meta.has("payload"))
            if (index == 0) assertEquals(listOf("accessibility", "screen_capture"), broker.requests.last().getJSONArray("permissions").toStringList())
        }
        assertEquals(2, broker.requests.count { it.getString("module") == "media_projection" })
        val capture = broker.requests.last { it.getString("module") == "image" }
        assertEquals(576, capture.getJSONArray("args").getJSONObject(0).getInt("maxWidth"))
        assertEquals(listOf("image", "screen_capture"), capture.getJSONArray("permissions").toStringList())
        assertEquals(15_000L, capture.getLong("timeoutMs"))
        val state = post(toolsCallRequest(ToolCatalog.SCREEN_STATE), sessionId).result().getJSONObject("structuredContent")
        assertTrue(state.getBoolean("screenOn"))
        assertEquals(1080, state.getInt("width"))
        broker.denyCapture = true
        val denied = post(toolsCallRequest(ToolCatalog.SCREEN_CAPTURE), sessionId).result()
        val deniedError = denied.getJSONObject("structuredContent").getJSONObject("error")
        assertEquals("CAPABILITY_DENIED", deniedError.getString("code"))
        // Decision D20: a denied consent starts the 60 s cooldown of the session, whose guidance points to the accessibility service.
        assertTrue(denied.toString(), deniedError.getString("hint").contains("accessibility service"))
        assertEquals(60_000L, deniedError.getLong("retryAfterMs"))
        ToolPermissionStore(context).save(ToolPermissions.DEFAULT.with(ToolGroup.SCREEN, false))
        val disabled = post(toolsCallRequest(ToolCatalog.SCREEN_CAPTURE), sessionId).result()
        assertEquals("TOOL_DISABLED", disabled.getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        session.close()
    }

    @Test
    fun selfDescribedPluginToolsFollowTheSwitchesAndRunThroughPluginToolsInvoke() {
        val broker = FakeBroker()
        broker.pluginTools = JSONObject(PLUGIN_TOOLS_LIST)
        val session = runtime.openSession(configBundle(PORT), broker, RecordingCallback(), Process.myUid())
        awaitStatus(session) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        val sessionId = post(initializeRequest(), sessionId = null).header("mcp-session-id")
        post(initializedNotification(), sessionId)
        val catalog = ToolCatalog.enabled(ToolPermissions.DEFAULT).map { it.name }

        // Roadmap P12 D34: the official read-only tool is listed, the writing one and the user-granted plugin wait for their switches.
        val listed = post(toolsListRequest(), sessionId)
        assertEquals(catalog + "opencc_convert", toolNames(listed))
        val opencc = listed.result().getJSONArray("tools").let { tools -> (0 until tools.length()).map { tools.getJSONObject(it) } }.single { it.getString("name") == "opencc_convert" }
        assertEquals(listOf("text"), opencc.getJSONObject("inputSchema").getJSONArray("required").toStringList())
        assertTrue(opencc.getJSONObject("annotations").getBoolean("readOnlyHint"))
        assertTrue(broker.requests.any { it.getString("method") == "list" && it.getJSONArray("permissions").toStringList() == listOf("plugin_tools", "plugin_tools.user_granted") })

        val held = post(toolsCallRequest("opencc_convert", """{"text":"汉字"}"""), sessionId)
        assertTrue(runtime.server.pairingGate!!.approve(held.json().getJSONObject("error").getJSONObject("data").getString("fingerprint")))
        val converted = post(toolsCallRequest("opencc_convert", """{"text":"汉字","config":"s2twi"}"""), sessionId).result()
        assertFalse(converted.toString(), converted.optBoolean("isError"))
        assertEquals("漢字", converted.getJSONArray("content").getJSONObject(0).getString("text"))
        assertEquals("s2twi", converted.getJSONObject("structuredContent").getString("config"))
        val invoke = broker.requests.last { it.getString("method") == "invoke" }
        assertEquals("plugin_tools", invoke.getString("module"))
        assertEquals("""["opencc_convert",{"text":"汉字","config":"s2twi"}]""", invoke.getJSONArray("args").toString())
        assertEquals(listOf("plugin_tools"), invoke.getJSONArray("permissions").toStringList())
        assertEquals(12_000L, invoke.getLong("timeoutMs"))

        val hidden = post(toolsCallRequest("quant_quantize", """{"image":"screen"}"""), sessionId).result()
        assertTrue(hidden.optBoolean("isError"))
        assertEquals("TOOL_DISABLED", hidden.getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        assertTrue(post(toolsCallRequest("no_such_tool"), sessionId).result().optBoolean("isError"))

        ToolPermissionStore(context).update { it.withPluginWrites("quant", true).withPluginGroup("fake", true) }
        assertEquals(catalog + listOf("fake_echo", "opencc_convert", "quant_quantize"), toolNames(post(toolsListRequest(), sessionId)))
        val quantized = post(toolsCallRequest("quant_quantize", """{"image":"screen","colors":16}"""), sessionId).result()
        assertFalse(quantized.toString(), quantized.optBoolean("isError"))
        val quantInvoke = broker.requests.last { it.getString("method") == "invoke" }
        assertEquals(listOf("plugin_tools", "screen_capture", "files.write"), quantInvoke.getJSONArray("permissions").toStringList())
        val outputPath = quantInvoke.getJSONArray("args").getJSONObject(2).getJSONObject("outputs").getString("image")
        assertTrue(outputPath, outputPath.matches(Regex("plugin-outputs/quant/quantize-\\d{8}-\\d{6}-\\d{3}\\.png")))
        assertEquals(outputPath, quantized.getJSONObject("structuredContent").getJSONArray("outputs").getJSONObject(0).getString("path"))
        assertEquals("image", quantized.getJSONArray("content").getJSONObject(1).getString("type"))
        assertEquals("files.read", broker.requests.last().let { "${it.getString("module")}.${it.getString("method")}" })
        session.close()
    }

    @Test
    fun pluginFamilyToolsFollowTheHostReportAndRunThroughTheHost() {
        val broker = FakeBroker()
        broker.pluginFamilies = pluginFamiliesReport("available")
        val session = runtime.openSession(configBundle(PORT), broker, RecordingCallback(), Process.myUid())
        awaitStatus(session) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        val sessionId = post(initializeRequest(), sessionId = null).header("mcp-session-id")
        post(initializedNotification(), sessionId)
        fun call(name: String, args: String = "{}"): JSONObject {
            var response = post(toolsCallRequest(name, args), sessionId)
            if (response.status == 429) {
                Thread.sleep(response.header("retry-after")!!.toLong() * 1_000L)
                response = post(toolsCallRequest(name, args), sessionId)
            }
            return response.result()
        }
        // The soft probe (roadmap P11 D27 / D28): the row appears once the host grants its methods and reports the family available.
        assertEquals(ToolCatalog.enabled(ToolPermissions.DEFAULT).map { it.name } + ToolCatalog.pluginFamilyRows.map { it.name }, toolNames(post(toolsListRequest(), sessionId)))
        assertTrue(broker.requests.any { it.getString("method") == "pluginCapabilities" && it.getJSONArray("permissions").toStringList() == listOf("app.query") })
        val held = post(toolsCallRequest(ToolCatalog.OCR_RECOGNIZE, """{"image":"screen"}"""), sessionId)
        assertTrue(runtime.server.pairingGate!!.approve(held.json().getJSONObject("error").getJSONObject("data").getString("fingerprint")))

        val screen = call(ToolCatalog.OCR_RECOGNIZE, """{"image":"screen","region":{"left":100,"top":200,"right":500,"bottom":400}}""")
        assertFalse(screen.toString(), screen.optBoolean("isError"))
        assertEquals("Hello", screen.getJSONArray("content").getJSONObject(0).getString("text"))
        val screenMeta = screen.getJSONObject("structuredContent")
        assertEquals("screen", screenMeta.getString("source"))
        assertEquals(1, screenMeta.getInt("count"))
        assertEquals(10, screenMeta.getJSONArray("items").getJSONObject(0).getJSONObject("bounds").getInt("left"))
        val readScreen = broker.requests.last { it.getString("method") == "readScreenText" }
        assertEquals(listOf("accessibility", "screen_capture", "ocr"), readScreen.getJSONArray("permissions").toStringList())
        val region = readScreen.getJSONArray("args").getJSONObject(0).getJSONObject("region")
        assertEquals(listOf(100, 200, 400, 200), listOf("x", "y", "width", "height").map { region.getInt(it) })
        assertEquals(60_000L, readScreen.getLong("timeoutMs"))

        val file = call(ToolCatalog.OCR_RECOGNIZE, """{"image":"pics/a.png","engine":"rapid"}""")
        assertFalse(file.toString(), file.optBoolean("isError"))
        val fileMeta = file.getJSONObject("structuredContent")
        assertEquals("file", fileMeta.getString("source"))
        assertEquals(2000, fileMeta.getInt("width"))
        assertEquals(0.5, fileMeta.getDouble("scale"), 0.0)
        val bounds = fileMeta.getJSONArray("items").getJSONObject(0).getJSONObject("bounds")
        assertEquals(listOf(20, 40, 220, 120), listOf("left", "top", "right", "bottom").map { bounds.getInt(it) })
        val sequence = broker.requests.map { "${it.getString("module")}.${it.getString("method")}" }
        val start = sequence.lastIndexOf("image.readImage")
        assertEquals(listOf("image.readImage", "ocr.recognize", "image.recycle"), sequence.subList(start, start + 3))
        assertEquals("pics/a.png", broker.requests[start].getJSONArray("args").getString(0))
        assertEquals("rapid-ocr", broker.requests[start + 1].getJSONArray("args").getJSONObject(1).getString("engine"))
        assertEquals("img-1", broker.requests[start + 2].getJSONArray("args").getJSONObject(0).getString("__autojs6ImageHandle"))

        // Barcode and OpenCV (roadmap P11 D23 / D38): the screen becomes a session handle, every handle is recycled in the same call.
        fun sequenceSince(mark: Int) = broker.requests.drop(mark).map { "${it.getString("module")}.${it.getString("method")}" }
        var mark = broker.requests.size
        val barcode = call(ToolCatalog.BARCODE_DETECT, """{"image":"screen","formats":["QR_CODE"]}""")
        assertFalse(barcode.toString(), barcode.optBoolean("isError"))
        assertEquals("QR_CODE: https://example.org", barcode.getJSONArray("content").getJSONObject(0).getString("text"))
        assertEquals(listOf("accessibility.captureScreenImage", "barcode.detectAll", "image.recycle"), sequenceSince(mark))
        val capture = broker.requests[mark]
        assertEquals(listOf("accessibility", "screen_capture", "image"), capture.getJSONArray("permissions").toStringList())
        val detect = broker.requests[mark + 1]
        assertEquals(listOf("barcode", "image"), detect.getJSONArray("permissions").toStringList())
        assertEquals("screen-1", detect.getJSONArray("args").getJSONObject(0).getString("__autojs6ImageHandle"))
        assertEquals("QR_CODE", detect.getJSONArray("args").getJSONObject(1).getJSONArray("formats").getString(0))
        assertEquals("screen-1", broker.requests[mark + 2].getJSONArray("args").getJSONObject(0).getString("id"))
        assertEquals("accessibility", barcode.getJSONObject("structuredContent").getString("captureSource"))

        mark = broker.requests.size
        val found = call(ToolCatalog.OPENCV_FIND_IMAGE, """{"image":"screen","template":"tpl/button.png","maxResults":2}""")
        assertFalse(found.toString(), found.optBoolean("isError"))
        assertEquals(listOf("accessibility.captureScreenImage", "image.readImage", "image.matchTemplate", "image.recycle", "image.recycle"), sequenceSince(mark))
        val matchArgs = broker.requests[mark + 2].getJSONArray("args")
        assertEquals("screen-1", matchArgs.getJSONObject(0).getString("id"))
        assertEquals("tpl-1", matchArgs.getJSONObject(1).getString("id"))
        assertEquals(2, matchArgs.getJSONObject(2).getInt("limit"))
        assertEquals(listOf("tpl-1", "screen-1"), (3..4).map { broker.requests[mark + it].getJSONArray("args").getJSONObject(0).getString("id") })
        val center = found.getJSONObject("structuredContent").getJSONArray("matches").getJSONObject(0).getJSONObject("center")
        assertEquals(listOf(250, 530), listOf(center.getInt("x"), center.getInt("y")))

        mark = broker.requests.size
        val color = call(ToolCatalog.OPENCV_FIND_COLOR, """{"image":"pics/a.png","color":"#f00"}""")
        assertFalse(color.toString(), color.optBoolean("isError"))
        assertEquals(listOf("image.readImage", "image.findColor", "image.recycle"), sequenceSince(mark))
        assertEquals("#FF0000", broker.requests[mark + 1].getJSONArray("args").getString(1))
        // Decoded pixel (40, 30) of the half-size decode lies on file pixel (81, 61).
        val point = color.getJSONObject("structuredContent").getJSONObject("point")
        assertEquals(listOf(81, 61), listOf(point.getInt("x"), point.getInt("y")))

        mark = broker.requests.size
        val pattern = call(ToolCatalog.OPENCV_FIND_MULTI_COLORS, """{"image":"screen","color":"#FFFFFF","points":[{"x":4,"y":0,"color":"#000000"}]}""")
        assertFalse(pattern.toString(), pattern.optBoolean("isError"))
        assertEquals(listOf("accessibility.captureScreenImage", "image.findMultiColors", "image.recycle"), sequenceSince(mark))
        val offsets = broker.requests[mark + 1].getJSONArray("args").getJSONArray(2).getJSONArray(0)
        assertEquals(listOf("4", "0", "#000000"), (0 until 3).map { offsets.get(it).toString() })
        assertFalse(pattern.getJSONObject("structuredContent").getBoolean("found"))

        // Text and media tools (roadmap P11 D38): one host call each, plain arguments.
        mark = broker.requests.size
        val pinyin = call(ToolCatalog.PINYIN_CONVERT, """{"text":"银行"}""")
        assertFalse(pinyin.toString(), pinyin.optBoolean("isError"))
        assertEquals("yín háng", pinyin.getJSONArray("content").getJSONObject(0).getString("text"))
        val convert = broker.requests[mark]
        assertEquals("pinyin.convert", "${convert.getString("module")}.${convert.getString("method")}")
        assertEquals(listOf("pinyin"), convert.getJSONArray("permissions").toStringList())
        assertTrue(convert.getJSONArray("args").getJSONObject(1).getBoolean("segment"))

        mark = broker.requests.size
        val pinyin4j = call(ToolCatalog.PINYIN4J_CONVERT, """{"text":"中国","romanization":"wade_giles","allReadings":true}""")
        assertFalse(pinyin4j.toString(), pinyin4j.optBoolean("isError"))
        assertEquals("chung1|chung4 kuo2", pinyin4j.getJSONArray("content").getJSONObject(0).getString("text"))
        val readings = broker.requests[mark]
        assertEquals("pinyin4j.readings", "${readings.getString("module")}.${readings.getString("method")}")
        assertEquals("WADE_GILES", readings.getJSONArray("args").getJSONObject(1).getString("romanization"))
        assertFalse(readings.getJSONArray("args").getJSONObject(1).has("tone"))

        mark = broker.requests.size
        val media = call(ToolCatalog.MEDIAINFO_READ, """{"path":"music/a.mp3"}""")
        assertFalse(media.toString(), media.optBoolean("isError"))
        assertEquals("general: format=MPEG Audio, duration=1 s 0 ms\naudio: format=MPEG Audio, channels=2 channels", media.getJSONArray("content").getJSONObject(0).getString("text"))
        val read = broker.requests[mark]
        assertEquals("mediainfo.read", "${read.getString("module")}.${read.getString("method")}")
        assertEquals(listOf("media", "media.metadata"), read.getJSONArray("permissions").toStringList())
        assertEquals("music/a.mp3", read.getJSONArray("args").getString(0))
        assertEquals(1, media.getJSONObject("structuredContent").getJSONObject("trackCounts").getInt("audio"))

        // device_info lists the families with their tools (roadmap P11 D27).
        val families = call(ToolCatalog.DEVICE_INFO).getJSONObject("structuredContent").getJSONObject("plugins").getJSONArray("families")
        val ocrFamily = (0 until families.length()).map { families.getJSONObject(it) }.first { it.getString("id") == "ocr" }
        assertEquals("available", ocrFamily.getString("status"))
        assertEquals("ocr_recognize", ocrFamily.getJSONArray("tools").getString(0))

        // The plugin goes away: the row leaves the list on the next request and a call explains why.
        broker.pluginFamilies = pluginFamiliesReport("not_installed")
        runtime.pluginFamilies.invalidate()
        assertEquals(ToolCatalog.enabled(ToolPermissions.DEFAULT).map { it.name }, toolNames(post(toolsListRequest(), sessionId)))
        val gone = call(ToolCatalog.OCR_RECOGNIZE, """{"image":"screen"}""")
        assertEquals("PLUGIN_UNAVAILABLE", gone.getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        assertTrue(gone.toString(), gone.toString().contains("not installed"))
        val goneBarcode = call(ToolCatalog.BARCODE_DETECT, """{"image":"screen"}""")
        assertEquals("PLUGIN_UNAVAILABLE", goneBarcode.getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        val goneFamilies = call(ToolCatalog.DEVICE_INFO).getJSONObject("structuredContent").getJSONObject("plugins").getJSONArray("families")
        val goneBarcodeFamily = (0 until goneFamilies.length()).map { goneFamilies.getJSONObject(it) }.first { it.getString("id") == "barcode" }
        assertEquals("not_installed", goneBarcodeFamily.getString("status"))
        assertTrue(goneBarcodeFamily.getString("hint").contains("plugin center"))
        val goneMedia = call(ToolCatalog.MEDIAINFO_READ, """{"path":"music/a.mp3"}""")
        assertEquals("PLUGIN_UNAVAILABLE", goneMedia.getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        session.close()
    }

    @Test
    fun registeredScriptToolsListAndRunThroughTheHost() {
        val broker = FakeBroker()
        val session = runtime.openSession(configBundle(PORT), broker, RecordingCallback(), Process.myUid())
        awaitStatus(session) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        val sessionId = post(initializeRequest(), sessionId = null).header("mcp-session-id")
        post(initializedNotification(), sessionId)
        // Roadmap P11 D42: the grant-gated rows are listed because the fake grant has the agent methods.
        val names = toolNames(post(toolsListRequest(), sessionId))
        assertTrue(names.containsAll(listOf(ToolCatalog.SCRIPT_CATALOG, ToolCatalog.SCRIPT_REGISTERED_RUN)))
        val held = post(toolsCallRequest(ToolCatalog.SCRIPT_CATALOG), sessionId)
        assertTrue(runtime.server.pairingGate!!.approve(held.json().getJSONObject("error").getJSONObject("data").getString("fingerprint")))

        val catalog = post(toolsCallRequest(ToolCatalog.SCRIPT_CATALOG, """{"query":"clean"}"""), sessionId).result()
        assertFalse(catalog.toString(), catalog.optBoolean("isError"))
        assertEquals("clean-downloads", catalog.getJSONObject("structuredContent").getJSONArray("scripts").getJSONObject(0).getString("id"))
        val list = broker.requests.last()
        assertEquals("listScripts", list.getString("method"))
        assertEquals(listOf("agent"), list.getJSONArray("permissions").toStringList())
        assertEquals("clean", list.getJSONArray("args").getJSONObject(0).getString("query"))

        val mark = broker.requests.size
        val run = post(toolsCallRequest(ToolCatalog.SCRIPT_REGISTERED_RUN, """{"id":"clean-downloads","arguments":{"days":7}}"""), sessionId).result()
        assertFalse(run.toString(), run.optBoolean("isError"))
        val sequence = broker.requests.drop(mark).map { "${it.getString("module")}.${it.getString("method")}" }
        assertEquals(listOf("agent.listScripts", "agent.readManifest", "agent.execRegistered"), sequence)
        val exec = broker.requests.last()
        assertEquals(listOf("agent", "agent.exec", "engines", "engines.exec"), exec.getJSONArray("permissions").toStringList())
        assertEquals(REGISTERED_SCRIPT.getString("path"), exec.getJSONArray("args").getString(0))
        assertEquals(7, exec.getJSONArray("args").getJSONObject(1).getInt("days"))
        assertEquals("clean-downloads", exec.getJSONArray("args").getJSONObject(2).getJSONObject("expectedManifest").getString("id"))
        val structured = run.getJSONObject("structuredContent")
        assertEquals("finished", structured.getString("status"))
        assertEquals(3, structured.getJSONObject("result").getInt("removed"))
        session.close()
    }

    /** The `app.pluginCapabilities` answer with the ocr, barcode, opencv, pinyin, pinyin4j and mediainfo families in [status]. */
    private fun pluginFamiliesReport(status: String): JSONObject = JSONObject()
        .put("schema", "autojs6-bridge-app-plugin-capabilities-v1")
        .put("hostVersionCode", 5352)
        .put("families", JSONArray()
            .put(JSONObject().put("id", "ocr").put("status", status)
                .put("methods", JSONArray().put("ocr.recognize").put("accessibility.readScreenText")).put("plugins", JSONArray()))
            .put(JSONObject().put("id", "barcode").put("status", status)
                .put("methods", JSONArray().put("barcode.detectAll")).put("plugins", JSONArray()))
            .put(JSONObject().put("id", "opencv").put("status", status)
                .put("methods", JSONArray().put("image.matchTemplate").put("image.findColor").put("image.findMultiColors")).put("plugins", JSONArray()))
            .put(JSONObject().put("id", "pinyin").put("status", status).put("methods", JSONArray().put("pinyin.convert")).put("plugins", JSONArray()))
            .put(JSONObject().put("id", "pinyin4j").put("status", status).put("methods", JSONArray().put("pinyin4j.readings")).put("plugins", JSONArray()))
            .put(JSONObject().put("id", "mediainfo").put("status", status).put("methods", JSONArray().put("mediainfo.read")).put("plugins", JSONArray())))

    @Test
    fun workspaceToolsBridgeArgumentsPayloadsAndSeparateDangerousSwitches() {
        val broker = FakeBroker()
        val session = runtime.openSession(configBundle(PORT), broker, RecordingCallback(), Process.myUid())
        awaitStatus(session) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        val sessionId = post(initializeRequest(), sessionId = null).header("mcp-session-id")
        post(initializedNotification(), sessionId)
        val held = post(toolsCallRequest(ToolCatalog.FILES_LIST), sessionId)
        assertTrue(runtime.server.pairingGate!!.approve(held.json().getJSONObject("error").getJSONObject("data").getString("fingerprint")))
        fun call(name: String, args: String = "{}"): JSONObject {
            var response = post(toolsCallRequest(name, args), sessionId)
            if (response.status == 429) {
                // A warm emulator issues the calls below faster than RateLimits.REQUESTS_PER_SECOND allows;
                // honour the Retry-After of the listener once, as a client is expected to (roadmap P6).
                Thread.sleep(response.header("retry-after")!!.toLong() * 1_000L)
                response = post(toolsCallRequest(name, args), sessionId)
            }
            return response.result()
        }
        fun success(name: String, args: String = "{}"): JSONObject = call(name, args).also { assertFalse("$name: $it", it.optBoolean("isError")) }.getJSONObject("structuredContent")
        success(ToolCatalog.FILES_WRITE, """{"path":"./test.js","content":"a\nb","overwrite":false}""")
        val write = broker.requests.last()
        assertEquals("files", write.getString("module")); assertEquals("write", write.getString("method"))
        assertEquals("test.js", write.getJSONArray("args").getString(0))
        assertFalse(write.getJSONArray("args").getJSONObject(2).getBoolean("overwrite"))
        assertEquals("files.write", write.getJSONArray("permissions").getString(1))
        success(ToolCatalog.FILES_LIST, """{"path":".","maxEntries":7}""")
        assertEquals(7, broker.requests.last().getJSONArray("args").getJSONObject(1).getInt("maxEntries"))
        success(ToolCatalog.FILES_STAT, """{"path":"test.js"}""")
        success(ToolCatalog.FILES_MKDIR, """{"path":"sub"}""")
        success(ToolCatalog.FILES_RENAME, """{"path":"test.js","to":"sub/test.js"}""")
        val read = success(ToolCatalog.FILES_READ, """{"path":"large.bin","encoding":"base64"}""")
        assertEquals(1024 * 1024, android.util.Base64.decode(read.getString("content"), android.util.Base64.DEFAULT).size)
        assertEquals("base64", read.getString("encoding")); assertFalse(read.has("schema"))
        success(ToolCatalog.EDITOR_OPEN, """{"path":"test.js","line":3,"column":4}""")
        assertEquals(3, broker.requests.last().getJSONArray("args").getJSONObject(1).getInt("line"))
        success(ToolCatalog.APP_LIST, """{"query":"AutoJs"}""")
        assertEquals("listApps", broker.requests.last().getString("method"))
        success(ToolCatalog.APP_LAUNCH, """{"appName":"Settings"}""")
        assertEquals("launchApp", broker.requests.last().getString("method"))
        success(ToolCatalog.CLIPBOARD_SET, """{"text":"sample"}""")
        assertEquals("sample", success(ToolCatalog.CLIPBOARD_GET).getString("text"))
        success(ToolCatalog.DEVICE_ENSURE_ACCESSIBILITY)
        val remoteServer = success(ToolCatalog.DEVICE_START_REMOTE_SERVER)
        assertTrue(remoteServer.getBoolean("enabled"))
        assertEquals(7347, remoteServer.getInt("port"))
        assertFalse(remoteServer.has("schema"))
        val remoteRequest = broker.requests.last()
        assertEquals("app", remoteRequest.getString("module"))
        assertEquals("startRemoteServer", remoteRequest.getString("method"))
        assertEquals(0, remoteRequest.getJSONArray("args").length())
        assertEquals(listOf("app.remote_server"), remoteRequest.getJSONArray("permissions").toStringList())
        success(ToolCatalog.TOAST, """{"text":"sample"}""")
        val before = broker.requests.size
        assertEquals("INVALID_ARGUMENTS", call(ToolCatalog.FILES_WRITE, """{"path":"../escape","content":"x"}""").getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        assertEquals(before, broker.requests.size)
        assertEquals("TOOL_DISABLED", call(ToolCatalog.FILES_DELETE, """{"path":"test.js"}""").getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        assertEquals("TOOL_DISABLED", call(ToolCatalog.SHELL_EXEC, """{"cmd":"id"}""").getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        val policy = ToolPermissions.DEFAULT.with(ToolGroup.FILES_DELETE, true).with(ToolGroup.SHELL, true)
        ToolPermissionStore(context).save(policy)
        success(ToolCatalog.FILES_DELETE, """{"path":"test.js"}""")
        success(ToolCatalog.SHELL_EXEC, """{"cmd":"id","maxOutputBytes":9,"timeoutMs":1000}""")
        assertEquals(9, broker.requests.last().getJSONArray("args").getJSONObject(1).getInt("maxOutputBytes"))
        assertEquals("TOOL_DISABLED", call(ToolCatalog.SHELL_EXEC, """{"cmd":"id","root":true}""").getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        ToolPermissionStore(context).save(policy.copy(allowShellRoot = true))
        success(ToolCatalog.SHELL_EXEC, """{"cmd":"id","root":true}""")
        assertEquals("shell.root", broker.requests.last().getJSONArray("permissions").getString(1))

        // Roadmap P11 D26: absolute shared storage paths only while the switch is on (read for every call), declaring files.shared_read.
        val sharedBefore = broker.requests.size
        val refused = call(ToolCatalog.FILES_LIST, """{"path":"/sdcard/Download"}""").getJSONObject("structuredContent").getJSONObject("error")
        assertEquals("CAPABILITY_DENIED", refused.getString("code"))
        assertTrue(refused.toString(), refused.getString("hint").contains("Allow reading shared storage"))
        assertEquals(sharedBefore, broker.requests.size)
        ToolPermissionStore(context).save(policy.copy(allowShellRoot = true, allowSharedStorageRead = true))
        val shared = success(ToolCatalog.FILES_LIST, """{"path":"/sdcard/Download"}""")
        val sharedRequest = broker.requests.last()
        assertEquals("/sdcard/Download", sharedRequest.getJSONArray("args").getString(0))
        assertEquals(listOf("files", "files.shared_read"), sharedRequest.getJSONArray("permissions").toStringList())
        assertEquals("/storage/emulated/0", shared.getString("root"))
        assertEquals("/storage/emulated/0/Download/a.png", shared.getJSONArray("entries").getJSONObject(0).getString("path"))
        assertTrue(shared.getBoolean("sharedStorage"))
        val hidden = call(ToolCatalog.FILES_STAT, """{"path":"/sdcard/Android/data"}""").getJSONObject("structuredContent").getJSONObject("error")
        assertEquals("INVALID_ARGUMENTS", hidden.getString("code"))
        assertEquals("INVALID_ARGUMENTS", call(ToolCatalog.FILES_READ, """{"path":"/sdcard/Download/a.png"}""").getJSONObject("structuredContent").getJSONObject("error").getString("code"))
        success(ToolCatalog.FILES_LIST, """{"path":"."}""")
        assertEquals(listOf("files"), broker.requests.last().getJSONArray("permissions").toStringList())
        session.close()
    }

    @Test
    fun resourcesAndPromptsUsePairedHostSessionsAndLiveFilePermissions() {
        val broker = FakeBroker()
        val session = runtime.openSession(configBundle(PORT), broker, RecordingCallback(), Process.myUid())
        awaitStatus(session) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        val sessionId = post(initializeRequest(), sessionId = null).header("mcp-session-id")
        post(initializedNotification(), sessionId)
        fun rpc(method: String, params: String = "{}"): Response = post(rpcRequest(method, params), sessionId)
        val listed = rpc("resources/list").result()
        assertEquals(0, listed.getJSONObject("_meta").getInt("ttlMs"))
        assertEquals(4, listed.getJSONArray("resources").length())
        assertEquals(2, rpc("resources/templates/list").result().getJSONArray("resourceTemplates").length())
        assertEquals(3, rpc("prompts/list").result().getJSONArray("prompts").length())
        val held = rpc("resources/read", """{"uri":"autojs6://samples/Examples/hello.js"}""").json().getJSONObject("error")
        assertEquals("PAIRING_REQUIRED", held.getJSONObject("data").getString("code"))
        assertTrue(runtime.server.pairingGate!!.approve(held.getJSONObject("data").getString("fingerprint")))
        val sample = rpc("resources/read", """{"uri":"autojs6://samples/Examples/hello.js"}""").result()
        assertEquals("console.log('sample');", sample.getJSONArray("contents").getJSONObject(0).getString("text"))
        assertEquals("readSample", broker.requests.last().getString("method"))
        val binary = rpc("resources/read", """{"uri":"autojs6://workspace/large.bin"}""").result()
        assertEquals(1024 * 1024, android.util.Base64.decode(binary.getJSONArray("contents").getJSONObject(0).getString("blob"), android.util.Base64.DEFAULT).size)
        val prompt = rpc("prompts/get", """{"name":"write_autojs6_script","arguments":{"goal":"Log a message","language":"zh"}}""").result()
        assertTrue(prompt.getJSONArray("messages").getJSONObject(0).getJSONObject("content").getString("text").contains("ui_dump"))
        assertEquals(-32602, rpc("resources/read", """{"uri":"autojs6://workspace/%2e%2e/escape"}""").json().getJSONObject("error").getInt("code"))
        ToolPermissionStore(context).save(ToolPermissions.DEFAULT.with(ToolGroup.FILES, false))
        assertEquals(0, rpc("resources/templates/list").result().getJSONArray("resourceTemplates").length())
        assertEquals("TOOL_DISABLED", rpc("resources/read", """{"uri":"autojs6://samples/Examples/hello.js"}""").json().getJSONObject("error").getJSONObject("data").getString("code"))
        session.close()
    }

    /**
     * Contract version 2 (roadmap P10): `openServerV2` hands over the shared host capability
     * broker. The same fake host logic answers through it, so the round trip proves that requests,
     * client names, replies, and descriptor payloads travel unchanged and that the session reports
     * version 2 in its status and event Bundles.
     */
    @Test
    fun openServerV2ServesTheCatalogThroughTheSharedBroker() {
        val core = FakeBroker()
        val callback = RecordingCallback()
        val session = runtime.openSessionV2(configBundle(PORT, HostContractVersion.V2), SharedBroker(core), callback, Process.myUid())

        val running = awaitStatus(session) { it.getString(McpServerContract.KEY_STATUS_STATE) == McpServerContract.STATE_RUNNING }
        assertEquals(HostContractVersion.V2, running.getInt(McpServerContract.KEY_CONTRACT_VERSION))
        assertTrue(running.getBoolean(McpServerContract.KEY_STATUS_HOST_AVAILABLE))
        awaitCondition("host probe") { core.requests.any { it.getString("method") == "info" } }

        val init = post(initializeRequest(), sessionId = null)
        assertEquals(200, init.status)
        val sessionId = init.header("mcp-session-id")
        post(initializedNotification(), sessionId)
        val held = post(toolsCallRequest(ToolCatalog.DEVICE_INFO), sessionId).json().getJSONObject("error")
        assertEquals(McpErrors.PAIRING_REQUIRED, held.getInt("code"))
        assertTrue(runtime.server.pairingGate!!.approve(held.getJSONObject("data").getString("fingerprint")))
        awaitCondition("client_paired event") {
            callback.events.any { it.getString(McpServerContract.KEY_EVENT_TYPE) == McpServerContract.EVENT_CLIENT_PAIRED && it.getInt(McpServerContract.KEY_CONTRACT_VERSION) == HostContractVersion.V2 }
        }

        val info = post(toolsCallRequest(ToolCatalog.DEVICE_INFO), sessionId).result()
        assertFalse(info.optBoolean("isError"))
        assertEquals("autojs6-bridge-device-info-v1", info.getJSONObject("structuredContent").getString("schema"))
        assertEquals("info", core.requests.last().getString("method"))
        assertEquals(CLIENT_NAME, core.clientNames.last())

        // A JSON result moved into a descriptor arrives through the shared callback as well.
        val read = post(toolsCallRequest(ToolCatalog.FILES_READ, """{"path":"large.bin","encoding":"base64"}"""), sessionId).result()
        assertFalse(read.toString().take(300), read.optBoolean("isError"))
        assertEquals(1024 * 1024, android.util.Base64.decode(read.getJSONObject("structuredContent").getString("content"), android.util.Base64.DEFAULT).size)
        assertEquals("read", core.requests.last().getString("method"))
        Log.i(TAG, "openServerV2 -> running, device_info and files_read through the shared broker")
        session.close()
    }

    private class FakeBroker : IMcpHostCapabilityBroker.Stub() {

        val requests = CopyOnWriteArrayList<JSONObject>()
        val clientNames = CopyOnWriteArrayList<String?>()
        private var scrolls = 0
        var screenFallback = false
        var denyCapture = false

        /** When set, the grant covers the plugin family methods and `app.pluginCapabilities` answers with this report (roadmap P11). */
        @Volatile
        var pluginFamilies: JSONObject? = null

        /** When set, the grant covers `plugin_tools.list` / `invoke` and the list answers with this document (roadmap P12). */
        @Volatile
        var pluginTools: JSONObject? = null

        private val familyGrantMethods = arrayOf(
            "app.pluginCapabilities", "accessibility.readScreenText", "media_projection.requestScreenCapture", "image.readImage", "ocr.recognize", "image.recycle",
            "accessibility.captureScreenImage", "barcode.detectAll", "image.matchTemplate", "image.findColor", "image.findMultiColors",
            "pinyin.convert", "pinyin4j.readings", "mediainfo.read",
        )

        override fun getBrokerInfo(): Bundle = Bundle().apply {
            putInt(McpServerContract.KEY_CONTRACT_VERSION, McpServerContract.CONTRACT_VERSION)
            putInt(McpServerContract.KEY_HOST_CAPABILITY_BROKER_VERSION, McpServerContract.HOST_CAPABILITY_BROKER_CONTRACT_VERSION)
            putString(McpServerContract.KEY_HOST_CAPABILITY_BROKER_ID, "fake-broker")
            putStringArray(McpServerContract.KEY_HOST_CAPABILITY_MODULES, arrayOf("device", "engines", "console", "accessibility", "keys", "app"))
            putStringArray(
                McpServerContract.KEY_GRANT_METHODS,
                arrayOf(
                    "device.info", "engines.execScript", "engines.execScriptFile", "engines.list", "engines.stop", "engines.stopAll", "console.tail",
                    "accessibility.dump", "accessibility.findAll", "accessibility.findOne", "accessibility.click", "accessibility.setText",
                    "accessibility.scrollForward", "accessibility.swipe", "accessibility.back", "keys.notifications", "app.currentWindow",
                    "device.isScreenOn", "accessibility.screenshot", "media_projection.requestScreenCapture", "image.captureScreen",
                    "files.list", "files.stat", "files.read", "files.write", "files.mkdir", "files.rename", "files.delete",
                    "app.editFile", "app.launchPackage", "app.launchApp", "app.startRemoteServer", "package_manager.listApps", "clipboard.getText", "clipboard.setText",
                    "accessibility.ensureEnabled", "toast.toast", "shell.exec", "app.listSamples", "app.readSample",
                    "agent.listScripts", "agent.readManifest", "agent.execRegistered",
                ) + (if (pluginFamilies != null) familyGrantMethods else emptyArray())
                    + if (pluginTools != null) arrayOf("plugin_tools.list", "plugin_tools.invoke", "plugin_tools.cancel") else emptyArray(),
            )
            putStringArray(McpServerContract.KEY_GRANT_PERMISSIONS, arrayOf("device", "engines", "engines.exec", "console", "accessibility", "accessibility.gesture", "keys", "app.query", "files", "files.write", "files.delete", "files.shared_read", "agent", "agent.exec", "app.activity", "app.launch", "app.remote_server", "package_manager", "clipboard", "toast", "shell", "shell.root")
                + (if (pluginFamilies != null) arrayOf("ocr", "barcode", "image", "screen_capture", "pinyin", "pinyin4j", "media", "media.metadata") else emptyArray())
                + if (pluginTools != null) arrayOf("plugin_tools", "plugin_tools.user_granted", "screen_capture") else emptyArray())
            putInt(McpServerContract.KEY_GRANT_MAX_REQUEST_BYTES, McpServerContract.MAX_BRIDGE_INLINE_JSON_BYTES)
            putInt(McpServerContract.KEY_GRANT_MAX_CONCURRENT_CALLS, McpServerContract.MAX_CONCURRENT_TOOL_CALLS)
            putLong(McpServerContract.KEY_GRANT_DEFAULT_TIMEOUT_MS, McpServerContract.DEFAULT_TOOL_TIMEOUT_MS)
            putLong(McpServerContract.KEY_GRANT_MAX_TIMEOUT_MS, McpServerContract.MAX_TOOL_TIMEOUT_MS)
        }

        override fun dispatch(request: Bundle?, callback: IMcpHostCapabilityCallback?) {
            val json = JSONObject(requireNotNull(request?.getString(McpServerContract.KEY_BRIDGE_REQUEST_JSON)))
            requests += json
            clientNames += request?.getString(McpServerContract.KEY_BRIDGE_CLIENT_NAME)
            val id = json.getString("id")
            var imageBytes: ByteArray? = null
            var payloadMime = "image/jpeg"
            val nodeRef = json.optJSONArray("args")?.optJSONObject(0)?.optString("nodeRef").orEmpty()
            val response = when ("${json.getString("module")}.${json.getString("method")}") {
                // Host snapshot references (roadmap P10): #n1 - #n3 exist in the fake snapshot, anything else is stale.
                "accessibility.click", "accessibility.longClick", "accessibility.setText", "accessibility.scrollForward", "accessibility.scrollBackward"
                    -> if (nodeRef.isEmpty()) null else if (nodeRef in setOf("#n1", "#n2", "#n3")) ok(id, true) else JSONObject().put("id", id).put("ok", false)
                    .put("error", JSONObject().put("name", "Error").put("message", "NODE_REF_STALE: unknown node; take a new compact dump.").put("code", "invalid-request").put("category", "invalid-request"))
                else -> null
            } ?: when ("${json.getString("module")}.${json.getString("method")}") {
                "app.listSamples" -> ok(id, JSONObject().put("available", true).put("truncated", false).put("entries", JSONArray().put(JSONObject().put("path", "Examples/hello.js").put("name", "hello.js").put("type", "file"))))
                "app.readSample" -> ok(id, JSONObject().put("content", "console.log('sample');").put("encoding", "utf-8").put("bytes", 22).put("truncated", false))
                "files.list" -> if (json.getJSONArray("args").getString(0).startsWith("/")) {
                    ok(id, JSONObject().put("schema", "file-v1").put("root", "/storage/emulated/0").put("path", "Download").put("count", 1).put("truncated", false)
                        .put("entries", JSONArray().put(JSONObject().put("path", "Download/a.png").put("name", "a.png").put("type", "file").put("size", 3).put("lastModified", 1))))
                } else {
                    ok(id, JSONObject().put("schema", "file-v1").put("path", json.getJSONArray("args").getString(0)))
                }
                "files.stat", "files.write", "files.mkdir", "files.rename", "files.delete" -> ok(id, JSONObject().put("schema", "file-v1").put("path", json.getJSONArray("args").getString(0)))
                "files.read" -> {
                    payloadMime = "application/json"
                    imageBytes = JSONObject().put("schema", "file-v1").put("encoding", "base64").put("bytes", 1024 * 1024)
                        .put("content", android.util.Base64.encodeToString(ByteArray(1024 * 1024), android.util.Base64.NO_WRAP)).toString().toByteArray()
                    ok(id, JSONObject().put("payload", JSONObject().put("kind", "descriptor")))
                }
                "app.editFile", "app.launchPackage", "app.launchApp", "accessibility.ensureEnabled" -> ok(id, true)
                "app.startRemoteServer" -> ok(id, JSONObject().put("schema", "autojs6-bridge-remote-server-v1")
                    .put("enabled", true).put("alreadyRunning", false).put("port", 7347).put("connectedClients", 0))
                "clipboard.getText" -> ok(id, "sample")
                "clipboard.setText", "toast.toast" -> ok(id, JSONObject.NULL)
                "package_manager.listApps" -> ok(id, JSONObject().put("schema", "apps-v1").put("apps", JSONArray()).put("count", 0))
                "shell.exec" -> ok(id, JSONObject().put("code", 0).put("stdout", "ok").put("stderr", "").put("truncated", false).put("timedOut", false))
                "app.pluginCapabilities" -> pluginFamilies?.let { ok(id, it) }
                    ?: JSONObject().put("id", id).put("ok", false).put("error", JSONObject().put("category", "capability-denied").put("message", "not granted"))
                "plugin_tools.list" -> pluginTools?.let { ok(id, it) }
                    ?: JSONObject().put("id", id).put("ok", false).put("error", JSONObject().put("category", "capability-denied").put("message", "not granted"))
                "plugin_tools.invoke" -> {
                    val args = json.getJSONArray("args")
                    val outputs = args.optJSONObject(2)?.optJSONObject("outputs")
                    val written = JSONArray()
                    outputs?.keys()?.forEach { name -> written.put(JSONObject().put("name", name).put("path", outputs.getString(name)).put("bytes", 2048).put("mimeType", "image/png")) }
                    val result = if (args.getString(0) == "opencc_convert") JSONObject().put("text", "漢字").put("config", args.getJSONObject(1).optString("config", "s2t"))
                        else JSONObject().put("colors", args.getJSONObject(1).optInt("colors", 256))
                    ok(id, JSONObject().put("schema", "autojs6-bridge-plugin-tools-invoke-v1").put("tool", args.getString(0)).put("provider", "io.github.example")
                        .put("invocationId", "inv-1").put("result", result).put("text", if (result.has("text")) result.getString("text") else JSONObject.NULL)
                        .put("outputs", written).put("durationMs", 3))
                }
                "accessibility.readScreenText" -> ok(id, JSONArray().put(JSONObject().put("text", "Hello").put("confidence", 0.91)
                    .put("bounds", JSONObject().put("left", 10).put("top", 20).put("right", 110).put("bottom", 60))))
                "image.readImage" -> if (json.getJSONArray("args").getString(0).startsWith("tpl/")) {
                    ok(id, JSONObject().put("id", "tpl-1").put("__autojs6ImageHandle", "tpl-1").put("width", 100).put("height", 60))
                } else {
                    ok(id, JSONObject().put("id", "img-1").put("__autojs6ImageHandle", "img-1").put("width", 1000).put("height", 500)
                        .put("sourceWidth", 2000).put("sourceHeight", 1000).put("scale", 0.5))
                }
                "accessibility.captureScreenImage" -> ok(id, JSONObject().put("id", "screen-1").put("__autojs6ImageHandle", "screen-1")
                    .put("width", 1080).put("height", 2400).put("captureSource", "accessibility"))
                "barcode.detectAll" -> ok(id, JSONArray().put(JSONObject().put("rawValue", "https://example.org").put("displayValue", "example.org")
                    .put("formatName", "QR_CODE").put("valueTypeName", "URL")
                    .put("boundingBox", JSONObject().put("left", 100).put("top", 200).put("right", 300).put("bottom", 400))))
                "image.matchTemplate" -> ok(id, JSONArray().put(JSONObject().put("x", 200).put("y", 500).put("score", 0.97)))
                "image.findColor" -> ok(id, JSONObject().put("x", 40).put("y", 30))
                "image.findMultiColors" -> ok(id, JSONObject.NULL)
                "agent.listScripts" -> ok(id, JSONArray().put(REGISTERED_SCRIPT))
                "agent.readManifest" -> ok(id, REGISTERED_SCRIPT)
                "agent.execRegistered" -> ok(id, JSONObject().put("executionId", 9).put("finished", true).put("outcome", "success").put("error", JSONObject.NULL)
                    .put("result", JSONObject().put("removed", 3)).put("resultReported", true).put("consoleTail", JSONArray().put("done")))
                "pinyin.convert" -> ok(id, JSONArray().put(JSONArray().put("yín")).put(JSONArray().put("háng")))
                "pinyin4j.readings" -> ok(id, JSONArray().put(JSONArray().put("chung1").put("chung4")).put(JSONArray().put("kuo2")))
                "mediainfo.read" -> ok(id, JSONObject().put("schema", "autojs6-node-mediainfo-snapshot-v1").put("fileName", "a.mp3").put("sizeBytes", 4096)
                    .put("inform", "").put("sections", JSONObject()
                        .put("general", JSONArray().put(JSONObject().put("format", "MPEG Audio").put("duration", "1 s 0 ms")))
                        .put("audio", JSONArray().put(JSONObject().put("format", "MPEG Audio").put("channels", "2 channels")))))
                "ocr.recognize" -> ok(id, JSONArray().put(JSONObject().put("text", "Decoded").put("confidence", 0.8)
                    .put("bounds", JSONObject().put("left", 10).put("top", 20).put("right", 110).put("bottom", 60))))
                "image.recycle" -> ok(id, true)
                "device.info" -> JSONObject()
                    .put("id", id)
                    .put("ok", true)
                    .put("result", JSONObject().put("schema", "autojs6-bridge-device-info-v1").put("host", JSONObject().put("versionName", "6.8.0").put("pid", 4242))
                        .put("screen", JSONObject().put("width", 1080).put("height", 2400).put("densityDpi", 480).put("orientation", "portrait")))
                "device.isScreenOn" -> ok(id, true)
                "media_projection.requestScreenCapture" -> if (denyCapture) JSONObject().put("id", id).put("ok", false).put("error",
                    JSONObject().put("category", "permission-denied").put("message", "denied on phone")) else ok(id, JSONObject().put("id", "projection"))
                "accessibility.screenshot", "image.captureScreen" -> if (screenFallback && json.getString("module") == "accessibility") {
                    JSONObject().put("id", id).put("ok", false).put("error", JSONObject().put("category", "unavailable").put("module", "accessibility").put("message", "fallback: media_projection"))
                } else {
                    val bitmap = android.graphics.Bitmap.createBitmap(20, 30, android.graphics.Bitmap.Config.ARGB_8888)
                    imageBytes = java.io.ByteArrayOutputStream().use { output ->
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, output)
                        output.toByteArray()
                    }
                    bitmap.recycle()
                    ok(id, JSONObject().put("width", 20).put("height", 30).put("bytes", imageBytes.size).put("mime", "image/jpeg"))
                }
                "engines.execScript" -> {
                    val source = json.getJSONArray("args").getString(1)
                    when {
                        source.startsWith("fail") -> JSONObject().put("id", id).put("ok", false).put(
                            "error",
                            JSONObject().put("name", "ScriptError").put("message", source).put("code", "script-failed").put("category", "provider-failed").put("module", "engines").put("method", "execScript"),
                        )
                        source.startsWith("throw") -> ok(
                            id,
                            JSONObject().put("id", 4).put("sourceName", "demo").put("outcome", "exception").put("finished", true).put("waitedMs", 8)
                                .put("error", "Error: boom (\$engine/demo.js#2)"),
                        )
                        else -> {
                            val entries = JSONArray().put(JSONObject().put("id", 1).put("level", 4).put("levelName", "info").put("time", 1L).put("text", "first"))
                                .put(JSONObject().put("id", 2).put("level", 4).put("levelName", "info").put("time", 2L).put("text", "second"))
                            ok(
                                id,
                                JSONObject().put("id", 3).put("sourceName", "demo").put("engineName", "rhino").put("outcome", "success").put("finished", true).put("waitedMs", 12)
                                    .put("console", JSONObject().put("count", 2).put("truncated", false).put("entries", entries)),
                            )
                        }
                    }
                }
                "engines.execScriptFile" -> ok(
                    id,
                    JSONObject().put("id", 7).put("sourceName", "run.js").put("outcome", "running").put("finished", false).put("waitedMs", 0)
                        .put("console", JSONObject().put("count", 0).put("truncated", false).put("entries", JSONArray())),
                )
                "engines.list" -> ok(
                    id,
                    JSONObject().put("schema", "autojs6-bridge-engines-list-v1").put("scope", "host").put("count", 1).put(
                        "executions",
                        JSONArray().put(
                            JSONObject().put("id", 7).put("engineName", "rhino").put("sourceName", "run.js").put("sourcePath", "demo/run.js")
                                .put("workingDirectory", "/sdcard/Scripts").put("state", "running").put("startedAt", 1L).put("uptimeMs", 5L),
                        ),
                    ),
                )
                "engines.stop" -> ok(
                    id,
                    JSONObject().put("schema", "autojs6-bridge-engines-stop-v1").put("scope", "host").put("id", json.getJSONArray("args").getInt(0))
                        .put("sourceName", "run.js").put("state", "finished").put("stopped", true),
                )
                "engines.stopAll" -> ok(
                    id,
                    JSONObject().put("schema", "autojs6-bridge-engines-stop-all-v1").put("scope", json.getJSONArray("args").getJSONObject(0).getString("scope")).put("stopped", 2),
                )
                "console.tail" -> {
                    val options = json.getJSONArray("args").getJSONObject(0)
                    val entries = JSONArray().put(JSONObject().put("id", 8).put("level", 5).put("levelName", "warn").put("time", 8L).put("text", "w1"))
                        .put(JSONObject().put("id", 9).put("level", 6).put("levelName", "error").put("time", 9L).put("text", "e1"))
                    ok(
                        id,
                        JSONObject().put("schema", "autojs6-bridge-console-tail-v1").put("lines", options.optInt("lines")).put("count", 2)
                            .put("nextSinceId", 9).put("latestId", 9).put("total", 40).put("truncated", false).put("entries", entries),
                    )
                }
                "accessibility.dump" -> if (json.getJSONArray("args").getJSONObject(0).optString("format") == "compact") ok(
                    id,
                    JSONObject().put("schema", "autojs6-bridge-accessibility-dump-v1").put("format", "compact").put("window", "active").put("roots", 1)
                        .put("packageName", "com.android.settings").put("activityName", "com.android.settings.Settings").put("nodeCount", 3).put("truncated", false)
                        .put("snapshotId", FAKE_SNAPSHOT_ID).put("windowIdentity", "ab12")
                        .put(
                            "text",
                            listOf(
                                "window: com.android.settings/.Settings  bounds=[0,0][1080,2400]  nodes=3",
                                "#n1 FrameLayout [0,0][1080,2400]",
                                "#n2  RecyclerView scrollable id=com.android.settings:id/list [0,200][1080,2400]",
                                "#n3   TextView clickable \"Wi-Fi\" c=(540,250)",
                            ).joinToString("\n"),
                        ),
                ) else ok(
                    id,
                    JSONObject().put("schema", "autojs6-bridge-accessibility-dump-v1").put("format", "json").put("window", "active").put("roots", 1)
                        .put("packageName", "com.android.settings").put("activityName", "com.android.settings.Settings").put("nodeCount", 3).put("truncated", false)
                        .put(
                            "nodes",
                            JSONArray()
                                .put(uiNode("android.widget.FrameLayout", "", "", 0, 0, 1080, 2400, depth = 0, childCount = 1))
                                .put(uiNode("androidx.recyclerview.widget.RecyclerView", "", "com.android.settings:id/list", 0, 200, 1080, 2400, depth = 1, childCount = 1, scrollable = true))
                                .put(uiNode("android.widget.TextView", "Wi-Fi", "", 0, 200, 1080, 300, depth = 2, clickable = true)),
                        ),
                )
                "accessibility.findAll" -> {
                    val selector = json.getJSONArray("args").getJSONObject(0)
                    ok(id, JSONArray().apply { if (selector.optString("text") == "Wi-Fi") put(uiNode("android.widget.TextView", "Wi-Fi", "", 0, 210, 1080, 310, depth = 2, clickable = true)) })
                }
                "accessibility.findOne" -> {
                    val selector = json.getJSONArray("args").getJSONObject(0)
                    val node = when {
                        selector.optBoolean("scrollable") -> uiNode("androidx.recyclerview.widget.RecyclerView", "", "com.android.settings:id/list", 0, 200, 1080, 2400, depth = 1, childCount = 1, scrollable = true)
                        selector.has("idMatches") -> uiNode("android.widget.EditText", "old", "com.android.settings:id/search", 0, 100, 1080, 180, depth = 2)
                        else -> null
                    }
                    ok(id, node ?: JSONObject.NULL)
                }
                "accessibility.click", "accessibility.setText", "accessibility.swipe", "accessibility.back", "keys.notifications" -> ok(id, true)
                "accessibility.scrollForward" -> ok(id, scrolls++ == 0)
                "app.currentWindow" -> ok(
                    id,
                    JSONObject().put("schema", "autojs6-bridge-app-current-window-v1").put("packageName", "com.android.settings")
                        .put("activityName", "com.android.settings.Settings").put("accessibilityAvailable", true).put("windows", JSONArray()),
                )
                else -> JSONObject().put("id", id).put("ok", false).put("error", JSONObject().put("name", "Error").put("message", "not granted").put("code", "x").put("category", "capability-denied"))
            }
            val reply = Bundle().apply {
                imageBytes?.let { bytes ->
                    val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
                    val file = java.io.File.createTempFile("mcp-screen-test", ".jpg", cache).apply { writeBytes(bytes) }
                    val fd = android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
                    file.delete()
                    putParcelable(McpServerContract.KEY_BRIDGE_PAYLOAD_FD, fd)
                    putLong(McpServerContract.KEY_BRIDGE_PAYLOAD_BYTES, bytes.size.toLong())
                    putString(McpServerContract.KEY_BRIDGE_PAYLOAD_MIME, payloadMime)
                }
                putString(McpServerContract.KEY_BRIDGE_RESPONSE_JSON, response.toString())
                putBoolean(McpServerContract.KEY_BRIDGE_RESPONSE_OK, response.getBoolean("ok"))
                if (!response.getBoolean("ok")) putString(McpServerContract.KEY_BRIDGE_ERROR_MESSAGE, response.getJSONObject("error").getString("message"))
            }
            // A script source starting with "slow" answers after SLOW_SCRIPT_MS so the 2 s script heartbeat fires.
            val slow = json.getString("method") == "execScript" && json.getJSONArray("args").getString(1).startsWith("slow")
            if (slow) Thread { Thread.sleep(SLOW_SCRIPT_MS); callback?.onResponse(reply) }.start() else callback?.onResponse(reply)
        }

        override fun destroy(reason: Bundle?) = Unit

        private fun ok(id: String, result: Any): JSONObject = JSONObject().put("id", id).put("ok", true).put("result", result)

        /** One node of the host dump JSON (`BridgeNodeDump` entries with the P3.2 state flags). */
        private fun uiNode(
            className: String, text: String, id: String, left: Int, top: Int, right: Int, bottom: Int,
            depth: Int = 0, childCount: Int = 0, clickable: Boolean = false, scrollable: Boolean = false,
        ): JSONObject = JSONObject().put("className", className).put("text", text).put("desc", "").put("id", id)
            .put("bounds", JSONObject().put("left", left).put("top", top).put("right", right).put("bottom", bottom))
            .put("clickable", clickable).put("enabled", true).put("root", 0).put("depth", depth).put("index", if (depth == 0) -1 else 0)
            .put("childCount", childCount).put("visible", true).put("scrollable", scrollable).put("checkable", false).put("checked", false)
            .put("editable", className.endsWith("EditText")).put("focused", false).put("selected", false).put("longClickable", false)
    }

    /** The shared broker of `openServerV2` in front of the same fake host: only the Binder interfaces differ. */
    private class SharedBroker(private val core: FakeBroker) : IHostCapabilityBroker.Stub() {

        override fun getBrokerInfo(): Bundle = core.brokerInfo.apply { putInt(McpServerContract.KEY_CONTRACT_VERSION, 1) }

        override fun dispatch(request: Bundle?, callback: IHostCapabilityCallback?) {
            core.dispatch(request, object : IMcpHostCapabilityCallback.Stub() {
                override fun onResponse(response: Bundle?) {
                    callback?.onResponse(response)
                }
            })
        }

        override fun destroy(reason: Bundle?) = Unit
    }

    private class RecordingCallback : IMcpServerCallback.Stub() {

        val statuses = CopyOnWriteArrayList<Bundle>()
        val events = CopyOnWriteArrayList<Bundle>()

        override fun onStatus(status: Bundle?) {
            status?.let { statuses += it }
        }

        override fun onEvent(event: Bundle?) {
            event?.let { events += it }
        }
    }

    // ------------------------------------------------------------------ helpers

    /** The host sends version 1 with `openServer` and version 2 with `openServerV2`. */
    private fun configBundle(port: Int, contractVersion: Int = HostContractVersion.V1): Bundle = Bundle().apply {
        putInt(McpServerContract.KEY_CONTRACT_VERSION, contractVersion)
        putInt(McpServerContract.KEY_SERVER_CONFIG_PORT, port)
        putString(McpServerContract.KEY_SERVER_CONFIG_BIND_SCOPE, McpServerContract.BIND_SCOPE_LOOPBACK)
        putString(McpServerContract.KEY_SERVER_CONFIG_PROTOCOL_MODE, McpServerContract.PROTOCOL_MODE_STATEFUL)
        putString(McpServerContract.KEY_SERVER_CONFIG_HOST_LABEL, "AutoJs6 test host")
    }

    private fun reasonBundle(code: String): Bundle = Bundle().apply {
        putInt(McpServerContract.KEY_CONTRACT_VERSION, McpServerContract.CONTRACT_VERSION)
        putString(McpServerContract.KEY_ERROR_CODE, code)
    }

    private fun awaitStatus(session: org.autojs.plugin.mcp.server.api.IMcpServerSession, accept: (Bundle) -> Boolean): Bundle {
        val deadline = System.currentTimeMillis() + 20_000
        while (true) {
            val status = session.status
            if (accept(status)) return status
            if (System.currentTimeMillis() > deadline) {
                throw AssertionError("status did not settle within 20 s: ${status.getString(McpServerContract.KEY_STATUS_STATE)} ${status.getString(McpServerContract.KEY_STATUS_LAST_ERROR_CODE)}: ${status.getString(McpServerContract.KEY_STATUS_LAST_ERROR)}")
            }
            Thread.sleep(100)
        }
    }

    private fun awaitCondition(what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 10_000
        while (!condition()) {
            if (System.currentTimeMillis() > deadline) throw AssertionError("$what did not happen within 10 s")
            Thread.sleep(100)
        }
    }

    private fun isListening(): Boolean = try {
        Socket().use { it.connect(InetSocketAddress(McpHttpServer.LOOPBACK_HOST, PORT), 500) }
        true
    } catch (e: Exception) {
        false
    }

    private fun awaitPort(open: Boolean) {
        val deadline = System.currentTimeMillis() + 20_000
        while (isListening() != open) {
            if (System.currentTimeMillis() > deadline) throw AssertionError("port $PORT did not become ${if (open) "open" else "closed"} within 20 s")
            Thread.sleep(200)
        }
    }

    private fun toolNames(response: Response): List<String> {
        val tools = response.result().getJSONArray("tools")
        return (0 until tools.length()).map { tools.getJSONObject(it).getString("name") }
    }

    private fun JSONArray.toStringList(): List<String> = (0 until length()).map { getString(it) }

    private fun post(body: String, sessionId: String?): Response {
        val request = JSONObject(body)
        val connection = URL(McpHttpServer.endpointUrl(PORT)).openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.connectTimeout = 5_000
        connection.readTimeout = 30_000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("Accept", "application/json, text/event-stream")
        connection.setRequestProperty("MCP-Protocol-Version", PROTOCOL_VERSION)
        connection.setRequestProperty("Authorization", "Bearer $token")
        sessionId?.let { connection.setRequestProperty("Mcp-Session-Id", it) }
        connection.outputStream.use { it.write(body.toByteArray()) }
        val status = connection.responseCode
        val headers = connection.headerFields.filterKeys { it != null }.map { (name, values) -> name.lowercase() to values.joinToString(",") }.toMap()
        val stream = if (status >= 400) connection.errorStream else connection.inputStream
        val contentType = connection.contentType.orEmpty()
        val events = stream?.bufferedReader()?.use { reader ->
            if (contentType.startsWith("text/event-stream")) reader.readSseData() else listOf(reader.readText())
        }.orEmpty()
        connection.disconnect()
        return Response(status, headers, events.lastOrNull().orEmpty(), events, request.getString("method"), request.opt("id"))
    }

    /** Every `data:` payload of the response stream; the last one is the JSON-RPC response. */
    private fun BufferedReader.readSseData(): List<String> {
        val data = mutableListOf<String>()
        while (true) {
            val line = readLine() ?: return data
            if (line.startsWith("data:")) line.removePrefix("data:").trim().takeIf { it.isNotEmpty() }?.let { data += it }
        }
    }

    private class Response(
        val status: Int,
        val headers: Map<String, String>,
        val body: String,
        val events: List<String>,
        private val requestMethod: String,
        private val requestId: Any?,
    ) {
        fun header(name: String): String? = headers[name.lowercase()]

        fun json(): JSONObject = runCatching { JSONObject(body) }.getOrElse {
            throw AssertionError("$requestMethod id=$requestId: HTTP $status did not return a JSON object")
        }

        fun result(): JSONObject {
            val document = json()
            val error = document.optJSONObject("error")
            // Keep unexpected errors actionable without printing headers, arguments or result payloads.
            val diagnostic = "$requestMethod id=$requestId: HTTP $status, error=${error?.optInt("code")}, message=${error?.optString("message")?.take(240)}"
            assertEquals(diagnostic, 200, status)
            assertFalse(diagnostic, document.has("error"))
            assertEquals("$requestMethod response id", requestId, document.opt("id"))
            return document.optJSONObject("result") ?: throw AssertionError("$diagnostic, missing object result")
        }
    }

    // MCP request ids must be unique within a session, including calls sent after an earlier response.
    private fun rpcRequest(method: String, params: String = "{}"): String =
        """{"jsonrpc":"2.0","id":${++lastRequestId},"method":"$method","params":$params}"""

    private fun initializeRequest(): String = rpcRequest("initialize", """{"protocolVersion":"$PROTOCOL_VERSION",
        "capabilities":{},"clientInfo":{"name":"$CLIENT_NAME","version":"1"}}""")

    private fun initializedNotification(): String = """{"jsonrpc":"2.0","method":"notifications/initialized"}"""

    private fun toolsListRequest(): String = rpcRequest("tools/list")

    private fun toolsCallRequest(name: String, arguments: String = "{}"): String =
        rpcRequest("tools/call", """{"name":"$name","arguments":$arguments}""")

    private companion object {
        /** The registered script the fake broker reports (roadmap P11 D42); a fresh object per use. */
        val REGISTERED_SCRIPT: JSONObject
            get() = JSONObject().put("id", "clean-downloads").put("path", "/storage/emulated/0/Scripts/clean.js").put("kind", "file")
                .put("description", "Clean old downloads").put("parameters", JSONObject().put("type", "object")
                    .put("properties", JSONObject().put("days", JSONObject().put("type", "integer").put("default", 30))).put("additionalProperties", false))
                .put("risk", "normal").put("confirm", "never").put("timeoutMs", 60_000)
        /** The `plugin_tools.list` answer of the fake broker (roadmap P12): an official read-only tool, an official writing tool, a user-granted one. */
        const val PLUGIN_TOOLS_LIST = """{"schema":"autojs6-bridge-plugin-tools-list-v1","tools":[
            {"name":"opencc_convert","tool":"convert","shortName":"opencc","provider":"io.github.example.cc","trust":"official","title":"Convert Chinese text (OpenCC)",
             "description":"Converts Chinese text.","inputSchema":{"type":"object","properties":{"text":{"type":"string"},"config":{"type":"string","enum":["s2t","s2twi"],"default":"s2t"}},"required":["text"],"additionalProperties":false},
             "outputSchema":{"type":"object","properties":{"text":{"type":"string"},"config":{"type":"string"}},"required":["text","config"],"additionalProperties":false},
             "risk":"readonly","timeoutMs":10000,"maxConcurrency":4,"outputs":[],"imageParameters":[],"fileParameters":[]},
            {"name":"quant_quantize","tool":"quantize","shortName":"quant","provider":"io.github.example.quant","trust":"official","description":"Quantizes an image.",
             "inputSchema":{"type":"object","properties":{"image":{"type":"string","x-autojs6-type":"image"},"colors":{"type":"integer"}},"required":["image"],"additionalProperties":false},
             "risk":"write","timeoutMs":60000,"maxConcurrency":1,"outputs":[{"name":"image","mimeType":"image/png"}],"imageParameters":["image"],"fileParameters":[]},
            {"name":"fake_echo","tool":"echo","shortName":"fake","provider":"org.example.fake","trust":"user_granted","description":"Echoes.",
             "inputSchema":{"type":"object","properties":{},"additionalProperties":false},"risk":"readonly","timeoutMs":5000}
            ],"providers":[
            {"packageName":"io.github.example.cc","trust":"official","status":"available","shortName":"opencc","tools":1},
            {"packageName":"io.github.example.quant","trust":"official","status":"available","shortName":"quant","tools":1},
            {"packageName":"org.example.fake","trust":"user_granted","status":"available","shortName":"fake","tools":1}]}"""
        const val TAG = "McpServerHostSessionTest"
        const val CLIENT_NAME = "McpServerHostSessionTest"
        const val FAKE_SNAPSHOT_ID = "fake-broker:1"
        const val PROTOCOL_VERSION = "2025-06-18"
        const val PORT = 9639
        const val SLOW_SCRIPT_MS = 2_600L
    }
}
