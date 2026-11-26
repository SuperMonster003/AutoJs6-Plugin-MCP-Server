package io.github.supermonster003.autojs6.plugin.mcp.server.server

import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCallPipeline
import io.ktor.server.application.call
import io.ktor.server.plugins.mutableOriginConnectionPoint
import io.ktor.server.request.header
import io.ktor.server.response.respondText
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthInterceptorTest {

    @Volatile
    private var token: String? = BearerTokens.generate()

    /** "Require access token for LAN connections" off while the server listens on the LAN (roadmap P26.5). */
    @Volatile
    private var lanTokenless = false

    private fun ApplicationTestBuilder.mount() {
        application {
            installRequestGate { GatePolicy.loopback() }
            // The test engine has no socket; this stands in for the address a real connection comes from.
            intercept(ApplicationCallPipeline.Plugins) {
                call.request.header(PEER_HEADER)?.let { call.mutableOriginConnectionPoint.remoteAddress = it }
            }
            installBearerAuth({ token }, { lanTokenless })
            routing { post("/mcp") { call.respondText(call.attributes.getOrNull(TOKENLESS_PEER)?.let { "tokenless $it" } ?: "ok") } }
        }
    }

    private suspend fun ApplicationTestBuilder.post(authorization: String?, peer: String? = null): HttpResponse = client.post("/mcp") {
        header(HttpHeaders.Host, "localhost")
        authorization?.let { header(HttpHeaders.Authorization, it) }
        peer?.let { header(PEER_HEADER, it) }
        setBody("{}")
    }

    @Test
    fun missingOrWrongTokensAre401WithAChallenge() = testApplication {
        mount()
        val missing = post(null)
        assertEquals(HttpStatusCode.Unauthorized, missing.status)
        assertEquals("Bearer realm=\"${BearerTokens.REALM}\"", missing.headers[HttpHeaders.WWWAuthenticate])
        val error = Json.parseToJsonElement(missing.bodyAsText()).jsonObject["error"]!!.jsonObject
        assertEquals(McpErrors.UNAUTHORIZED, error["code"]!!.jsonPrimitive.int)
        assertTrue(error["message"]!!.jsonPrimitive.content.startsWith(McpErrors.CODE_UNAUTHORIZED))

        val wrong = post("Bearer ${BearerTokens.generate()}")
        assertEquals(HttpStatusCode.Unauthorized, wrong.status)
        assertTrue(wrong.bodyAsText().contains("not accepted"))
        assertEquals(HttpStatusCode.Unauthorized, post("Basic abc").status)
        assertEquals(HttpStatusCode.Unauthorized, post("Bearer ${token!!.dropLast(1)}").status)
    }

    @Test
    fun theConfiguredTokenPassesRegardlessOfSchemeCase() = testApplication {
        mount()
        val ok = post("Bearer $token")
        assertEquals(HttpStatusCode.OK, ok.status)
        assertEquals("ok", ok.bodyAsText())
        assertNull(ok.headers[HttpHeaders.WWWAuthenticate])
        assertEquals(HttpStatusCode.OK, post("bearer $token").status)
    }

    @Test
    fun noConfiguredTokenFailsClosed() = testApplication {
        mount()
        token = null
        assertEquals(HttpStatusCode.Unauthorized, post("Bearer ${BearerTokens.generate()}").status)
        token = ""
        assertEquals(HttpStatusCode.Unauthorized, post("Bearer ").status)
    }

    @Test
    fun withTheTokenRequiredALanClientNeedsTheRightToken() = testApplication {
        mount()
        assertEquals(HttpStatusCode.OK, post("Bearer $token", LAN_PEER).status)
        assertEquals("ok", post("Bearer $token", LAN_PEER).bodyAsText())
        assertEquals(HttpStatusCode.Unauthorized, post(null, LAN_PEER).status)
        assertEquals(HttpStatusCode.Unauthorized, post("Bearer ${BearerTokens.generate()}", LAN_PEER).status)
    }

    @Test
    fun withTheTokenOffALanClientPassesWithAnyOrNoTokenAndKeepsItsAddress() = testApplication {
        mount()
        lanTokenless = true
        for (authorization in listOf("Bearer $token", null, "Bearer ${BearerTokens.generate()}", "Basic abc")) {
            val response = post(authorization, LAN_PEER)
            assertEquals(authorization.toString(), HttpStatusCode.OK, response.status)
            assertEquals("a right token counts as none as well", "tokenless $LAN_PEER", response.bodyAsText())
            assertNull(response.headers[HttpHeaders.WWWAuthenticate])
        }
        assertEquals("tokenless 192.168.1.5", post(null, "::ffff:192.168.1.5").bodyAsText())
        assertEquals("tokenless fe80::1", post(null, "[fe80::1%wlan0]").bodyAsText())
    }

    @Test
    fun withTheTokenOffLoopbackAndUnknownSourcesStillNeedIt() = testApplication {
        mount()
        lanTokenless = true
        for (peer in listOf(null, "127.0.0.1", "::1", "0:0:0:0:0:0:0:1", "::ffff:127.0.0.1", "localhost", "0.0.0.0", "", "not-an-address")) {
            assertEquals(peer.toString(), HttpStatusCode.Unauthorized, post(null, peer).status)
            assertEquals(peer.toString(), HttpStatusCode.Unauthorized, post("Bearer ${BearerTokens.generate()}", peer).status)
            assertEquals(peer.toString(), "ok", post("Bearer $token", peer).bodyAsText())
        }
    }

    @Test
    fun theRequestGateStillAnswersFirst() = testApplication {
        mount()
        val response = client.post("/mcp") {
            header(HttpHeaders.Host, "evil.example")
            header(HttpHeaders.Authorization, "Bearer $token")
            setBody("{}")
        }
        assertEquals(HttpStatusCode.Forbidden, response.status)
    }

    private companion object {
        const val PEER_HEADER = "X-Test-Peer"
        const val LAN_PEER = "192.168.1.23"
    }
}
