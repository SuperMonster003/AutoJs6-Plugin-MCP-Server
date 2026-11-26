package io.github.supermonster003.autojs6.plugin.mcp.server.tools

import io.github.supermonster003.autojs6.plugin.mcp.server.bridge.BridgeError
import io.github.supermonster003.autojs6.plugin.mcp.server.bridge.BridgeOutcome
import io.github.supermonster003.autojs6.plugin.mcp.server.bridge.ToolErrorCodes
import io.github.supermonster003.autojs6.plugin.mcp.server.bridge.ToolFailure
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * The consent cooldown of decision D20 (AutoJs6 docs/issues/ROADMAP.md P24, issue #601): after the phone denied the
 * MediaProjection consent of `media_projection.requestScreenCapture`, or left it unanswered, the screen tools of the same MCP
 * session (`screen_capture`, and `ocr_recognize`, `barcode_scan` and the OpenCV tools with `image: "screen"`) do not show the
 * consent dialog again for [windowMs]; they answer at once with a tool error that says why and when the dialog comes back.
 *
 * Only the time and the kind of the last refusal are kept per session, never a granted flag: the host keeps reusing its own
 * consent (AGENTS.md). While cooling down, a consent request still asks the host with `requireExistingPermission`, which joins a
 * compatible projection another script or page already holds and never shows the dialog; when that works, or any screen capture
 * of the session succeeds (for example through the accessibility service that was switched on meanwhile), the cooldown ends.
 * Entries expire after [windowMs] and are pruned on every access, so closed sessions need no separate cleanup (T110).
 */
class ScreenConsentCooldown(
    private val clock: () -> Long = { System.nanoTime() / 1_000_000L },
    val windowMs: Long = WINDOW_MS,
) {

    enum class Reason { DENIED, TIMED_OUT }

    /** A cooldown in force: why, and how long until the dialog may be shown again. */
    class Active(val reason: Reason, val remainingMs: Long)

    private class Entry(val reason: Reason, val at: Long)

    private val entries = HashMap<String, Entry>()

    @Synchronized
    fun active(session: String): Active? {
        val now = clock()
        prune(now)
        val entry = entries[session] ?: return null
        return Active(entry.reason, (entry.at + windowMs - now).coerceAtLeast(1L))
    }

    @Synchronized
    fun record(session: String, reason: Reason) {
        val now = clock()
        prune(now)
        entries[session] = Entry(reason, now)
    }

    @Synchronized
    fun clear(session: String) {
        entries.remove(session)
    }

    /** Sessions with a cooldown in force, for the tests. */
    @Synchronized
    fun size(): Int {
        prune(clock())
        return entries.size
    }

    private fun prune(now: Long) {
        entries.values.removeAll { now - it.at >= windowMs }
    }

    /** [inner] with the cooldown of [session] applied to its consent requests and cleared by its successful captures. */
    fun guard(inner: BridgeCaller, session: String): BridgeCaller = BridgeCaller { module, method, args, timeoutMs, permissions ->
        if (module == CONSENT_MODULE && method == CONSENT_METHOD) {
            consent(inner, session, args, timeoutMs, permissions)
        } else {
            inner.call(module, method, args, timeoutMs, permissions).also { outcome ->
                if (outcome is BridgeOutcome.Ok && captured(module, method, outcome)) clear(session)
            }
        }
    }

    private suspend fun consent(inner: BridgeCaller, session: String, args: JsonArray, timeoutMs: Long, permissions: List<String>): BridgeOutcome {
        active(session)?.let { cooling ->
            val joined = inner.call(CONSENT_MODULE, CONSENT_METHOD, existingOnly(args), PROBE_TIMEOUT_MS, permissions)
            if (joined is BridgeOutcome.Ok) {
                clear(session)
                return joined
            }
            return BridgeOutcome.Failed(refused(cooling.reason, cooling.remainingMs, cooling = true, base = null))
        }
        val outcome = inner.call(CONSENT_MODULE, CONSENT_METHOD, args, timeoutMs, permissions)
        when (outcome) {
            is BridgeOutcome.Ok -> clear(session)
            is BridgeOutcome.Failed -> reasonOf(outcome.failure)?.let { reason ->
                record(session, reason)
                return BridgeOutcome.Failed(refused(reason, windowMs, cooling = false, base = outcome.failure))
            }
        }
        return outcome
    }

    private fun refused(reason: Reason, retryAfterMs: Long, cooling: Boolean, base: ToolFailure?): ToolFailure {
        val windowSeconds = seconds(windowMs)
        val retrySeconds = seconds(retryAfterMs)
        val denied = reason == Reason.DENIED
        val message = buildString {
            append(if (denied) "the phone denied AutoJs6 screen capture consent" else "AutoJs6 screen capture consent got no answer on the phone")
            if (cooling) {
                append(" ").append(windowSeconds - retrySeconds).append(" s ago; this MCP session does not ask again within ").append(windowSeconds).append(" s")
            } else {
                append("; this MCP session does not ask again for ").append(windowSeconds).append(" s")
            }
        }
        val accessibility = "enable the AutoJs6 accessibility service and retry (screen capture then needs no consent on Android 11+)"
        val hint = if (denied) {
            "$accessibility, or retry in $retrySeconds s to be asked again"
        } else {
            "unlock the phone and retry in $retrySeconds s to be asked again, or $accessibility"
        }
        return ToolFailure(
            code = if (denied) ToolErrorCodes.CAPABILITY_DENIED else ToolErrorCodes.TIMEOUT,
            message = message,
            hint = hint,
            category = base?.category ?: if (denied) BridgeError.CATEGORY_PERMISSION_DENIED else BridgeError.CATEGORY_TIMEOUT,
            hostCode = base?.hostCode,
            module = CONSENT_MODULE,
            method = CONSENT_METHOD,
            retryAfterMs = retryAfterMs,
        )
    }

    companion object {

        const val WINDOW_MS = 60_000L

        /** The host answers a `requireExistingPermission` request at once; this only bounds a host that does not. */
        const val PROBE_TIMEOUT_MS = 5_000L

        private const val CONSENT_MODULE = "media_projection"
        private const val CONSENT_METHOD = "requestScreenCapture"

        /**
         * The failure a screen tool reports for a failed consent request: a refusal of the cooldown keeps its own guidance,
         * anything else gets [hint] (the phone guidance of the tool).
         */
        fun consentFailure(failure: ToolFailure, hint: String): ToolFailure =
            if (isRefusal(failure)) failure else failure.copy(hint = hint)

        /** Whether [failure] is a denied or unanswered consent reported by [ScreenConsentCooldown]. */
        fun isRefusal(failure: ToolFailure): Boolean =
            failure.module == CONSENT_MODULE && failure.method == CONSENT_METHOD && failure.retryAfterMs != null

        private fun reasonOf(failure: ToolFailure): Reason? = when (failure.category) {
            BridgeError.CATEGORY_PERMISSION_DENIED -> Reason.DENIED
            BridgeError.CATEGORY_TIMEOUT -> Reason.TIMED_OUT
            else -> null
        }

        /** A capture that worked: the accessibility screenshot (not its MediaProjection fallback marker) or any host capture. */
        private fun captured(module: String, method: String, outcome: BridgeOutcome.Ok): Boolean = when ("$module.$method") {
            "accessibility.screenshot" -> (outcome.result as? JsonObject)?.get("fallback") == null
            "accessibility.captureScreenImage", "accessibility.readScreenText", "image.captureScreen" -> true
            else -> false
        }

        private fun existingOnly(args: JsonArray): JsonArray {
            val options = args.firstOrNull() as? JsonObject ?: JsonObject(emptyMap())
            return JsonArray(listOf(buildJsonObject {
                options.forEach { (key, value) -> if (key != "requireExistingPermission") put(key, value) }
                put("requireExistingPermission", JsonPrimitive(true))
            }))
        }

        private fun seconds(ms: Long): Long = (ms + 999L) / 1_000L
    }
}
