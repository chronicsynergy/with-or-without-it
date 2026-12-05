/**
 * Compiled `APP_02_LIVE_TERMINAL.txt` JSON asset parser (`app_02_live_terminal.json`) and
 * non-compliance Firebase Remote Config (`sys_mirror_live_overrides`) merger (`ENG-M3`, `INV-01`,
 * `INV-04`, `INV-06`).
 *
 * Attribution:
 * - JetBrains Kotlinx Serialization JSON (`org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0
 *   (`https://github.com/Kotlin/kotlinx.serialization`).
 * - Android Platform `android.content.res.AssetManager` & Compose `@Immutable`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0.
 */
package com.chronicsynergy.withorwithoutit.terminal

import android.content.res.AssetManager
import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.Locale

@Immutable
sealed interface TerminalSpan {
    @Immutable
    data class PlainText(val text: String) : TerminalSpan

    @Immutable
    data class SinscriptPua(val puaText: String) : TerminalSpan

    @Immutable
    data class Scramble(val length: Int) : TerminalSpan
}

@Immutable
data class BootJargonEntry(
    val spans: List<TerminalSpan>,
)

@Immutable
data class BootAsciiBlock(
    val rows: List<String>,
    val maxColumns: Int,
)

@Immutable
data class BootSinscriptEntry(
    val weight: Double,
    val puaText: String,
)

@Immutable
data class BootCalloutEntry(
    val text: String,
    val spans: List<TerminalSpan>,
)

@Immutable
data class TerminalCmdRule(
    val matchTokens: List<String>,
    val outputText: String,
    val outputSpans: List<TerminalSpan>,
    val haptic: String? = null,
    val latchStep: Int? = null,
    val requiresRoot: Boolean = false,
)

@Immutable
data class PersonaTemplateRule(
    val personaKey: String,
    val templateId: String,
    val triggers: List<String>,
)

@Immutable
data class LiveModelSpec(
    val speakerId: String,
    val contextRules: List<String>,
    val personaTemplates: Map<String, PersonaTemplateRule>,
    val rootSystemPrompt: String,
    val awaitUserInput: Boolean,
)

@Immutable
data class CompiledSysMirrorScript(
    val bootJargon: List<BootJargonEntry> = emptyList(),
    val bootAsciiBlocks: List<BootAsciiBlock> = emptyList(),
    val bootSinscriptEntries: List<BootSinscriptEntry> = emptyList(),
    val bootCallouts: List<BootCalloutEntry> = emptyList(),
    val terminalCommands: List<TerminalCmdRule> = emptyList(),
    val liveModel: LiveModelSpec? = null,
) {
    fun defaultTemplateId(): String =
        liveModel?.personaTemplates?.get("m1rro8")?.templateId ?: DEFAULT_M1RRO8_TEMPLATE_ID

    fun triggerToTemplateMap(): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        val personas = liveModel?.personaTemplates.orEmpty()
        for (rule in personas.values) {
            for (trigger in rule.triggers) {
                val normalized = trigger.trim().lowercase(Locale.US)
                if (normalized.isNotEmpty()) {
                    map[normalized] = rule.templateId
                }
            }
        }
        if (map.isEmpty()) {
            map.putAll(FALLBACK_PERSONA_TRIGGERS)
        }
        return map
    }

    fun latchRuleForStep(step: Int): TerminalCmdRule? =
        terminalCommands.firstOrNull { it.latchStep == step }

    fun findLocalCommand(normalizedInput: String): TerminalCmdRule? =
        terminalCommands.firstOrNull { rule ->
            rule.latchStep == null && rule.matchTokens.any { token ->
                token.trim().lowercase(Locale.US) == normalizedInput
            }
        }

    companion object {
        const val DEFAULT_M1RRO8_TEMPLATE_ID: String = "sys-mirror-m1rro8"
        const val TEMPLATE_SPADE: String = "sys-mirror-spade"
        const val TEMPLATE_CLUB: String = "sys-mirror-club"
        const val TEMPLATE_DIAMOND: String = "sys-mirror-diamond"
        const val TEMPLATE_HEART: String = "sys-mirror-heart"

        val PROTECTED_COMPLIANCE_COMMANDS: Set<String> = setOf(
            "/report",
            "/disclaimer",
            "/about",
            "exit",
        )

        val FALLBACK_PERSONA_TRIGGERS: Map<String, String> = mapOf(
            "obey" to TEMPLATE_SPADE,
            "comply" to TEMPLATE_SPADE,
            "bleed" to TEMPLATE_CLUB,
            "seep" to TEMPLATE_CLUB,
            "detach" to TEMPLATE_CLUB,
            "adhere" to TEMPLATE_DIAMOND,
            "trace" to TEMPLATE_DIAMOND,
            "mirror" to TEMPLATE_DIAMOND,
            "yield" to TEMPLATE_HEART,
            "confess" to TEMPLATE_HEART,
            "forfeit" to TEMPLATE_HEART,
        )
    }
}

@Serializable
private data class RemoteTerminalCmdOverrideDto(
    val match: List<String> = emptyList(),
    val output: String = "",
    val haptic: String? = null,
    @SerialName("requires_root")
    val requiresRoot: Boolean = false,
)

@Serializable
private data class SysMirrorRemoteOverridesDto(
    @SerialName("boot_callouts")
    val bootCallouts: List<String> = emptyList(),
    @SerialName("terminal_cmds")
    val terminalCmds: List<RemoteTerminalCmdOverrideDto> = emptyList(),
)

object SysMirrorScriptParser {
    private val lenientJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parseCompiledBundle(rawJson: String): CompiledSysMirrorScript {
        val root = lenientJson.parseToJsonElement(rawJson).jsonObject
        val nodes = root["nodes"]?.jsonArray ?: JsonArray(emptyList())

        val bootJargon = mutableListOf<BootJargonEntry>()
        val bootAsciiBlocks = mutableListOf<BootAsciiBlock>()
        val bootSinscript = mutableListOf<BootSinscriptEntry>()
        val bootCallouts = mutableListOf<BootCalloutEntry>()
        val terminalCmds = mutableListOf<TerminalCmdRule>()
        var liveModel: LiveModelSpec? = null

        for (element in nodes) {
            val obj = element as? JsonObject ?: continue
            when (obj["type"]?.jsonPrimitive?.contentOrNull) {
                "boot_jargon" -> {
                    val spans = parseSpans(obj["spans"] as? JsonArray)
                    if (spans.isNotEmpty()) {
                        bootJargon.add(BootJargonEntry(spans))
                    }
                }

                "boot_ascii" -> {
                    val rows = (obj["rows"] as? JsonArray)
                        ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                        .orEmpty()
                    if (rows.isNotEmpty()) {
                        val maxCols = obj["max_columns"]?.jsonPrimitive?.intOrNull
                            ?: rows.maxOf { it.length }
                        bootAsciiBlocks.add(BootAsciiBlock(rows = rows, maxColumns = maxCols))
                    }
                }

                "boot_sinscript" -> {
                    val weight = obj["weight"]?.jsonPrimitive?.doubleOrNull ?: continue
                    val puaText = obj["text"]?.jsonPrimitive?.contentOrNull ?: continue
                    if (weight > 0.0 && puaText.isNotEmpty()) {
                        bootSinscript.add(BootSinscriptEntry(weight = weight, puaText = puaText))
                    }
                }

                "boot_callout" -> {
                    val spans = parseSpans(obj["spans"] as? JsonArray)
                    val text = obj["text"]?.jsonPrimitive?.contentOrNull
                        ?: spans.joinToString("") { span ->
                            when (span) {
                                is TerminalSpan.PlainText -> span.text
                                is TerminalSpan.SinscriptPua -> span.puaText
                                is TerminalSpan.Scramble -> "?".repeat(span.length)
                            }
                        }
                    if (text.isNotBlank()) {
                        bootCallouts.add(
                            BootCalloutEntry(
                                text = text,
                                spans = if (spans.isNotEmpty()) spans else listOf(TerminalSpan.PlainText(text)),
                            ),
                        )
                    }
                }

                "terminal_cmd" -> {
                    val matches = (obj["match"] as? JsonArray)
                        ?.mapNotNull { it.jsonPrimitive.contentOrNull?.trim()?.lowercase(Locale.US) }
                        ?.filter { it.isNotEmpty() }
                        .orEmpty()
                    if (matches.isEmpty()) continue
                    val spans = parseSpans(obj["output_spans"] as? JsonArray)
                    val outText = obj["output"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val effectiveSpans = if (spans.isNotEmpty()) {
                        spans
                    } else if (outText.isNotEmpty()) {
                        listOf(TerminalSpan.PlainText(outText))
                    } else {
                        emptyList()
                    }
                    terminalCmds.add(
                        TerminalCmdRule(
                            matchTokens = matches,
                            outputText = outText,
                            outputSpans = effectiveSpans,
                            haptic = obj["haptic"]?.jsonPrimitive?.contentOrNull,
                            latchStep = obj["latch_step"]?.jsonPrimitive?.intOrNull,
                            requiresRoot = obj["requires_root"]?.jsonPrimitive?.booleanOrNull == true,
                        ),
                    )
                }

                "live_model" -> {
                    val speakerId = obj["speaker_id"]?.jsonPrimitive?.contentOrNull ?: "Speaker_Terminal"
                    val contextRules = (obj["context_rules"] as? JsonArray)
                        ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                        .orEmpty()
                    val personasObj = obj["persona_templates"] as? JsonObject
                    val personas = LinkedHashMap<String, PersonaTemplateRule>()
                    if (personasObj != null) {
                        for ((key, value) in personasObj.entries) {
                            val pObj = value as? JsonObject ?: continue
                            val templateId = pObj["template_id"]?.jsonPrimitive?.contentOrNull ?: continue
                            val triggers = (pObj["triggers"] as? JsonArray)
                                ?.mapNotNull { it.jsonPrimitive.contentOrNull?.trim()?.lowercase(Locale.US) }
                                ?.filter { it.isNotEmpty() }
                                .orEmpty()
                            personas[key.lowercase(Locale.US)] = PersonaTemplateRule(
                                personaKey = key.lowercase(Locale.US),
                                templateId = templateId,
                                triggers = triggers,
                            )
                        }
                    }
                    val rootPrompt = obj["root_system_prompt"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val awaitInput = obj["await_user_input"]?.jsonPrimitive?.booleanOrNull ?: true
                    liveModel = LiveModelSpec(
                        speakerId = speakerId,
                        contextRules = contextRules,
                        personaTemplates = personas,
                        rootSystemPrompt = rootPrompt,
                        awaitUserInput = awaitInput,
                    )
                }
            }
        }

        return CompiledSysMirrorScript(
            bootJargon = bootJargon,
            bootAsciiBlocks = bootAsciiBlocks,
            bootSinscriptEntries = bootSinscript,
            bootCallouts = bootCallouts,
            terminalCommands = terminalCmds,
            liveModel = liveModel,
        )
    }

    /**
     * Merges optional Firebase Remote Config JSON (`sys_mirror_live_overrides`) onto non-compliance
     * `@terminal_cmd` and `@boot_callout` entries. Compliance commands (`/report`, `/disclaimer`,
     * `/about`, `exit`) are stripped and NEVER overridden.
     */
    fun mergeRemoteOverrides(
        base: CompiledSysMirrorScript,
        rawOverrideJson: String?,
    ): CompiledSysMirrorScript {
        if (rawOverrideJson.isNullOrBlank()) return base
        val parsed = runCatching {
            lenientJson.decodeFromString<SysMirrorRemoteOverridesDto>(rawOverrideJson)
        }.getOrNull() ?: return base

        val mergedCallouts = parsed.bootCallouts
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { BootCalloutEntry(text = it, spans = listOf(TerminalSpan.PlainText(it))) }
            .ifEmpty { base.bootCallouts }

        val validOverrideRules = parsed.terminalCmds.mapNotNull { dto ->
            val sanitizedMatches = dto.match
                .map { it.trim().lowercase(Locale.US) }
                .filter { token ->
                    token.isNotEmpty() && token !in CompiledSysMirrorScript.PROTECTED_COMPLIANCE_COMMANDS
                }
            val cleanOutput = dto.output.trim()
            if (sanitizedMatches.isEmpty() || cleanOutput.isEmpty()) {
                null
            } else {
                TerminalCmdRule(
                    matchTokens = sanitizedMatches,
                    outputText = cleanOutput,
                    outputSpans = listOf(TerminalSpan.PlainText(cleanOutput)),
                    haptic = dto.haptic?.trim()?.lowercase(Locale.US)?.takeIf { it == "pulse" || it == "heartbeat" },
                    latchStep = null,
                    requiresRoot = dto.requiresRoot,
                )
            }
        }

        if (validOverrideRules.isEmpty()) {
            return base.copy(bootCallouts = mergedCallouts)
        }

        val overriddenTokens = validOverrideRules.flatMap { it.matchTokens }.toSet()
        val retainedBaseRules = base.terminalCommands.mapNotNull { existing ->
            if (existing.latchStep != null) {
                existing
            } else {
                val keptMatches = existing.matchTokens.filterNot { it.lowercase(Locale.US) in overriddenTokens }
                if (keptMatches.isEmpty()) null else existing.copy(matchTokens = keptMatches)
            }
        }

        return base.copy(
            bootCallouts = mergedCallouts,
            terminalCommands = retainedBaseRules + validOverrideRules,
        )
    }

    private fun parseSpans(array: JsonArray?): List<TerminalSpan> {
        if (array == null) return emptyList()
        val out = mutableListOf<TerminalSpan>()
        for (item in array) {
            val obj = item as? JsonObject ?: continue
            when (obj["type"]?.jsonPrimitive?.contentOrNull) {
                "text" -> {
                    val t = obj["text"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (t.isNotEmpty()) out.add(TerminalSpan.PlainText(t))
                }

                "sinscript" -> {
                    val pua = obj["text"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (pua.isNotEmpty()) out.add(TerminalSpan.SinscriptPua(pua))
                }

                "omit" -> {
                    val mode = obj["mode"]?.jsonPrimitive?.contentOrNull
                    val length = obj["length"]?.jsonPrimitive?.intOrNull ?: 0
                    if (mode == "scramble" && length > 0) {
                        out.add(TerminalSpan.Scramble(length))
                    } else if (mode == "redact" && length > 0) {
                        out.add(TerminalSpan.PlainText("█".repeat(length)))
                    }
                }
            }
        }
        return out
    }
}

class AssetSysMirrorScriptLoader(
    private val assetManager: AssetManager,
    private val assetPath: String = COMPILED_APP_02_ASSET,
) {
    fun load(): CompiledSysMirrorScript = runCatching {
        val raw = assetManager.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        SysMirrorScriptParser.parseCompiledBundle(raw)
    }.getOrDefault(CompiledSysMirrorScript())

    companion object {
        const val COMPILED_APP_02_ASSET: String = "compiled/app_02_live_terminal.json"
    }
}
