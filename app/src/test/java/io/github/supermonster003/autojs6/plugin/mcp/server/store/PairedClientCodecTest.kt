package io.github.supermonster003.autojs6.plugin.mcp.server.store

import io.github.supermonster003.autojs6.plugin.mcp.server.server.AddressClass
import io.github.supermonster003.autojs6.plugin.mcp.server.server.PairedClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PairedClientCodecTest {

    private val clients = listOf(
        PairedClient("aaaa", "Claude Code", "2.1", AddressClass.LOOPBACK, 1_000L, 2_000L),
        PairedClient("bbbb", "Cursor", null, AddressClass.LAN, 3_000L, 3_000L),
        PairedClient("cccc", "Cursor", null, AddressClass.LAN, 4_000L, 5_000L, "192.168.1.5"),
    )

    @Test
    fun roundTripKeepsEveryField() {
        val json = PairedClientCodec.encode(clients)
        assertTrue(json, json.contains("\"format\":1"))
        assertEquals(clients, PairedClientCodec.decode(json))
        val legacy = PairedClientCodec.encode(clients.take(2))
        assertTrue("pairings made with the token keep the 1.3 form", !legacy.contains("address\""))
    }

    @Test
    fun invalidTokenlessAddressesAreSkipped() {
        val json = """
            {"format":1,"clients":[
              {"fingerprint":"aaaa","name":"a","addressClass":"lan","firstPairedAt":1,"lastSeenAt":1,"address":"192.168.1.5"},
              {"fingerprint":"bbbb","name":"b","addressClass":"lan","firstPairedAt":1,"lastSeenAt":1,"address":"127.0.0.1"},
              {"fingerprint":"cccc","name":"c","addressClass":"lan","firstPairedAt":1,"lastSeenAt":1,"address":"example.org"},
              {"fingerprint":"dddd","name":"d","addressClass":"loopback","firstPairedAt":1,"lastSeenAt":1,"address":"192.168.1.6"},
              {"fingerprint":"eeee","name":"e","addressClass":"lan","firstPairedAt":1,"lastSeenAt":1,"address":"[FE80::1]"},
              {"fingerprint":"ffff","name":"f","addressClass":"lan","firstPairedAt":1,"lastSeenAt":1,"address":null}
            ]}
        """.trimIndent()
        assertEquals(listOf("aaaa", "ffff"), PairedClientCodec.decode(json).map { it.fingerprint })
        assertEquals("192.168.1.5", PairedClientCodec.decode(json).first().address)
    }

    @Test
    fun decodingIsTolerant() {
        assertTrue(PairedClientCodec.decode(null).isEmpty())
        assertTrue(PairedClientCodec.decode("").isEmpty())
        assertTrue(PairedClientCodec.decode("not json").isEmpty())
        assertTrue(PairedClientCodec.decode("[]").isEmpty())
        assertTrue(PairedClientCodec.decode("{\"format\":1}").isEmpty())
        val partial = """
            {"format":1,"clients":[
              {"fingerprint":"aaaa","name":"Claude Code","addressClass":"loopback","firstPairedAt":10},
              {"fingerprint":"","name":"x","addressClass":"lan","firstPairedAt":1,"lastSeenAt":1},
              {"fingerprint":"cccc","name":"y","addressClass":"wan","firstPairedAt":1,"lastSeenAt":1},
              {"fingerprint":"dddd","name":"z","addressClass":"lan","firstPairedAt":"soon","lastSeenAt":1},
              {"fingerprint":"aaaa","name":"Duplicate","addressClass":"loopback","firstPairedAt":10,"lastSeenAt":12},
              "garbage"
            ]}
        """.trimIndent()
        val decoded = PairedClientCodec.decode(partial)
        assertEquals(listOf(PairedClient("aaaa", "Claude Code", null, AddressClass.LOOPBACK, 10L, 10L)), decoded)
    }
}
