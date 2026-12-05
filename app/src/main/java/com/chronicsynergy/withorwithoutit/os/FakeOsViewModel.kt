/**
 * Constructor-injected `FakeOsViewModel` managing `StateFlow<FakeOsWorldState>`,
 * `StateFlow<OsTelemetrySnapshot>`, transient `SavedStateHandle <= 16,384` bytes,
 * movable vs. bolted Home Grid coordinates, `HomeFolder` grouping, `STACK` pack lifecycle,
 * and the `5` agnostic cartridge hooks (`ENG-OS-M1`, `INV-02`, `INV-03`, `INV-07`).
 *
 * Attribution:
 * - AndroidX Lifecycle (`androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.1`, `ViewModel`,
 *   `SavedStateHandle`, `createSavedStateHandle`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/topic/libraries/architecture/viewmodel`).
 */
package com.chronicsynergy.withorwithoutit.os

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.chronicsynergy.withorwithoutit.data.SimPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FakeOsViewModel(
    private val persistenceRepository: ArgPersistenceRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val simPreferencesRepository: SimPreferencesRepository? = null,
    private val soundBridge: CartridgeSoundBridge? = null,
    initialPosture: DevicePosture = DevicePosture.CompactPhone,
) : ViewModel() {

    private var notificationSequence: Long = 0L
    private val cartridgeCallbacks = mutableMapOf<String, OsCartridgeHostCallbacks>()

    private val _worldState: MutableStateFlow<FakeOsWorldState>
    private val _telemetrySnapshot: MutableStateFlow<OsTelemetrySnapshot>

    init {
        val initialPersisted = persistenceRepository.state.value
        val initialTransient = readTransientFlagsFromSavedState()
        val initialCustomKey = queryHasCustomApiKeyOverride()

        val seedWorld = buildWorldState(
            base = FakeOsWorldState(
                posture = initialPosture,
                hasCustomApiKeyOverride = initialCustomKey,
                transientUi = initialTransient,
            ),
            persisted = initialPersisted,
        )
        _worldState = MutableStateFlow(seedWorld)
        _telemetrySnapshot = MutableStateFlow(seedWorld.toTelemetrySnapshot())

        viewModelScope.launch {
            persistenceRepository.state.collect { persisted ->
                updateWorldState { current ->
                    buildWorldState(base = current, persisted = persisted)
                }
            }
        }
    }

    val worldState: StateFlow<FakeOsWorldState> = _worldState.asStateFlow()
    val telemetrySnapshot: StateFlow<OsTelemetrySnapshot> = _telemetrySnapshot.asStateFlow()

    fun updatePosture(
        posture: DevicePosture,
        hingeAngleDegrees: Float = if (posture == DevicePosture.MediumTabletopHinge) {
            105f
        } else {
            FakeOsPostureResolver.DEFAULT_FLAT_HINGE_DEGREES
        },
        hingeBoundsPx: HingeBoundsPx = if (posture == DevicePosture.CompactPhone) {
            HingeBoundsPx.Empty
        } else {
            _worldState.value.hingeBoundsPx
        },
        isHingeSeparating: Boolean = if (posture == DevicePosture.CompactPhone) {
            false
        } else {
            _worldState.value.isHingeSeparating
        },
        hingeOrientation: HingeOrientation = HingeOrientation.None,
    ) {
        updateWorldState { current ->
            val effectiveOrientation = when {
                hingeBoundsPx.isEmpty -> HingeOrientation.None
                hingeOrientation != HingeOrientation.None -> hingeOrientation
                else -> hingeBoundsPx.inferredOrientation()
            }
            val effectiveSeparating = !hingeBoundsPx.isEmpty &&
                (isHingeSeparating || posture == DevicePosture.MediumTabletopHinge)

            var nextWindows = current.openWindows
            var nextCartridges = current.cartridgeSlots
            var nextSuspendedSplit = current.suspendedSplitPair

            when (posture) {
                DevicePosture.CompactPhone -> {
                    val leftWin = current.openWindows.lastOrNull { it.slotMode == WindowSlotMode.SplitLeft }
                    val rightWin = current.openWindows.lastOrNull { it.slotMode == WindowSlotMode.SplitRight }
                    if (leftWin != null && rightWin != null) {
                        val primaryAppId = when {
                            rightWin.isFocused -> rightWin.appId
                            leftWin.isFocused -> leftWin.appId
                            else -> leftWin.appId
                        }
                        val wasForeground = leftWin.isFocused || rightWin.isFocused
                        nextSuspendedSplit = SuspendedSplitPair(
                            leftAppId = leftWin.appId,
                            rightAppId = rightWin.appId,
                            primaryAppId = primaryAppId,
                        )
                        nextWindows = current.openWindows.map { win ->
                            if (win.slotMode == WindowSlotMode.SplitLeft ||
                                win.slotMode == WindowSlotMode.SplitRight
                            ) {
                                win.copy(
                                    slotMode = WindowSlotMode.Fullscreen,
                                    isFocused = wasForeground && win.appId == primaryAppId,
                                )
                            } else {
                                win
                            }
                        }
                        nextCartridges = updateCartridgeSlotModes(
                            cartridges = nextCartridges,
                            updates = mapOf(
                                leftWin.appId to WindowSlotMode.Fullscreen,
                                rightWin.appId to WindowSlotMode.Fullscreen,
                            ),
                        )
                    } else if (leftWin != null || rightWin != null) {
                        val singleSplit = leftWin ?: rightWin!!
                        nextWindows = current.openWindows.map { win ->
                            if (win.appId == singleSplit.appId) {
                                win.copy(slotMode = WindowSlotMode.Fullscreen)
                            } else {
                                win
                            }
                        }
                        nextCartridges = updateCartridgeSlotModes(
                            cartridges = nextCartridges,
                            updates = mapOf(singleSplit.appId to WindowSlotMode.Fullscreen),
                        )
                    }
                }

                DevicePosture.MediumFoldFlat,
                DevicePosture.MediumTabletopHinge,
                -> {
                    val hasExistingSplit = current.openWindows.any {
                        it.slotMode == WindowSlotMode.SplitLeft || it.slotMode == WindowSlotMode.SplitRight
                    }
                    val suspended = current.suspendedSplitPair
                    if (!hasExistingSplit && suspended != null) {
                        val hasLeft = current.openWindows.any { it.appId == suspended.leftAppId }
                        val hasRight = current.openWindows.any { it.appId == suspended.rightAppId }
                        val focusedAppId = current.openWindows.lastOrNull { it.isFocused }?.appId
                        val canRestorePair = hasLeft && hasRight && (
                            focusedAppId == null ||
                                focusedAppId == suspended.leftAppId ||
                                focusedAppId == suspended.rightAppId
                            )
                        if (canRestorePair) {
                            val targetFocusId = focusedAppId ?: suspended.primaryAppId
                            val shouldFocus = focusedAppId != null
                            nextWindows = current.openWindows.map { win ->
                                when (win.appId) {
                                    suspended.leftAppId -> win.copy(
                                        slotMode = WindowSlotMode.SplitLeft,
                                        isFocused = shouldFocus && targetFocusId == suspended.leftAppId,
                                    )
                                    suspended.rightAppId -> win.copy(
                                        slotMode = WindowSlotMode.SplitRight,
                                        isFocused = shouldFocus && targetFocusId == suspended.rightAppId,
                                    )
                                    else -> win.copy(isFocused = false)
                                }
                            }
                            nextCartridges = updateCartridgeSlotModes(
                                cartridges = nextCartridges,
                                updates = mapOf(
                                    suspended.leftAppId to WindowSlotMode.SplitLeft,
                                    suspended.rightAppId to WindowSlotMode.SplitRight,
                                ),
                            )
                        }
                        nextSuspendedSplit = null
                    }
                }

                DevicePosture.ExpandedDesktop -> Unit
            }

            current.copy(
                posture = posture,
                hingeAngleDegrees = hingeAngleDegrees.coerceIn(0f, 180f),
                hingeBoundsPx = hingeBoundsPx,
                isHingeSeparating = effectiveSeparating,
                hingeOrientation = effectiveOrientation,
                openWindows = nextWindows,
                cartridgeSlots = nextCartridges,
                suspendedSplitPair = nextSuspendedSplit,
            )
        }
    }

    fun setSplitRatio(ratio: Float) {
        val clamped = FakeOsSplitDefaults.clampSplitRatio(ratio)
        updateWorldState { current ->
            current.copy(splitRatio = clamped)
        }
    }

    fun swapSplitPanes() {
        updateWorldState { current ->
            val hasSplit = current.openWindows.any {
                it.slotMode == WindowSlotMode.SplitLeft || it.slotMode == WindowSlotMode.SplitRight
            }
            if (!hasSplit) return@updateWorldState current

            val updates = mutableMapOf<String, WindowSlotMode>()
            val swappedWindows = current.openWindows.map { win ->
                when (win.slotMode) {
                    WindowSlotMode.SplitLeft -> {
                        updates[win.appId] = WindowSlotMode.SplitRight
                        win.copy(slotMode = WindowSlotMode.SplitRight)
                    }
                    WindowSlotMode.SplitRight -> {
                        updates[win.appId] = WindowSlotMode.SplitLeft
                        win.copy(slotMode = WindowSlotMode.SplitLeft)
                    }
                    else -> win
                }
            }
            current.copy(
                openWindows = swappedWindows,
                cartridgeSlots = updateCartridgeSlotModes(current.cartridgeSlots, updates),
                suspendedSplitPair = null,
            )
        }
    }

    fun promoteSplitPaneToFullscreen(appId: String) {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(appId)
        updateWorldState { current ->
            if (current.openWindows.none { it.appId == normalizedId }) {
                return@updateWorldState current
            }
            val updates = mutableMapOf<String, WindowSlotMode>()
            val nextWindows = current.openWindows.map { win ->
                when {
                    win.appId == normalizedId -> {
                        updates[win.appId] = WindowSlotMode.Fullscreen
                        win.copy(slotMode = WindowSlotMode.Fullscreen, isFocused = true)
                    }
                    win.slotMode == WindowSlotMode.SplitLeft || win.slotMode == WindowSlotMode.SplitRight -> {
                        updates[win.appId] = WindowSlotMode.Fullscreen
                        win.copy(slotMode = WindowSlotMode.Fullscreen, isFocused = false)
                    }
                    else -> win.copy(isFocused = false)
                }
            }
            current.copy(
                openWindows = nextWindows,
                cartridgeSlots = updateCartridgeSlotModes(current.cartridgeSlots, updates),
                suspendedSplitPair = null,
            )
        }
    }

    fun closeSplitPane(appId: String) {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(appId)
        updateWorldState { current ->
            val nextLock = if (current.inputFocusLock.ownerAppId == normalizedId) {
                WindowInputFocusLock()
            } else {
                current.inputFocusLock
            }
            val filtered = current.openWindows.filterNot { it.appId == normalizedId }
            val remainingSplit = filtered.lastOrNull {
                it.slotMode == WindowSlotMode.SplitLeft || it.slotMode == WindowSlotMode.SplitRight
            }
            val updates = mutableMapOf<String, WindowSlotMode>()
            val nextWindows = if (remainingSplit != null) {
                filtered.map { win ->
                    if (win.appId == remainingSplit.appId) {
                        updates[win.appId] = WindowSlotMode.Fullscreen
                        win.copy(slotMode = WindowSlotMode.Fullscreen, isFocused = true)
                    } else {
                        win.copy(isFocused = false)
                    }
                }
            } else {
                filtered
            }
            current.copy(
                openWindows = nextWindows,
                cartridgeSlots = updateCartridgeSlotModes(current.cartridgeSlots, updates),
                inputFocusLock = nextLock,
                suspendedSplitPair = null,
            )
        }
    }

    fun focusWindow(appId: String) {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(appId)
        updateWorldState { current ->
            if (current.openWindows.none { it.appId == normalizedId }) {
                return@updateWorldState current
            }
            val nextWindows = current.openWindows.map { win ->
                if (win.appId == normalizedId) {
                    val unminimizedMode = if (win.slotMode is WindowSlotMode.DesktopWindow && win.slotMode.isMinimized) {
                        win.slotMode.copy(isMinimized = false)
                    } else {
                        win.slotMode
                    }
                    win.copy(slotMode = unminimizedMode, isFocused = true)
                } else {
                    win.copy(isFocused = false)
                }
            }
            current.copy(openWindows = nextWindows)
        }
    }

    fun openAppWindow(
        appId: String,
        slotMode: WindowSlotMode = defaultSlotModeForPosture(_worldState.value.posture),
    ) {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(appId)
        if (normalizedId in FakeOsGridDefaults.BOLTED_SLOT_IDS) return

        updateWorldState { current ->
            val sanitizedMode = sanitizeSlotMode(slotMode, current.openWindows)
            val cartridgeUpdates = mutableMapOf<String, WindowSlotMode>()
            val remaining = current.openWindows
                .filterNot { it.appId == normalizedId }
                .map { existing ->
                    val demotedMode = when {
                        (sanitizedMode == WindowSlotMode.SplitLeft || sanitizedMode == WindowSlotMode.SplitRight) &&
                            existing.slotMode == sanitizedMode -> {
                            cartridgeUpdates[existing.appId] = WindowSlotMode.Fullscreen
                            WindowSlotMode.Fullscreen
                        }
                        sanitizedMode == WindowSlotMode.Fullscreen &&
                            (existing.slotMode == WindowSlotMode.SplitLeft ||
                                existing.slotMode == WindowSlotMode.SplitRight) -> {
                            cartridgeUpdates[existing.appId] = WindowSlotMode.Fullscreen
                            WindowSlotMode.Fullscreen
                        }
                        else -> existing.slotMode
                    }
                    existing.copy(slotMode = demotedMode, isFocused = false)
                }
            if (normalizedId in current.cartridgeSlots) {
                cartridgeUpdates[normalizedId] = sanitizedMode
            }
            current.copy(
                openWindows = remaining + OsOpenWindow(
                    appId = normalizedId,
                    slotMode = sanitizedMode,
                    isFocused = true,
                ),
                cartridgeSlots = updateCartridgeSlotModes(current.cartridgeSlots, cartridgeUpdates),
                suspendedSplitPair = null,
            )
        }
    }

    fun updateWindowSlotMode(appId: String, slotMode: WindowSlotMode) {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(appId)
        updateWorldState { current ->
            val sanitizedMode = sanitizeSlotMode(slotMode, current.openWindows)
            val cartridgeUpdates = mutableMapOf<String, WindowSlotMode>()
            val nextWindows = current.openWindows.map { win ->
                if (win.appId == normalizedId) {
                    cartridgeUpdates[win.appId] = sanitizedMode
                    val focusTarget = sanitizedMode == WindowSlotMode.SplitLeft ||
                        sanitizedMode == WindowSlotMode.SplitRight ||
                        sanitizedMode == WindowSlotMode.Fullscreen
                    win.copy(
                        slotMode = sanitizedMode,
                        isFocused = if (focusTarget) true else win.isFocused,
                    )
                } else if (
                    (sanitizedMode == WindowSlotMode.SplitLeft || sanitizedMode == WindowSlotMode.SplitRight) &&
                    win.slotMode == sanitizedMode
                ) {
                    cartridgeUpdates[win.appId] = WindowSlotMode.Fullscreen
                    win.copy(slotMode = WindowSlotMode.Fullscreen, isFocused = false)
                } else if (
                    sanitizedMode == WindowSlotMode.SplitLeft ||
                    sanitizedMode == WindowSlotMode.SplitRight ||
                    sanitizedMode == WindowSlotMode.Fullscreen
                ) {
                    win.copy(isFocused = false)
                } else {
                    win
                }
            }
            current.copy(
                openWindows = nextWindows,
                cartridgeSlots = updateCartridgeSlotModes(current.cartridgeSlots, cartridgeUpdates),
                suspendedSplitPair = null,
            )
        }
    }

    fun minimizeDesktopWindow(appId: String, isMinimized: Boolean = true) {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(appId)
        updateWorldState { current ->
            val nextWindows = current.openWindows.map { win ->
                if (win.appId == normalizedId && win.slotMode is WindowSlotMode.DesktopWindow) {
                    win.copy(
                        slotMode = win.slotMode.copy(isMinimized = isMinimized),
                        isFocused = if (isMinimized) false else win.isFocused,
                    )
                } else {
                    win
                }
            }
            current.copy(openWindows = nextWindows)
        }
    }

    fun minimizeAppWindow(appId: String) {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(appId)
        updateWorldState { current ->
            val nextLock = if (current.inputFocusLock.ownerAppId == normalizedId) {
                WindowInputFocusLock()
            } else {
                current.inputFocusLock
            }
            val nextWindows = current.openWindows.map { win ->
                if (win.appId != normalizedId) {
                    win
                } else if (win.slotMode is WindowSlotMode.DesktopWindow) {
                    win.copy(
                        slotMode = win.slotMode.copy(isMinimized = true),
                        isFocused = false,
                    )
                } else {
                    win.copy(isFocused = false)
                }
            }
            current.copy(
                openWindows = nextWindows,
                inputFocusLock = nextLock,
            )
        }
    }

    fun navigateHome() {
        savedStateHandle[KEY_IS_SHADE_EXPANDED] = false
        savedStateHandle[KEY_IS_APP_DRAWER_OPEN] = false
        updateWorldState { current ->
            val nextWindows = current.openWindows.map { win ->
                if (win.slotMode is WindowSlotMode.DesktopWindow) {
                    win
                } else {
                    win.copy(isFocused = false)
                }
            }
            current.copy(
                openWindows = nextWindows,
                transientUi = current.transientUi.copy(
                    isShadeExpanded = false,
                    isAppDrawerOpen = false,
                ),
                boltedSlotFeedback = null,
            )
        }
    }

    fun closeAppWindow(appId: String) {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(appId)
        updateWorldState { current ->
            val nextLock = if (current.inputFocusLock.ownerAppId == normalizedId) {
                WindowInputFocusLock()
            } else {
                current.inputFocusLock
            }
            val nextSuspended = current.suspendedSplitPair?.takeUnless {
                it.leftAppId == normalizedId || it.rightAppId == normalizedId
            }
            current.copy(
                openWindows = current.openWindows.filterNot { it.appId == normalizedId },
                inputFocusLock = nextLock,
                suspendedSplitPair = nextSuspended,
            )
        }
    }

    suspend fun setSkinMode(skinMode: OsSkinMode) {
        persistenceRepository.setSkinMode(skinMode)
        syncFromPersistence()
    }

    suspend fun setThemePolarity(polarity: OsThemePolarity) {
        persistenceRepository.setThemePolarity(polarity)
        syncFromPersistence()
    }

    fun updateExpressiveTuning(tuning: ExpressiveTuningConfig) {
        updateWorldState { it.copy(expressiveTuning = tuning) }
    }

    suspend fun setMuted(isMuted: Boolean) {
        persistenceRepository.setMuted(isMuted)
        simPreferencesRepository?.saveMutedPreference(isMuted)
        syncFromPersistence()
    }

    suspend fun toggleMute() {
        setMuted(!_worldState.value.isMuted)
    }

    suspend fun setSysMirrorDisclaimerAccepted(accepted: Boolean) {
        persistenceRepository.setSysMirrorDisclaimerAccepted(accepted)
        syncFromPersistence()
    }

    fun setCustomApiKeyOverride(hasOverride: Boolean) {
        updateWorldState { it.copy(hasCustomApiKeyOverride = hasOverride) }
    }

    fun refreshCustomApiKeyOverride() {
        val hasOverride = queryHasCustomApiKeyOverride()
        updateWorldState { it.copy(hasCustomApiKeyOverride = hasOverride) }
    }

    suspend fun moveHomeIcon(iconId: String, target: GridCoordinate): Boolean {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(iconId)
        if (!FakeOsGridDefaults.isMovableUnlockedId(normalizedId)) {
            return false
        }
        if (!target.isValid() || FakeOsGridDefaults.isBoltedCoordinate(target)) {
            return false
        }

        val currentPositions = _worldState.value.homeGridIcons
            .filterKeys { it in FakeOsGridDefaults.MOVABLE_ICON_IDS }
            .mapValues { it.value.coordinate }
            .toMutableMap()

        val previousCoord = currentPositions[normalizedId] ?: return false
        if (previousCoord == target) return true

        val occupyingMovableId = currentPositions.entries
            .firstOrNull { (otherId, coord) -> otherId != normalizedId && coord == target }
            ?.key
        if (occupyingMovableId != null) {
            currentPositions[occupyingMovableId] = previousCoord
        }
        currentPositions[normalizedId] = target

        val currentFolders = _worldState.value.folders.map {
            PersistedFolder(
                folderId = it.folderId,
                title = it.title,
                memberIconIds = it.memberIconIds,
                coordinate = it.coordinate,
            )
        }
        persistenceRepository.updateHomeLayout(
            gridPositions = currentPositions,
            folders = currentFolders,
        )
        syncFromPersistence()
        return true
    }

    suspend fun createOrUpdateFolder(
        folderId: String,
        title: String,
        memberIconIds: List<String>,
        coordinate: GridCoordinate,
    ): Boolean {
        val trimmedId = folderId.trim()
        if (trimmedId.isEmpty()) return false
        if (!coordinate.isValid() || FakeOsGridDefaults.isBoltedCoordinate(coordinate)) {
            return false
        }

        val normalizedMembers = memberIconIds.map(FakeOsGridDefaults::normalizeIconId).distinct()
        if (normalizedMembers.size < 2) {
            return false
        }
        if (normalizedMembers.any { !FakeOsGridDefaults.isMovableUnlockedId(it) }) {
            return false
        }

        val existingOthers = _worldState.value.folders
            .filterNot { it.folderId == trimmedId }
            .mapNotNull { existing ->
                val remainingMembers = existing.memberIconIds.filterNot { it in normalizedMembers }
                if (remainingMembers.size >= 2) {
                    PersistedFolder(
                        folderId = existing.folderId,
                        title = existing.title,
                        memberIconIds = remainingMembers,
                        coordinate = existing.coordinate,
                    )
                } else {
                    null
                }
            }

        val updatedFolders = existingOthers + PersistedFolder(
            folderId = trimmedId,
            title = title.trim().ifEmpty { "FOLDER" },
            memberIconIds = normalizedMembers,
            coordinate = coordinate,
        )

        val currentPositions = _worldState.value.homeGridIcons
            .filterKeys { it in FakeOsGridDefaults.MOVABLE_ICON_IDS }
            .mapValues { it.value.coordinate }
        persistenceRepository.updateHomeLayout(
            gridPositions = currentPositions,
            folders = updatedFolders,
        )
        syncFromPersistence()
        return true
    }

    suspend fun dissolveFolder(folderId: String): Boolean {
        val trimmedId = folderId.trim()
        val existing = _worldState.value.folders
        if (existing.none { it.folderId == trimmedId }) return false

        val remainingFolders = existing
            .filterNot { it.folderId == trimmedId }
            .map {
                PersistedFolder(
                    folderId = it.folderId,
                    title = it.title,
                    memberIconIds = it.memberIconIds,
                    coordinate = it.coordinate,
                )
            }
        val currentPositions = _worldState.value.homeGridIcons
            .filterKeys { it in FakeOsGridDefaults.MOVABLE_ICON_IDS }
            .mapValues { it.value.coordinate }
        persistenceRepository.updateHomeLayout(
            gridPositions = currentPositions,
            folders = remainingFolders,
        )
        syncFromPersistence()
        return true
    }

    fun onBoltedSlotInteractionRejected(iconOrSlotId: String): String? {
        val descriptor = FakeOsGridDefaults.boltedDescriptorForId(iconOrSlotId) ?: return null
        updateWorldState { it.copy(boltedSlotFeedback = descriptor) }
        return descriptor
    }

    fun clearBoltedSlotFeedback() {
        updateWorldState { it.copy(boltedSlotFeedback = null) }
    }

    suspend fun dropHomeGridItem(draggedId: String, target: GridCoordinate): Boolean {
        val sourceBolted = FakeOsGridDefaults.boltedDescriptorForId(draggedId)
        if (sourceBolted != null) {
            updateWorldState { it.copy(boltedSlotFeedback = sourceBolted) }
            return false
        }

        val normalizedDragged = FakeOsGridDefaults.normalizeIconId(draggedId)
        if (!FakeOsGridDefaults.isMovableUnlockedId(normalizedDragged) || !target.isValid()) {
            return false
        }

        val targetBolted = FakeOsGridDefaults.boltedDescriptorForCoordinate(target)
        if (targetBolted != null) {
            updateWorldState { it.copy(boltedSlotFeedback = targetBolted) }
            return false
        }

        val currentState = _worldState.value
        val existingFolderAtTarget = currentState.folders.firstOrNull { it.coordinate == target }
        if (existingFolderAtTarget != null) {
            val grouped = createOrUpdateFolder(
                folderId = existingFolderAtTarget.folderId,
                title = existingFolderAtTarget.title,
                memberIconIds = existingFolderAtTarget.memberIconIds + normalizedDragged,
                coordinate = target,
            )
            if (grouped) {
                clearBoltedSlotFeedback()
            }
            return grouped
        }

        val folderedIds = currentState.folders.flatMap { it.memberIconIds }.toSet()
        val unfolderedTargetIcon = currentState.homeGridIcons.values.firstOrNull { icon ->
            icon.id in FakeOsGridDefaults.MOVABLE_ICON_IDS &&
                icon.id !in folderedIds &&
                icon.id != normalizedDragged &&
                icon.coordinate == target
        }
        if (unfolderedTargetIcon != null) {
            val existingIds = currentState.folders.map { it.folderId }.toSet()
            var index = currentState.folders.size + 1
            var candidateId = "folder_$index"
            while (candidateId in existingIds) {
                index += 1
                candidateId = "folder_$index"
            }
            val created = createOrUpdateFolder(
                folderId = candidateId,
                title = "FOLDER",
                memberIconIds = listOf(unfolderedTargetIcon.id, normalizedDragged),
                coordinate = target,
            )
            if (created) {
                clearBoltedSlotFeedback()
            }
            return created
        }

        if (normalizedDragged in folderedIds) {
            val updatedFolders = currentState.folders.mapNotNull { existing ->
                val remaining = existing.memberIconIds.filterNot { it == normalizedDragged }
                if (remaining.size >= 2) {
                    PersistedFolder(
                        folderId = existing.folderId,
                        title = existing.title,
                        memberIconIds = remaining,
                        coordinate = existing.coordinate,
                    )
                } else {
                    null
                }
            }
            val updatedPositions = currentState.homeGridIcons
                .filterKeys { it in FakeOsGridDefaults.MOVABLE_ICON_IDS }
                .mapValues { it.value.coordinate }
                .toMutableMap()
            updatedPositions[normalizedDragged] = target
            persistenceRepository.updateHomeLayout(
                gridPositions = updatedPositions,
                folders = updatedFolders,
            )
            syncFromPersistence()
            clearBoltedSlotFeedback()
            return true
        }

        val moved = moveHomeIcon(normalizedDragged, target)
        if (moved) {
            clearBoltedSlotFeedback()
        }
        return moved
    }

    suspend fun enqueuePackForCard(cardId: String): Boolean {
        val enqueued = persistenceRepository.enqueuePackForCard(cardId)
        if (!enqueued) return false

        notificationSequence += 1L
        val packNotification = OsNotification(
            id = "pack_${notificationSequence}_${cardId.trim()}",
            title = UNOPENED_PACK_NOTIFICATION_TITLE,
            body = "STACK",
            sourceAppId = FakeOsGridDefaults.ID_APP_03,
            timestampMillis = notificationSequence,
        )
        val persisted = persistenceRepository.state.value
        updateWorldState { current ->
            buildWorldState(
                base = current.copy(notifications = current.notifications + packNotification),
                persisted = persisted,
            )
        }
        return true
    }

    suspend fun openNextPack(): String? {
        val openedCard = persistenceRepository.openNextPack()
        syncFromPersistence()
        return openedCard
    }

    suspend fun slotCardIntoBinder(cardId: String): Boolean {
        val slotted = persistenceRepository.slotCardIntoBinder(cardId)
        syncFromPersistence()
        return slotted
    }

    fun postNotification(notification: OsNotification) {
        updateWorldState { current ->
            current.copy(notifications = current.notifications + notification)
        }
    }

    fun dismissNotification(notificationId: String) {
        updateWorldState { current ->
            current.copy(notifications = current.notifications.filterNot { it.id == notificationId })
        }
    }

    fun onNotificationTapped(notificationId: String) {
        val targetNotification = _worldState.value.notifications.firstOrNull { it.id == notificationId }
            ?: return
        dismissNotification(notificationId)
        setShadeExpanded(false)
        setAppDrawerOpen(false)
        val destinationAppId = when {
            targetNotification.title == UNOPENED_PACK_NOTIFICATION_TITLE -> FakeOsGridDefaults.ID_APP_03
            targetNotification.sourceAppId != null -> targetNotification.sourceAppId
            else -> null
        }
        if (destinationAppId != null) {
            openAppWindow(
                appId = destinationAppId,
                slotMode = WindowSlotMode.Fullscreen,
            )
        }
    }

    fun clearNotifications() {
        updateWorldState { it.copy(notifications = emptyList()) }
    }

    // Transient UI flags stored strictly inside `SavedStateHandle <= 16,384` bytes
    fun setShadeExpanded(expanded: Boolean) {
        savedStateHandle[KEY_IS_SHADE_EXPANDED] = expanded
        updateWorldState { current ->
            current.copy(transientUi = current.transientUi.copy(isShadeExpanded = expanded))
        }
    }

    fun setAppDrawerOpen(open: Boolean) {
        savedStateHandle[KEY_IS_APP_DRAWER_OPEN] = open
        updateWorldState { current ->
            current.copy(transientUi = current.transientUi.copy(isAppDrawerOpen = open))
        }
    }

    fun setActiveSettingsTab(tabId: String) {
        val safeTab = capSettingsTabForBudget(tabId.trim().ifEmpty { TransientOsUiFlags.DEFAULT_SETTINGS_TAB })
        savedStateHandle[KEY_ACTIVE_SETTINGS_TAB] = safeTab
        updateWorldState { current ->
            current.copy(transientUi = current.transientUi.copy(activeSettingsTab = safeTab))
        }
    }

    fun estimateSavedStateBytes(): Int {
        var total = PARCEL_HEADER_OVERHEAD_BYTES
        for (key in savedStateHandle.keys()) {
            total += key.toByteArray(Charsets.UTF_8).size + 8
            val value: Any? = savedStateHandle[key]
            total += when (value) {
                null -> 4
                is Boolean -> 4
                is Int -> 4
                is Long -> 8
                is Float -> 4
                is String -> value.toByteArray(Charsets.UTF_8).size + 4
                else -> value.toString().toByteArray(Charsets.UTF_8).size + 16
            }
        }
        return total
    }

    // 5 Agnostic Cartridge / Minigame Host Hooks
    fun mountCartridge(
        cartridgeId: String,
        slotMode: WindowSlotMode = defaultSlotModeForPosture(_worldState.value.posture),
        callbacks: OsCartridgeHostCallbacks? = null,
    ) {
        val cleanId = cartridgeId.trim()
        if (cleanId.isEmpty()) return
        if (callbacks != null) {
            cartridgeCallbacks[cleanId] = callbacks
        }
        callbacks?.onMount(slotMode)
        updateWorldState { current ->
            val slot = CartridgeRuntimeSlot(
                cartridgeId = cleanId,
                slotMode = slotMode,
                phase = CartridgeLifecyclePhase.Mounted,
            )
            current.copy(cartridgeSlots = current.cartridgeSlots + (cleanId to slot))
        }
    }

    fun focusCartridge(cartridgeId: String, isFocused: Boolean) {
        val cleanId = cartridgeId.trim()
        val existing = _worldState.value.cartridgeSlots[cleanId] ?: return
        cartridgeCallbacks[cleanId]?.onFocusChanged(isFocused)
        val nextPhase = if (isFocused) CartridgeLifecyclePhase.Focused else CartridgeLifecyclePhase.Paused
        updateWorldState { current ->
            current.copy(
                cartridgeSlots = current.cartridgeSlots + (cleanId to existing.copy(phase = nextPhase))
            )
        }
    }

    fun pauseCartridge(cartridgeId: String) {
        val cleanId = cartridgeId.trim()
        val existing = _worldState.value.cartridgeSlots[cleanId] ?: return
        cartridgeCallbacks[cleanId]?.onPause()
        updateWorldState { current ->
            current.copy(
                cartridgeSlots = current.cartridgeSlots + (cleanId to existing.copy(phase = CartridgeLifecyclePhase.Paused))
            )
        }
    }

    fun resumeCartridge(cartridgeId: String) {
        val cleanId = cartridgeId.trim()
        val existing = _worldState.value.cartridgeSlots[cleanId] ?: return
        cartridgeCallbacks[cleanId]?.onResume()
        updateWorldState { current ->
            current.copy(
                cartridgeSlots = current.cartridgeSlots + (cleanId to existing.copy(phase = CartridgeLifecyclePhase.Resumed))
            )
        }
    }

    fun disposeCartridge(cartridgeId: String): String? {
        val cleanId = cartridgeId.trim()
        val existing = _worldState.value.cartridgeSlots[cleanId] ?: return null
        val snapshot = cartridgeCallbacks.remove(cleanId)?.onDispose()
        updateWorldState { current ->
            val disposedSlot = existing.copy(
                phase = CartridgeLifecyclePhase.Disposed,
                lastSnapshotPayload = snapshot,
            )
            val nextLock = if (current.inputFocusLock.ownerAppId == cleanId) {
                WindowInputFocusLock()
            } else {
                current.inputFocusLock
            }
            current.copy(
                cartridgeSlots = current.cartridgeSlots + (cleanId to disposedSlot),
                inputFocusLock = nextLock,
            )
        }
        return snapshot
    }

    fun stepFixedClock(frameDeltaSeconds: Float): Int {
        var executedTicks = 0
        updateWorldState { current ->
            val (nextClock, steps) = current.fixedTimestep.advance(frameDeltaSeconds)
            executedTicks = steps
            current.copy(fixedTimestep = nextClock)
        }
        return executedTicks
    }

    fun playCartridgeSound(sampleId: Int, volume: Float = 1f, rate: Float = 1f): Boolean {
        if (_worldState.value.isMuted) return false
        return soundBridge?.playSample(sampleId = sampleId, volume = volume, rate = rate) ?: false
    }

    fun acquireInputFocusLock(lock: WindowInputFocusLock) {
        updateWorldState { it.copy(inputFocusLock = lock) }
    }

    fun releaseInputFocusLock(ownerAppId: String) {
        val normalizedId = FakeOsGridDefaults.normalizeIconId(ownerAppId)
        updateWorldState { current ->
            if (current.inputFocusLock.ownerAppId == normalizedId ||
                current.inputFocusLock.ownerAppId == ownerAppId.trim()
            ) {
                current.copy(inputFocusLock = WindowInputFocusLock())
            } else {
                current
            }
        }
    }

    suspend fun setCartridgeFlag(key: String, value: String) {
        persistenceRepository.putCartridgeFlag(key = key, value = value)
        syncFromPersistence()
    }

    suspend fun removeCartridgeFlag(key: String) {
        persistenceRepository.removeCartridgeFlag(key = key)
        syncFromPersistence()
    }

    override fun onCleared() {
        soundBridge?.release()
        super.onCleared()
    }

    private fun syncFromPersistence() {
        val latest = persistenceRepository.state.value
        updateWorldState { current -> buildWorldState(base = current, persisted = latest) }
    }

    private inline fun updateWorldState(transform: (FakeOsWorldState) -> FakeOsWorldState) {
        val next = transform(_worldState.value)
        _worldState.value = next
        _telemetrySnapshot.value = next.toTelemetrySnapshot()
    }

    private fun buildWorldState(
        base: FakeOsWorldState,
        persisted: PersistedArgWorldState,
    ): FakeOsWorldState {
        val homeIcons = FakeOsGridDefaults.buildHomeGridIcons(
            movablePositions = persisted.gridPositions,
            unlockedCardsCount = persisted.unlockedCards.size,
            unopenedPackQueue = persisted.unopenedPackQueue,
        )
        val uiFolders = persisted.folders.map {
            HomeFolder(
                folderId = it.folderId,
                title = it.title,
                memberIconIds = it.memberIconIds,
                coordinate = it.coordinate,
            )
        }
        return base.copy(
            skinMode = persisted.skinMode,
            themePolarity = persisted.themePolarity,
            isMuted = persisted.isMuted,
            homeGridIcons = homeIcons,
            folders = uiFolders,
            unlockedCards = persisted.unlockedCards,
            unopenedPackQueue = persisted.unopenedPackQueue,
            sysMirrorDisclaimerAccepted = persisted.sysMirrorDisclaimerAccepted,
            cartridgeFlags = persisted.cartridgeFlags,
        )
    }

    private fun readTransientFlagsFromSavedState(): TransientOsUiFlags {
        val shade = savedStateHandle.get<Boolean>(KEY_IS_SHADE_EXPANDED) ?: false
        val drawer = savedStateHandle.get<Boolean>(KEY_IS_APP_DRAWER_OPEN) ?: false
        val rawTab = savedStateHandle.get<String>(KEY_ACTIVE_SETTINGS_TAB)
            ?: TransientOsUiFlags.DEFAULT_SETTINGS_TAB
        val cappedTab = capSettingsTabForBudget(rawTab)
        savedStateHandle[KEY_IS_SHADE_EXPANDED] = shade
        savedStateHandle[KEY_IS_APP_DRAWER_OPEN] = drawer
        savedStateHandle[KEY_ACTIVE_SETTINGS_TAB] = cappedTab
        return TransientOsUiFlags(
            isShadeExpanded = shade,
            isAppDrawerOpen = drawer,
            activeSettingsTab = cappedTab,
        )
    }

    private fun capSettingsTabForBudget(rawTab: String): String {
        val maxStringBytes = MAX_TRANSIENT_TAB_UTF8_BYTES
        val utf8 = rawTab.toByteArray(Charsets.UTF_8)
        if (utf8.size <= maxStringBytes) return rawTab
        return String(utf8, 0, maxStringBytes, Charsets.UTF_8)
    }

    private fun queryHasCustomApiKeyOverride(): Boolean {
        val stored = simPreferencesRepository?.loadState() ?: return false
        return stored.isValidated && !stored.apiKey.isNullOrBlank()
    }

    private fun defaultSlotModeForPosture(posture: DevicePosture): WindowSlotMode = when (posture) {
        DevicePosture.ExpandedDesktop -> WindowSlotMode.DesktopWindow()
        DevicePosture.CompactPhone,
        DevicePosture.MediumFoldFlat,
        DevicePosture.MediumTabletopHinge,
        -> WindowSlotMode.Fullscreen
    }

    private fun updateCartridgeSlotModes(
        cartridges: Map<String, CartridgeRuntimeSlot>,
        updates: Map<String, WindowSlotMode>,
    ): Map<String, CartridgeRuntimeSlot> {
        if (updates.isEmpty() || cartridges.isEmpty()) return cartridges
        val mutable = cartridges.toMutableMap()
        for ((appId, mode) in updates) {
            val existing = mutable[appId] ?: continue
            mutable[appId] = existing.copy(slotMode = mode)
        }
        return mutable
    }

    private fun sanitizeSlotMode(
        requested: WindowSlotMode,
        existingWindows: List<OsOpenWindow>,
    ): WindowSlotMode = when (requested) {
        is WindowSlotMode.DesktopWindow -> {
            val nextZ = if (requested.zIndex > 0) {
                requested.zIndex
            } else {
                val maxZ = existingWindows
                    .mapNotNull { (it.slotMode as? WindowSlotMode.DesktopWindow)?.zIndex }
                    .maxOrNull() ?: 0
                maxZ + 1
            }
            requested.copy(
                bounds = requested.bounds.clamped(),
                zIndex = nextZ,
            )
        }
        WindowSlotMode.Fullscreen,
        WindowSlotMode.SplitLeft,
        WindowSlotMode.SplitRight,
        -> requested
    }

    class Factory(
        private val persistenceRepository: ArgPersistenceRepository,
        private val simPreferencesRepository: SimPreferencesRepository? = null,
        private val soundBridge: CartridgeSoundBridge? = null,
        private val initialPosture: DevicePosture = DevicePosture.CompactPhone,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            val handle = extras.createSavedStateHandle()
            return FakeOsViewModel(
                persistenceRepository = persistenceRepository,
                savedStateHandle = handle,
                simPreferencesRepository = simPreferencesRepository,
                soundBridge = soundBridge,
                initialPosture = initialPosture,
            ) as T
        }
    }

    companion object {
        const val KEY_IS_SHADE_EXPANDED: String = "os_is_shade_expanded"
        const val KEY_IS_APP_DRAWER_OPEN: String = "os_is_app_drawer_open"
        const val KEY_ACTIVE_SETTINGS_TAB: String = "os_active_settings_tab"
        const val UNOPENED_PACK_NOTIFICATION_TITLE: String = "1 UNOPENED PACK"

        private const val PARCEL_HEADER_OVERHEAD_BYTES: Int = 256
        private const val MAX_TRANSIENT_TAB_UTF8_BYTES: Int = 4_096
    }
}
