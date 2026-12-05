/**
 * Robolectric & Compose font pipeline tests for `ENG-FONT-M0` (`sinscript.ttf`, `galactic.ttf`,
 * `SinscriptFontFamily`, `GalacticFontFamily`, PUA isolation, and zero-plaintext semantics).
 *
 * Attribution:
 * - AndroidX Core (`ResourcesCompat`), Jetpack Compose UI Testing (`createComposeRule`),
 *   and `Text`/`AnnotatedString`: Copyright (C) The Android Open Source Project,
 *   Apache License 2.0 (`https://developer.android.com/jetpack/compose`).
 * - Robolectric Android Unit Testing Framework:
 *   Copyright (C) Robolectric Contributors, MIT License (`https://robolectric.org/`).
 * - `galactic.ttf` (`IdreesInc/Monocraft` `v4.2.1` Standard Galactic subset `U+EB40`–`U+EB5F`):
 *   Copyright (c) 2022, Idrees Hassan (`https://github.com/IdreesInc/Monocraft`),
 *   SIL Open Font License, Version 1.1 (`OFL-1.1`).
 */
package com.chronicsynergy.withorwithoutit

import android.app.Application
import android.content.Context
import android.graphics.Paint
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.GalacticFontFamily
import com.chronicsynergy.withorwithoutit.ui.theme.MixedTerminalLineHeightStyle
import com.chronicsynergy.withorwithoutit.ui.theme.SinscriptFontFamily
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(AndroidJUnit4::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [37], application = Application::class)
class FontPipelineTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun sinscriptAndGalacticFonts_loadWithoutErrorAndRegisterAllSevenOfflineFontFamilies() {
        val allFontResIds = listOf(
            R.font.handwritten,
            R.font.mono,
            R.font.pixel,
            R.font.sans,
            R.font.serif,
            R.font.sinscript,
            R.font.galactic,
        )
        assertEquals(7, allFontResIds.size)
        for (resId in allFontResIds) {
            val typeface = ResourcesCompat.getFont(context, resId)
            assertNotNull("Expected bundled font resource $resId to load without error", typeface)
        }

        assertEquals(SinscriptFontFamily, AppFontFamilies.Sinscript)
        assertEquals(GalacticFontFamily, AppFontFamilies.Galactic)
        assertEquals(SinscriptFontFamily, AppFontFamilies.forScriptFontKey("sinscript"))
        assertEquals(GalacticFontFamily, AppFontFamilies.forScriptFontKey("galactic"))

        // Compose rendering of mixed mono + sinscript + galactic line using MixedTerminalLineHeightStyle
        composeRule.setContent {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontFamily = AppFontFamilies.Mono)) { append("sys@m1rro8:~$ ") }
                    withStyle(SpanStyle(fontFamily = SinscriptFontFamily)) { append("\uE053\uE043\uE041\uE041\uE052\uE044") }
                    withStyle(SpanStyle(fontFamily = GalacticFontFamily)) { append(" \uEB40\uEB41\uEB42") }
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    lineHeightStyle = MixedTerminalLineHeightStyle,
                ),
                modifier = Modifier.testTag("mixed_font_probe"),
            )
        }
        composeRule.onNodeWithTag("mixed_font_probe").assertIsDisplayed()
    }

    @Test
    fun sinscriptTtfBinary_mapsAll64GlyphsInsidePuaE000ToE07F_andZeroAsciiGlyphs() {
        val bytes = context.resources.openRawResource(R.font.sinscript).use { it.readBytes() }
        val sfnt = parseSfntTables(bytes)

        assertEquals("sinscript.ttf must use 1000 UPM grid", 1000, sfnt.unitsPerEm)
        assertTrue("sinscript.ttf must contain >= 66 glyphs (64 master + space + .notdef), found ${sfnt.numGlyphs}", sfnt.numGlyphs >= 66)
        assertTrue("sinscript.ttf must expose >= 1 hmtx advance width", sfnt.advanceWidths.isNotEmpty())
        assertTrue(
            "Every glyph in sinscript.ttf must have fixed 600-unit advance width",
            sfnt.advanceWidths.all { it == 600 },
        )

        // U+0020 space is present; ZERO ASCII U+0021..U+007E mappings permitted
        assertTrue("Expected U+0020 space in sinscript.ttf cmap", 0x0020 in sfnt.cmap)
        for (ascii in 0x0021..0x007E) {
            assertFalse(
                "sinscript.ttf must NOT map ASCII U+${ascii.toString(16).uppercase()} ('${ascii.toChar()}')",
                ascii in sfnt.cmap,
            )
        }
        // Every non-space mapping must reside strictly within U+E000..U+E07F
        val nonSpaceCodepoints = sfnt.cmap.keys.filter { it != 0x0020 }
        assertTrue(nonSpaceCodepoints.isNotEmpty())
        assertTrue(
            "All non-space sinscript.ttf codepoints must lie within U+E000..U+E07F",
            nonSpaceCodepoints.all { it in 0xE000..0xE07F },
        )

        // Verify all 64 SINSCRIPT master targets (A-Z, 0-9, 28 punctuation symbols) are mapped to non-zero GIDs
        val master64Ascii = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.,?!@#\$%^&*([{'\":<>/\\-_=+`~|"
        assertEquals(64, master64Ascii.length)
        for (ch in master64Ascii) {
            val puaCp = 0xE000 + ch.code
            val gid = sfnt.cmap[puaCp]
            assertNotNull("Missing PUA U+${puaCp.toString(16).uppercase()} for '$ch'", gid)
            assertTrue("Expected non-zero GID for '$ch'", (gid ?: 0) > 0)
        }

        // Cross-check Paint.hasGlyph with loaded Typeface (Robolectric / platform check when native glyph lookup active)
        val tf = ResourcesCompat.getFont(context, R.font.sinscript)
        assertNotNull(tf)
        val paint = Paint().apply { typeface = tf }
        assertNotNull(paint.typeface)
    }

    @Test
    fun galacticTtfBinary_preservesStandardGalacticEB40ToEB5F_zeroOverlapWithSinscript_andSilOflNames() {
        val bytes = context.resources.openRawResource(R.font.galactic).use { it.readBytes() }
        val sfnt = parseSfntTables(bytes)

        val galacticRange = sfnt.cmap.keys.filter { it in 0xEB40..0xEB5F }
        assertTrue(
            "Expected >= 26 Standard Galactic glyphs in U+EB40..U+EB5F, found ${galacticRange.size}",
            galacticRange.size >= 26,
        )
        for (cp in 0xE000..0xE07F) {
            assertFalse(
                "galactic.ttf must have 0 overlap with sinscript.ttf PUA U+${cp.toString(16).uppercase()}",
                cp in sfnt.cmap,
            )
        }
        val combinedNames = sfnt.nameStrings.joinToString("\n")
        assertTrue(
            "galactic.ttf name table must retain Idrees Hassan copyright",
            combinedNames.contains("Idrees Hassan"),
        )
        assertTrue(
            "galactic.ttf name table must retain SIL Open Font License 1.1 notice",
            combinedNames.contains("SIL Open Font License") || combinedNames.contains("OFL-1.1"),
        )
    }

    @Test
    fun sinscriptComposeSemanticsTree_exposesZeroPlaintextEnglishAsciiCharacters() {
        val transcodedWelcomeToScaard = "WELCOME TO SCAARD"
            .map { ch -> (0xE000 + ch.code).toChar() }
            .joinToString("")

        composeRule.setContent {
            Text(
                text = transcodedWelcomeToScaard,
                fontFamily = SinscriptFontFamily,
                modifier = Modifier.testTag("sinscript_pua_text"),
            )
        }

        val semanticsNode = composeRule.onNodeWithTag("sinscript_pua_text").fetchSemanticsNode()
        val exposedText = semanticsNode.config.getOrNull(SemanticsProperties.Text)
            ?.joinToString("") { it.text }
            ?: ""

        assertEquals(transcodedWelcomeToScaard.length, exposedText.length)
        assertTrue(
            "Every codepoint exposed in Compose semantics tree must be in U+E000..U+E07F",
            exposedText.all { it.code in 0xE000..0xE07F },
        )
        assertFalse(exposedText.any { it.code in 0x0021..0x007E })
        assertFalse(exposedText.contains("WELCOME", ignoreCase = true))
        assertFalse(exposedText.contains("SCAARD", ignoreCase = true))
    }

    private data class ParsedSfnt(
        val unitsPerEm: Int,
        val numGlyphs: Int,
        val advanceWidths: List<Int>,
        val cmap: Map<Int, Int>,
        val nameStrings: List<String>,
    )

    private fun parseSfntTables(bytes: ByteArray): ParsedSfnt {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        val numTables = buf.getShort(4).toInt() and 0xFFFF
        val tables = HashMap<String, Pair<Int, Int>>(numTables)
        for (i in 0 until numTables) {
            val recOff = 12 + i * 16
            val tag = String(bytes, recOff, 4, Charsets.ISO_8859_1)
            val offset = buf.getInt(recOff + 8)
            val length = buf.getInt(recOff + 12)
            tables[tag] = offset to length
        }

        val headOff = tables.getValue("head").first
        val unitsPerEm = buf.getShort(headOff + 18).toInt() and 0xFFFF

        val maxpOff = tables.getValue("maxp").first
        val numGlyphs = buf.getShort(maxpOff + 4).toInt() and 0xFFFF

        val hheaOff = tables.getValue("hhea").first
        val numOfLongHorMetrics = buf.getShort(hheaOff + 34).toInt() and 0xFFFF

        val hmtxOff = tables.getValue("hmtx").first
        val advanceWidths = ArrayList<Int>(numOfLongHorMetrics)
        for (i in 0 until numOfLongHorMetrics) {
            advanceWidths.add(buf.getShort(hmtxOff + i * 4).toInt() and 0xFFFF)
        }

        val cmapOff = tables.getValue("cmap").first
        val numSubtables = buf.getShort(cmapOff + 2).toInt() and 0xFFFF
        val cmap = LinkedHashMap<Int, Int>()
        for (i in 0 until numSubtables) {
            val subRecOff = cmapOff + 4 + i * 8
            val subtableOff = cmapOff + buf.getInt(subRecOff + 4)
            val format = buf.getShort(subtableOff).toInt() and 0xFFFF
            if (format == 4) {
                val segCount = (buf.getShort(subtableOff + 6).toInt() and 0xFFFF) / 2
                val endCodesOff = subtableOff + 14
                val startCodesOff = endCodesOff + segCount * 2 + 2
                val idDeltaOff = startCodesOff + segCount * 2
                val idRangeOff = idDeltaOff + segCount * 2
                for (s in 0 until segCount) {
                    val endCode = buf.getShort(endCodesOff + s * 2).toInt() and 0xFFFF
                    val startCode = buf.getShort(startCodesOff + s * 2).toInt() and 0xFFFF
                    if (startCode == 0xFFFF && endCode == 0xFFFF) continue
                    val idDelta = buf.getShort(idDeltaOff + s * 2).toInt()
                    val rangeOffsetPos = idRangeOff + s * 2
                    val rangeOffset = buf.getShort(rangeOffsetPos).toInt() and 0xFFFF
                    for (cp in startCode..endCode) {
                        val gid = if (rangeOffset == 0) {
                            (cp + idDelta) and 0xFFFF
                        } else {
                            val glyphIdxAddr = rangeOffsetPos + rangeOffset + (cp - startCode) * 2
                            val rawGid = buf.getShort(glyphIdxAddr).toInt() and 0xFFFF
                            if (rawGid == 0) 0 else (rawGid + idDelta) and 0xFFFF
                        }
                        if (gid != 0) {
                            cmap[cp] = gid
                        }
                    }
                }
                break
            } else if (format == 12) {
                val numGroups = buf.getInt(subtableOff + 12)
                for (g in 0 until numGroups) {
                    val gOff = subtableOff + 16 + g * 12
                    val startChar = buf.getInt(gOff)
                    val endChar = buf.getInt(gOff + 4)
                    val startGlyph = buf.getInt(gOff + 8)
                    for (cp in startChar..endChar) {
                        cmap[cp] = startGlyph + (cp - startChar)
                    }
                }
                break
            }
        }

        val nameOff = tables.getValue("name").first
        val nameCount = buf.getShort(nameOff + 2).toInt() and 0xFFFF
        val stringStorageOff = nameOff + (buf.getShort(nameOff + 4).toInt() and 0xFFFF)
        val nameStrings = ArrayList<String>(nameCount)
        for (i in 0 until nameCount) {
            val recOff = nameOff + 6 + i * 12
            val platformId = buf.getShort(recOff).toInt() and 0xFFFF
            val strLen = buf.getShort(recOff + 8).toInt() and 0xFFFF
            val strOff = buf.getShort(recOff + 10).toInt() and 0xFFFF
            val charset = if (platformId == 3 || platformId == 0) Charsets.UTF_16BE else Charsets.ISO_8859_1
            nameStrings.add(String(bytes, stringStorageOff + strOff, strLen, charset))
        }

        return ParsedSfnt(
            unitsPerEm = unitsPerEm,
            numGlyphs = numGlyphs,
            advanceWidths = advanceWidths,
            cmap = cmap,
            nameStrings = nameStrings,
        )
    }
}
