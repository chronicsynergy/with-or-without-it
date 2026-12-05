/**
 * Immutable & serializable `FakeOsWorldState` contracts for the three-tier adaptive Fake OS
 * (`ENG-OS-M1`, `INV-02`, `INV-03`, `INV-07`).
 *
 * Attribution:
 * - Jetpack Compose Runtime (`@Immutable`):
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/reference/kotlin/androidx/compose/runtime/Immutable`).
 * - Kotlinx Serialization (`@Serializable`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0
 *   (`https://github.com/Kotlin/kotlinx.serialization`).
 */
package com.chronicsynergy.withorwithoutit.os

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import java.util.Locale

const val STACK_TOTAL_CARD_COUNT: Int = 54
const val MAX_SAVED_STATE_HANDLE_BYTES: Int = 16_384

@Serializable
enum class DevicePosture {
    CompactPhone,
    MediumFoldFlat,
    MediumTabletopHinge,
    ExpandedDesktop,
}

@Serializable
enum class HingeOrientation {
    None,
    Vertical,
    Horizontal,
}

@Immutable
@Serializable
data class HingeBoundsPx(
    val left: Int = 0,
    val top: Int = 0,
    val right: Int = 0,
    val bottom: Int = 0,
) {
    val width: Int
        get() = (right - left).coerceAtLeast(0)

    val height: Int
        get() = (bottom - top).coerceAtLeast(0)

    val isEmpty: Boolean
        get() = width <= 0 && height <= 0

    fun inferredOrientation(): HingeOrientation = when {
        isEmpty -> HingeOrientation.None
        width >= height -> HingeOrientation.Horizontal
        else -> HingeOrientation.Vertical
    }

    companion object {
        val Empty: HingeBoundsPx = HingeBoundsPx()
    }
}

@Immutable
@Serializable
data class SuspendedSplitPair(
    val leftAppId: String,
    val rightAppId: String,
    val primaryAppId: String,
)

object FakeOsSplitDefaults {
    const val MIN_SPLIT_RATIO: Float = 0.30f
    const val MAX_SPLIT_RATIO: Float = 0.70f
    const val DEFAULT_SPLIT_RATIO: Float = 0.50f
    const val MEDIUM_UNFOLDED_COLUMNS: Int = 6
    const val MEDIUM_UNFOLDED_ROWS: Int = 4

    fun clampSplitRatio(ratio: Float): Float = ratio.coerceIn(MIN_SPLIT_RATIO, MAX_SPLIT_RATIO)
}

@Immutable
@Serializable
data class NormalizedWindowBounds(
    val x: Float = 0.08f,
    val y: Float = 0.08f,
    val width: Float = 0.68f,
    val height: Float = 0.74f,
) {
    fun clamped(): NormalizedWindowBounds {
        val safeWidth = width.coerceIn(MIN_NORMALIZED_DIMENSION, 1f)
        val safeHeight = height.coerceIn(MIN_NORMALIZED_DIMENSION, 1f)
        val safeX = x.coerceIn(0f, 1f - safeWidth)
        val safeY = y.coerceIn(0f, 1f - safeHeight)
        return NormalizedWindowBounds(
            x = safeX,
            y = safeY,
            width = safeWidth,
            height = safeHeight,
        )
    }

    companion object {
        const val MIN_NORMALIZED_DIMENSION: Float = 0.20f
    }
}

@Immutable
@Serializable
sealed interface WindowSlotMode {
    @Serializable
    data object Fullscreen : WindowSlotMode

    @Serializable
    data object SplitLeft : WindowSlotMode

    @Serializable
    data object SplitRight : WindowSlotMode

    @Immutable
    @Serializable
    data class DesktopWindow(
        val bounds: NormalizedWindowBounds = NormalizedWindowBounds(),
        val zIndex: Int = 0,
        val isMinimized: Boolean = false,
    ) : WindowSlotMode
}

@Immutable
@Serializable
data class OsOpenWindow(
    val appId: String,
    val slotMode: WindowSlotMode,
    val isFocused: Boolean = false,
)

@Serializable
enum class OsSkinMode {
    WhiteLightExpressive,
    RetroWin95,
}

@Immutable
@Serializable
sealed interface OsThemePolarity {
    @Serializable
    data object SystemDynamic : OsThemePolarity

    @Immutable
    @Serializable
    data class CustomOverride(
        val seedArgb: Int,
    ) : OsThemePolarity

    @Serializable
    data object ForceLight : OsThemePolarity

    @Serializable
    data object ForceDark : OsThemePolarity
}

@Immutable
@Serializable
data class ExpressiveTuningConfig(
    val spatialFastDamping: Float = 0.6f,
    val spatialDefaultDamping: Float = 0.8f,
    val spatialSlowDamping: Float = 0.8f,
    val effectsCriticalDamping: Float = 1.0f,
    val backdropBlurRadiusDp: Float = 24f,
    val pointerFieldIntensity: Float = 1.0f,
    val whiteLightIgnitionGain: Float = 1.0f,
)

@Immutable
@Serializable
data class GridCoordinate(
    val column: Int,
    val row: Int,
    val page: Int = 0,
) {
    fun isValid(
        columns: Int = FakeOsGridDefaults.DEFAULT_COLUMNS,
        rowsPerPage: Int = FakeOsGridDefaults.DEFAULT_ROWS,
    ): Boolean = page >= 0 && column in 0 until columns && row in 0 until rowsPerPage

    fun toSlotNumber(
        columns: Int = FakeOsGridDefaults.DEFAULT_COLUMNS,
        rowsPerPage: Int = FakeOsGridDefaults.DEFAULT_ROWS,
    ): Int = page * (columns * rowsPerPage) + row * columns + column + 1

    companion object {
        fun fromSlotNumber(
            slotNumber: Int,
            columns: Int = FakeOsGridDefaults.DEFAULT_COLUMNS,
            rowsPerPage: Int = FakeOsGridDefaults.DEFAULT_ROWS,
        ): GridCoordinate {
            require(slotNumber >= 1) { "slotNumber must be >= 1, got $slotNumber" }
            val zeroBased = slotNumber - 1
            val cellsPerPage = columns * rowsPerPage
            val page = zeroBased / cellsPerPage
            val inPage = zeroBased % cellsPerPage
            return GridCoordinate(
                column = inPage % columns,
                row = inPage / columns,
                page = page,
            )
        }
    }
}

@Immutable
@Serializable
data class PersistedFolder(
    val folderId: String,
    val title: String,
    val memberIconIds: List<String>,
    val coordinate: GridCoordinate,
)

@Immutable
@Serializable
data class HomeFolder(
    val folderId: String,
    val title: String,
    val memberIconIds: List<String>,
    val coordinate: GridCoordinate,
)

@Immutable
@Serializable
data class HomeGridIcon(
    val id: String,
    val defaultSlotNumber: Int,
    val label: String,
    val coordinate: GridCoordinate,
    val isMovable: Boolean,
    val isLocked: Boolean,
    val slotDescriptor: String = label,
    val counterText: String? = null,
    val hasUnopenedPackBadge: Boolean = false,
)

@Immutable
@Serializable
data class OsNotification(
    val id: String,
    val title: String,
    val body: String = "",
    val sourceAppId: String? = null,
    val timestampMillis: Long = 0L,
)

@Immutable
@Serializable
data class OsTelemetrySnapshot(
    val activeSkin: OsSkinMode,
    val polarity: OsThemePolarity,
    val posture: DevicePosture,
    val openAppIds: List<String>,
    val stackUnlockedCount: Int,
    val stackTotalCount: Int = STACK_TOTAL_CARD_COUNT,
    val unopenedPackCount: Int,
    val hasCustomApiKeyOverride: Boolean,
)

@Immutable
@Serializable
data class TransientOsUiFlags(
    val isShadeExpanded: Boolean = false,
    val isAppDrawerOpen: Boolean = false,
    val activeSettingsTab: String = DEFAULT_SETTINGS_TAB,
) {
    companion object {
        const val DEFAULT_SETTINGS_TAB: String = "sim_network"
    }
}

@Immutable
@Serializable
data class FakeOsWorldState(
    val posture: DevicePosture = DevicePosture.CompactPhone,
    val hingeAngleDegrees: Float = 180f,
    val hingeBoundsPx: HingeBoundsPx = HingeBoundsPx.Empty,
    val isHingeSeparating: Boolean = false,
    val hingeOrientation: HingeOrientation = HingeOrientation.None,
    val splitRatio: Float = FakeOsSplitDefaults.DEFAULT_SPLIT_RATIO,
    val suspendedSplitPair: SuspendedSplitPair? = null,
    val openWindows: List<OsOpenWindow> = emptyList(),
    val skinMode: OsSkinMode = OsSkinMode.WhiteLightExpressive,
    val themePolarity: OsThemePolarity = OsThemePolarity.SystemDynamic,
    val expressiveTuning: ExpressiveTuningConfig = ExpressiveTuningConfig(),
    val isMuted: Boolean = false,
    val homeGridIcons: Map<String, HomeGridIcon> = FakeOsGridDefaults.buildHomeGridIcons(),
    val folders: List<HomeFolder> = emptyList(),
    val notifications: List<OsNotification> = emptyList(),
    val unlockedCards: Set<String> = emptySet(),
    val unopenedPackQueue: List<String> = emptyList(),
    val sysMirrorDisclaimerAccepted: Boolean = false,
    val hasCustomApiKeyOverride: Boolean = false,
    val transientUi: TransientOsUiFlags = TransientOsUiFlags(),
    val cartridgeSlots: Map<String, CartridgeRuntimeSlot> = emptyMap(),
    val fixedTimestep: FixedTimestepState = FixedTimestepState(),
    val inputFocusLock: WindowInputFocusLock = WindowInputFocusLock(),
    val cartridgeFlags: Map<String, String> = emptyMap(),
    val boltedSlotFeedback: String? = null,
) {
    val stackCounterText: String
        get() = FakeOsGridDefaults.formatStackCounter(unlockedCards.size)

    fun toTelemetrySnapshot(): OsTelemetrySnapshot = OsTelemetrySnapshot(
        activeSkin = skinMode,
        polarity = themePolarity,
        posture = posture,
        openAppIds = openWindows
            .filterNot { (it.slotMode as? WindowSlotMode.DesktopWindow)?.isMinimized == true }
            .map { it.appId },
        stackUnlockedCount = unlockedCards.size.coerceAtMost(STACK_TOTAL_CARD_COUNT),
        stackTotalCount = STACK_TOTAL_CARD_COUNT,
        unopenedPackCount = unopenedPackQueue.size,
        hasCustomApiKeyOverride = hasCustomApiKeyOverride,
    )
}

object FakeOsGridDefaults {
    const val DEFAULT_COLUMNS: Int = 4
    const val DEFAULT_ROWS: Int = 6

    const val ID_APP_01: String = "app_01"
    const val ID_APP_02: String = "app_02"
    const val ID_APP_03: String = "app_03"
    const val ID_SIM_NETWORK: String = "os_sim_network"

    const val ID_SLOT_18: String = "slot_18"
    const val ID_SLOT_21: String = "slot_21"
    const val ID_SLOT_22: String = "slot_22"

    const val DESCRIPTOR_SLOT_18: String = "UPDATING..."
    const val DESCRIPTOR_SLOT_21: String = "PENDING"
    const val DESCRIPTOR_SLOT_22: String = "parity_corrupt"

    val MOVABLE_ICON_IDS: Set<String> = setOf(
        ID_APP_01,
        ID_APP_02,
        ID_APP_03,
        ID_SIM_NETWORK,
    )

    val BOLTED_SLOT_IDS: Set<String> = setOf(
        ID_SLOT_18,
        ID_SLOT_21,
        ID_SLOT_22,
    )

    val BOLTED_COORDINATES: Map<String, GridCoordinate> = mapOf(
        ID_SLOT_18 to GridCoordinate.fromSlotNumber(18),
        ID_SLOT_21 to GridCoordinate.fromSlotNumber(21),
        ID_SLOT_22 to GridCoordinate.fromSlotNumber(22),
    )

    private val BOLTED_COORDINATE_SET: Set<GridCoordinate> = BOLTED_COORDINATES.values.toSet()

    fun defaultMovableCoordinates(): Map<String, GridCoordinate> = mapOf(
        ID_APP_01 to GridCoordinate.fromSlotNumber(1),
        ID_APP_02 to GridCoordinate.fromSlotNumber(2),
        ID_APP_03 to GridCoordinate.fromSlotNumber(3),
        ID_SIM_NETWORK to GridCoordinate.fromSlotNumber(4),
    )

    fun normalizeIconId(rawId: String): String = when (rawId.trim()) {
        "1", "01", "app_01_end_reader", ID_APP_01 -> ID_APP_01
        "2", "02", "app_02_live_terminal", ID_APP_02 -> ID_APP_02
        "3", "03", "app_03_stack", ID_APP_03 -> ID_APP_03
        "4", "04", ID_SIM_NETWORK -> ID_SIM_NETWORK
        "18", ID_SLOT_18 -> ID_SLOT_18
        "21", ID_SLOT_21 -> ID_SLOT_21
        "22", ID_SLOT_22 -> ID_SLOT_22
        else -> rawId.trim()
    }

    fun isBoltedCoordinate(coordinate: GridCoordinate): Boolean =
        coordinate in BOLTED_COORDINATE_SET

    fun boltedDescriptorForId(rawId: String): String? = when (normalizeIconId(rawId)) {
        ID_SLOT_18 -> DESCRIPTOR_SLOT_18
        ID_SLOT_21 -> DESCRIPTOR_SLOT_21
        ID_SLOT_22 -> DESCRIPTOR_SLOT_22
        else -> null
    }

    fun boltedDescriptorForCoordinate(coordinate: GridCoordinate): String? {
        val boltedEntry = BOLTED_COORDINATES.entries.firstOrNull { it.value == coordinate }
            ?: return null
        return boltedDescriptorForId(boltedEntry.key)
    }

    fun isMovableUnlockedId(iconId: String): Boolean =
        normalizeIconId(iconId) in MOVABLE_ICON_IDS

    fun formatStackCounter(unlockedCount: Int): String =
        String.format(
            Locale.US,
            "%02d/%02d",
            unlockedCount.coerceIn(0, STACK_TOTAL_CARD_COUNT),
            STACK_TOTAL_CARD_COUNT,
        )

    fun sanitizeGridPositions(rawPositions: Map<String, GridCoordinate>): Map<String, GridCoordinate> {
        val merged = defaultMovableCoordinates().toMutableMap()
        val used = BOLTED_COORDINATE_SET.toMutableSet()

        for (id in listOf(ID_APP_01, ID_APP_02, ID_APP_03, ID_SIM_NETWORK)) {
            val candidate = rawPositions[id]
            if (candidate != null && candidate.isValid() && candidate !in used) {
                merged[id] = candidate
                used.add(candidate)
            } else {
                val fallback = merged.getValue(id)
                if (fallback !in used) {
                    used.add(fallback)
                } else {
                    val free = firstFreeCoordinate(used)
                    merged[id] = free
                    used.add(free)
                }
            }
        }
        return merged
    }

    fun sanitizeFolders(rawFolders: List<PersistedFolder>): List<PersistedFolder> {
        val claimedIcons = mutableSetOf<String>()
        val sanitized = mutableListOf<PersistedFolder>()
        for (folder in rawFolders) {
            if (!folder.coordinate.isValid() || isBoltedCoordinate(folder.coordinate)) continue
            val validMembers = folder.memberIconIds
                .map(::normalizeIconId)
                .distinct()
                .filter { it in MOVABLE_ICON_IDS && it !in claimedIcons }
            if (validMembers.size >= 2 && folder.folderId.isNotBlank()) {
                claimedIcons.addAll(validMembers)
                sanitized.add(
                    folder.copy(
                        folderId = folder.folderId.trim(),
                        memberIconIds = validMembers,
                    )
                )
            }
        }
        return sanitized
    }

    fun buildHomeGridIcons(
        movablePositions: Map<String, GridCoordinate> = defaultMovableCoordinates(),
        unlockedCardsCount: Int = 0,
        unopenedPackQueue: List<String> = emptyList(),
    ): Map<String, HomeGridIcon> {
        val safeMovable = sanitizeGridPositions(movablePositions)
        return linkedMapOf(
            ID_APP_01 to HomeGridIcon(
                id = ID_APP_01,
                defaultSlotNumber = 1,
                label = "",
                coordinate = safeMovable.getValue(ID_APP_01),
                isMovable = true,
                isLocked = false,
                slotDescriptor = "Micro App 01",
            ),
            ID_APP_02 to HomeGridIcon(
                id = ID_APP_02,
                defaultSlotNumber = 2,
                label = "SYS.MIRROR",
                coordinate = safeMovable.getValue(ID_APP_02),
                isMovable = true,
                isLocked = false,
                slotDescriptor = "SYS.MIRROR",
            ),
            ID_APP_03 to HomeGridIcon(
                id = ID_APP_03,
                defaultSlotNumber = 3,
                label = "STACK",
                coordinate = safeMovable.getValue(ID_APP_03),
                isMovable = true,
                isLocked = false,
                slotDescriptor = "STACK",
                counterText = formatStackCounter(unlockedCardsCount),
                hasUnopenedPackBadge = unopenedPackQueue.isNotEmpty(),
            ),
            ID_SIM_NETWORK to HomeGridIcon(
                id = ID_SIM_NETWORK,
                defaultSlotNumber = 4,
                label = "SIM & Network",
                coordinate = safeMovable.getValue(ID_SIM_NETWORK),
                isMovable = true,
                isLocked = false,
                slotDescriptor = "SIM & Network",
            ),
            ID_SLOT_18 to HomeGridIcon(
                id = ID_SLOT_18,
                defaultSlotNumber = 18,
                label = DESCRIPTOR_SLOT_18,
                coordinate = BOLTED_COORDINATES.getValue(ID_SLOT_18),
                isMovable = false,
                isLocked = true,
                slotDescriptor = DESCRIPTOR_SLOT_18,
            ),
            ID_SLOT_21 to HomeGridIcon(
                id = ID_SLOT_21,
                defaultSlotNumber = 21,
                label = DESCRIPTOR_SLOT_21,
                coordinate = BOLTED_COORDINATES.getValue(ID_SLOT_21),
                isMovable = false,
                isLocked = true,
                slotDescriptor = DESCRIPTOR_SLOT_21,
            ),
            ID_SLOT_22 to HomeGridIcon(
                id = ID_SLOT_22,
                defaultSlotNumber = 22,
                label = "",
                coordinate = BOLTED_COORDINATES.getValue(ID_SLOT_22),
                isMovable = false,
                isLocked = true,
                slotDescriptor = DESCRIPTOR_SLOT_22,
            ),
        )
    }

    private fun firstFreeCoordinate(occupied: Set<GridCoordinate>): GridCoordinate {
        for (slot in 1..(DEFAULT_COLUMNS * DEFAULT_ROWS)) {
            val candidate = GridCoordinate.fromSlotNumber(slot)
            if (candidate !in occupied) return candidate
        }
        return GridCoordinate(column = 0, row = 0, page = 1)
    }
}
