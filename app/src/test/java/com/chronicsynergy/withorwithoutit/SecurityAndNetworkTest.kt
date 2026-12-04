package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.data.AesGcmPayloadCodec
import com.chronicsynergy.withorwithoutit.data.AndroidNetworkStatusProvider
import com.chronicsynergy.withorwithoutit.data.KeyStoreSimPreferencesRepository
import com.chronicsynergy.withorwithoutit.data.SimKeyCipher
import com.chronicsynergy.withorwithoutit.data.SimKeyStorageException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class)
class SecurityAndNetworkTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteSharedPreferences(KeyStoreSimPreferencesRepository.PREFS_FILE_NAME)
    }

    private class JcaAes256GcmSimKeyCipher : SimKeyCipher {
        private val secretKey: SecretKey = KeyGenerator.getInstance("AES").apply {
            init(256, SecureRandom())
        }.generateKey()
        private val random = SecureRandom()

        override fun encrypt(plaintext: ByteArray): ByteArray {
            val iv = ByteArray(AesGcmPayloadCodec.GCM_IV_LENGTH_BYTES).also(random::nextBytes)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.ENCRYPT_MODE,
                secretKey,
                GCMParameterSpec(AesGcmPayloadCodec.GCM_TAG_LENGTH_BITS, iv),
            )
            val ciphertextWithTag = cipher.doFinal(plaintext)
            return AesGcmPayloadCodec.frame(iv, ciphertextWithTag)
        }

        override fun decrypt(framedPayload: ByteArray): ByteArray {
            val (iv, ciphertextWithTag) = AesGcmPayloadCodec.unframe(framedPayload)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                secretKey,
                GCMParameterSpec(AesGcmPayloadCodec.GCM_TAG_LENGTH_BITS, iv),
            )
            return cipher.doFinal(ciphertextWithTag)
        }
    }

    private fun buildNetworkCapabilities(
        internet: Boolean,
        validated: Boolean,
    ): NetworkCapabilities {
        val caps = ShadowNetworkCapabilities.newInstance()
        val shadowCaps = Shadows.shadowOf(caps)
        if (internet) {
            shadowCaps.addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } else {
            shadowCaps.removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
        if (validated) {
            shadowCaps.addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            shadowCaps.removeCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
        return caps
    }

    @Test
    fun networkStatusProvider_reportsOfflineForUnvalidatedCaptivePortal_andOnlineOnlyWhenValidated() {
        val cm = context.getSystemService(ConnectivityManager::class.java)!!
        val shadowCm = Shadows.shadowOf(cm)
        val activeNetwork = cm.activeNetwork!!

        // 1. Unvalidated Wi-Fi / captive portal (INTERNET only, missing VALIDATED) -> offline
        val unvalidatedInternet = buildNetworkCapabilities(internet = true, validated = false)
        shadowCm.setNetworkCapabilities(activeNetwork, unvalidatedInternet)

        val provider = AndroidNetworkStatusProvider(context)
        try {
            assertFalse(provider.isOnline.value)
            assertFalse(provider.refreshOnlineStatus())

            // 2. VALIDATED without INTERNET -> offline
            val validatedNoInternet = buildNetworkCapabilities(internet = false, validated = true)
            shadowCm.setNetworkCapabilities(activeNetwork, validatedNoInternet)
            assertFalse(provider.refreshOnlineStatus())
            assertFalse(provider.isOnline.value)

            // 3. Both INTERNET and VALIDATED -> online
            val fullyValidated = buildNetworkCapabilities(internet = true, validated = true)
            shadowCm.setNetworkCapabilities(activeNetwork, fullyValidated)
            val callback = shadowCm.networkCallbacks.single()
            callback.onCapabilitiesChanged(activeNetwork, fullyValidated)
            assertTrue(provider.isOnline.value)
            assertTrue(provider.refreshOnlineStatus())

            // 4. Losing VALIDATED dynamically via onCapabilitiesChanged -> immediately offline
            callback.onCapabilitiesChanged(activeNetwork, unvalidatedInternet)
            assertFalse(provider.isOnline.value)

            // 5. Restoring VALIDATED then triggering onLost -> immediately offline
            callback.onCapabilitiesChanged(activeNetwork, fullyValidated)
            assertTrue(provider.isOnline.value)
            callback.onLost(activeNetwork)
            assertFalse(provider.isOnline.value)
        } finally {
            provider.unregister()
        }
    }

    @Test
    fun aesGcmRepository_framesFresh12ByteIvPerWrite_roundTripsCleanly_andStoresZeroPlaintext() {
        val prefs = context.getSharedPreferences(
            KeyStoreSimPreferencesRepository.PREFS_FILE_NAME,
            Context.MODE_PRIVATE,
        )
        val cipher = JcaAes256GcmSimKeyCipher()
        val repo = KeyStoreSimPreferencesRepository(prefs = prefs, cipher = cipher)

        val secretKey = "AIzaSyTestSecretKey_998877665544"
        repo.saveValidatedSimKey(secretKey)
        val encodedFirst = prefs.getString(KeyStoreSimPreferencesRepository.KEY_ENCRYPTED_SIM_KEY, null)!!

        // Re-encrypt identical key and confirm fresh random 12-byte IV produces distinct ciphertext
        repo.saveValidatedSimKey(secretKey)
        val encodedSecond = prefs.getString(KeyStoreSimPreferencesRepository.KEY_ENCRYPTED_SIM_KEY, null)!!
        assertNotEquals(encodedFirst, encodedSecond)

        val framedFirst = AesGcmPayloadCodec.decodeBase64(encodedFirst)
        val framedSecond = AesGcmPayloadCodec.decodeBase64(encodedSecond)
        assertEquals(12, framedFirst[0].toInt() and 0xFF)
        assertEquals(12, framedSecond[0].toInt() and 0xFF)
        assertEquals(1 + 12 + secretKey.toByteArray(Charsets.UTF_8).size + 16, framedFirst.size)

        val (iv1, _) = AesGcmPayloadCodec.unframe(framedFirst)
        val (iv2, _) = AesGcmPayloadCodec.unframe(framedSecond)
        assertFalse(iv1.contentEquals(iv2))

        // Verify zero plaintext key substrings exist anywhere in SharedPreferences map
        val allDump = prefs.all.toString()
        assertFalse(allDump.contains(secretKey))
        assertFalse(allDump.contains("AIzaSy"))
        assertFalse(allDump.contains("998877665544"))

        // Verify round-trip decryption and independent mute_sound_haptics boolean storage
        repo.saveMutedPreference(true)
        val loaded = repo.loadState()
        assertEquals(secretKey, loaded.apiKey)
        assertTrue(loaded.isValidated)
        assertEquals(true, loaded.mutedOverride)

        // Removing SIM key deletes ciphertext while preserving mute_sound_haptics
        repo.removeSimKey()
        val afterRemove = repo.loadState()
        assertNull(afterRemove.apiKey)
        assertFalse(afterRemove.isValidated)
        assertEquals(true, afterRemove.mutedOverride)
        assertFalse(prefs.contains(KeyStoreSimPreferencesRepository.KEY_ENCRYPTED_SIM_KEY))
    }

    @Test
    fun aesGcmRepository_failsClosedOnCorruptedCiphertextOrPlaintextInjection_andDeletesUnreadableEntry() {
        val prefs = context.getSharedPreferences(
            KeyStoreSimPreferencesRepository.PREFS_FILE_NAME,
            Context.MODE_PRIVATE,
        )
        val cipher = JcaAes256GcmSimKeyCipher()
        val repo = KeyStoreSimPreferencesRepository(prefs = prefs, cipher = cipher)

        repo.saveMutedPreference(true)
        repo.saveValidatedSimKey("AIzaSyValidBeforeTamper_123456")

        // 1. Flip one bit inside the authenticated GCM ciphertext/tag -> fail closed & purge entry
        val validEncoded = prefs.getString(KeyStoreSimPreferencesRepository.KEY_ENCRYPTED_SIM_KEY, null)!!
        val tamperedBytes = AesGcmPayloadCodec.decodeBase64(validEncoded)
        tamperedBytes[tamperedBytes.lastIndex] = (tamperedBytes.last().toInt() xor 0x01).toByte()
        prefs.edit()
            .putString(
                KeyStoreSimPreferencesRepository.KEY_ENCRYPTED_SIM_KEY,
                AesGcmPayloadCodec.encodeBase64(tamperedBytes),
            )
            .commit()

        val tamperedState = repo.loadState()
        assertNull(tamperedState.apiKey)
        assertFalse(tamperedState.isValidated)
        assertEquals(true, tamperedState.mutedOverride)
        assertFalse(prefs.contains(KeyStoreSimPreferencesRepository.KEY_ENCRYPTED_SIM_KEY))

        // 2. Inject raw unencrypted string directly into preferences -> fail closed & purge entry
        prefs.edit()
            .putString(KeyStoreSimPreferencesRepository.KEY_ENCRYPTED_SIM_KEY, "raw-unencrypted-api-key")
            .commit()

        val rawInjectedState = repo.loadState()
        assertNull(rawInjectedState.apiKey)
        assertFalse(rawInjectedState.isValidated)
        assertFalse(prefs.contains(KeyStoreSimPreferencesRepository.KEY_ENCRYPTED_SIM_KEY))

        // 3. Malformed IV length header -> fail closed
        assertThrows(GeneralSecurityException::class.java) {
            AesGcmPayloadCodec.unframe(ByteArray(36).apply { this[0] = 16 })
        }
        val exactIv = ByteArray(12) { it.toByte() }
        val fakeBody = ByteArray(20) { (it + 1).toByte() }
        val framed = AesGcmPayloadCodec.frame(exactIv, fakeBody)
        val (unframedIv, unframedBody) = AesGcmPayloadCodec.unframe(framed)
        assertArrayEquals(exactIv, unframedIv)
        assertArrayEquals(fakeBody, unframedBody)
    }

    @Test
    fun aesGcmRepository_failsClosedOnEncryptionErrorWithZeroPlaintextFallback_andPurgesLegacyFiles() {
        val prefs = context.getSharedPreferences(
            KeyStoreSimPreferencesRepository.PREFS_FILE_NAME,
            Context.MODE_PRIVATE,
        )
        val brokenCipher = object : SimKeyCipher {
            override fun encrypt(plaintext: ByteArray): ByteArray {
                throw GeneralSecurityException("KeyStore hardware unavailable")
            }

            override fun decrypt(framedPayload: ByteArray): ByteArray {
                throw GeneralSecurityException("KeyStore hardware unavailable")
            }
        }
        val repo = KeyStoreSimPreferencesRepository(prefs = prefs, cipher = brokenCipher)

        val sensitiveKey = "AIzaSyNeverWriteMeInPlaintext_0001"
        assertThrows(SimKeyStorageException::class.java) {
            repo.saveValidatedSimKey(sensitiveKey)
        }
        assertTrue(prefs.all.isEmpty())
        assertFalse(prefs.all.toString().contains(sensitiveKey))

        // Verify legacy wowi_sim_* preference files are deleted on purgeLegacySimPreferences
        val legacySecureName = "wowi_sim_" + "secure_prefs"
        val legacyOldName = "wowi_sim_" + "legacy_test_prefs"
        context.getSharedPreferences(legacySecureName, Context.MODE_PRIVATE)
            .edit()
            .putString("legacy", "stale")
            .commit()
        context.getSharedPreferences(legacyOldName, Context.MODE_PRIVATE)
            .edit()
            .putString("legacy", "stale")
            .commit()

        val sharedPrefsDir = File(context.dataDir, "shared_prefs")
        assertTrue(File(sharedPrefsDir, "$legacySecureName.xml").exists())
        assertTrue(File(sharedPrefsDir, "$legacyOldName.xml").exists())

        KeyStoreSimPreferencesRepository.purgeLegacySimPreferences(context)

        assertFalse(File(sharedPrefsDir, "$legacySecureName.xml").exists())
        assertFalse(File(sharedPrefsDir, "$legacyOldName.xml").exists())
    }
}
