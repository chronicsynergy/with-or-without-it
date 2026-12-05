package com.chronicsynergy.withorwithoutit

import com.chronicsynergy.withorwithoutit.data.PhoneShellJsonParser
import com.chronicsynergy.withorwithoutit.model.NetworkMode
import com.chronicsynergy.withorwithoutit.model.NotificationMode
import com.chronicsynergy.withorwithoutit.model.SlotState
import com.chronicsynergy.withorwithoutit.model.SoundDefault
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PhoneShellParserTest {

    private fun readCompiledPhoneShellAsset(): String {
        val candidates = listOf(
            File("src/main/assets/compiled/phone_shell.json"),
            File("app/src/main/assets/compiled/phone_shell.json"),
        )
        val file = candidates.firstOrNull { it.isFile }
            ?: error("Could not locate compiled phone_shell.json in ${File(".").absolutePath}")
        return file.readText(Charsets.UTF_8)
    }

    @Test
    fun `parses compiled phone_shell json top-level fields accurately`() {
        val config = PhoneShellJsonParser.parse(readCompiledPhoneShellAsset())

        assertEquals(1, config.schemaVersion)
        assertEquals(NetworkMode.MANDATORY_CLOUD_AI, config.network)
        assertEquals("18:18", config.clockDefault)
        assertEquals(NotificationMode.SILENT, config.notifications.mode)
        assertEquals(21, config.notifications.badgeCount)
        assertEquals(SoundDefault.ON, config.soundDefault)
    }

    @Test
    fun `maps slots 01 02 03 18 21 22 states icons and display labels accurately`() {
        val config = PhoneShellJsonParser.parse(readCompiledPhoneShellAsset())

        assertEquals(6, config.appSlots.size)
        val bySlot = config.appSlots.associateBy { it.slot }
        assertEquals(setOf("01", "02", "03", "18", "21", "22"), bySlot.keys)

        val slot01 = bySlot.getValue("01")
        assertEquals(1, slot01.slotNumber)
        assertEquals(SlotState.ACTIVE, slot01.state)
        assertEquals("app_01_end_reader", slot01.appId)
        assertNull(slot01.label)
        assertEquals("", slot01.displayLabel)
        assertEquals("dark_bubble", slot01.icon)

        val slot02 = bySlot.getValue("02")
        assertEquals(2, slot02.slotNumber)
        assertEquals(SlotState.ACTIVE, slot02.state)
        assertEquals("app_02_live_terminal", slot02.appId)
        assertEquals("SYS.MIRROR", slot02.label)
        assertEquals("SYS.MIRROR", slot02.displayLabel)
        assertEquals("terminal", slot02.icon)

        val slot03 = bySlot.getValue("03")
        assertEquals(3, slot03.slotNumber)
        assertEquals(SlotState.ACTIVE, slot03.state)
        assertEquals("app_03_stack", slot03.appId)
        assertEquals("STACK", slot03.label)
        assertEquals("STACK", slot03.displayLabel)
        assertEquals("stack", slot03.icon)

        val slot18 = bySlot.getValue("18")
        assertEquals(18, slot18.slotNumber)
        assertEquals(SlotState.LOCKED, slot18.state)
        assertNull(slot18.appId)
        assertNull(slot18.label)
        assertEquals("UPDATING...", slot18.displayLabel)
        assertEquals("locked", slot18.icon)

        val slot21 = bySlot.getValue("21")
        assertEquals(21, slot21.slotNumber)
        assertEquals(SlotState.LOCKED, slot21.state)
        assertNull(slot21.appId)
        assertNull(slot21.label)
        assertEquals("PENDING", slot21.displayLabel)
        assertEquals("locked", slot21.icon)

        val slot22 = bySlot.getValue("22")
        assertEquals(22, slot22.slotNumber)
        assertEquals(SlotState.GHOST, slot22.state)
        assertNull(slot22.appId)
        assertNull(slot22.label)
        assertEquals("", slot22.displayLabel)
        assertEquals("ghost", slot22.icon)
    }

    @Test
    fun `maps home grid positions so slot 22 lands in exact grid cell 22`() {
        val config = PhoneShellJsonParser.parse(readCompiledPhoneShellAsset())

        assertEquals(24, config.totalGridCells())
        val positions = config.slotsByPosition()
        assertTrue(positions.containsKey(1))
        assertTrue(positions.containsKey(2))
        assertTrue(positions.containsKey(3))
        assertTrue(positions.containsKey(18))
        assertTrue(positions.containsKey(21))
        assertTrue(positions.containsKey(22))
        assertNull(positions[4])
        assertNull(positions[17])
        assertNull(positions[24])
    }
}
