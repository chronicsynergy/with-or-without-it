/**
 * Compiled `APP_01_END_READER.txt` (`compiled/app_01_end_reader.json`) and `01_SPEAKERS.txt`
 * (`compiled/speakers.json`) data models and JSON asset parser (`ENG-M4`, `INV-01`, `INV-02`,
 * `INV-05`, `INV-06`).
 *
 * Zero narrative prose is hardcoded in Kotlin; `100%` of reader blocks, speaker styling, inline
 * spans (`bend`, `pronoun`, `pry`, `anim`, `size`, `sinscript`, `omit`), and pacing/haptic cues
 * are loaded from compiled offline JSON bundles.
 *
 * Attribution:
 * - JetBrains Kotlinx Serialization JSON (`org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0
 *   (`https://github.com/Kotlin/kotlinx.serialization`).
 * - Android Platform `android.content.res.AssetManager` & Jetpack Compose `@Immutable`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose`).
 * - Bundled offline fonts (`serif.ttf`, `sans.ttf`, `mono.ttf`, `pixel.ttf`, `handwritten.ttf`,
 *   `sinscript.ttf`, `galactic.ttf`): see `/THIRD_PARTY_NOTICES.md` Section 2.
 */
package com.chronicsynergy.withorwithoutit.reader

import android.content.res.AssetManager
import androidx.compose.runtime.Immutable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.util.Locale

@Immutable
data class ReaderSpeakerSpec(
    val id: String,
    val name: String? = null,
    val colorHex: String = "#E6E6E6",
    val colorArgb: Int = DEFAULT_SPEAKER_COLOR_ARGB,
    val fontKey: String = "serif",
    val sizeKey: String = "normal",
    val alignKey: String = "left",
    val speedKey: String = "measured",
) {
    fun millisPerChar(): Long = when (speedKey.lowercase(Locale.US)) {
        "instant" -> 0L
        "frantic" -> 12L
        "fast" -> 20L
        "measured" -> 32L
        "slow" -> 52L
        else -> 32L
    }

    companion object {
        const val DEFAULT_SPEAKER_COLOR_ARGB: Int = 0xFFE6E6E6.toInt()

        val Fallback: ReaderSpeakerSpec = ReaderSpeakerSpec(
            id = "Speaker_Fallback",
            name = null,
            colorHex = "#E6E6E6",
            colorArgb = DEFAULT_SPEAKER_COLOR_ARGB,
            fontKey = "serif",
            sizeKey = "normal",
            alignKey = "left",
            speedKey = "measured",
        )
    }
}

@Immutable
sealed interface ReaderSpan {
    val charCount: Int

    @Immutable
    data class PlainText(val text: String) : ReaderSpan {
        override val charCount: Int get() = text.length
    }

    @Immutable
    data class SinscriptPua(val puaText: String) : ReaderSpan {
        override val charCount: Int get() = puaText.length
    }

    @Immutable
    data class Bend(
        val primary: String,
        val secondary: String,
    ) : ReaderSpan {
        override val charCount: Int get() = maxOf(primary.length, secondary.length).coerceAtLeast(1)
    }

    @Immutable
    data class Pronoun(
        val options: List<String>,
    ) : ReaderSpan {
        override val charCount: Int get() = (options.maxOfOrNull { it.length } ?: 1).coerceAtLeast(1)
    }

    @Immutable
    data class Pry(
        val surface: String,
        val hidden: String,
    ) : ReaderSpan {
        override val charCount: Int get() = surface.length.coerceAtLeast(1)
    }

    @Immutable
    data class Anim(
        val effect: String,
        val text: String,
    ) : ReaderSpan {
        override val charCount: Int get() = text.length
    }

    @Immutable
    data class Sized(
        val sizeKey: String,
        val text: String,
    ) : ReaderSpan {
        override val charCount: Int get() = text.length
    }

    @Immutable
    data class OmitScramble(
        val length: Int,
    ) : ReaderSpan {
        override val charCount: Int get() = length.coerceAtLeast(1)
    }

    @Immutable
    data class OmitRedact(
        val length: Int,
    ) : ReaderSpan {
        override val charCount: Int get() = length.coerceAtLeast(1)
    }

    @Immutable
    data class OmitStrike(
        val text: String,
    ) : ReaderSpan {
        override val charCount: Int get() = text.length
    }

    @Immutable
    data class OmitBackspace(
        val erased: String,
        val kept: String,
    ) : ReaderSpan {
        override val charCount: Int get() = maxOf(erased.length, kept.length).coerceAtLeast(1)
    }

    @Immutable
    data class OmitSystem(
        val label: String,
    ) : ReaderSpan {
        override val charCount: Int get() = label.length
    }
}

@Immutable
data class ReaderUtterance(
    val speakerId: String,
    val spans: List<ReaderSpan>,
    val layoutMode: String = "stream",
    val sourceLine: Int = 0,
) {
    val totalCharCount: Int = spans.sumOf { it.charCount }.coerceAtLeast(1)
}

@Immutable
data class ReaderClashColumn(
    val index: Int,
    val utterances: List<ReaderUtterance>,
) {
    val totalCharCount: Int = utterances.sumOf { it.totalCharCount }.coerceAtLeast(1)
}

@Immutable
sealed interface ReaderBlockContent {
    @Immutable
    data class Single(val utterance: ReaderUtterance) : ReaderBlockContent

    @Immutable
    data class Clash(
        val columnCount: Int,
        val columns: List<ReaderClashColumn>,
    ) : ReaderBlockContent
}

@Immutable
data class ReaderBeatBlock(
    val blockIndex: Int,
    val sourceLine: Int,
    val content: ReaderBlockContent,
    val spaceBefore: String? = null,
    val pauseBeforeMs: Long = 0L,
    val interruptAfterMs: Long = 0L,
    val requireTapBefore: Boolean = false,
    val prePauseHapticCues: List<String> = emptyList(),
    val postPauseHapticCues: List<String> = emptyList(),
    val prePauseSoundCues: List<String> = emptyList(),
    val postPauseSoundCues: List<String> = emptyList(),
    val screenEffectBefore: String? = null,
    val screenEffectAfter: String? = null,
    val clockCue: String? = null,
    val timestampLabel: String? = null,
) {
    val totalCharCount: Int = when (content) {
        is ReaderBlockContent.Single -> content.utterance.totalCharCount
        is ReaderBlockContent.Clash -> content.columns.maxOfOrNull { it.totalCharCount } ?: 1
    }

    val primarySpeakerId: String = when (content) {
        is ReaderBlockContent.Single -> content.utterance.speakerId
        is ReaderBlockContent.Clash -> content.columns.firstOrNull()?.utterances?.firstOrNull()?.speakerId
            ?: ReaderSpeakerSpec.Fallback.id
    }

    val allHapticCues: List<String>
        get() = prePauseHapticCues + postPauseHapticCues
}

@Immutable
data class CompiledEndReaderBundle(
    val appId: String = "app_01_end_reader",
    val speakers: Map<String, ReaderSpeakerSpec> = emptyMap(),
    val blocks: List<ReaderBeatBlock> = emptyList(),
) {
    fun speakerFor(speakerId: String): ReaderSpeakerSpec =
        speakers[speakerId] ?: ReaderSpeakerSpec.Fallback
}

object EndReaderScriptParser {
    private val lenientJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parseHexColorArgb(hex: String?): Int {
        if (hex.isNullOrBlank()) return ReaderSpeakerSpec.DEFAULT_SPEAKER_COLOR_ARGB
        val clean = hex.trim().removePrefix("#")
        return when (clean.length) {
            6 -> {
                val rgb = clean.toLongOrNull(16) ?: return ReaderSpeakerSpec.DEFAULT_SPEAKER_COLOR_ARGB
                (0xFF000000L or rgb).toInt()
            }

            8 -> {
                val argb = clean.toLongOrNull(16) ?: return ReaderSpeakerSpec.DEFAULT_SPEAKER_COLOR_ARGB
                argb.toInt()
            }

            else -> ReaderSpeakerSpec.DEFAULT_SPEAKER_COLOR_ARGB
        }
    }

    fun parseSpeakersJson(speakersJson: String): Map<String, ReaderSpeakerSpec> {
        val root = runCatching {
            lenientJson.parseToJsonElement(speakersJson).jsonObject
        }.getOrNull() ?: return emptyMap()
        val speakersObj = root["speakers"] as? JsonObject ?: return emptyMap()
        val result = LinkedHashMap<String, ReaderSpeakerSpec>()
        for ((key, value) in speakersObj.entries) {
            val obj = value as? JsonObject ?: continue
            val id = obj["id"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: key
            val rawName = obj["name"]?.jsonPrimitive?.contentOrNull
            val normalizedName = rawName?.takeIf { it.isNotBlank() && !it.equals("NONE", ignoreCase = true) }
            val colorHex = obj["color"]?.jsonPrimitive?.contentOrNull ?: "#E6E6E6"
            val fontKey = obj["font"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US) ?: "serif"
            val sizeKey = obj["size"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US) ?: "normal"
            val alignKey = obj["align"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US) ?: "left"
            val speedKey = obj["speed"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US) ?: "measured"
            result[id] = ReaderSpeakerSpec(
                id = id,
                name = normalizedName,
                colorHex = colorHex.uppercase(Locale.US),
                colorArgb = parseHexColorArgb(colorHex),
                fontKey = fontKey,
                sizeKey = sizeKey,
                alignKey = alignKey,
                speedKey = speedKey,
            )
        }
        return result
    }

    fun parseBundle(readerJson: String, speakersJson: String): CompiledEndReaderBundle {
        val speakers = parseSpeakersJson(speakersJson)
        val root = runCatching {
            lenientJson.parseToJsonElement(readerJson).jsonObject
        }.getOrNull() ?: return CompiledEndReaderBundle(speakers = speakers)

        val appId = root["app_id"]?.jsonPrimitive?.contentOrNull ?: "app_01_end_reader"
        val nodes = root["nodes"]?.jsonArray ?: JsonArray(emptyList())

        val blocks = mutableListOf<ReaderBeatBlock>()
        var activeLayoutMode = "stream"

        // Pending stage directives that bind onto the next playable dialogue/clash beat
        var pendingSpace: String? = null
        var pendingPauseMs = 0L
        var seenPauseInPendingWindow = false
        var pendingRequireTap = false
        val pendingPreHaptics = mutableListOf<String>()
        val pendingPostHaptics = mutableListOf<String>()
        val pendingPreSounds = mutableListOf<String>()
        val pendingPostSounds = mutableListOf<String>()
        var pendingScreenBefore: String? = null
        var pendingScreenAfter: String? = null
        var pendingClock: String? = null
        var pendingTimestamp: String? = null

        fun consumePendingAndAppend(content: ReaderBlockContent, sourceLine: Int) {
            val block = ReaderBeatBlock(
                blockIndex = blocks.size,
                sourceLine = sourceLine,
                content = content,
                spaceBefore = pendingSpace,
                pauseBeforeMs = pendingPauseMs,
                interruptAfterMs = 0L,
                requireTapBefore = pendingRequireTap,
                prePauseHapticCues = pendingPreHaptics.toList(),
                postPauseHapticCues = pendingPostHaptics.toList(),
                prePauseSoundCues = pendingPreSounds.toList(),
                postPauseSoundCues = pendingPostSounds.toList(),
                screenEffectBefore = pendingScreenBefore,
                screenEffectAfter = pendingScreenAfter,
                clockCue = pendingClock,
                timestampLabel = pendingTimestamp,
            )
            blocks.add(block)

            pendingSpace = null
            pendingPauseMs = 0L
            seenPauseInPendingWindow = false
            pendingRequireTap = false
            pendingPreHaptics.clear()
            pendingPostHaptics.clear()
            pendingPreSounds.clear()
            pendingPostSounds.clear()
            pendingScreenBefore = null
            pendingScreenAfter = null
            pendingClock = null
            pendingTimestamp = null
        }

        for (element in nodes) {
            val obj = element as? JsonObject ?: continue
            val type = obj["type"]?.jsonPrimitive?.contentOrNull ?: continue
            val line = obj["line"]?.jsonPrimitive?.intOrNull ?: 0

            when (type) {
                "layout" -> {
                    activeLayoutMode = obj["mode"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US) ?: "stream"
                }

                "clock" -> {
                    pendingClock = obj["time"]?.jsonPrimitive?.contentOrNull
                }

                "timestamp" -> {
                    pendingTimestamp = obj["label"]?.jsonPrimitive?.contentOrNull
                }

                "space" -> {
                    pendingSpace = obj["size"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US)
                }

                "pause" -> {
                    val durationMs = obj["duration_ms"]?.jsonPrimitive?.longOrNull ?: 0L
                    if (durationMs > 0L) {
                        pendingPauseMs += durationMs
                        seenPauseInPendingWindow = true
                    }
                }

                "interrupt" -> {
                    val durationMs = obj["duration_ms"]?.jsonPrimitive?.longOrNull ?: 0L
                    if (durationMs > 0L && blocks.isNotEmpty()) {
                        val lastIdx = blocks.lastIndex
                        blocks[lastIdx] = blocks[lastIdx].copy(interruptAfterMs = durationMs)
                    }
                }

                "require" -> {
                    val action = obj["action"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US)
                    if (action == "tap") {
                        pendingRequireTap = true
                    }
                }

                "haptic" -> {
                    val pattern = obj["pattern"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US)
                    if (!pattern.isNullOrBlank()) {
                        if (seenPauseInPendingWindow) {
                            pendingPostHaptics.add(pattern)
                        } else {
                            pendingPreHaptics.add(pattern)
                        }
                    }
                }

                "sound" -> {
                    val cue = obj["cue"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US)
                    if (!cue.isNullOrBlank()) {
                        if (seenPauseInPendingWindow) {
                            pendingPostSounds.add(cue)
                        } else {
                            pendingPreSounds.add(cue)
                        }
                    }
                }

                "screen" -> {
                    val effect = obj["effect"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US)
                    if (effect == "shatter") {
                        pendingScreenBefore = effect
                    } else if (effect == "clear") {
                        if (seenPauseInPendingWindow || pendingScreenBefore != null) {
                            pendingScreenAfter = effect
                        } else {
                            pendingScreenBefore = effect
                        }
                    }
                }

                "utterance" -> {
                    val utterance = parseUtterance(obj, defaultLayout = activeLayoutMode)
                    if (utterance != null) {
                        consumePendingAndAppend(ReaderBlockContent.Single(utterance), sourceLine = line)
                    }
                }

                "clash" -> {
                    val columnCount = (obj["column_count"]?.jsonPrimitive?.intOrNull ?: 2).coerceIn(2, 3)
                    val colsArr = obj["columns"] as? JsonArray
                    val parsedColumns = mutableListOf<ReaderClashColumn>()
                    if (colsArr != null) {
                        for ((idx, colElem) in colsArr.withIndex()) {
                            val colObj = colElem as? JsonObject ?: continue
                            val colIndex = colObj["index"]?.jsonPrimitive?.intOrNull ?: idx
                            val itemsArr = colObj["items"] as? JsonArray ?: continue
                            val colUtterances = mutableListOf<ReaderUtterance>()
                            for (itemElem in itemsArr) {
                                val itemObj = itemElem as? JsonObject ?: continue
                                if (itemObj["type"]?.jsonPrimitive?.contentOrNull == "utterance") {
                                    parseUtterance(itemObj, defaultLayout = "clash")?.let { colUtterances.add(it) }
                                }
                            }
                            if (colUtterances.isNotEmpty()) {
                                parsedColumns.add(ReaderClashColumn(index = colIndex, utterances = colUtterances))
                            }
                        }
                    }
                    if (parsedColumns.isNotEmpty()) {
                        consumePendingAndAppend(
                            content = ReaderBlockContent.Clash(
                                columnCount = columnCount,
                                columns = parsedColumns,
                            ),
                            sourceLine = line,
                        )
                    }
                }
            }
        }

        return CompiledEndReaderBundle(
            appId = appId,
            speakers = speakers,
            blocks = blocks,
        )
    }

    private fun parseUtterance(obj: JsonObject, defaultLayout: String): ReaderUtterance? {
        val speakerId = obj["speaker_id"]?.jsonPrimitive?.contentOrNull ?: return null
        val spans = parseSpans(obj["spans"] as? JsonArray)
        if (spans.isEmpty()) return null
        val layoutMode = obj["layout"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US) ?: defaultLayout
        val line = obj["line"]?.jsonPrimitive?.intOrNull ?: 0
        return ReaderUtterance(
            speakerId = speakerId,
            spans = spans,
            layoutMode = layoutMode,
            sourceLine = line,
        )
    }

    private fun parseSpans(array: JsonArray?): List<ReaderSpan> {
        if (array == null) return emptyList()
        val spans = mutableListOf<ReaderSpan>()
        for (elem in array) {
            val obj = elem as? JsonObject ?: continue
            when (obj["type"]?.jsonPrimitive?.contentOrNull) {
                "text" -> {
                    val text = obj["text"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (text.isNotEmpty()) spans.add(ReaderSpan.PlainText(text))
                }

                "sinscript" -> {
                    val pua = obj["text"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (pua.isNotEmpty()) spans.add(ReaderSpan.SinscriptPua(pua))
                }

                "bend" -> {
                    val primary = obj["primary"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val secondary = obj["secondary"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (primary.isNotEmpty() && secondary.isNotEmpty()) {
                        spans.add(ReaderSpan.Bend(primary = primary, secondary = secondary))
                    }
                }

                "pronoun" -> {
                    val options = (obj["options"] as? JsonArray)
                        ?.mapNotNull { it.jsonPrimitive.contentOrNull?.takeIf { opt -> opt.isNotEmpty() } }
                        .orEmpty()
                    if (options.isNotEmpty()) {
                        spans.add(ReaderSpan.Pronoun(options = options))
                    }
                }

                "pry" -> {
                    val surface = obj["surface"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val hidden = obj["hidden"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (surface.isNotEmpty() && hidden.isNotEmpty()) {
                        spans.add(ReaderSpan.Pry(surface = surface, hidden = hidden))
                    }
                }

                "anim" -> {
                    val effect = obj["effect"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US) ?: "breathe"
                    val text = obj["text"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (text.isNotEmpty()) spans.add(ReaderSpan.Anim(effect = effect, text = text))
                }

                "size" -> {
                    val sizeKey = obj["size"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US) ?: "normal"
                    val text = obj["text"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (text.isNotEmpty()) spans.add(ReaderSpan.Sized(sizeKey = sizeKey, text = text))
                }

                "omit" -> {
                    when (obj["mode"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.US)) {
                        "scramble" -> {
                            val len = obj["length"]?.jsonPrimitive?.intOrNull ?: 0
                            if (len > 0) spans.add(ReaderSpan.OmitScramble(length = len))
                        }

                        "redact" -> {
                            val len = obj["length"]?.jsonPrimitive?.intOrNull ?: 0
                            if (len > 0) spans.add(ReaderSpan.OmitRedact(length = len))
                        }

                        "strike" -> {
                            val text = obj["text"]?.jsonPrimitive?.contentOrNull.orEmpty()
                            if (text.isNotEmpty()) spans.add(ReaderSpan.OmitStrike(text = text))
                        }

                        "backspace" -> {
                            val erased = obj["erased"]?.jsonPrimitive?.contentOrNull.orEmpty()
                            val kept = obj["kept"]?.jsonPrimitive?.contentOrNull.orEmpty()
                            if (erased.isNotEmpty() || kept.isNotEmpty()) {
                                spans.add(ReaderSpan.OmitBackspace(erased = erased, kept = kept))
                            }
                        }

                        "system" -> {
                            val label = obj["label"]?.jsonPrimitive?.contentOrNull.orEmpty()
                            if (label.isNotEmpty()) spans.add(ReaderSpan.OmitSystem(label = label))
                        }
                    }
                }
            }
        }
        return spans
    }
}

class AssetEndReaderScriptLoader(
    private val assetManager: AssetManager,
    private val readerAssetPath: String = COMPILED_APP_01_ASSET,
    private val speakersAssetPath: String = COMPILED_SPEAKERS_ASSET,
) {
    fun load(): CompiledEndReaderBundle {
        val readerJson = runCatching {
            assetManager.open(readerAssetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrDefault("")
        val speakersJson = runCatching {
            assetManager.open(speakersAssetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrDefault("")
        return EndReaderScriptParser.parseBundle(
            readerJson = readerJson,
            speakersJson = speakersJson,
        )
    }

    companion object {
        const val COMPILED_APP_01_ASSET: String = "compiled/app_01_end_reader.json"
        const val COMPILED_SPEAKERS_ASSET: String = "compiled/speakers.json"
    }
}
