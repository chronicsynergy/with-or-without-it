package com.chronicsynergy.withorwithoutit.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PhoneShellConfig(
    @SerialName("schema_version")
    val schemaVersion: Int,
    @SerialName("network")
    val network: NetworkMode,
    @SerialName("clock_default")
    val clockDefault: String,
    @SerialName("notifications")
    val notifications: ShellNotifications,
    @SerialName("sound_default")
    val soundDefault: SoundDefault,
    @SerialName("app_slots")
    val appSlots: List<AppSlotConfig>,
) {
    fun totalGridCells(minCells: Int = 24, columns: Int = 4): Int {
        val maxSlot = appSlots.maxOfOrNull { it.slotNumber } ?: minCells
        val target = maxOf(minCells, maxSlot)
        val remainder = target % columns
        return if (remainder == 0) target else target + (columns - remainder)
    }

    fun slotsByPosition(): Map<Int, AppSlotConfig> =
        appSlots.associateBy { it.slotNumber }
}

@Serializable
enum class NetworkMode {
    @SerialName("mandatory_cloud_ai")
    MANDATORY_CLOUD_AI,

    @SerialName("optional_cloud_ai")
    OPTIONAL_CLOUD_AI,

    @SerialName("offline")
    OFFLINE,
}

@Serializable
data class ShellNotifications(
    @SerialName("mode")
    val mode: NotificationMode,
    @SerialName("badge_count")
    val badgeCount: Int,
)

@Serializable
enum class NotificationMode {
    @SerialName("silent")
    SILENT,

    @SerialName("on")
    ON,

    @SerialName("off")
    OFF,
}

@Serializable
enum class SoundDefault {
    @SerialName("on")
    ON,

    @SerialName("muted")
    MUTED,
}

@Serializable
data class AppSlotConfig(
    @SerialName("slot")
    val slot: String,
    @SerialName("slot_number")
    val slotNumber: Int,
    @SerialName("state")
    val state: SlotState,
    @SerialName("app_id")
    val appId: String? = null,
    @SerialName("label")
    val label: String? = null,
    @SerialName("icon")
    val icon: String,
) {
    val displayLabel: String
        get() = when {
            !label.isNullOrEmpty() -> label
            state == SlotState.LOCKED && slotNumber == 18 -> "UPDATING..."
            state == SlotState.LOCKED && slotNumber == 21 -> "PENDING"
            state == SlotState.LOCKED -> "LOCKED"
            else -> ""
        }
}

@Serializable
enum class SlotState {
    @SerialName("active")
    ACTIVE,

    @SerialName("locked")
    LOCKED,

    @SerialName("ghost")
    GHOST,
}
