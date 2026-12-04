package com.chronicsynergy.withorwithoutit

import com.chronicsynergy.withorwithoutit.data.SimKeyStorageException
import com.chronicsynergy.withorwithoutit.data.SimPreferencesRepository
import com.chronicsynergy.withorwithoutit.data.StoredSimState

class InMemorySimPreferencesRepository(
    initialState: StoredSimState = StoredSimState(),
) : SimPreferencesRepository {

    var failOnSave: Boolean = false
    private var state: StoredSimState = initialState

    override fun loadState(): StoredSimState = state

    override fun saveValidatedSimKey(apiKey: String) {
        val trimmed = apiKey.trim()
        require(trimmed.isNotEmpty()) { "SIM API key must not be blank" }
        if (failOnSave) {
            throw SimKeyStorageException("Simulated AndroidKeyStore write failure")
        }
        state = state.copy(apiKey = trimmed, isValidated = true)
    }

    override fun removeSimKey() {
        state = state.copy(apiKey = null, isValidated = false)
    }

    override fun saveMutedPreference(isMuted: Boolean) {
        state = state.copy(mutedOverride = isMuted)
    }
}
