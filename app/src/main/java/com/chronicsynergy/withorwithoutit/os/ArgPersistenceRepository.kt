/**
 * Durable `AtomicFile` JSON persistence for `FakeOsWorldState` (`ENG-OS-M1`, `INV-03`).
 *
 * Attribution:
 * - AndroidX Core `androidx.core.util.AtomicFile` (`androidx.core:core-ktx:1.19.1`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/reference/androidx/core/util/AtomicFile`).
 * - JetBrains Kotlinx Serialization JSON (`org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0`)
 *   and Kotlinx Coroutines `Mutex` (`org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0
 *   (`https://github.com/Kotlin/kotlinx.serialization`, `https://github.com/Kotlin/kotlinx.coroutines`).
 */
package com.chronicsynergy.withorwithoutit.os

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.core.util.AtomicFile
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

@Immutable
@Serializable
data class PersistedArgWorldState(
    val unlockedCards: Set<String> = emptySet(),
    val unopenedPackQueue: List<String> = emptyList(),
    val sysMirrorDisclaimerAccepted: Boolean = false,
    val gridPositions: Map<String, GridCoordinate> = FakeOsGridDefaults.defaultMovableCoordinates(),
    val folders: List<PersistedFolder> = emptyList(),
    val skinMode: OsSkinMode = OsSkinMode.WhiteLightExpressive,
    val themePolarity: OsThemePolarity = OsThemePolarity.SystemDynamic,
    val expressiveTuning: ExpressiveTuningConfig = ExpressiveTuningConfig(),
    val isMuted: Boolean = false,
    val cartridgeFlags: Map<String, String> = emptyMap(),
    val openedPendingCards: Set<String> = emptySet(),
) {
    fun sanitized(): PersistedArgWorldState {
        val cleanUnlocked = unlockedCards
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(STACK_TOTAL_CARD_COUNT)
            .toSet()
        val cleanOpenedPending = openedPendingCards
            .map { it.trim() }
            .filter { it.isNotEmpty() && it !in cleanUnlocked }
            .toSet()
        val remainingCap = (STACK_TOTAL_CARD_COUNT - cleanUnlocked.size - cleanOpenedPending.size)
            .coerceAtLeast(0)
        val cleanQueue = unopenedPackQueue
            .map { it.trim() }
            .filter { it.isNotEmpty() && it !in cleanUnlocked && it !in cleanOpenedPending }
            .distinct()
            .take(remainingCap)

        return copy(
            unlockedCards = cleanUnlocked,
            unopenedPackQueue = cleanQueue,
            gridPositions = FakeOsGridDefaults.sanitizeGridPositions(gridPositions),
            folders = FakeOsGridDefaults.sanitizeFolders(folders),
            openedPendingCards = cleanOpenedPending,
        )
    }
}

interface ArgPersistenceRepository {
    val state: StateFlow<PersistedArgWorldState>
    suspend fun reload(): PersistedArgWorldState
    suspend fun enqueuePackForCard(cardId: String): Boolean
    suspend fun openNextPack(): String?
    suspend fun slotCardIntoBinder(cardId: String): Boolean
    suspend fun setSysMirrorDisclaimerAccepted(accepted: Boolean)
    suspend fun updateHomeLayout(
        gridPositions: Map<String, GridCoordinate>,
        folders: List<PersistedFolder>,
    )
    suspend fun setSkinMode(skinMode: OsSkinMode)
    suspend fun setThemePolarity(polarity: OsThemePolarity)
    suspend fun setExpressiveTuning(tuning: ExpressiveTuningConfig)
    suspend fun setMuted(isMuted: Boolean)
    suspend fun putCartridgeFlag(key: String, value: String)
    suspend fun removeCartridgeFlag(key: String)
}

class AtomicFileArgPersistenceRepository(
    private val filesDir: File,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ArgPersistenceRepository {

    constructor(
        context: Context,
        ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    ) : this(
        filesDir = context.applicationContext.filesDir,
        ioDispatcher = ioDispatcher,
    )

    private val mutex = Mutex()
    private val baseFile = File(filesDir, STATE_FILE_NAME)
    private val corruptFile = File(filesDir, CORRUPT_FILE_NAME)
    private val atomicFile = AtomicFile(baseFile)

    private val _state: MutableStateFlow<PersistedArgWorldState>

    init {
        filesDir.mkdirs()
        _state = MutableStateFlow(readOrRecoverInitial())
    }

    override val state: StateFlow<PersistedArgWorldState> = _state.asStateFlow()

    override suspend fun reload(): PersistedArgWorldState = withContext(ioDispatcher) {
        mutex.withLock {
            val loaded = readOrRecoverInitial()
            _state.value = loaded
            loaded
        }
    }

    override suspend fun enqueuePackForCard(cardId: String): Boolean = withContext(ioDispatcher) {
        val normalized = cardId.trim()
        if (normalized.isEmpty()) return@withContext false

        mutex.withLock {
            val current = _state.value
            if (normalized in current.unlockedCards ||
                normalized in current.unopenedPackQueue ||
                normalized in current.openedPendingCards
            ) {
                return@withLock false
            }
            val totalKnownCards = current.unlockedCards.size +
                current.unopenedPackQueue.size +
                current.openedPendingCards.size
            if (totalKnownCards >= STACK_TOTAL_CARD_COUNT) {
                return@withLock false
            }

            val updated = current.copy(
                unopenedPackQueue = current.unopenedPackQueue + normalized,
            ).sanitized()
            writeAtomicallyLocked(updated)
            _state.value = updated
            true
        }
    }

    override suspend fun openNextPack(): String? = withContext(ioDispatcher) {
        mutex.withLock {
            val current = _state.value
            val nextCardId = current.unopenedPackQueue.firstOrNull() ?: return@withLock null
            val updated = current.copy(
                unopenedPackQueue = current.unopenedPackQueue.drop(1),
                openedPendingCards = current.openedPendingCards + nextCardId,
            ).sanitized()
            writeAtomicallyLocked(updated)
            _state.value = updated
            nextCardId
        }
    }

    override suspend fun slotCardIntoBinder(cardId: String): Boolean = withContext(ioDispatcher) {
        val normalized = cardId.trim()
        if (normalized.isEmpty()) return@withContext false

        mutex.withLock {
            val current = _state.value
            if (normalized in current.unlockedCards) {
                return@withLock false
            }
            if (current.unlockedCards.size >= STACK_TOTAL_CARD_COUNT) {
                return@withLock false
            }

            val updated = current.copy(
                unlockedCards = current.unlockedCards + normalized,
                unopenedPackQueue = current.unopenedPackQueue.filterNot { it == normalized },
                openedPendingCards = current.openedPendingCards - normalized,
            ).sanitized()
            writeAtomicallyLocked(updated)
            _state.value = updated
            true
        }
    }

    override suspend fun setSysMirrorDisclaimerAccepted(accepted: Boolean) {
        mutateLocked { it.copy(sysMirrorDisclaimerAccepted = accepted) }
    }

    override suspend fun updateHomeLayout(
        gridPositions: Map<String, GridCoordinate>,
        folders: List<PersistedFolder>,
    ) {
        mutateLocked {
            it.copy(
                gridPositions = FakeOsGridDefaults.sanitizeGridPositions(gridPositions),
                folders = FakeOsGridDefaults.sanitizeFolders(folders),
            )
        }
    }

    override suspend fun setSkinMode(skinMode: OsSkinMode) {
        mutateLocked { it.copy(skinMode = skinMode) }
    }

    override suspend fun setThemePolarity(polarity: OsThemePolarity) {
        mutateLocked { it.copy(themePolarity = polarity) }
    }

    override suspend fun setExpressiveTuning(tuning: ExpressiveTuningConfig) {
        mutateLocked { it.copy(expressiveTuning = tuning) }
    }

    override suspend fun setMuted(isMuted: Boolean) {
        mutateLocked { it.copy(isMuted = isMuted) }
    }

    override suspend fun putCartridgeFlag(key: String, value: String) {
        val cleanKey = key.trim()
        if (cleanKey.isEmpty()) return
        mutateLocked { current ->
            current.copy(cartridgeFlags = current.cartridgeFlags + (cleanKey to value))
        }
    }

    override suspend fun removeCartridgeFlag(key: String) {
        val cleanKey = key.trim()
        if (cleanKey.isEmpty()) return
        mutateLocked { current ->
            current.copy(cartridgeFlags = current.cartridgeFlags - cleanKey)
        }
    }

    private suspend fun mutateLocked(
        transform: (PersistedArgWorldState) -> PersistedArgWorldState,
    ) = withContext(ioDispatcher) {
        mutex.withLock {
            val next = transform(_state.value).sanitized()
            writeAtomicallyLocked(next)
            _state.value = next
        }
    }

    private fun readOrRecoverInitial(): PersistedArgWorldState {
        val newBackup = File(filesDir, "$STATE_FILE_NAME.new")
        val oldBackup = File(filesDir, "$STATE_FILE_NAME.bak")
        if (!baseFile.exists() && !newBackup.exists() && !oldBackup.exists()) {
            return PersistedArgWorldState()
        }

        return try {
            val rawBytes = atomicFile.readFully()
            val decoder = Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
            val jsonText = decoder.decode(ByteBuffer.wrap(rawBytes)).toString()
            PERSISTENCE_JSON.decodeFromString<PersistedArgWorldState>(jsonText).sanitized()
        } catch (_: Exception) {
            quarantineCorruptPayload()
            val defaults = PersistedArgWorldState()
            runCatching { writeAtomicallyLocked(defaults) }
            defaults
        }
    }

    private fun quarantineCorruptPayload() {
        runCatching {
            if (corruptFile.exists()) {
                corruptFile.delete()
            }
            val source = when {
                baseFile.exists() -> baseFile
                File(filesDir, "$STATE_FILE_NAME.bak").exists() -> File(filesDir, "$STATE_FILE_NAME.bak")
                File(filesDir, "$STATE_FILE_NAME.new").exists() -> File(filesDir, "$STATE_FILE_NAME.new")
                else -> null
            }
            if (source != null) {
                if (!source.renameTo(corruptFile)) {
                    source.copyTo(corruptFile, overwrite = true)
                    source.delete()
                }
            }
            File(filesDir, "$STATE_FILE_NAME.new").delete()
            File(filesDir, "$STATE_FILE_NAME.bak").delete()
        }
    }

    private fun writeAtomicallyLocked(snapshot: PersistedArgWorldState) {
        filesDir.mkdirs()
        val encodedBytes = PERSISTENCE_JSON.encodeToString(snapshot).toByteArray(Charsets.UTF_8)
        var stream: FileOutputStream? = null
        try {
            stream = atomicFile.startWrite()
            stream.write(encodedBytes)
            stream.fd.sync()
            atomicFile.finishWrite(stream)
        } catch (error: Exception) {
            if (stream != null) {
                atomicFile.failWrite(stream)
            }
            throw error
        }
    }

    companion object {
        const val STATE_FILE_NAME: String = "os_arg_world_state.json"
        const val CORRUPT_FILE_NAME: String = "os_arg_world_state.corrupt"

        val PERSISTENCE_JSON: Json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }
}
