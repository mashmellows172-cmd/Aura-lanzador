package com.laura.launcher.core.data

import com.laura.launcher.core.data.model.AppFolder
import com.laura.launcher.core.data.model.LauncherPreferences
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class FoldersAndBackupTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun folderSerializationRoundTrip() {
        val folders = listOf(
            AppFolder(id = "f1", name = "Bancos", packages = listOf("com.bank.a", "com.bank.b")),
            AppFolder(id = "f2", name = "Social", packages = listOf("com.whatsapp")),
        )
        val encoded = json.encodeToString(folders)
        val decoded = json.decodeFromString<List<AppFolder>>(encoded)
        assertEquals(folders, decoded)
    }

    @Test
    fun preferencesBackupRoundTrip() {
        val prefs = LauncherPreferences(
            themeModeName = "DARK",
            skinName = "OLED_SIGILO",
            fontPackName = "NOTHING_OS",
            appAliases = mapOf("com.whatsapp" to "WA"),
            foldersJson = """[{"id":"f1","name":"Bancos","packages":["com.bank.a"]}]""",
        )
        val encoded = json.encodeToString(prefs)
        val decoded = json.decodeFromString<LauncherPreferences>(encoded)
        assertEquals(prefs.appAliases, decoded.appAliases)
        assertEquals(prefs.foldersJson, decoded.foldersJson)
    }
}
