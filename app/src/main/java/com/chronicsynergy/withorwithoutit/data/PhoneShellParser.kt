package com.chronicsynergy.withorwithoutit.data

import android.content.res.AssetManager
import com.chronicsynergy.withorwithoutit.model.PhoneShellConfig
import kotlinx.serialization.json.Json

interface ShellConfigDataSource {
    fun loadPhoneShell(): PhoneShellConfig
}

object PhoneShellJsonParser {
    private val json = Json {
        ignoreUnknownKeys = false
        isLenient = false
        explicitNulls = false
    }

    fun parse(rawJson: String): PhoneShellConfig {
        val parsed = json.decodeFromString<PhoneShellConfig>(rawJson)
        require(parsed.schemaVersion == EXPECTED_SCHEMA_VERSION) {
            "Unsupported phone_shell.json schema_version=${parsed.schemaVersion} (expected $EXPECTED_SCHEMA_VERSION)"
        }
        return parsed
    }

    private const val EXPECTED_SCHEMA_VERSION = 1
}

class AssetShellConfigDataSource(
    private val assetManager: AssetManager,
    private val assetPath: String = COMPILED_PHONE_SHELL_ASSET,
) : ShellConfigDataSource {

    override fun loadPhoneShell(): PhoneShellConfig {
        val raw = assetManager.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return PhoneShellJsonParser.parse(raw)
    }

    companion object {
        const val COMPILED_PHONE_SHELL_ASSET = "compiled/phone_shell.json"
    }
}
