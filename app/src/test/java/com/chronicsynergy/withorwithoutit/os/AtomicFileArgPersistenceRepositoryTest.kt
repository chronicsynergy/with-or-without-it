/**
 * Robolectric integration tests for `AtomicFileArgPersistenceRepository` (`ENG-OS-M1`).
 */
package com.chronicsynergy.withorwithoutit.os

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [37], application = Application::class)
class AtomicFileArgPersistenceRepositoryTest {

    private lateinit var context: Context
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        File(context.filesDir, AtomicFileArgPersistenceRepository.STATE_FILE_NAME).delete()
        File(context.filesDir, AtomicFileArgPersistenceRepository.CORRUPT_FILE_NAME).delete()
        File(context.filesDir, "${AtomicFileArgPersistenceRepository.STATE_FILE_NAME}.new").delete()
        File(context.filesDir, "${AtomicFileArgPersistenceRepository.STATE_FILE_NAME}.bak").delete()
    }

    @Test
    fun atomicFilePersistence_survivesRepositoryReinstantiationAcrossAllFields() = runTest(testDispatcher) {
        val repo1 = AtomicFileArgPersistenceRepository(context, ioDispatcher = testDispatcher)
        assertTrue(repo1.enqueuePackForCard("card_spades_02"))
        assertTrue(repo1.enqueuePackForCard("card_clubs_10"))
        assertEquals("card_spades_02", repo1.openNextPack())
        assertTrue(repo1.slotCardIntoBinder("card_spades_02"))

        repo1.setSysMirrorDisclaimerAccepted(true)
        repo1.setSkinMode(OsSkinMode.RetroWin95)
        repo1.setThemePolarity(OsThemePolarity.CustomOverride(seedArgb = 0xFF44AAFF.toInt()))
        repo1.setMuted(true)
        repo1.putCartridgeFlag("cartridge_04_high_score", "12800")

        val customPositions = FakeOsGridDefaults.defaultMovableCoordinates().toMutableMap().apply {
            put(FakeOsGridDefaults.ID_APP_01, GridCoordinate(column = 2, row = 2))
        }
        val customFolders = listOf(
            PersistedFolder(
                folderId = "folder_tools",
                title = "TOOLS",
                memberIconIds = listOf(FakeOsGridDefaults.ID_APP_02, FakeOsGridDefaults.ID_SIM_NETWORK),
                coordinate = GridCoordinate(column = 3, row = 1),
            )
        )
        repo1.updateHomeLayout(gridPositions = customPositions, folders = customFolders)

        // Re-instantiate from disk and verify 100% survival
        val repo2 = AtomicFileArgPersistenceRepository(context, ioDispatcher = testDispatcher)
        val restored = repo2.state.value

        assertEquals(setOf("card_spades_02"), restored.unlockedCards)
        assertEquals(listOf("card_clubs_10"), restored.unopenedPackQueue)
        assertTrue(restored.sysMirrorDisclaimerAccepted)
        assertEquals(OsSkinMode.RetroWin95, restored.skinMode)
        assertEquals(OsThemePolarity.CustomOverride(seedArgb = 0xFF44AAFF.toInt()), restored.themePolarity)
        assertTrue(restored.isMuted)
        assertEquals(mapOf("cartridge_04_high_score" to "12800"), restored.cartridgeFlags)
        assertEquals(GridCoordinate(column = 2, row = 2), restored.gridPositions[FakeOsGridDefaults.ID_APP_01])
        assertEquals(1, restored.folders.size)
        assertEquals("folder_tools", restored.folders.single().folderId)
    }

    @Test
    fun corruptJsonBytes_renamesPayloadToCorruptBackupAndResetsToDefaultsWithoutThrowing() = runTest(testDispatcher) {
        val stateFile = File(context.filesDir, AtomicFileArgPersistenceRepository.STATE_FILE_NAME)
        val corruptFile = File(context.filesDir, AtomicFileArgPersistenceRepository.CORRUPT_FILE_NAME)
        val corruptBytes = "{corrupt_json: [unclosed, invalid".toByteArray(Charsets.UTF_8)
        context.filesDir.mkdirs()
        stateFile.writeBytes(corruptBytes)

        val recoveredRepo = AtomicFileArgPersistenceRepository(context, ioDispatcher = testDispatcher)
        val recoveredState = recoveredRepo.state.value

        assertTrue("Expected os_arg_world_state.corrupt backup file to exist", corruptFile.isFile)
        assertArrayEquals(corruptBytes, corruptFile.readBytes())
        assertEquals(PersistedArgWorldState(), recoveredState)
    }

    @Test
    fun malformedUtf8BinaryBytes_quarantinedToCorruptFileAndSubsequentWritesSucceed() = runTest(testDispatcher) {
        val stateFile = File(context.filesDir, AtomicFileArgPersistenceRepository.STATE_FILE_NAME)
        val corruptFile = File(context.filesDir, AtomicFileArgPersistenceRepository.CORRUPT_FILE_NAME)
        val invalidUtf8 = byteArrayOf(0xFF.toByte(), 0xFE.toByte(), 0x00, 0x81.toByte())
        context.filesDir.mkdirs()
        stateFile.writeBytes(invalidUtf8)

        val repo = AtomicFileArgPersistenceRepository(context, ioDispatcher = testDispatcher)
        assertTrue(corruptFile.isFile)
        assertArrayEquals(invalidUtf8, corruptFile.readBytes())

        assertTrue(repo.enqueuePackForCard("card_diamonds_07"))
        val reloaded = AtomicFileArgPersistenceRepository(context, ioDispatcher = testDispatcher)
        assertEquals(listOf("card_diamonds_07"), reloaded.state.value.unopenedPackQueue)
    }

    @Test
    fun enqueuePackForCard_enforcesIdempotencyAcrossQueueOpenedPendingAndUnlockedBinder() = runTest(testDispatcher) {
        val repo = AtomicFileArgPersistenceRepository(context, ioDispatcher = testDispatcher)

        assertTrue(repo.enqueuePackForCard("card_spades_02"))
        assertFalse("Duplicate queue entry must be rejected", repo.enqueuePackForCard("card_spades_02"))
        assertEquals(listOf("card_spades_02"), repo.state.value.unopenedPackQueue)

        // Pop via openNextPack -> card is opened pending binder slotting; duplicate enqueue still rejected
        assertEquals("card_spades_02", repo.openNextPack())
        assertNull(repo.openNextPack())
        assertFalse(repo.enqueuePackForCard("card_spades_02"))

        // Slot into binder -> card is unlocked; duplicate slotting and duplicate enqueue both rejected
        assertTrue(repo.slotCardIntoBinder("card_spades_02"))
        assertFalse(repo.slotCardIntoBinder("card_spades_02"))
        assertFalse(repo.enqueuePackForCard("card_spades_02"))
        assertEquals(setOf("card_spades_02"), repo.state.value.unlockedCards)
        assertTrue(repo.state.value.unopenedPackQueue.isEmpty())
    }

    @Test
    fun enqueuePackForCard_enforces54CardCollectionCeiling() = runTest(testDispatcher) {
        val repo = AtomicFileArgPersistenceRepository(context, ioDispatcher = testDispatcher)
        for (index in 1..STACK_TOTAL_CARD_COUNT) {
            val id = "card_%02d".format(index)
            assertTrue("Expected card $id to enqueue within 54-card cap", repo.enqueuePackForCard(id))
        }
        assertFalse("55th card must be rejected by 54-card ceiling", repo.enqueuePackForCard("card_55_overflow"))
        assertEquals(STACK_TOTAL_CARD_COUNT, repo.state.value.unopenedPackQueue.size)
    }

    @Test
    fun sanitization_ignoresUnknownJsonKeysAndStripsInvalidBoltedOverridesOnLoad() = runTest(testDispatcher) {
        val stateFile = File(context.filesDir, AtomicFileArgPersistenceRepository.STATE_FILE_NAME)
        val boltedCell18 = GridCoordinate.fromSlotNumber(18)
        val rawJson = """
            {
              "unlockedCards": ["card_spades_02"],
              "unopenedPackQueue": ["card_spades_02", "card_hearts_03", "card_hearts_03"],
              "gridPositions": {
                "app_01": {"column": ${boltedCell18.column}, "row": ${boltedCell18.row}, "page": 0},
                "slot_18": {"column": 0, "row": 0, "page": 0}
              },
              "folders": [
                {
                  "folderId": "invalid_bolted_folder",
                  "title": "BAD",
                  "memberIconIds": ["app_01", "slot_21"],
                  "coordinate": {"column": 2, "row": 2, "page": 0}
                }
              ],
              "futureUnknownField": "ignored_cleanly"
            }
        """.trimIndent()
        context.filesDir.mkdirs()
        stateFile.writeText(rawJson, Charsets.UTF_8)

        val repo = AtomicFileArgPersistenceRepository(context, ioDispatcher = testDispatcher)
        val loaded = repo.state.value

        assertEquals(setOf("card_spades_02"), loaded.unlockedCards)
        assertEquals(listOf("card_hearts_03"), loaded.unopenedPackQueue)
        assertFalse(loaded.gridPositions.containsKey(FakeOsGridDefaults.ID_SLOT_18))
        assertEquals(GridCoordinate.fromSlotNumber(1), loaded.gridPositions[FakeOsGridDefaults.ID_APP_01])
        assertTrue(loaded.folders.isEmpty())
    }
}
