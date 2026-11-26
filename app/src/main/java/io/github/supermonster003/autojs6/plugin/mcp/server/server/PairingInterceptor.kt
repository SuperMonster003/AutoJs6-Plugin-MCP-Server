package io.github.supermonster003.autojs6.plugin.mcp.server.server

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCallPipeline
import io.ktor.server.application.call
import io.ktor.server.plugins.origin
import io.ktor.server.request.header
import io.ktor.server.request.httpMethod
import io.ktor.server.response.respondText
import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.StreamableHttpServerTransport
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/**
 * The requests of one POST body: the JSON-RPC method and id of every request object, whether the
 * body was a batch, and whether any of them is gated. Notifications carry no id and are never
 * gated. Pure so the JVM tests cover it.
 */
data class JsonRpcCalls(val ids: List<JsonElement?>, val methods: List<String>, val batch: Boolean) {

    /** True when any request needs a pairing; [addressBound] for a tokenless LAN client (every method except `initialize`). */
    fun hasGated(gate: PairingGate, addressBound: Boolean = false): Boolean = methods.any { gate.isGated(it, addressBound) }

    companion object {

        /** Null when the body is not JSON-RPC at all; the SDK answers the parse error then. */
        fun parse(body: String): JsonRpcCalls? {
            val root = runCatching { Json.parseToJsonElement(body) }.getOrNull() ?: return null
            val elements = when (root) {
                is JsonArray -> root
                is JsonObject -> listOf(root)
                else -> return null
            }
            val requests = elements.filterIsInstance<JsonObject>().filter { it.containsKey("method") && it.containsKey("id") }
            return JsonRpcCalls(
                ids = requests.map { it["id"] },
                methods = requests.mapNotNull { runCatching { it["method"]?.jsonPrimitive?.content }.getOrNull() },
                batch = root is JsonArray,
            )
        }
    }
}

/**
 * First-use pairing in front of the SDK transport (roadmap P2.2), after the bearer check.
 *
 * The client identity comes from the SDK session the request belongs to (the `clientInfo` of
 * its `initialize`), or from the `User-Agent` header when there is no session yet, plus the
 * class of the remote address; a request the bearer check let through without a token
 * ([TOKENLESS_PEER], roadmap P26.5) adds its source address, and then every method except
 * `initialize` is gated. A gated request from an unpaired client is answered with a
 * JSON-RPC error (`PAIRING_REQUIRED` or `PAIRING_DENIED`, `data.fingerprint` identifies the
 * confirmation) and never reaches the transport.
 *
 * A request that names a session this listener does not have (closed, or created by a previous
 * listener process that died or was restarted for a token rotation) is left to the transport,
 * which answers `404` so the client initializes again; gating it under the `User-Agent` would
 * raise a pairing prompt for a client that is already paired under its `clientInfo` name
 * (roadmap P6 lifecycle matrix).
 */
fun Application.installPairingGate(server: Server, gate: PairingGate) {
    intercept(ApplicationCallPipeline.Plugins) {
        if (call.request.httpMethod != HttpMethod.Post) return@intercept
        val body = call.attributes.getOrNull(BUFFERED_BODY) ?: return@intercept
        val calls = call.attributes.getOrNull(JSON_RPC_CALLS) ?: JsonRpcCalls.parse(String(body, Charsets.UTF_8)) ?: return@intercept
        val peer = call.attributes.getOrNull(TOKENLESS_PEER)
        if (calls.ids.isEmpty() || !calls.hasGated(gate, peer != null)) return@intercept
        val sessionId = call.request.header(SESSION_HEADER)
        if (!sessionId.isNullOrEmpty() && !server.hasSession(sessionId)) return@intercept
        val identity = resolveIdentity(server, sessionId, call.request.header(HttpHeaders.UserAgent), call.request.origin.remoteHost, peer)
        val method = calls.methods.first { gate.isGated(it, identity.addressBound) }
        val document: JsonElement = when (val decision = gate.check(identity, method)) {
            is PairingDecision.Allowed -> return@intercept
            is PairingDecision.Required -> McpErrors.errors(
                calls.ids,
                calls.batch,
                McpErrors.PAIRING_REQUIRED,
                "${McpErrors.CODE_PAIRING_REQUIRED}: confirm \"${identity.name}\" on the phone within ${(decision.expiresAt - gate.now()).coerceAtLeast(0) / 1000} s, then retry " +
                    "(if no prompt appears, open the MCP Server settings page on the phone)",
                buildJsonObject {
                    put("code", McpErrors.CODE_PAIRING_REQUIRED)
                    put("fingerprint", decision.fingerprint)
                    put("client", identity.name)
                    put("addressClass", identity.addressClass.id)
                    identity.address?.let { put("address", it) }
                    put("expiresAt", decision.expiresAt)
                    put("firstRequest", decision.firstRequest)
                },
            )
            is PairingDecision.Denied -> McpErrors.errors(
                calls.ids,
                calls.batch,
                McpErrors.PAIRING_DENIED,
                "${McpErrors.CODE_PAIRING_DENIED}: pairing was ${decision.reason}; retry after ${(decision.retryAt - gate.now()).coerceAtLeast(0) / 1000} s",
                buildJsonObject {
                    put("code", McpErrors.CODE_PAIRING_DENIED)
                    put("fingerprint", decision.fingerprint)
                    put("client", identity.name)
                    put("reason", decision.reason)
                    put("retryAt", decision.retryAt)
                },
            )
        }
        call.respondText(document.toString(), ContentType.Application.Json, HttpStatusCode.OK)
        finish()
    }
}

private const val SESSION_HEADER = "Mcp-Session-Id"

/**
 * The `Mcp-Session-Id` of the HTTP transport is not the id the SDK keys its sessions by, so the
 * session is found through its transport; the client version is unset until `initialize` ran.
 */
internal fun resolveIdentity(server: Server, sessionId: String?, userAgent: String?, remoteHost: String?, tokenlessPeer: String? = null): ClientIdentity {
    val clientInfo = sessionId?.let { id -> server.sessionOf(id)?.clientVersion }
    val name = PairingGate.normalizeName(clientInfo?.name ?: userAgent)
    val addressClass = if (tokenlessPeer != null) AddressClass.LAN else AddressClass.ofRemoteHost(remoteHost)
    return ClientIdentity(name, clientInfo?.version, addressClass, tokenlessPeer)
}

/** True when a live session of this server has the Streamable HTTP transport with [sessionId]. */
internal fun Server.hasSession(sessionId: String): Boolean = sessionOf(sessionId) != null

private fun Server.sessionOf(sessionId: String) = runCatching {
    sessions.values.firstOrNull { (it.transport as? StreamableHttpServerTransport)?.sessionId == sessionId }
}.getOrNull()
