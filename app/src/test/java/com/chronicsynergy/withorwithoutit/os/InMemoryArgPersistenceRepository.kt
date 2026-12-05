/**
 * In-memory `ArgPersistenceRepository` test double for fast deterministic JVM & Robolectric
 * `FakeOsViewModel` verification (`ENG-OS-M1`).
 */
package com.chronicsynergy.withorwithoutit.os

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryArgPersistenceRepository(
    initialState: PersistedArgWorldState = PersistedArgWorldState(),
) : ArgPersistenceRepository {

    private val mutex = Mutex()
    private val _state = MutableStateFlow(initialState.sanitized())

    override val state: StateFlow<PersistedArgWorldState> = _state.asStateFlow()

    override suspend fun reload(): PersistedArgWorldState = mutex.withLock {
        _state.value
    }

    override suspend fun enqueuePackForCard(cardId: String): Boolean = mutex.withLock {
        val normalized = cardId.trim()
        if (normalized.isEmpty()) return@withLock false
        val current = _state.value
        if (normalized in current.unlockedCards ||
            normalized in current.unopenedPackQueue ||
            normalized in current.openedPendingCards
        ) {
            return@withLock false
        }
        val totalKnown = current.unlockedCards.size +
            current.unopenedPackQueue.size +
            current.openedPendingCards.size
        if (totalKnown >= STACK_TOTAL_CARD_COUNT) {
            return@withLock false
        }
        val next = current.copy(
            unopenedPackQueue = current.unopenedPackQueue + normalized,
        ).sanitized()
        _state.value = next
        true
    }

    override suspend fun openNextPack(): String? = mutex.withLock {
        val current = _state.value
        val nextCard = current.unopenedPackQueue.firstOrNull() ?: return@withLock null
        _state.value = current.copy(
            unopenedPackQueue = current.unopenedPackQueue.drop(1),
            openedPendingCards = current.openedPendingCards + nextCard,
        ).sanitized()
        nextCard
    }

    override suspend fun slotCardIntoBinder(cardId: String): Boolean = mutex.withLock {
        val normalized = cardId.trim()
        if (normalized.isEmpty()) return@withLock false
        val current = _state.value
        if (normalized in current.unlockedCards || current.unlockedCards.size >= STACK_TOTAL_CARD_COUNT) {
            return@withLock false
        }
        _state.value = current.copy(
            unlockedCards = current.unlockedCards + normalized,
            unopenedPackQueue = current.unopenedPackQueue.filterNot { it == normalized },
            openedPendingCards = current.openedPendingCards - normalized,
        ).sanitized()
        true
    }

    override suspend fun setSysMirrorDisclaimerAccepted(accepted: Boolean) = mutex.withLock {
        _state.value = _state.value.copy(sysMirrorDisclaimerAccepted = accepted)
    }

    override suspend fun updateHomeLayout(
        gridPositions: Map<String, GridCoordinate>,
        folders: List<PersistedFolder>,
    ) = mutex.withLock {
        _state.value = _state.value.copy(
            gridPositions = FakeOsGridDefaults.sanitizeGridPositions(gridPositions),
            folders = FakeOsGridDefaults.sanitizeFolders(folders),
        )
    }

    override suspend fun setSkinMode(skinMode: OsSkinMode) = mutex.withLock {
        _state.value = _state.value.copy(skinMode = skinMode)
    }

    override suspend fun setThemePolarity(polarity: OsThemePolarity) = mutex.withLock {
        _state.value = _state.value.copy(themePolarity = polarity)
    }

    override suspend fun setExpressiveTuning(tuning: ExpressiveTuningConfig) = mutex.withLock {
        _state.value = _state.value.copy(expressiveTuning = tuning)
    }

    override suspend fun setMuted(isMuted: Boolean) = mutex.withLock {
        _state.value = _state.value.copy(isMuted = isMuted)
    }

    override suspend fun putCartridgeFlag(key: String, value: String) = mutex.withLock {
        val cleanKey = key.trim()
        if (cleanKey.isNotEmpty()) {
            _state.value = _state.value.copy(
                cartridgeFlags = _state.value.cartridgeFlags + (cleanKey to value),
            )
        }
    }

    override suspend fun removeCartridgeFlag(key: String) = mutex.withLock {
        val cleanKey = key.trim()
        if (cleanKey.isNotEmpty()) {
            _state.value = _state.value.copy(
                cartridgeFlags = _state.value.cartridgeFlags - cleanKey,
            )
        }
    }
}
