package me.weishu.kernelsu.data.plugin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class XenonPluginTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun inspectValidZipParsesManifestAndPermissions() {
        val manifest = XenonPluginManifest(
            id = "com.example.monitor",
            name = "Monitor",
            version = "1.0.0",
            capabilities = listOf(PluginCapability.HOME_WIDGET, PluginCapability.THEME_PACK),
            permissions = listOf(PluginPermission.SHELL_READONLY.wire, PluginPermission.THEME_WRITE.wire),
            homeWidget = PluginHomeWidgetSpec(title = "CPU", readCommand = "cat /proc/loadavg"),
            themePack = PluginThemeSpec(accentColorHex = "#007AFF", cardOpacity = 0.65f),
        )
        val zip = writeZip(
            "valid.zip",
            mapOf(XenonPluginStore.MANIFEST_NAME to PluginJson.encodeToString(XenonPluginManifest.serializer(), manifest)),
        )
        val res = XenonPluginStore.inspectZipFile(zip).getOrThrow()
        assertEquals("com.example.monitor", res.manifest.id)
        assertEquals(64, res.sha256.length)
        assertTrue(res.staticWarnings.isEmpty())
    }

    @Test
    fun inspectRejectsZipSlipTraversal() {
        val zip = writeZip(
            "evil.zip",
            mapOf(
                XenonPluginStore.MANIFEST_NAME to """{"id":"evil.test","name":"Evil","version":"1.0","capabilities":["quick_action"]}""",
                "../escape.sh" to "echo pwned",
            ),
        )
        val res = XenonPluginStore.inspectZipFile(zip)
        assertTrue(res.isFailure)
    }

    @Test
    fun inspectFlagsDangerousShellPatterns() {
        val manifest = XenonPluginManifest(
            id = "com.example.risky",
            name = "Risky",
            version = "1.0.0",
            capabilities = listOf(PluginCapability.QUICK_ACTION),
            permissions = listOf(PluginPermission.SHELL_ROOT.wire),
            quickActions = listOf(
                PluginQuickActionSpec(
                    id = "wipe",
                    title = "Wipe",
                    command = "rm -rf /data",
                    requireRoot = true,
                ),
            ),
        )
        val zip = writeZip(
            "risky.zip",
            mapOf(XenonPluginStore.MANIFEST_NAME to PluginJson.encodeToString(XenonPluginManifest.serializer(), manifest)),
        )
        val res = XenonPluginStore.inspectZipFile(zip).getOrThrow()
        assertTrue(res.manifest.hasHighRiskPermissions())
        assertTrue(res.staticWarnings.isNotEmpty())
    }

    @Test
    fun builtInDemoCatalogHasAllSixCapabilitiesCovered() {
        val demos = XenonPluginStore.builtInDemoCatalog()
        assertEquals(4, demos.size)
        val allCaps = demos.flatMap { it.capabilities }.toSet()
        assertTrue(PluginCapability.HOME_WIDGET in allCaps)
        assertTrue(PluginCapability.COUI_PAGE in allCaps)
        assertTrue(PluginCapability.WEBUI in allCaps)
        assertTrue(PluginCapability.STEALTH_PRESET in allCaps)
        assertTrue(PluginCapability.QUICK_ACTION in allCaps)
        assertTrue(PluginCapability.THEME_PACK in allCaps)
    }

    private fun writeZip(name: String, entries: Map<String, String>): File {
        val file = tmp.newFile(name)
        ZipOutputStream(FileOutputStream(file)).use { zos ->
            for ((path, content) in entries) {
                zos.putNextEntry(ZipEntry(path))
                zos.write(content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }
        return file
    }
}
