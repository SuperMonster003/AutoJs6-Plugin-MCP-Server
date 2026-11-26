package io.github.supermonster003.autojs6.plugin.mcp.server.tools

import io.github.supermonster003.autojs6.plugin.mcp.server.bridge.BridgeBytes
import io.github.supermonster003.autojs6.plugin.mcp.server.bridge.BridgeError
import io.github.supermonster003.autojs6.plugin.mcp.server.bridge.BridgeOutcome
import io.github.supermonster003.autojs6.plugin.mcp.server.bridge.ToolErrorCodes
import io.github.supermonster003.autojs6.plugin.mcp.server.bridge.ToolFailure
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Decision D20 (AutoJs6 docs/issues/ROADMAP.md P24): the per-session cooldown after a denied or unanswered capture consent. */
class ScreenConsentCooldownTest {

    private class Call(val key: String, val args: JsonArray) {
        val existingOnly: Boolean
            get() = (args.firstOrNull() as? JsonObject)?.get("requireExistingPermission")?.jsonPrimitive?.booleanOrNull == true
    }

    /** A phone without a usable accessibility screenshot by default; [answer] is what the user does with a consent dialog. */
    private class Phone : BridgeCaller {
        val calls = mutableListOf<Call>()
        var answer: BridgeOutcome = DENIED
        var accessibility = false
        var heldElsewhere = false
        var held = false

        val dialogs: Int
            get() = calls.count { it.key == CONSENT && !it.existingOnly }
        val probes: List<Call>
            get() = calls.filter { it.key == CONSENT && it.existingOnly }

        override suspend fun call(module: String, method: String, args: JsonArray, timeoutMs: Long, permissions: List<String>): BridgeOutcome {
            val call = Call("$module.$method", args).also { calls += it }
            return when (call.key) {
                "device.info" -> BridgeOutcome.Ok(json("""{"screen":{"width":1080,"height":2400,"density":3,"densityDpi":480,"orientation":"portrait","rotation":0}}"""), 1)
                CONSENT -> when {
                    call.existingOnly && heldElsewhere -> granted()
                    call.existingOnly -> BridgeOutcome.Failed(denial("Screen capture permission has not been granted for this execution."))
                    else -> answer.also { if (it is BridgeOutcome.Ok) held = true }
                }
                "accessibility.screenshot" -> if (accessibility) image(call) else BridgeOutcome.Ok(json("""{"fallback":"media_projection"}"""), 1)
                "image.captureScreen" -> if (held) image(call) else BridgeOutcome.Failed(denial("Screen capture permission is missing or was revoked."))
                "accessibility.captureScreenImage" -> if (accessibility || held) BridgeOutcome.Ok(HANDLE, 1) else BridgeOutcome.Failed(denial("Screen capture permission is required."))
                "accessibility.readScreenText" -> if (accessibility || held) BridgeOutcome.Ok(ITEMS, 1) else BridgeOutcome.Failed(denial("Screen capture permission is required."))
                else -> BridgeOutcome.Ok(JsonPrimitive(true), 1)
            }
        }

        private fun granted(): BridgeOutcome {
            held = true
            return BridgeOutcome.Ok(json("""{"id":"projection"}"""), 1)
        }
    }

    private var now = 0L
    private val cooldown = ScreenConsentCooldown(clock = { now })
    private val phone = Phone()

    @Test
    fun `a denied consent is not asked again within 60 s and is asked again after`() = runBlocking {
        val first = failure { capture("s1") }
        assertEquals(ToolErrorCodes.CAPABILITY_DENIED, first.code)
        assertEquals(BridgeError.CATEGORY_PERMISSION_DENIED, first.category)
        assertEquals(60_000L, first.retryAfterMs)
        assertEquals("requestScreenCapture", first.method)
        assertTrue(first.message, first.message.contains("denied"))
        assertTrue(first.hint!!, first.hint.contains("accessibility service"))
        assertNotEquals(ScreenTools.CONSENT_HINT, first.hint)
        assertEquals(1, phone.dialogs)

        now = 59_999L
        val cooling = failure { capture("s1") }
        assertEquals(ToolErrorCodes.CAPABILITY_DENIED, cooling.code)
        assertEquals(1L, cooling.retryAfterMs)
        assertTrue(cooling.message, cooling.message.contains("60 s ago") || cooling.message.contains("59 s ago"))
        assertTrue(cooling.hint!!, cooling.hint.contains("retry in 1 s"))
        assertEquals(1, phone.dialogs)
        assertEquals(1, phone.probes.size)
        assertFalse(phone.calls.any { it.key == "image.captureScreen" })

        now = 60_000L
        phone.answer = BridgeOutcome.Ok(json("""{"id":"projection"}"""), 1)
        assertEquals(JsonPrimitive("media_projection"), capture("s1").structured["source"])
        assertEquals(2, phone.dialogs)
        assertEquals(0, cooldown.size())
    }

    @Test
    fun `an unanswered consent cools down the same way`() = runBlocking {
        phone.answer = BridgeOutcome.Failed(ToolFailure.timeout(CONSENT_MODULE, CONSENT_METHOD, ToolCatalog.Screen.CONSENT_TIMEOUT_MS))
        val first = failure { capture("s1") }
        assertEquals(ToolErrorCodes.TIMEOUT, first.code)
        assertEquals(BridgeError.CATEGORY_TIMEOUT, first.category)
        assertEquals(60_000L, first.retryAfterMs)
        assertTrue(first.message, first.message.contains("no answer"))
        assertTrue(first.hint!!, first.hint.startsWith("unlock the phone") && first.hint.contains("accessibility service"))

        now = 30_000L
        val cooling = failure { capture("s1") }
        assertEquals(ToolErrorCodes.TIMEOUT, cooling.code)
        assertEquals(30_000L, cooling.retryAfterMs)
        assertTrue(cooling.message, cooling.message.contains("30 s ago"))
        assertEquals(1, phone.dialogs)

        now = 60_000L
        failure { capture("s1") }
        assertEquals(2, phone.dialogs)
    }

    @Test
    fun `the cooldown belongs to one MCP session`() = runBlocking {
        failure { capture("s1") }
        now = 1_000L
        phone.answer = BridgeOutcome.Ok(json("""{"id":"projection"}"""), 1)
        assertEquals(JsonPrimitive("media_projection"), capture("s2").structured["source"])
        assertEquals(2, phone.dialogs)

        // s1 still cools down: its probe finds no projection to join, and no dialog is shown.
        now = 2_000L
        val probesBefore = phone.probes.size
        phone.held = false
        val cooling = failure { capture("s1") }
        assertEquals(ToolErrorCodes.CAPABILITY_DENIED, cooling.code)
        assertEquals(58_000L, cooling.retryAfterMs)
        assertEquals(probesBefore + 1, phone.probes.size)
        assertEquals(2, phone.dialogs)
        assertEquals(1, cooldown.size())
    }

    @Test
    fun `a working accessibility screenshot ends the cooldown`() = runBlocking {
        failure { capture("s1") }
        now = 10_000L
        phone.accessibility = true
        assertEquals(JsonPrimitive("accessibility"), capture("s1").structured["source"])
        assertEquals(0, cooldown.size())

        now = 20_000L
        phone.accessibility = false
        failure { capture("s1") }
        assertEquals(2, phone.dialogs)
    }

    @Test
    fun `a projection held elsewhere is joined without a dialog during the cooldown`() = runBlocking {
        failure { capture("s1") }
        now = 5_000L
        phone.heldElsewhere = true
        assertEquals(JsonPrimitive("media_projection"), capture("s1").structured["source"])
        assertEquals(1, phone.dialogs)
        val probe = phone.probes.single().args.single().jsonObject
        assertEquals(JsonPrimitive("auto"), probe["orientation"])
        assertEquals(JsonPrimitive(true), probe["requireExistingPermission"])
        assertEquals(0, cooldown.size())
    }

    @Test
    fun `OCR and screen image inputs share the cooldown of screen_capture`() = runBlocking {
        failure { capture("s1") }
        now = 1_000L
        val ocr = failure { OcrTools(clock = { now }).planFor(ToolCatalog.ocrRecognize, json("""{"image":"screen"}"""))!!.run(guard("s1")) }
        assertTrue(ScreenConsentCooldown.isRefusal(ocr))
        assertEquals(ToolErrorCodes.CAPABILITY_DENIED, ocr.code)
        assertEquals(59_000L, ocr.retryAfterMs)
        val image = failure { ImageInputs.capture(guard("s1"), ToolCatalog.barcodeDetect.name) }
        assertTrue(ScreenConsentCooldown.isRefusal(image))
        assertEquals(1, phone.dialogs)

        // The first refusal through OCR keeps its own guidance too.
        val fresh = failure { OcrTools().planFor(ToolCatalog.ocrRecognize, json("""{"image":"screen"}"""))!!.run(guard("s2")) }
        assertTrue(ScreenConsentCooldown.isRefusal(fresh))
        assertEquals(60_000L, fresh.retryAfterMs)
        assertEquals(2, phone.dialogs)
    }

    @Test
    fun `failures other than a denial or a timeout are not cooled`() = runBlocking {
        phone.answer = BridgeOutcome.Failed(ToolFailure.hostUnavailable())
        val dead = failure { capture("s1") }
        assertEquals(ToolErrorCodes.HOST_UNAVAILABLE, dead.code)
        assertEquals(ScreenTools.CONSENT_HINT, dead.hint)
        assertNull(dead.retryAfterMs)

        phone.answer = BridgeOutcome.Failed(ToolFailure.fromBridge(BridgeError(name = "Error", message = "not granted", code = "x", category = BridgeError.CATEGORY_CAPABILITY_DENIED, module = CONSENT_MODULE, method = CONSENT_METHOD)))
        assertFalse(ScreenConsentCooldown.isRefusal(failure { capture("s1") }))
        failure { capture("s1") }
        assertEquals(3, phone.dialogs)
        assertEquals(0, cooldown.size())
    }

    @Test
    fun `the MediaProjection fallback marker does not end the cooldown and entries expire`() = runBlocking {
        failure { capture("s1") }
        now = 10_000L
        guard("s1").call("accessibility", "screenshot", JsonArray(emptyList()), 1_000L, emptyList())
        assertNotNull(cooldown.active("s1"))
        cooldown.record("s2", ScreenConsentCooldown.Reason.TIMED_OUT)
        assertEquals(2, cooldown.size())
        now = 60_000L
        assertNull(cooldown.active("s1"))
        assertEquals(1, cooldown.size())
        now = 70_000L
        assertEquals(0, cooldown.size())
    }

    @Test
    fun `the tool guidance replaces only the hints of other consent failures`() {
        val refusal = ToolFailure(ToolErrorCodes.CAPABILITY_DENIED, "denied", "own", module = CONSENT_MODULE, method = CONSENT_METHOD, retryAfterMs = 1L)
        assertEquals("own", ScreenConsentCooldown.consentFailure(refusal, "tool").hint)
        val other = ToolFailure(ToolErrorCodes.CAPABILITY_DENIED, "denied", "own", module = CONSENT_MODULE, method = CONSENT_METHOD)
        assertEquals("tool", ScreenConsentCooldown.consentFailure(other, "tool").hint)
    }

    private fun guard(session: String): BridgeCaller = cooldown.guard(phone, session)

    private suspend fun capture(session: String): ToolFlowResult =
        ScreenTools(clock = { now }).planFor(ToolCatalog.screenCapture, json("{}"))!!.run(guard(session))

    private suspend fun failure(block: suspend () -> Unit): ToolFailure {
        try {
            block()
        } catch (e: ToolFailureException) {
            return e.failure
        }
        throw AssertionError("expected a tool failure")
    }

    private companion object {
        const val CONSENT_MODULE = "media_projection"
        const val CONSENT_METHOD = "requestScreenCapture"
        const val CONSENT = "$CONSENT_MODULE.$CONSENT_METHOD"

        val DENIED = BridgeOutcome.Failed(denial("Screen capture permission was denied.", CONSENT_MODULE, CONSENT_METHOD))
        val HANDLE = json("""{"id":"img-1","__autojs6ImageHandle":"img-1","width":1080,"height":2400,"sourceWidth":1080,"sourceHeight":2400,"scale":1.0}""")
        val ITEMS = Json.parseToJsonElement("""[{"text":"Hello","confidence":0.9,"bounds":{"left":1,"top":2,"right":3,"bottom":4}}]""")

        fun denial(message: String, module: String = "image", method: String = "captureScreen"): ToolFailure =
            ToolFailure.fromBridge(BridgeError(name = "Error", message = message, code = "x", category = BridgeError.CATEGORY_PERMISSION_DENIED, module = module, method = method))

        fun json(value: String): JsonObject = Json.parseToJsonElement(value).jsonObject

        fun image(call: Call): BridgeOutcome {
            val format = call.args[0].jsonObject["format"]!!.jsonPrimitive.content
            return BridgeOutcome.Ok(json("""{"width":100,"height":200,"bytes":3,"mime":"image/$format"}"""), 2, BridgeBytes(byteArrayOf(1, 2, 3), "image/$format"))
        }
    }
}
