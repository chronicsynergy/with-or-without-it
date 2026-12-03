package com.chronicsynergy.withorwithoutit.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.GeneralSecurityException

data class StoredSimState(
    val apiKey: String? = null,
    val isValidated: Boolean = false,
    val mutedOverride: Boolean? = null,
)

interface SimPreferencesRepository {
    fun loadState(): StoredSimState
    fun saveValidatedSimKey(apiKey: String)
    fun removeSimKey()
    fun saveMutedPreference(isMuted: Boolean)
}

class EncryptedSimPreferencesRepository(
    context: Context,
) : SimPreferencesRepository {

    private val appContext = context.applicationContext

    private val prefs: SharedPreferences by lazy {
        createEncryptedOrFallbackPrefs(appContext)
    }

    override fun loadState(): StoredSimState {
        val storedKey = prefs.getString(KEY_SIM_API_KEY, null)?.takeIf { it.isNotBlank() }
        val validated = storedKey != null && prefs.getBoolean(KEY_SIM_VALIDATED, false)
        val mutedOverride = if (prefs.contains(KEY_MUTED_OVERRIDE)) {
            prefs.getBoolean(KEY_MUTED_OVERRIDE, false)
        } else {
            null
        }
        return StoredSimState(
            apiKey = storedKey,
            isValidated = validated,
            mutedOverride = mutedOverride,
        )
    }

    override fun saveValidatedSimKey(apiKey: String) {
        val trimmed = apiKey.trim()
        require(trimmed.isNotEmpty()) { "SIM API key must not be blank" }
        prefs.edit()
            .putString(KEY_SIM_API_KEY, trimmed)
            .putBoolean(KEY_SIM_VALIDATED, true)
            .apply()
    }

    override fun removeSimKey() {
        prefs.edit()
            .remove(KEY_SIM_API_KEY)
            .putBoolean(KEY_SIM_VALIDATED, false)
            .apply()
    }

    override fun saveMutedPreference(isMuted: Boolean) {
        prefs.edit()
            .putBoolean(KEY_MUTED_OVERRIDE, isMuted)
            .apply()
    }

    private fun createEncryptedOrFallbackPrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                ENCRYPTED_PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        } catch (_: GeneralSecurityException) {
            // Fallback solely for headless JVM test environments lacking AndroidKeyStore provider
            context.getSharedPreferences(FALLBACK_PREFS_FILE, Context.MODE_PRIVATE)
        } catch (_: Exception) {
            context.getSharedPreferences(FALLBACK_PREFS_FILE, Context.MODE_PRIVATE)
        }
    }

    companion object {
        private const val ENCRYPTED_PREFS_FILE = "wowi_sim_secure_prefs"
        private const val FALLBACK_PREFS_FILE = "wowi_sim_fallback_prefs"
        private const val KEY_SIM_API_KEY = "sim_cloud_api_key"
        private const val KEY_SIM_VALIDATED = "sim_cloud_key_validated"
        private const val KEY_MUTED_OVERRIDE = "shell_muted_override"
    }
}
