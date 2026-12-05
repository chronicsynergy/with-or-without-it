/**
 * Canonical `54`-card `STACK` (`Slot 03`) registry, `0%`-saturation achromatic greyscale tokens
 * (`#0A0A0C` -> `#141416` -> `#1C1C1E` -> `#8E8E93` -> `#FFFFFF`), and `sinscript.ttf` Private Use
 * Area (`U+E000`–`U+E07F`) transcoder (`ENG-M5`, `INV-02`, `INV-05`, `INV-06`).
 *
 * Attribution:
 * - Jetpack Compose Material 3 (`ColorScheme`, `darkColorScheme`) and UI Text (`AnnotatedString`,
 *   `SpanStyle`, `buildAnnotatedString`): Copyright (C) The Android Open Source Project,
 *   Apache License 2.0 (`https://developer.android.com/jetpack/compose`).
 * - Bundled offline first-party CAD typeface `sinscript.ttf` (`U+E000`–`U+E07F` PUA, `0` ASCII
 *   `U+0021`–`U+007E` glyph mappings) and `mono.ttf` (`DejaVu Sans Mono`):
 *   see `/THIRD_PARTY_NOTICES.md` Section 2.2 & Section 2.6.
 */
package com.chronicsynergy.withorwithoutit.stack

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.chronicsynergy.withorwithoutit.os.STACK_TOTAL_CARD_COUNT
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.SinscriptFontFamily
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/**
 * Hard-locked `0%`-saturation achromatic greyscale tokens for `STACK` (`INV-02`), immune to
 * `SystemDynamic`, `CustomOverride`, `ForceLight`, and `RetroWin95`.
 */
object StackAchromaticTokens {
    val ObsidianVoid: Color = Color(0xFF0A0A0C)
    val RecessedPocket: Color = Color(0xFF141416)
    val CardCharcoal: Color = Color(0xFF1C1C1E)
    val ElevatedGraphite: Color = Color(0xFF2C2C2E)
    val RimHairline: Color = Color(0xFF3A3A3C)
    val MutedPewter: Color = Color(0xFF636366)
    val NeutralSilver: Color = Color(0xFF8E8E93)
    val FoilHighlight: Color = Color(0xFFD1D1D6)
    val PureWhite: Color = Color(0xFFFFFFFF)

    val SilverSpecularBorderStops: List<Color> = listOf(
        PureWhite,
        FoilHighlight,
        NeutralSilver,
        RimHairline,
        FoilHighlight,
        PureWhite,
    )

    val StackAchromaticColorScheme: ColorScheme = darkColorScheme(
        primary = PureWhite,
        onPrimary = ObsidianVoid,
        primaryContainer = ElevatedGraphite,
        onPrimaryContainer = PureWhite,
        secondary = FoilHighlight,
        onSecondary = ObsidianVoid,
        secondaryContainer = CardCharcoal,
        onSecondaryContainer = FoilHighlight,
        tertiary = NeutralSilver,
        onTertiary = ObsidianVoid,
        background = ObsidianVoid,
        onBackground = PureWhite,
        surface = CardCharcoal,
        onSurface = PureWhite,
        surfaceVariant = RecessedPocket,
        onSurfaceVariant = NeutralSilver,
        outline = RimHairline,
        error = NeutralSilver,
        onError = ObsidianVoid,
    )

    fun isAchromaticGreyscaleArgb(argb: Int): Boolean {
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        return (max(r, max(g, b)) - min(r, min(g, b))) <= 6
    }
}

enum class StackSuitCategory(
    val idPrefix: String,
    val suitWordUppercase: String,
    val tabLabel: String,
    val expectedCount: Int,
) {
    SPADES(
        idPrefix = "spades",
        suitWordUppercase = "SPADES",
        tabLabel = "Spades [13]",
        expectedCount = 13,
    ),
    CLUBS(
        idPrefix = "clubs",
        suitWordUppercase = "CLUBS",
        tabLabel = "Clubs [13]",
        expectedCount = 13,
    ),
    DIAMONDS(
        idPrefix = "diamonds",
        suitWordUppercase = "DIAMONDS",
        tabLabel = "Diamonds [13]",
        expectedCount = 13,
    ),
    HEARTS(
        idPrefix = "hearts",
        suitWordUppercase = "HEARTS",
        tabLabel = "Hearts [13]",
        expectedCount = 13,
    ),
    EXTRAS(
        idPrefix = "joker",
        suitWordUppercase = "EXTRAS",
        tabLabel = "Extras [2]",
        expectedCount = 2,
    ),
}

@Immutable
data class StackCardSpec(
    val id: String,
    val binderNumber: Int,
    val suit: StackSuitCategory,
    val rank: Int,
    val rankIndexGlyphChar: Char,
    val sinscriptSlotSpanAscii: String,
    val sinscriptTitleSpanAscii: String,
) {
    val isJoker: Boolean
        get() = suit == StackSuitCategory.EXTRAS

    val isAceOfSpades: Boolean
        get() = suit == StackSuitCategory.SPADES && rank == 1

    val pocketIndexTwoDigitAscii: String
        get() = String.format(Locale.US, "%02d", binderNumber)

    val pocketIndexSinscriptPua: String
        get() = transcodeAsciiToSinscriptPua(pocketIndexTwoDigitAscii)

    val sinscriptSlotSpanPua: String
        get() = transcodeAsciiToSinscriptPua(sinscriptSlotSpanAscii)

    val sinscriptTitleSpanPua: String
        get() = transcodeAsciiToSinscriptPua(sinscriptTitleSpanAscii)
}

object StackCardRegistry {
    const val SINSCRIPT_PUA_OFFSET: Int = 0xE000
    const val THREE_BY_THREE_PAGE_SIZE: Int = 9
    const val THREE_BY_THREE_PAGE_COUNT: Int = STACK_TOTAL_CARD_COUNT / THREE_BY_THREE_PAGE_SIZE
    const val CARD_SPADES_02_ID: String = "card_spades_02"
    const val BULLET_SEPARATOR_CHAR: Char = '\u2022'

    private val RANK_WORDS: Map<Int, String> = mapOf(
        1 to "ACE",
        2 to "TWO",
        3 to "THREE",
        4 to "FOUR",
        5 to "FIVE",
        6 to "SIX",
        7 to "SEVEN",
        8 to "EIGHT",
        9 to "NINE",
        10 to "TEN",
        11 to "JACK",
        12 to "QUEEN",
        13 to "KING",
    )

    private val RANK_INDEX_CHARS: Map<Int, Char> = mapOf(
        1 to 'A',
        2 to '2',
        3 to '3',
        4 to '4',
        5 to '5',
        6 to '6',
        7 to '7',
        8 to '8',
        9 to '9',
        10 to '0',
        11 to 'J',
        12 to 'Q',
        13 to 'K',
    )

    val ALL_CARDS: List<StackCardSpec> = buildList(STACK_TOTAL_CARD_COUNT) {
        var slot = 1
        val standardSuits = listOf(
            StackSuitCategory.SPADES,
            StackSuitCategory.CLUBS,
            StackSuitCategory.DIAMONDS,
            StackSuitCategory.HEARTS,
        )
        for (suit in standardSuits) {
            for (rank in 1..13) {
                val id = String.format(Locale.US, "card_%s_%02d", suit.idPrefix, rank)
                val rankWord = RANK_WORDS.getValue(rank)
                val indexChar = RANK_INDEX_CHARS.getValue(rank)
                add(
                    StackCardSpec(
                        id = id,
                        binderNumber = slot,
                        suit = suit,
                        rank = rank,
                        rankIndexGlyphChar = indexChar,
                        sinscriptSlotSpanAscii = String.format(Locale.US, "/ %02d %02d", slot, STACK_TOTAL_CARD_COUNT),
                        sinscriptTitleSpanAscii = "OF ${suit.suitWordUppercase} $rankWord",
                    )
                )
                slot += 1
            }
        }
        add(
            StackCardSpec(
                id = "card_joker_01",
                binderNumber = slot,
                suit = StackSuitCategory.EXTRAS,
                rank = 14,
                rankIndexGlyphChar = 'J',
                sinscriptSlotSpanAscii = String.format(Locale.US, "/ %02d %02d", slot, STACK_TOTAL_CARD_COUNT),
                sinscriptTitleSpanAscii = "JOKER ONE",
            )
        )
        slot += 1
        add(
            StackCardSpec(
                id = "card_joker_02",
                binderNumber = slot,
                suit = StackSuitCategory.EXTRAS,
                rank = 15,
                rankIndexGlyphChar = 'J',
                sinscriptSlotSpanAscii = String.format(Locale.US, "/ %02d %02d", slot, STACK_TOTAL_CARD_COUNT),
                sinscriptTitleSpanAscii = "JOKER TWO",
            )
        )
    }

    private val CARDS_BY_ID: Map<String, StackCardSpec> = ALL_CARDS.associateBy { it.id }

    private val CARDS_BY_SUIT: Map<StackSuitCategory, List<StackCardSpec>> =
        StackSuitCategory.entries.associateWith { suit -> ALL_CARDS.filter { it.suit == suit } }

    fun cardById(cardId: String): StackCardSpec? = CARDS_BY_ID[cardId.trim()]

    fun cardsForSuit(suit: StackSuitCategory): List<StackCardSpec> = CARDS_BY_SUIT.getValue(suit)

    fun cardsForThreeByThreePage(pageIndex: Int): List<StackCardSpec> {
        val clampedPage = pageIndex.coerceIn(0, THREE_BY_THREE_PAGE_COUNT - 1)
        val start = clampedPage * THREE_BY_THREE_PAGE_SIZE
        val endExclusive = (start + THREE_BY_THREE_PAGE_SIZE).coerceAtMost(ALL_CARDS.size)
        return ALL_CARDS.subList(start, endExclusive)
    }
}

/**
 * Transcodes printable ASCII (`0x20`–`0x7E`, normalizing `a`–`z` to `A`–`Z`) strictly into
 * `sinscript.ttf`'s Private Use Area range `U+E000`–`U+E07F` (mapping space `0x20` to `U+E020`)
 * so `0` printable ASCII `U+0021`–`U+007E` characters appear in rendered text or semantics trees.
 */
fun transcodeAsciiToSinscriptPua(ascii: String): String {
    require(ascii.isNotEmpty()) { "Sinscript PUA transcoding requires non-empty ASCII input." }
    val out = StringBuilder(ascii.length)
    for (ch in ascii) {
        val upper = ch.uppercaseChar()
        val code = upper.code
        require(code in 0x20..0x7E) {
            "Unsupported character U+${code.toString(16).uppercase(Locale.US)} for Sinscript PUA transcoding."
        }
        out.append((StackCardRegistry.SINSCRIPT_PUA_OFFSET + code).toChar())
    }
    return out.toString()
}

/**
 * Builds the `3D` Card Inspection bottom greyscale glass pill containing `2` `sinscript.ttf` PUA
 * spans separated by `•` (`U+2022`), matching `<PUA: / 02 54> • <PUA: OF SPADES TWO>`.
 */
fun buildInspectionSinscriptPillAnnotatedString(card: StackCardSpec): AnnotatedString =
    buildAnnotatedString {
        withStyle(
            SpanStyle(
                fontFamily = SinscriptFontFamily,
                color = StackAchromaticTokens.FoilHighlight,
            )
        ) {
            append(card.sinscriptSlotSpanPua)
        }
        withStyle(
            SpanStyle(
                fontFamily = AppFontFamilies.Mono,
                color = StackAchromaticTokens.NeutralSilver,
            )
        ) {
            append(" ${StackCardRegistry.BULLET_SEPARATOR_CHAR} ")
        }
        withStyle(
            SpanStyle(
                fontFamily = SinscriptFontFamily,
                color = StackAchromaticTokens.PureWhite,
            )
        ) {
            append(card.sinscriptTitleSpanPua)
        }
    }
