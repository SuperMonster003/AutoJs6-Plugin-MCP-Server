package io.github.supermonster003.autojs6.plugin.mcp.server.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolPermissionsTest {

    @Test
    fun `defaults come from the group table`() {
        val permissions = ToolPermissions.DEFAULT
        ToolGroup.entries.forEach { group -> assertEquals(group.id, group.defaultEnabled, permissions.isEnabled(group)) }
        assertTrue(permissions.overrides.isEmpty())
    }

    @Test
    fun `overrides round-trip through the document`() {
        val permissions = ToolPermissions.DEFAULT.with(ToolGroup.SHELL, true).with(ToolGroup.SCRIPT, false)

        val encoded = permissions.encode()
        assertEquals(
            """{"format":1,"allowShellRoot":false,"allowSharedStorageRead":false,"groups":{"script":false,"ui":true,"ui_gesture":false,"screen":true,"files":true,"files_delete":false,"device":true,"shell":true,"ocr":true,"barcode":true,"opencv":true,"pinyin":true,"pinyin4j":true,"mediainfo":true}}""",
            encoded,
        )
        val decoded = ToolPermissions.decode(encoded)
        assertEquals(permissions.effective, decoded.effective)
        assertTrue(decoded.isEnabled(ToolGroup.SHELL))
        assertFalse(decoded.isEnabled(ToolGroup.SCRIPT))
    }

    @Test
    fun `unknown groups and broken documents fall back to the defaults`() {
        assertEquals(ToolPermissions.DEFAULT.effective, ToolPermissions.decode(null).effective)
        assertEquals(ToolPermissions.DEFAULT.effective, ToolPermissions.decode("{{").effective)
        assertEquals(ToolPermissions.DEFAULT.effective, ToolPermissions.decode("""{"format":1}""").effective)
        val partial = ToolPermissions.decode("""{"format":1,"allowShellRoot":false,"groups":{"future_group":true,"ui":"yes","files_delete":true}}""")
        assertEquals(mapOf(ToolGroup.FILES_DELETE to true), partial.overrides)
        assertTrue(partial.isEnabled(ToolGroup.UI))
        assertTrue(partial.isEnabled(ToolGroup.FILES_DELETE))
        assertFalse(partial.allowSharedStorageRead)
    }

    @Test
    fun `the shared storage switch round-trips and only a JSON true enables it`() {
        val on = ToolPermissions.DEFAULT.copy(allowSharedStorageRead = true)
        assertTrue(ToolPermissions.decode(on.encode()).allowSharedStorageRead)
        assertFalse(ToolPermissions.decode(on.encode()).allowShellRoot)
        assertFalse(ToolPermissions.decode("""{"format":1,"allowSharedStorageRead":"true","groups":{}}""").allowSharedStorageRead)
        assertFalse(ToolPermissions.DEFAULT.allowSharedStorageRead)
    }

    @Test
    fun `missing keys keep the defaults instead of a hard-coded false`() {
        // feedback-680 P26.3: every key the document lacks falls back to the default table.
        val empty = ToolPermissions.decode("""{"format":1}""")
        assertEquals(ToolPermissions.DEFAULT, empty)
        val noFlags = ToolPermissions.decode("""{"format":1,"groups":{"shell":true}}""")
        assertEquals(ToolPermissions.DEFAULT.allowShellRoot, noFlags.allowShellRoot)
        assertEquals(ToolPermissions.DEFAULT.allowSharedStorageRead, noFlags.allowSharedStorageRead)
        ToolGroup.entries.filter { it != ToolGroup.SHELL }.forEach { group -> assertEquals(group.id, group.defaultEnabled, noFlags.isEnabled(group)) }
        // A document without a groups object no longer drops its other switches.
        val noGroups = ToolPermissions.decode("""{"format":1,"allowShellRoot":true,"allowSharedStorageRead":true,"pluginGroups":{"maple":{"writes":true}}}""")
        assertTrue(noGroups.allowShellRoot)
        assertTrue(noGroups.allowSharedStorageRead)
        assertEquals(mapOf("maple" to PluginGroupSwitch(writes = true)), noGroups.pluginGroups)
        assertEquals(ToolPermissions.DEFAULT.effective, noGroups.effective)
        // A plugin group without a writes choice keeps the write default.
        val pluginOnly = ToolPermissions.decode("""{"format":1,"groups":{},"pluginGroups":{"maple":{"enabled":true}}}""")
        assertEquals(ToolPermissions.DEFAULT_PLUGIN_WRITES, pluginOnly.arePluginWritesEnabled("maple"))
        assertEquals(ToolPermissions.DEFAULT_PLUGIN_WRITES, pluginOnly.arePluginWritesEnabled("unknown"))
    }

    @Test
    fun `the three groups that are off by default stay off when their keys are missing`() {
        assertEquals(listOf(ToolGroup.UI_GESTURE, ToolGroup.FILES_DELETE, ToolGroup.SHELL), ToolPermissions.RISKY_GROUPS)
        val documents = listOf(
            """{"format":1}""",
            """{"format":1,"groups":{}}""",
            """{"format":1,"allowShellRoot":true,"groups":{"script":true,"ui":true,"screen":true,"files":true,"device":true}}""",
            """{"format":1,"groups":{"ui_gesture":"maybe","files_delete":null,"shell":1}}""",
        )
        documents.forEach { document ->
            val decoded = ToolPermissions.decode(document)
            ToolPermissions.RISKY_GROUPS.forEach { group -> assertFalse("$document ${group.id}", decoded.isEnabled(group)) }
        }
    }

    @Test
    fun `documents saved by earlier versions round-trip unchanged`() {
        // The exact text 1.0.0 - 1.3.1 wrote (the encoder is unchanged): decoding and encoding again keeps every byte.
        val saved = listOf(
            ToolPermissions.DEFAULT.encode(),
            """{"format":1,"allowShellRoot":false,"allowSharedStorageRead":false,"groups":{"script":false,"ui":true,"ui_gesture":false,"screen":true,"files":true,"files_delete":false,"device":true,"shell":true,"ocr":true,"barcode":true,"opencv":true,"pinyin":true,"pinyin4j":true,"mediainfo":true}}""",
            """{"format":1,"allowShellRoot":true,"allowSharedStorageRead":true,"groups":{"script":true,"ui":false,"ui_gesture":true,"screen":false,"files":true,"files_delete":true,"device":false,"shell":true,"ocr":false,"barcode":true,"opencv":false,"pinyin":true,"pinyin4j":false,"mediainfo":true},"pluginGroups":{"maple":{"enabled":false,"writes":true},"slate":{"writes":false}}}""",
        )
        saved.forEach { document ->
            val decoded = ToolPermissions.decode(document)
            assertEquals(document, decoded.encode())
            assertEquals(decoded, ToolPermissions.decode(decoded.encode()))
        }
        // An older document without the later groups and switches keeps every group it names and gains only defaults.
        val older = ToolPermissions.decode("""{"format":1,"allowShellRoot":false,"groups":{"script":true,"ui":true,"ui_gesture":true,"screen":false,"files":true,"files_delete":false,"device":true,"shell":false}}""")
        assertTrue(older.isEnabled(ToolGroup.UI_GESTURE))
        assertFalse(older.isEnabled(ToolGroup.SCREEN))
        assertFalse(older.isEnabled(ToolGroup.FILES_DELETE))
        assertFalse(older.isEnabled(ToolGroup.SHELL))
        assertFalse(older.allowSharedStorageRead)
        assertEquals(ToolGroup.OCR.defaultEnabled, older.isEnabled(ToolGroup.OCR))
    }

    @Test
    fun `allow all turns on every built-in group and both extra switches and leaves the plugin groups alone`() {
        val before = ToolPermissions.DEFAULT.with(ToolGroup.SCRIPT, false).withPluginGroup("maple", false).withPluginWrites("slate", false)
        assertFalse(before.isAllAllowed)
        val all = before.allowAll()
        assertTrue(all.isAllAllowed)
        ToolGroup.entries.forEach { group -> assertTrue(group.id, all.isEnabled(group)) }
        assertTrue(all.allowShellRoot)
        assertTrue(all.allowSharedStorageRead)
        assertEquals(before.pluginGroups, all.pluginGroups)
        assertEquals(all, ToolPermissions.decode(all.encode()))
    }

    @Test
    fun `restore defaults resets the built-in groups and both extra switches and keeps the plugin groups`() {
        val changed = ToolPermissions.DEFAULT.allowAll().with(ToolGroup.SCREEN, false).withPluginGroup("maple", false).withPluginWrites("maple", true)
        assertFalse(changed.hasDefaultBuiltIns)
        val restored = changed.restoreDefaults()
        assertTrue(restored.hasDefaultBuiltIns)
        assertEquals(ToolPermissions.DEFAULT.effective, restored.effective)
        ToolPermissions.RISKY_GROUPS.forEach { group -> assertFalse(group.id, restored.isEnabled(group)) }
        assertFalse(restored.allowShellRoot)
        assertFalse(restored.allowSharedStorageRead)
        assertEquals(changed.pluginGroups, restored.pluginGroups)
        assertTrue(ToolPermissions.DEFAULT.hasDefaultBuiltIns)
    }
}
