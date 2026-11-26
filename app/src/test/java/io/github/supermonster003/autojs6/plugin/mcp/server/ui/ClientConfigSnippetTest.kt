package io.github.supermonster003.autojs6.plugin.mcp.server.ui

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.*
import org.junit.Test

class ClientConfigSnippetTest {
    private val token = "test_" + "0".repeat(43)

    @Test fun `all client outputs match the copyable snapshots`() {
        val expected = Json.parseToJsonElement(javaClass.getResource("/client-config.snapshot.json")!!.readText()).jsonObject
        McpClient.entries.forEach { client ->
            val actual = ClientConfigSnippet.create(client, "http://127.0.0.1:9637/mcp", token)
            val entry = expected.getValue(client.name).jsonObject
            assertEquals(client.name, entry.getValue("text").jsonPrimitive.content, actual.text)
            assertEquals(entry["environmentCommand"]?.jsonPrimitive?.content, actual.environmentCommand)
            assertEquals(entry["token"]?.jsonPrimitive?.content, actual.token)
        }
    }

    @Test fun `VS Code file uses the servers key and an input prompt instead of the secret`() {
        val snippet = ClientConfigSnippet.create(McpClient.VS_CODE, "http://[::1]:9637/mcp", token)
        assertFalse(snippet.text.contains(token))
        assertNull(snippet.environmentCommand)
        assertEquals(token, snippet.token)
        val root = Json.parseToJsonElement(snippet.text).jsonObject
        assertNull("VS Code ignores mcpServers in mcp.json", root["mcpServers"])
        val input = root.getValue("inputs").jsonArray.single().jsonObject
        assertEquals(ClientConfigSnippet.VS_CODE_TOKEN_INPUT, input.getValue("id").jsonPrimitive.content)
        assertEquals("promptString", input.getValue("type").jsonPrimitive.content)
        assertTrue(input.getValue("password").jsonPrimitive.boolean)
        val server = root.getValue("servers").jsonObject.getValue("autojs6").jsonObject
        assertEquals("http", server.getValue("type").jsonPrimitive.content)
        assertEquals("http://[::1]:9637/mcp", server.getValue("url").jsonPrimitive.content)
        assertEquals("Bearer \${input:${ClientConfigSnippet.VS_CODE_TOKEN_INPUT}}", server.getValue("headers").jsonObject.getValue("Authorization").jsonPrimitive.content)
    }

    @Test fun `Codex file uses an environment name and never embeds its secret`() {
        val snippet = ClientConfigSnippet.create(McpClient.CODEX, "http://192.168.1.5:10443/mcp", token)
        assertFalse(snippet.text.contains(token))
        assertTrue(snippet.text.contains("bearer_token_env_var = \"AUTOJS6_MCP_TOKEN\""))
        assertTrue(snippet.environmentCommand!!.endsWith("'$token'"))
    }

    @Test fun `JSON headers and IPv6 survive serialization unchanged`() {
        for (client in listOf(McpClient.CURSOR, McpClient.GENERIC)) {
            val text = ClientConfigSnippet.create(client, "http://[::1]:9637/mcp", token).text
            val server = Json.parseToJsonElement(text).jsonObject.getValue("mcpServers").jsonObject.getValue("autojs6").jsonObject
            assertEquals("http://[::1]:9637/mcp", server.getValue("url").jsonPrimitive.content)
            assertEquals("Bearer $token", server.getValue("headers").jsonObject.getValue("Authorization").jsonPrimitive.content)
        }
    }

    @Test fun `untrusted endpoint and token text cannot become shell instructions`() {
        for (endpoint in listOf("https://localhost:9637/mcp", "http://user@localhost:9637/mcp", "http://localhost:9637/mcp?x=1", "http://localhost:80/mcp", "http://localhost:9637/mcp\nwhoami", "http://localhost:9637/mcp#fragment")) {
            assertTrue(endpoint, runCatching { ClientConfigSnippet.create(McpClient.CLAUDE_CODE, endpoint, token) }.isFailure)
        }
        assertTrue(runCatching { ClientConfigSnippet.create(McpClient.CLAUDE_CODE, "http://localhost:9637/mcp", "'; whoami; '") }.isFailure)
        assertTrue(runCatching { ClientConfigSnippet.adbForward(65536) }.isFailure)
        assertEquals("adb forward tcp:11000 tcp:11000", ClientConfigSnippet.adbForward(11000))
    }

    @Test fun `tokenless snippets for a LAN address carry no credential at all`() {
        val endpoint = "http://192.168.1.5:9637/mcp"
        McpClient.entries.forEach { client ->
            val snippet = ClientConfigSnippet.create(client, endpoint, null)
            assertTrue(client.name, snippet.text.contains(endpoint))
            assertNull(client.name, snippet.environmentCommand)
            assertNull(client.name, snippet.token)
            assertFalse(client.name, snippet.carriesToken)
            assertTrue(client.name, ClientConfigSnippet.create(client, endpoint, token).carriesToken)
            listOf("Authorization", "Bearer", "bearer_token", "inputs", ClientConfigSnippet.TOKEN_ENV).forEach { secretHint ->
                assertFalse("${client.name} mentions $secretHint", snippet.text.contains(secretHint))
            }
        }
        assertEquals("claude mcp add --transport http autojs6 '$endpoint'", ClientConfigSnippet.create(McpClient.CLAUDE_CODE, endpoint, null).text)
        val vsCode = Json.parseToJsonElement(ClientConfigSnippet.create(McpClient.VS_CODE, endpoint, null).text).jsonObject
        assertEquals(endpoint, vsCode.getValue("servers").jsonObject.getValue("autojs6").jsonObject.getValue("url").jsonPrimitive.content)
        assertTrue(runCatching { ClientConfigSnippet.create(McpClient.CLAUDE_CODE, "http://192.168.1.5:9637/mcp\nwhoami", null) }.isFailure)
    }

    @Test fun `only LAN addresses skip the token and only while the switch is off`() {
        assertTrue(ClientConfigSnippet.needsToken("http://192.168.1.5:9637/mcp", lanTokenless = false))
        assertFalse(ClientConfigSnippet.needsToken("http://192.168.1.5:9637/mcp", lanTokenless = true))
        for (loopback in listOf("http://127.0.0.1:9637/mcp", "http://localhost:9637/mcp", "http://[::1]:9637/mcp")) {
            assertTrue(loopback, ClientConfigSnippet.needsToken(loopback, lanTokenless = true))
            assertTrue(loopback, ClientConfigSnippet.needsToken(loopback, lanTokenless = false))
            assertTrue(loopback, ClientConfigSnippet.isLoopback(loopback))
        }
        assertFalse(ClientConfigSnippet.isLoopback("http://192.168.1.5:9637/mcp"))
        assertFalse(ClientConfigSnippet.isLoopback("http://[fe80::1]:9637/mcp"))
    }
}
