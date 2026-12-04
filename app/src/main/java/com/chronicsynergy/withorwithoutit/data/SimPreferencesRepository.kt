/**
 * Hardware-backed `AndroidKeyStore` `AES-256-GCM` SIM API key storage (`INV-04`).
 *
 * Attribution:
 * - Android Platform `java.security.KeyStore` (`"AndroidKeyStore"`), `javax.crypto.KeyGenerator`,
 *   `javax.crypto.Cipher` (`"AES/GCM/NoPadding"`), and `android.security.keystore.KeyGenParameterSpec`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/privacy-and-security/keystore`,
 *   `https://developer.android.com/reference/android/security/keystore/KeyGenParameterSpec`).
 */
package com.chronicsynergy.withorwithoutit.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.File
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class StoredSimState(
    val apiKey: String? = null,
    val isValidated: Boolean = false,
    val mutedOverride: Boolean? = null,
)

class SimKeyStorageException(
    message: String,
    cause: Throwable? = null,
) : GeneralSecurityException(message, cause)

interface SimPreferencesRepository {
    fun loadState(): StoredSimState
    fun saveValidatedSimKey(apiKey: String)
    fun removeSimKey()
    fun saveMutedPreference(isMuted: Boolean)
}

internal interface SimKeyCipher {
    @Throws(GeneralSecurityException::class)
    fun encrypt(plaintext: ByteArray): ByteArray

    @Throws(GeneralSecurityException::class)
    fun decrypt(framedPayload: ByteArray): ByteArray
}

/**
 * Binary framing codec for `[1-byte IV length || IV bytes || ciphertext + 128-bit GCM tag]`.
 */
internal object AesGcmPayloadCodec {
    const val GCM_IV_LENGTH_BYTES = 12
    const val GCM_TAG_LENGTH_BITS = 128
    private const val GCM_TAG_LENGTH_BYTES = GCM_TAG_LENGTH_BITS / 8

    @Throws(GeneralSecurityException::class)
    fun frame(iv: ByteArray, ciphertextWithTag: ByteArray): ByteArray {
        if (iv.size != GCM_IV_LENGTH_BYTES) {
            throw GeneralSecurityException(
                "Expected $GCM_IV_LENGTH_BYTES-byte AES-GCM IV, got ${iv.size} bytes"
            )
        }
        if (ciphertextWithTag.size <= GCM_TAG_LENGTH_BYTES) {
            throw GeneralSecurityException(
                "AES-GCM ciphertext payload shorter than authentication tag"
            )
        }
        val framed = ByteArray(1 + iv.size + ciphertextWithTag.size)
        framed[0] = iv.size.toByte()
        System.arraycopy(iv, 0, framed, 1, iv.size)
        System.arraycopy(ciphertextWithTag, 0, framed, 1 + iv.size, ciphertextWithTag.size)
        return framed
    }

    @Throws(GeneralSecurityException::class)
    fun unframe(framed: ByteArray): Pair<ByteArray, ByteArray> {
        if (framed.isEmpty()) {
            throw GeneralSecurityException("Empty AES-GCM payload frame")
        }
        val ivLength = framed[0].toInt() and 0xFF
        if (ivLength != GCM_IV_LENGTH_BYTES) {
            throw GeneralSecurityException(
                "Invalid AES-GCM IV length header: $ivLength (expected $GCM_IV_LENGTH_BYTES)"
            )
        }
        val minTotalBytes = 1 + ivLength + GCM_TAG_LENGTH_BYTES + 1
        if (framed.size < minTotalBytes) {
            throw GeneralSecurityException(
                "Truncated AES-GCM payload frame (${framed.size} bytes < $minTotalBytes)"
            )
        }
        val iv = framed.copyOfRange(1, 1 + ivLength)
        val ciphertextWithTag = framed.copyOfRange(1 + ivLength, framed.size)
        return iv to ciphertextWithTag
    }

    fun encodeBase64(framed: ByteArray): String =
        Base64.encodeToString(framed, Base64.NO_WRAP)

    @Throws(GeneralSecurityException::class)
    fun decodeBase64(encoded: String): ByteArray {
        return try {
            Base64.decode(encoded, Base64.NO_WRAP)
        } catch (error: IllegalArgumentException) {
            throw GeneralSecurityException("Malformed Base64 AES-GCM payload", error)
        }
    }
}

private class AndroidKeyStoreSimKeyCipher(
    private val keyAlias: String,
) : SimKeyCipher {

    override fun encrypt(plaintext: ByteArray): ByteArray {
        val secretKey = getOrCreateSecretKey()
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val iv = cipher.iv
            ?: throw GeneralSecurityException("AndroidKeyStore AES-GCM cipher returned null IV")
        val ciphertextWithTag = cipher.doFinal(plaintext)
        return AesGcmPayloadCodec.frame(iv, ciphertextWithTag)
    }

    override fun decrypt(framedPayload: ByteArray): ByteArray {
        val secretKey = getExistingSecretKey()
            ?: throw GeneralSecurityException("Missing AndroidKeyStore key entry for alias=$keyAlias")
        val (iv, ciphertextWithTag) = AesGcmPayloadCodec.unframe(framedPayload)
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            secretKey,
            GCMParameterSpec(AesGcmPayloadCodec.GCM_TAG_LENGTH_BITS, iv),
        )
        return cipher.doFinal(ciphertextWithTag)
    }

    @Throws(GeneralSecurityException::class)
    private fun getExistingSecretKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE_PROVIDER).apply { load(null) }
        val entry = keyStore.getEntry(keyAlias, null) as? KeyStore.SecretKeyEntry
        return entry?.secretKey
    }

    @Throws(GeneralSecurityException::class)
    private fun getOrCreateSecretKey(): SecretKey {
        getExistingSecretKey()?.let { return it }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE_PROVIDER,
        )
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(AES_KEY_SIZE_BITS)
            .setRandomizedEncryptionRequired(true)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    companion object {
        private const val ANDROID_KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val AES_KEY_SIZE_BITS = 256
    }
}

class KeyStoreSimPreferencesRepository internal constructor(
    private val prefs: SharedPreferences,
    private val cipher: SimKeyCipher,
    legacyCleanup: () -> Unit = {},
) : SimPreferencesRepository {

    constructor(context: Context) : this(
        prefs = context.applicationContext.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE),
        cipher = AndroidKeyStoreSimKeyCipher(KEYSTORE_ALIAS),
        legacyCleanup = { purgeLegacySimPreferences(context.applicationContext) },
    )

    init {
        legacyCleanup()
    }

    override fun loadState(): StoredSimState {
        val mutedOverride = if (prefs.contains(KEY_MUTE_SOUND_HAPTICS)) {
            prefs.getBoolean(KEY_MUTE_SOUND_HAPTICS, false)
        } else {
            null
        }

        val encodedPayload = prefs.getString(KEY_ENCRYPTED_SIM_KEY, null)
        if (encodedPayload.isNullOrBlank()) {
            if (encodedPayload != null) {
                prefs.edit().remove(KEY_ENCRYPTED_SIM_KEY).apply()
            }
            return StoredSimState(
                apiKey = null,
                isValidated = false,
                mutedOverride = mutedOverride,
            )
        }

        var decryptedBytes: ByteArray? = null
        return try {
            val framed = AesGcmPayloadCodec.decodeBase64(encodedPayload)
            val rawBytes = cipher.decrypt(framed)
            decryptedBytes = rawBytes
            val apiKey = String(rawBytes, Charsets.UTF_8).trim()
            if (apiKey.isEmpty()) {
                prefs.edit().remove(KEY_ENCRYPTED_SIM_KEY).apply()
                StoredSimState(
                    apiKey = null,
                    isValidated = false,
                    mutedOverride = mutedOverride,
                )
            } else {
                StoredSimState(
                    apiKey = apiKey,
                    isValidated = true,
                    mutedOverride = mutedOverride,
                )
            }
        } catch (_: Exception) {
            prefs.edit().remove(KEY_ENCRYPTED_SIM_KEY).apply()
            StoredSimState(
                apiKey = null,
                isValidated = false,
                mutedOverride = mutedOverride,
            )
        } finally {
            decryptedBytes?.fill(0)
        }
    }

    @Throws(SimKeyStorageException::class)
    override fun saveValidatedSimKey(apiKey: String) {
        val trimmed = apiKey.trim()
        require(trimmed.isNotEmpty()) { "SIM API key must not be blank" }

        val plaintextBytes = trimmed.toByteArray(Charsets.UTF_8)
        val encodedPayload = try {
            val framed = cipher.encrypt(plaintextBytes)
            AesGcmPayloadCodec.encodeBase64(framed)
        } catch (error: Exception) {
            throw SimKeyStorageException(
                "AndroidKeyStore AES-256-GCM encryption failed; refusing plaintext key storage",
                error,
            )
        } finally {
            plaintextBytes.fill(0)
        }

        prefs.edit()
            .putString(KEY_ENCRYPTED_SIM_KEY, encodedPayload)
            .apply()
    }

    override fun removeSimKey() {
        prefs.edit()
            .remove(KEY_ENCRYPTED_SIM_KEY)
            .apply()
    }

    override fun saveMutedPreference(isMuted: Boolean) {
        prefs.edit()
            .putBoolean(KEY_MUTE_SOUND_HAPTICS, isMuted)
            .apply()
    }

    companion object {
        internal const val PREFS_FILE_NAME = "wowi_sim_keystore_prefs"
        internal const val KEY_ENCRYPTED_SIM_KEY = "encrypted_sim_api_key"
        internal const val KEY_MUTE_SOUND_HAPTICS = "mute_sound_haptics"
        private const val KEYSTORE_ALIAS = "wowi_sim_aes256_gcm_key"
        private const val LEGACY_PREFS_PREFIX = "wowi_sim_"

        internal fun purgeLegacySimPreferences(appContext: Context) {
            val sharedPrefsDir = File(appContext.dataDir, "shared_prefs")
            val legacyNames = sharedPrefsDir.listFiles()
                ?.mapNotNull { file ->
                    val name = file.name
                        .removeSuffix(".bak")
                        .removeSuffix(".xml")
                    name.takeIf { it.startsWith(LEGACY_PREFS_PREFIX) && it != PREFS_FILE_NAME }
                }
                ?.toSet()
                .orEmpty()

            for (legacyName in legacyNames) {
                runCatching {
                    appContext.deleteSharedPreferences(legacyName)
                }
            }
        }
    }
}
