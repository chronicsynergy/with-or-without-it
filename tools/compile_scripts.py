#!/usr/bin/env python3
"""Two-Step Plain-Text Script Converter for WITH_OR_WITHOUT_IT (Milestone 1).

Reads plain-text UTF-8 scripts from `raw_scripts/`, strips 100% of full-line and
inline `//` author comments before tokenization, validates all directives,
speaker blocks, and inline spans, converts `scramble` and `redact` tags strictly
to integer lengths, and outputs clean JSON bundles to
`app/src/main/assets/compiled/`.

Uses ONLY the Python 3 standard library (`json`, `re`, `pathlib`, `sys`).
"""

import json
import math
import re
from pathlib import Path
import sys

SCHEMA_VERSION = 1

VALID_FONTS = {"serif", "sans", "mono", "pixel", "handwritten", "sinscript", "galactic"}
SINSCRIPT_PUA_OFFSET = 0xE000
BOOT_ASCII_MAX_COLS = 34
BOOT_ASCII_MIN_ROWS = 6
BOOT_ASCII_MAX_ROWS = 14
BOOT_SINSCRIPT_WEIGHT_TOLERANCE = 0.001
VALID_SIZES = {"whisper", "small", "normal", "large", "shout", "screen"}
VALID_ALIGNS = {"left", "center", "right"}
VALID_SPEEDS = {"instant", "slow", "measured", "fast", "frantic"}
REQUIRED_SPEAKER_FIELDS = ("name", "color", "font", "size", "align", "speed")

VALID_SLOT_STATES = {"active", "locked", "ghost"}
PROCEDURAL_NATIVE_TARGETS = {"app_03_stack"}
VALID_NETWORK_MODES = {"mandatory_cloud_ai", "optional_cloud_ai", "offline"}
VALID_SOUND_DEFAULTS = {
    "on": "on",
    "unmuted": "on",
    "true": "on",
    "muted": "muted",
    "off": "muted",
    "false": "muted",
}

VALID_LAYOUT_SINGLE = {"stream", "crush", "scatter"}
VALID_SPACES = {"small", "normal", "large", "abyss"}
VALID_REQUIRE_ACTIONS = {"tap"}
VALID_SCREEN_EFFECTS = {"shatter", "clear"}
VALID_SOUNDS = {"tick", "latch-shut", "static"}
VALID_HAPTICS = {"pulse", "heartbeat"}
VALID_ANIMS = {"tremble", "breathe", "glitch", "fade"}

HEX_COLOR_RE = re.compile(r"^#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")
SPEAKER_HEADER_RE = re.compile(r"^\[([A-Za-z0-9_.-]+)\]$")
CLOCK_RE = re.compile(r"^([01]\d|2[0-3]):([0-5]\d)$")
SECONDS_RE = re.compile(r"^(\d+(?:\.\d+)?)s$")
POSITIVE_INT_RE = re.compile(r"^[1-9]\d*$")
SLOT_ID_RE = re.compile(r"^\d{1,3}$")


class ScriptCompileError(Exception):
    """Plain-English compilation error carrying exact filename and 1-based line number."""

    def __init__(self, filename: str, line_number: int, message: str) -> None:
        self.filename = filename
        self.line_number = line_number
        self.message = message
        if line_number > 0:
            formatted = f"{filename} (line {line_number}): {message}"
        else:
            formatted = f"{filename}: {message}"
        super().__init__(formatted)


def strip_comments_from_line(raw_line: str) -> tuple[str, bool]:
    """Strip 100% of full-line and inline `//` comments prior to tokenization.

    Handles both outer `// ...` comments and private in-tag notes like
    `{{omit: redact 7 // private note}}` without breaking closing `}}` delimiters.

    Returns `(cleaned_line, is_comment_only_line)`.
    """
    line = raw_line.rstrip("\r\n")
    if line.lstrip().startswith("//"):
        return "", True

    out: list[str] = []
    i = 0
    n = len(line)
    in_tag = False

    while i < n:
        if not in_tag:
            if line[i : i + 2] == "//":
                break
            if line[i : i + 2] == "{{":
                in_tag = True
                out.append("{{")
                i += 2
            else:
                out.append(line[i])
                i += 1
        else:
            if line[i : i + 2] == "}}":
                in_tag = False
                out.append("}}")
                i += 2
            elif line[i : i + 2] == "//":
                close_idx = line.find("}}", i + 2)
                if close_idx == -1:
                    # Unclosed tag containing a comment: drop the secret note and leave
                    # '{{' unclosed so the tokenizer raises a line-accurate error.
                    break
                in_tag = False
                out.append("}}")
                i = close_idx + 2
            else:
                out.append(line[i])
                i += 1

    return "".join(out).rstrip(), False


def preprocess_file(path: Path) -> list[tuple[int, str, bool]]:
    """Read UTF-8 script and strip all `//` comments while preserving 1-based line numbers.

    Returns a list of `(line_number, cleaned_line, is_comment_only)`.
    """
    try:
        raw_text = path.read_text(encoding="utf-8")
    except UnicodeDecodeError as exc:
        raise ScriptCompileError(
            path.name, 0, f"File must be saved as UTF-8 plain text ({exc})."
        ) from exc

    processed: list[tuple[int, str, bool]] = []
    for idx, raw_line in enumerate(raw_text.splitlines(), start=1):
        cleaned, comment_only = strip_comments_from_line(raw_line)
        if "//" in cleaned:
            raise ScriptCompileError(
                path.name, idx, "Internal comment-stripping check failed."
            )
        processed.append((idx, cleaned, comment_only))
    return processed


def _parse_clock_value(value: str, filename: str, line_num: int, directive: str) -> str:
    match = CLOCK_RE.fullmatch(value.strip())
    if not match:
        raise ScriptCompileError(
            filename,
            line_num,
            f"Invalid time '{value}' in '{directive}' — expected 24-hour HH:MM format (for example '18:18').",
        )
    return value.strip()


def _parse_seconds_value(
    value: str, filename: str, line_num: int, directive: str
) -> tuple[float, int]:
    match = SECONDS_RE.fullmatch(value.strip())
    if not match:
        raise ScriptCompileError(
            filename,
            line_num,
            f"Invalid duration '{value}' in '{directive}' — expected seconds ending in 's' (for example '1.5s' or '2s').",
        )
    seconds = float(match.group(1))
    if seconds <= 0:
        raise ScriptCompileError(
            filename,
            line_num,
            f"Duration in '{directive}' must be greater than 0s.",
        )
    duration_ms = int(round(seconds * 1000))
    return seconds, duration_ms


def transcode_sinscript_to_pua(ascii_text: str, filename: str, line_num: int) -> str:
    """Transcode printable ASCII text into exclusive `U+E000`–`U+E07F` PUA codepoints.

    Normalizes ASCII `a`–`z` to `A`–`Z` and offsets every character (`0x20`–`0x7E`,
    including space -> `U+E020`) by `+0xE000` so `0` plaintext ASCII characters remain
    inside transcoded output spans.
    """
    if not ascii_text:
        raise ScriptCompileError(
            filename,
            line_num,
            "'{{sinscript: ...}}' requires non-empty printable ASCII text.",
        )
    out_chars: list[str] = []
    for ch in ascii_text:
        code = ord(ch)
        if code < 0x20 or code > 0x7E:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Unsupported non-ASCII character U+{code:04X} inside '{{{{sinscript: ...}}}}' — expected printable ASCII 0x20..0x7E.",
            )
        norm_code = ord(ch.upper())
        out_chars.append(chr(SINSCRIPT_PUA_OFFSET + norm_code))
    pua = "".join(out_chars)
    if any(not (0xE000 <= ord(c) <= 0xE07F) for c in pua):
        raise ScriptCompileError(
            filename, line_num, "Internal SINSCRIPT PUA transcoding invariant failed."
        )
    return pua


def _split_pipes_outside_tags(text: str) -> list[str]:
    """Split `text` on `|` characters occurring outside `{{...}}` inline tags."""
    segments: list[str] = []
    buf: list[str] = []
    i = 0
    n = len(text)
    in_tag = False
    while i < n:
        if not in_tag and text[i : i + 2] == "{{":
            in_tag = True
            buf.append("{{")
            i += 2
        elif in_tag and text[i : i + 2] == "}}":
            in_tag = False
            buf.append("}}")
            i += 2
        elif not in_tag and text[i] == "|":
            segments.append("".join(buf).strip())
            buf = []
            i += 1
        else:
            buf.append(text[i])
            i += 1
    segments.append("".join(buf).strip())
    return segments


def _render_spans_text(spans: list[dict]) -> str | None:
    if all(s["type"] in {"text", "sinscript"} for s in spans):
        return "".join(s["text"] for s in spans)
    return None


def _check_no_inline_tags(text: str, filename: str, line_num: int, context: str) -> None:
    if "{{" in text or "}}" in text:
        # Validate balanced syntax first to surface clear unclosed-tag message if malformed
        parse_inline_spans(text, filename, line_num)
        raise ScriptCompileError(
            filename,
            line_num,
            f"Inline '{{{{...}}}}' tags are not allowed inside {context}.",
        )


def parse_single_tag(tag_body: str, filename: str, line_num: int) -> dict:
    """Parse the inside of a single `{{...}}` span."""
    if not tag_body or ":" not in tag_body:
        raise ScriptCompileError(
            filename,
            line_num,
            "Malformed '{{...}}' tag — expected '{{type: value}}' (for example '{{bend: wordA | wordB}}').",
        )

    raw_kind, raw_payload = tag_body.split(":", 1)
    kind = raw_kind.strip()
    payload = raw_payload.strip()

    if kind == "bend":
        if "|" not in payload:
            raise ScriptCompileError(
                filename,
                line_num,
                "'{{bend: ...}}' requires two meanings separated by '|' (for example '{{bend: wordA | wordB}}').",
            )
        parts = [p.strip() for p in payload.split("|")]
        if len(parts) != 2 or not parts[0] or not parts[1]:
            raise ScriptCompileError(
                filename,
                line_num,
                "'{{bend: ...}}' must contain exactly two non-empty options separated by '|'.",
            )
        return {
            "type": "bend",
            "primary": parts[0],
            "secondary": parts[1],
            "variants": parts,
        }

    if kind == "pronoun":
        if "/" not in payload:
            raise ScriptCompileError(
                filename,
                line_num,
                "'{{pronoun: ...}}' requires two or more pronouns separated by '/' (for example '{{pronoun: I / you / they}}').",
            )
        options = [p.strip() for p in payload.split("/")]
        if len(options) < 2 or any(not opt for opt in options):
            raise ScriptCompileError(
                filename,
                line_num,
                "'{{pronoun: ...}}' must list at least two non-empty pronouns separated by '/'.",
            )
        return {
            "type": "pronoun",
            "options": options,
        }

    if kind == "pry":
        if "||" not in payload:
            raise ScriptCompileError(
                filename,
                line_num,
                "'{{pry: ...}}' requires '||' between the surface phrase and hidden inner thought (for example '{{pry: surface || hidden}}').",
            )
        parts = [p.strip() for p in payload.split("||")]
        if len(parts) != 2 or not parts[0] or not parts[1]:
            raise ScriptCompileError(
                filename,
                line_num,
                "'{{pry: ...}}' must contain exactly one surface phrase and one hidden phrase separated by '||'.",
            )
        return {
            "type": "pry",
            "surface": parts[0],
            "hidden": parts[1],
        }

    if kind == "anim":
        if "|" not in payload:
            raise ScriptCompileError(
                filename,
                line_num,
                "'{{anim: ...}}' requires an animation name and phrase separated by '|' (for example '{{anim: tremble | phrase}}').",
            )
        effect, phrase = [p.strip() for p in payload.split("|", 1)]
        if effect not in VALID_ANIMS:
            allowed = ", ".join(sorted(VALID_ANIMS))
            raise ScriptCompileError(
                filename,
                line_num,
                f"Unknown animation '{effect}' in '{{{{anim: ...}}}}' — choose one of: {allowed}.",
            )
        if not phrase:
            raise ScriptCompileError(
                filename,
                line_num,
                f"'{{{{anim: {effect} | ...}}}}' is missing the text phrase after '|'.",
            )
        return {
            "type": "anim",
            "effect": effect,
            "text": phrase,
        }

    if kind == "size":
        if "|" not in payload:
            raise ScriptCompileError(
                filename,
                line_num,
                "'{{size: ...}}' requires a size name and phrase separated by '|' (for example '{{size: whisper | phrase}}').",
            )
        size_name, phrase = [p.strip() for p in payload.split("|", 1)]
        if size_name not in VALID_SIZES:
            allowed = ", ".join(sorted(VALID_SIZES))
            raise ScriptCompileError(
                filename,
                line_num,
                f"Unknown size '{size_name}' in '{{{{size: ...}}}}' — choose one of: {allowed}.",
            )
        if not phrase:
            raise ScriptCompileError(
                filename,
                line_num,
                f"'{{{{size: {size_name} | ...}}}}' is missing the text phrase after '|'.",
            )
        return {
            "type": "size",
            "size": size_name,
            "text": phrase,
        }

    if kind == "omit":
        if payload == "scramble" or payload.startswith(("scramble ", "scramble|")):
            arg = payload[len("scramble") :].strip()
            if not POSITIVE_INT_RE.fullmatch(arg):
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "'{{omit: scramble N}}' requires a positive whole number N only — never place underlying words inside scramble tags.",
                )
            return {
                "type": "omit",
                "mode": "scramble",
                "length": int(arg),
            }

        if payload == "redact" or payload.startswith(("redact ", "redact|")):
            arg = payload[len("redact") :].strip()
            if not POSITIVE_INT_RE.fullmatch(arg):
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "'{{omit: redact N}}' requires a positive whole number N only (put private notes after '//' so they are stripped).",
                )
            return {
                "type": "omit",
                "mode": "redact",
                "length": int(arg),
            }

        if payload == "strike" or payload.startswith(("strike ", "strike|")):
            if "|" not in payload:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "'{{omit: strike | phrase}}' requires '|' before the struck phrase.",
                )
            sub_mode, phrase = [p.strip() for p in payload.split("|", 1)]
            if sub_mode != "strike" or not phrase:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "'{{omit: strike | phrase}}' must include non-empty text after '|'.",
                )
            return {
                "type": "omit",
                "mode": "strike",
                "text": phrase,
            }

        if payload == "backspace" or payload.startswith(("backspace ", "backspace|")):
            if "|" not in payload:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "'{{omit: backspace | first -> kept}}' requires '|' after 'backspace'.",
                )
            sub_mode, rest = [p.strip() for p in payload.split("|", 1)]
            if sub_mode != "backspace" or "->" not in rest:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "'{{omit: backspace | first -> kept}}' requires '->' between the erased text and kept text.",
                )
            erased, kept = [p.strip() for p in rest.split("->", 1)]
            if not erased or not kept:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "'{{omit: backspace | first -> kept}}' requires non-empty text on both sides of '->'.",
                )
            return {
                "type": "omit",
                "mode": "backspace",
                "erased": erased,
                "kept": kept,
            }

        if payload == "system" or payload.startswith(("system ", "system|", 'system"')):
            arg = payload[len("system") :].strip()
            if arg.startswith("|"):
                arg = arg[1:].strip()
            if len(arg) < 2 or not (arg.startswith('"') and arg.endswith('"')):
                raise ScriptCompileError(
                    filename,
                    line_num,
                    '\'{{omit: system "..."}}\' requires a double-quoted system deletion label.',
                )
            label = arg[1:-1]
            if not label.strip():
                raise ScriptCompileError(
                    filename,
                    line_num,
                    '\'{{omit: system "..."}}\' cannot have an empty label.',
                )
            return {
                "type": "omit",
                "mode": "system",
                "label": label,
            }

        raise ScriptCompileError(
            filename,
            line_num,
            "Unknown '{{omit: ...}}' mode — expected 'scramble N', 'redact N', 'strike | ...', 'backspace | ... -> ...', or 'system \"...\"'.",
        )

    if kind == "sinscript":
        pua_text = transcode_sinscript_to_pua(payload, filename, line_num)
        return {
            "type": "sinscript",
            "text": pua_text,
            "length": len(pua_text),
        }

    raise ScriptCompileError(
        filename,
        line_num,
        f"Unknown inline tag '{{{{{kind}: ...}}}}' — expected 'bend', 'pronoun', 'pry', 'anim', 'size', 'omit', or 'sinscript'.",
    )


def parse_inline_spans(text: str, filename: str, line_num: int) -> list[dict]:
    """Tokenize a line of dialogue into plain-text and inline `{{...}}` span dicts."""
    spans: list[dict] = []
    pos = 0
    n = len(text)

    while pos < n:
        open_idx = text.find("{{", pos)
        stray_close_idx = text.find("}}", pos)

        if stray_close_idx != -1 and (open_idx == -1 or stray_close_idx < open_idx):
            raise ScriptCompileError(
                filename,
                line_num,
                "Unmatched closing '}}' without a preceding opening '{{'.",
            )

        if open_idx == -1:
            spans.append({"type": "text", "text": text[pos:]})
            break

        if open_idx > pos:
            spans.append({"type": "text", "text": text[pos:open_idx]})

        close_idx = text.find("}}", open_idx + 2)
        if close_idx == -1:
            raise ScriptCompileError(
                filename,
                line_num,
                "Unclosed '{{...}}' tag — missing closing '}}'.",
            )

        inner_raw = text[open_idx + 2 : close_idx]
        if "{{" in inner_raw:
            raise ScriptCompileError(
                filename,
                line_num,
                "Unclosed or nested '{{...}}' tag — found another '{{' before closing '}}'.",
            )

        spans.append(parse_single_tag(inner_raw.strip(), filename, line_num))
        pos = close_idx + 2

    return spans


def parse_speakers_file(path: Path) -> dict:
    """Parse `01_SPEAKERS.txt` into validated `speakers.json` dictionary."""
    lines = preprocess_file(path)
    filename = path.name
    speakers: dict[str, dict] = {}
    current_id: str | None = None
    current_header_line = 0
    current_fields: dict[str, object] = {}

    def finalize_current() -> None:
        if current_id is None:
            return
        missing = [f for f in REQUIRED_SPEAKER_FIELDS if f not in current_fields]
        if missing:
            missing_display = ", ".join(m.capitalize() for m in missing)
            raise ScriptCompileError(
                filename,
                current_header_line,
                f"Speaker '[{current_id}]' is missing required field(s): {missing_display}.",
            )
        speakers[current_id] = {
            "id": current_id,
            "name": current_fields["name"],
            "color": current_fields["color"],
            "font": current_fields["font"],
            "size": current_fields["size"],
            "align": current_fields["align"],
            "speed": current_fields["speed"],
        }

    for line_num, raw_cleaned, comment_only in lines:
        if comment_only:
            continue
        stripped = raw_cleaned.strip()
        if not stripped:
            continue

        _check_no_inline_tags(stripped, filename, line_num, "01_SPEAKERS.txt")

        if stripped.startswith("@"):
            cmd = stripped.split()[0]
            raise ScriptCompileError(
                filename,
                line_num,
                f"Unknown command '{cmd}' in {filename} — speaker registry only accepts '[Speaker_ID]' blocks and speaker properties.",
            )

        if stripped.startswith("["):
            match = SPEAKER_HEADER_RE.fullmatch(stripped)
            if not match:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Malformed speaker header '{stripped}' — expected '[Speaker_ID]' using letters, numbers, '_', '-', or '.'.",
                )
            finalize_current()
            speaker_id = match.group(1)
            if speaker_id in speakers:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Duplicate speaker definition '[{speaker_id}]'.",
                )
            current_id = speaker_id
            current_header_line = line_num
            current_fields = {}
            continue

        if current_id is None:
            raise ScriptCompileError(
                filename,
                line_num,
                "Speaker property appears before any '[Speaker_ID]' header.",
            )

        if ":" not in stripped:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Malformed line '{stripped}' inside '[{current_id}]' — expected 'Property: Value'.",
            )

        raw_key, raw_val = stripped.split(":", 1)
        key = raw_key.strip().lower()
        val = raw_val.strip()

        if not val:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Empty value for '{raw_key.strip()}' in speaker '[{current_id}]'.",
            )

        if key in current_fields:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Duplicate '{raw_key.strip()}' entry in speaker '[{current_id}]'.",
            )

        if key == "name":
            current_fields["name"] = None if val == "NONE" else val
        elif key == "color":
            if not HEX_COLOR_RE.fullmatch(val):
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Invalid hex color '{val}' for speaker '[{current_id}]' — expected '#RRGGBB' or '#AARRGGBB'.",
                )
            current_fields["color"] = val.upper()
        elif key == "font":
            val_lower = val.lower()
            if val_lower not in VALID_FONTS:
                allowed = ", ".join(sorted(VALID_FONTS))
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Invalid Font '{val}' for speaker '[{current_id}]' — choose one of: {allowed}.",
                )
            current_fields["font"] = val_lower
        elif key == "size":
            val_lower = val.lower()
            if val_lower not in VALID_SIZES:
                allowed = ", ".join(sorted(VALID_SIZES))
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Invalid Size '{val}' for speaker '[{current_id}]' — choose one of: {allowed}.",
                )
            current_fields["size"] = val_lower
        elif key == "align":
            val_lower = val.lower()
            if val_lower not in VALID_ALIGNS:
                allowed = ", ".join(sorted(VALID_ALIGNS))
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Invalid Align '{val}' for speaker '[{current_id}]' — choose one of: {allowed}.",
                )
            current_fields["align"] = val_lower
        elif key == "speed":
            val_lower = val.lower()
            if val_lower not in VALID_SPEEDS:
                allowed = ", ".join(sorted(VALID_SPEEDS))
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Invalid Speed '{val}' for speaker '[{current_id}]' — choose one of: {allowed}.",
                )
            current_fields["speed"] = val_lower
        else:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Unknown speaker property '{raw_key.strip()}' in '[{current_id}]' — expected Name, Color, Font, Size, Align, or Speed.",
            )

    finalize_current()

    if not speakers:
        raise ScriptCompileError(
            filename, 0, "At least one '[Speaker_ID]' block is required in 01_SPEAKERS.txt."
        )

    return {
        "schema_version": SCHEMA_VERSION,
        "speakers": speakers,
    }


def _parse_notifications(arg: str, filename: str, line_num: int) -> dict:
    tokens = arg.split()
    if not tokens:
        raise ScriptCompileError(
            filename,
            line_num,
            "'@notifications' requires a mode or badge count (for example '@notifications silent 21' or '@notifications off').",
        )

    if len(tokens) == 1:
        tok = tokens[0].lower()
        if POSITIVE_INT_RE.fullmatch(tok) or tok == "0":
            return {"mode": "silent", "badge_count": int(tok)}
        if tok in {"off", "none"}:
            return {"mode": "off", "badge_count": 0}
        if tok in {"silent", "on"}:
            return {"mode": tok, "badge_count": 0}
        raise ScriptCompileError(
            filename,
            line_num,
            f"Invalid '@notifications' value '{arg}' — expected 'silent <number>', '<number>', 'on', or 'off'.",
        )

    if len(tokens) == 2:
        mode = tokens[0].lower()
        count_str = tokens[1]
        if mode in {"silent", "on", "badge"} and (
            POSITIVE_INT_RE.fullmatch(count_str) or count_str == "0"
        ):
            normalized_mode = "silent" if mode == "badge" else mode
            return {"mode": normalized_mode, "badge_count": int(count_str)}

    raise ScriptCompileError(
        filename,
        line_num,
        f"Invalid '@notifications' value '{arg}' — expected 'silent <number>', '<number>', 'on', or 'off'.",
    )


def _parse_app_slot(
    arg: str,
    filename: str,
    line_num: int,
    available_apps: set[str],
    seen_slots: set[int],
) -> dict:
    if not arg:
        raise ScriptCompileError(
            filename,
            line_num,
            "'@app_slot' requires at least a slot number and state (for example '@app_slot 01 | active | APP_01_END_READER | label: NONE | icon: dark_bubble').",
        )

    if "|" in arg:
        segments = [s.strip() for s in arg.split("|")]
    else:
        segments = arg.split()

    if len(segments) < 2:
        raise ScriptCompileError(
            filename,
            line_num,
            "'@app_slot' must specify both slot number and state ('active', 'locked', or 'ghost').",
        )

    slot_raw = segments[0]
    if not SLOT_ID_RE.fullmatch(slot_raw):
        raise ScriptCompileError(
            filename,
            line_num,
            f"Invalid slot identifier '{slot_raw}' in '@app_slot' — expected digits like '01', '02', '18', '21', or '22'.",
        )
    slot_num = int(slot_raw)
    if slot_num <= 0:
        raise ScriptCompileError(
            filename,
            line_num,
            f"Slot number '{slot_raw}' in '@app_slot' must be 1 or greater.",
        )
    if slot_num in seen_slots:
        raise ScriptCompileError(
            filename,
            line_num,
            f"Duplicate '@app_slot' entry for slot '{slot_raw}'.",
        )
    seen_slots.add(slot_num)
    slot_str = f"{slot_num:02d}" if slot_num < 100 else str(slot_num)

    state = segments[1].lower()
    if state not in VALID_SLOT_STATES:
        allowed = ", ".join(sorted(VALID_SLOT_STATES))
        raise ScriptCompileError(
            filename,
            line_num,
            f"Invalid state '{segments[1]}' for slot {slot_str} — choose one of: {allowed}.",
        )

    target_raw: str | None = None
    label: str | None = None
    icon: str | None = None
    positional_idx = 0

    for seg in segments[2:]:
        if not seg:
            continue
        if ":" in seg:
            k_raw, v_raw = seg.split(":", 1)
            k = k_raw.strip().lower()
            v = v_raw.strip()
            if not v:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Empty value for '{k_raw.strip()}' in '@app_slot {slot_str}'.",
                )
            if k in {"target", "app", "app_id"}:
                target_raw = None if v.upper() == "NONE" else v
            elif k == "label":
                label = None if v == "NONE" else v
            elif k == "icon":
                icon = None if v.upper() == "NONE" else v.lower()
            else:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Unknown property '{k_raw.strip()}' in '@app_slot {slot_str}' — expected 'target', 'label', or 'icon'.",
                )
        else:
            if positional_idx == 0:
                target_raw = None if seg.upper() == "NONE" else seg
            elif positional_idx == 1:
                label = None if seg == "NONE" else seg
            elif positional_idx == 2:
                icon = None if seg.upper() == "NONE" else seg.lower()
            else:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Unexpected extra field '{seg}' in '@app_slot {slot_str}'.",
                )
            positional_idx += 1

    app_id: str | None = None
    if target_raw is not None:
        normalized = target_raw[:-4].lower() if target_raw.lower().endswith(".txt") else target_raw.lower()
        app_id = normalized

    if state == "active":
        if not app_id:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Active '@app_slot {slot_str}' must specify a target APP_* script (for example 'APP_01_END_READER').",
            )
        if app_id not in available_apps and app_id not in PROCEDURAL_NATIVE_TARGETS:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Active '@app_slot {slot_str}' references '{target_raw}', but no matching 'APP_*.txt' file exists in raw_scripts/.",
            )
    else:
        if app_id is not None:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Slot {slot_str} has state '{state}' and must not bind an active target app (use 'NONE').",
            )

    if icon is None:
        icon = state

    return {
        "slot": slot_str,
        "slot_number": slot_num,
        "state": state,
        "app_id": app_id,
        "label": label,
        "icon": icon,
    }


def parse_phone_shell_file(path: Path, available_apps: set[str]) -> dict:
    """Parse `00_PHONE_SHELL.txt` into validated `phone_shell.json` dictionary."""
    lines = preprocess_file(path)
    filename = path.name

    network: str | None = None
    clock_default: str | None = None
    notifications: dict | None = None
    sound_default: str | None = None
    app_slots: list[dict] = []
    seen_slots: set[int] = set()

    for line_num, raw_cleaned, comment_only in lines:
        if comment_only:
            continue
        stripped = raw_cleaned.strip()
        if not stripped:
            continue

        _check_no_inline_tags(stripped, filename, line_num, "00_PHONE_SHELL.txt")

        if not stripped.startswith("@"):
            raise ScriptCompileError(
                filename,
                line_num,
                f"Unexpected text '{stripped}' in {filename} — expected an '@' shell command.",
            )

        parts = stripped.split(None, 1)
        cmd = parts[0]
        arg = parts[1].strip() if len(parts) > 1 else ""

        if cmd == "@network":
            val = arg.lower()
            if val not in VALID_NETWORK_MODES:
                allowed = ", ".join(sorted(VALID_NETWORK_MODES))
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Invalid '@network' mode '{arg}' — choose one of: {allowed}.",
                )
            network = val
        elif cmd == "@clock":
            clock_default = _parse_clock_value(arg, filename, line_num, "@clock")
        elif cmd == "@notifications":
            notifications = _parse_notifications(arg, filename, line_num)
        elif cmd == "@sound_default":
            val = arg.lower()
            if val not in VALID_SOUND_DEFAULTS:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Invalid '@sound_default' value '{arg}' — expected 'on', 'unmuted', 'muted', or 'off'.",
                )
            sound_default = VALID_SOUND_DEFAULTS[val]
        elif cmd == "@app_slot":
            slot_entry = _parse_app_slot(
                arg, filename, line_num, available_apps, seen_slots
            )
            app_slots.append(slot_entry)
        else:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Unknown shell command '{cmd}' — expected '@network', '@clock', '@notifications', '@sound_default', or '@app_slot'.",
            )

    missing_directives: list[str] = []
    if network is None:
        missing_directives.append("@network")
    if clock_default is None:
        missing_directives.append("@clock")
    if notifications is None:
        missing_directives.append("@notifications")
    if sound_default is None:
        missing_directives.append("@sound_default")
    if not app_slots:
        missing_directives.append("@app_slot")

    if missing_directives:
        raise ScriptCompileError(
            filename,
            0,
            f"Missing required phone shell directive(s): {', '.join(missing_directives)}.",
        )

    app_slots.sort(key=lambda s: s["slot_number"])

    return {
        "schema_version": SCHEMA_VERSION,
        "network": network,
        "clock_default": clock_default,
        "notifications": notifications,
        "sound_default": sound_default,
        "app_slots": app_slots,
    }


def _parse_stage_directive(
    stripped: str, filename: str, line_num: int
) -> tuple[str, dict]:
    """Parse an `@` stage directive inside an `APP_*.txt` file."""
    parts = stripped.split(None, 1)
    cmd = parts[0]
    arg = parts[1].strip() if len(parts) > 1 else ""

    if cmd != "@timestamp":
        _check_no_inline_tags(stripped, filename, line_num, f"'{cmd}' directive")
    else:
        _check_no_inline_tags(arg, filename, line_num, "'@timestamp' label")

    if cmd == "@layout":
        if not arg:
            raise ScriptCompileError(
                filename,
                line_num,
                "'@layout' requires a mode ('stream', 'clash 2', 'clash 3', 'crush', or 'scatter').",
            )
        tokens = arg.split()
        mode = tokens[0].lower()
        if mode in VALID_LAYOUT_SINGLE and len(tokens) == 1:
            return "layout_single", {"type": "layout", "mode": mode, "line": line_num}
        if mode == "clash":
            if len(tokens) != 2 or tokens[1] not in {"2", "3"}:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Invalid clash layout '{stripped}' — expected '@layout clash 2' or '@layout clash 3'.",
                )
            return "layout_clash", {
                "column_count": int(tokens[1]),
                "line": line_num,
            }
        raise ScriptCompileError(
            filename,
            line_num,
            f"Unknown layout mode '{arg}' — expected 'stream', 'clash 2', 'clash 3', 'crush', or 'scatter'.",
        )

    if cmd == "@pause":
        seconds, duration_ms = _parse_seconds_value(arg, filename, line_num, "@pause")
        return "event", {
            "type": "pause",
            "seconds": seconds,
            "duration_ms": duration_ms,
            "line": line_num,
        }

    if cmd == "@interrupt":
        seconds, duration_ms = _parse_seconds_value(
            arg, filename, line_num, "@interrupt"
        )
        return "event", {
            "type": "interrupt",
            "seconds": seconds,
            "duration_ms": duration_ms,
            "line": line_num,
        }

    if cmd == "@space":
        val = arg.lower()
        if val not in VALID_SPACES:
            allowed = ", ".join(sorted(VALID_SPACES))
            raise ScriptCompileError(
                filename,
                line_num,
                f"Invalid '@space' value '{arg}' — choose one of: {allowed}.",
            )
        return "event", {"type": "space", "size": val, "line": line_num}

    if cmd == "@require":
        val = arg.lower()
        if val not in VALID_REQUIRE_ACTIONS:
            allowed = ", ".join(sorted(VALID_REQUIRE_ACTIONS))
            raise ScriptCompileError(
                filename,
                line_num,
                f"Invalid '@require' action '{arg}' — choose one of: {allowed}.",
            )
        return "event", {"type": "require", "action": val, "line": line_num}

    if cmd == "@screen":
        val = arg.lower()
        if val not in VALID_SCREEN_EFFECTS:
            allowed = ", ".join(sorted(VALID_SCREEN_EFFECTS))
            raise ScriptCompileError(
                filename,
                line_num,
                f"Invalid '@screen' effect '{arg}' — choose one of: {allowed}.",
            )
        return "event", {"type": "screen", "effect": val, "line": line_num}

    if cmd == "@sound":
        val = arg.lower()
        if val not in VALID_SOUNDS:
            allowed = ", ".join(sorted(VALID_SOUNDS))
            raise ScriptCompileError(
                filename,
                line_num,
                f"Invalid '@sound' cue '{arg}' — choose one of: {allowed}.",
            )
        return "event", {
            "type": "sound",
            "cue": val,
            "respects_mute": True,
            "line": line_num,
        }

    if cmd == "@haptic":
        val = arg.lower()
        if val not in VALID_HAPTICS:
            allowed = ", ".join(sorted(VALID_HAPTICS))
            raise ScriptCompileError(
                filename,
                line_num,
                f"Invalid '@haptic' pattern '{arg}' — choose one of: {allowed}.",
            )
        return "event", {"type": "haptic", "pattern": val, "line": line_num}

    if cmd == "@clock":
        clock_val = _parse_clock_value(arg, filename, line_num, "@clock")
        return "event", {"type": "clock", "time": clock_val, "line": line_num}

    if cmd == "@timestamp":
        if not arg:
            raise ScriptCompileError(
                filename,
                line_num,
                "'@timestamp' requires a non-empty label.",
            )
        return "event", {"type": "timestamp", "label": arg, "line": line_num}

    raise ScriptCompileError(
        filename,
        line_num,
        f"Unknown '@' command '{cmd}' in {filename}.",
    )


def _parse_boot_jargon_node(text: str, filename: str, line_num: int) -> dict:
    if not text:
        raise ScriptCompileError(
            filename, line_num, "'@boot_jargon' requires non-empty jargon text."
        )
    spans = parse_inline_spans(text, filename, line_num)
    node: dict = {"type": "boot_jargon", "spans": spans, "line": line_num}
    rendered = _render_spans_text(spans)
    if rendered is not None:
        node["text"] = rendered
    return node


def _parse_boot_sinscript_node(arg: str, filename: str, line_num: int) -> dict:
    if "|" not in arg:
        raise ScriptCompileError(
            filename,
            line_num,
            "'@boot_sinscript' requires '<weight> | <ASCII phrase>' (for example '@boot_sinscript 0.22 | WELCOME TO SCAARD').",
        )
    raw_weight, raw_phrase = arg.split("|", 1)
    weight_str = raw_weight.strip()
    phrase = raw_phrase.strip()
    try:
        weight = float(weight_str)
    except ValueError as exc:
        raise ScriptCompileError(
            filename,
            line_num,
            f"Invalid '@boot_sinscript' weight '{weight_str}' — expected a float in (0.0, 1.0].",
        ) from exc
    if not math.isfinite(weight) or weight <= 0.0 or weight > 1.0:
        raise ScriptCompileError(
            filename,
            line_num,
            f"'@boot_sinscript' weight {weight} is out of bounds — expected 0.0 < weight <= 1.0.",
        )
    if phrase.startswith("{{") and phrase.endswith("}}"):
        inner = phrase[2:-2].strip()
        if ":" in inner:
            kind, payload = inner.split(":", 1)
            if kind.strip() == "sinscript":
                phrase = payload.strip()
    pua_text = transcode_sinscript_to_pua(phrase, filename, line_num)
    return {
        "type": "boot_sinscript",
        "weight": weight,
        "text": pua_text,
        "length": len(pua_text),
        "line": line_num,
    }


def _parse_boot_callout_node(arg: str, filename: str, line_num: int) -> dict:
    if not arg:
        raise ScriptCompileError(
            filename, line_num, "'@boot_callout' requires non-empty callout text."
        )
    spans = parse_inline_spans(arg, filename, line_num)
    node: dict = {"type": "boot_callout", "spans": spans, "line": line_num}
    rendered = _render_spans_text(spans)
    if rendered is not None:
        node["text"] = rendered
    return node


def _parse_terminal_cmd_fields(
    fields: dict[str, str], filename: str, start_line: int
) -> dict:
    allowed_keys = {"match", "output", "haptic", "latch_step", "requires_root"}
    for key in fields:
        if key not in allowed_keys:
            raise ScriptCompileError(
                filename,
                start_line,
                f"Unknown '@terminal_cmd' field '{key}' — expected match, output, haptic, latch_step, or requires_root.",
            )

    raw_match = fields.get("match", "").strip()
    if not raw_match:
        raise ScriptCompileError(
            filename,
            start_line,
            "'@terminal_cmd' requires a non-empty 'match' field.",
        )
    _check_no_inline_tags(raw_match, filename, start_line, "'@terminal_cmd' match")
    matches = [m.strip() for m in raw_match.split(",") if m.strip()]
    if not matches:
        raise ScriptCompileError(
            filename,
            start_line,
            "'@terminal_cmd' 'match' field must list at least one command token.",
        )

    raw_output = fields.get("output", "").strip()
    if not raw_output:
        raise ScriptCompileError(
            filename,
            start_line,
            "'@terminal_cmd' requires a non-empty 'output' field.",
        )
    output_spans = parse_inline_spans(raw_output, filename, start_line)
    rendered_output = _render_spans_text(output_spans)

    haptic: str | None = None
    if "haptic" in fields:
        h_val = fields["haptic"].strip().lower()
        if h_val not in {"", "none"}:
            if h_val not in VALID_HAPTICS:
                allowed = ", ".join(sorted(VALID_HAPTICS))
                raise ScriptCompileError(
                    filename,
                    start_line,
                    f"Invalid '@terminal_cmd' haptic '{fields['haptic']}' — expected 'none' or one of: {allowed}.",
                )
            haptic = h_val

    latch_step: int | None = None
    if "latch_step" in fields:
        ls_val = fields["latch_step"].strip().lower()
        if ls_val not in {"", "none"}:
            if not POSITIVE_INT_RE.fullmatch(ls_val):
                raise ScriptCompileError(
                    filename,
                    start_line,
                    f"Invalid '@terminal_cmd' latch_step '{fields['latch_step']}' — expected a positive integer or 'none'.",
                )
            latch_step = int(ls_val)

    requires_root = False
    if "requires_root" in fields:
        rr_val = fields["requires_root"].strip().lower()
        if rr_val not in {"true", "false"}:
            raise ScriptCompileError(
                filename,
                start_line,
                f"Invalid '@terminal_cmd' requires_root '{fields['requires_root']}' — expected 'true' or 'false'.",
            )
        requires_root = rr_val == "true"

    return {
        "type": "terminal_cmd",
        "match": matches,
        "output": rendered_output if rendered_output is not None else "",
        "output_spans": output_spans,
        "haptic": haptic,
        "latch_step": latch_step,
        "requires_root": requires_root,
        "line": start_line,
    }


def _parse_terminal_cmd_inline(arg: str, filename: str, line_num: int) -> dict:
    segments = _split_pipes_outside_tags(arg)
    fields: dict[str, str] = {}
    positional_keys = ("match", "output")
    pos_idx = 0
    for seg in segments:
        if not seg:
            continue
        # Distinguish key: value (where key is a known field name) from positional output containing colons
        matched_key = None
        if ":" in seg:
            candidate, val = seg.split(":", 1)
            c_lower = candidate.strip().lower()
            if c_lower in {"match", "output", "haptic", "latch_step", "requires_root"}:
                matched_key = c_lower
                if matched_key in fields:
                    raise ScriptCompileError(
                        filename,
                        line_num,
                        f"Duplicate field '{matched_key}' in '@terminal_cmd'.",
                    )
                fields[matched_key] = val.strip()
        if matched_key is None:
            if pos_idx < len(positional_keys):
                pkey = positional_keys[pos_idx]
                if pkey in fields:
                    raise ScriptCompileError(
                        filename,
                        line_num,
                        f"Duplicate field '{pkey}' in '@terminal_cmd'.",
                    )
                fields[pkey] = seg
                pos_idx += 1
            else:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Unexpected segment '{seg}' in '@terminal_cmd' — expected key: value fields.",
                )
    return _parse_terminal_cmd_fields(fields, filename, line_num)


def _parse_persona_template_line(
    raw_line: str, filename: str, line_num: int
) -> tuple[str, dict]:
    _check_no_inline_tags(raw_line, filename, line_num, "@persona_templates")
    item = raw_line[1:].strip() if raw_line.startswith("-") else raw_line.strip()
    segments = [s.strip() for s in item.split("|")]
    head = segments[0]
    if ":" not in head:
        raise ScriptCompileError(
            filename,
            line_num,
            f"Malformed '@persona_templates' entry '{raw_line}' — expected '- <persona>: <template_id> [| triggers: cmd1, cmd2]'.",
        )
    persona_key, template_id = [p.strip() for p in head.split(":", 1)]
    if not persona_key or not template_id:
        raise ScriptCompileError(
            filename,
            line_num,
            "'@persona_templates' entry requires both a non-empty persona key and template ID.",
        )
    triggers: list[str] = []
    for seg in segments[1:]:
        if not seg:
            continue
        if ":" in seg:
            k, v = seg.split(":", 1)
            if k.strip().lower() != "triggers":
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Unknown '@persona_templates' option '{k.strip()}' — expected 'triggers'.",
                )
            triggers = [t.strip() for t in v.split(",") if t.strip()]
        else:
            triggers = [t.strip() for t in seg.split(",") if t.strip()]
    return persona_key.lower(), {"template_id": template_id, "triggers": triggers}


def parse_app_file(path: Path, speakers: dict[str, dict]) -> dict:
    """Parse an `APP_*.txt` script into its compiled JSON bundle dictionary."""
    lines = preprocess_file(path)
    filename = path.name
    app_id = path.stem.lower()

    nodes: list[dict] = []
    current_layout = "stream"
    current_speaker: str | None = None

    # Active `@layout clash N` state
    clash_state: dict | None = None

    # Active `@live_model` state
    live_model_state: dict | None = None
    live_model_section: str | None = None

    # Active `APP_02_LIVE_TERMINAL` block states
    boot_ascii_state: dict | None = None
    boot_jargon_block_line: int | None = None
    terminal_cmd_state: dict | None = None
    boot_sinscript_nodes: list[dict] = []

    def flush_clash(trigger_line: int) -> None:
        nonlocal clash_state, current_speaker
        if clash_state is None:
            return
        expected = clash_state["column_count"]
        columns = clash_state["columns"]
        start_line = clash_state["line"]
        if len(columns) != expected:
            raise ScriptCompileError(
                filename,
                start_line,
                f"'@layout clash {expected}' expected {expected} columns separated by '---', but found {len(columns)} column(s) before line {trigger_line}.",
            )
        for idx, col_items in enumerate(columns, start=1):
            if not col_items:
                raise ScriptCompileError(
                    filename,
                    start_line,
                    f"Column {idx} in '@layout clash {expected}' is empty.",
                )
        nodes.append(
            {
                "type": "clash",
                "column_count": expected,
                "columns": [
                    {"index": idx, "items": col_items}
                    for idx, col_items in enumerate(columns)
                ],
                "line": start_line,
            }
        )
        clash_state = None
        current_speaker = None

    def append_item(item: dict) -> None:
        if clash_state is not None:
            clash_state["columns"][-1].append(item)
        else:
            nodes.append(item)

    for line_num, raw_cleaned, comment_only in lines:
        if comment_only:
            continue
        stripped = raw_cleaned.strip()

        # Handle `@boot_ascii ... @end_boot_ascii` block (preserving leading spaces!)
        if boot_ascii_state is not None:
            if stripped == "@end_boot_ascii":
                rows = boot_ascii_state["rows"]
                start_line = boot_ascii_state["line"]
                if not (BOOT_ASCII_MIN_ROWS <= len(rows) <= BOOT_ASCII_MAX_ROWS):
                    raise ScriptCompileError(
                        filename,
                        start_line,
                        f"'@boot_ascii' block must contain between {BOOT_ASCII_MIN_ROWS} and {BOOT_ASCII_MAX_ROWS} rows (found {len(rows)}).",
                    )
                nodes.append(
                    {
                        "type": "boot_ascii",
                        "rows": rows,
                        "row_count": len(rows),
                        "max_columns": max(len(r) for r in rows),
                        "line": start_line,
                    }
                )
                boot_ascii_state = None
                continue
            if not stripped:
                continue
            if stripped.startswith("@"):
                cmd = stripped.split()[0]
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Unexpected directive '{cmd}' inside '@boot_ascii' block (missing '@end_boot_ascii').",
                )
            _check_no_inline_tags(raw_cleaned, filename, line_num, "@boot_ascii")
            if len(raw_cleaned) > BOOT_ASCII_MAX_COLS:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"'@boot_ascii' row exceeds maximum width of {BOOT_ASCII_MAX_COLS} columns ({len(raw_cleaned)} columns).",
                )
            boot_ascii_state["rows"].append(raw_cleaned)
            continue

        if not stripped:
            continue

        # Handle `@boot_jargon ... @end_boot_jargon` block
        if boot_jargon_block_line is not None:
            if stripped == "@end_boot_jargon":
                boot_jargon_block_line = None
                continue
            if stripped.startswith("@"):
                cmd = stripped.split()[0]
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Unexpected directive '{cmd}' inside '@boot_jargon' block (missing '@end_boot_jargon').",
                )
            nodes.append(_parse_boot_jargon_node(stripped, filename, line_num))
            continue

        # Handle `@terminal_cmd ... @end_terminal_cmd` block
        if terminal_cmd_state is not None:
            if stripped == "@end_terminal_cmd":
                nodes.append(
                    _parse_terminal_cmd_fields(
                        terminal_cmd_state["fields"],
                        filename,
                        terminal_cmd_state["line"],
                    )
                )
                terminal_cmd_state = None
                continue
            if stripped.startswith("@"):
                cmd = stripped.split()[0]
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Unexpected directive '{cmd}' inside '@terminal_cmd' block (missing '@end_terminal_cmd').",
                )
            if ":" not in stripped:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Malformed line '{stripped}' inside '@terminal_cmd' block — expected 'field: value'.",
                )
            raw_k, raw_v = stripped.split(":", 1)
            k = raw_k.strip().lower()
            if k in terminal_cmd_state["fields"]:
                raise ScriptCompileError(
                    filename, line_num, f"Duplicate field '{k}' in '@terminal_cmd' block."
                )
            terminal_cmd_state["fields"][k] = raw_v.strip()
            continue

        # Handle `@live_model ... @end_live_model` block
        if live_model_state is not None:
            if stripped == "@end_live_model":
                has_any = (
                    bool(live_model_state["context_rules"])
                    or bool(live_model_state["persona_templates"])
                    or bool(live_model_state["root_system_prompt_lines"])
                )
                if not has_any:
                    raise ScriptCompileError(
                        filename,
                        live_model_state["line"],
                        "'@live_model' block must define at least one rule under '@context_rules:', '@persona_templates:', or '@root_system_prompt:'.",
                    )
                live_node: dict = {
                    "type": "live_model",
                    "speaker_id": live_model_state["speaker_id"],
                    "context_rules": live_model_state["context_rules"],
                    "await_user_input": live_model_state["await_user_input"],
                    "line": live_model_state["line"],
                }
                if live_model_state["has_persona_templates"]:
                    live_node["persona_templates"] = live_model_state[
                        "persona_templates"
                    ]
                if live_model_state["has_root_system_prompt"]:
                    live_node["root_system_prompt"] = "\n".join(
                        live_model_state["root_system_prompt_lines"]
                    )
                nodes.append(live_node)
                live_model_state = None
                live_model_section = None
                continue

            if stripped.startswith("@context_rules"):
                rest = stripped[len("@context_rules") :].strip()
                if rest and not rest.startswith(":"):
                    raise ScriptCompileError(
                        filename,
                        line_num,
                        "Expected ':' after '@context_rules' (write '@context_rules:').",
                    )
                inline_rule = rest[1:].strip() if rest.startswith(":") else ""
                live_model_section = "context_rules"
                if inline_rule:
                    _check_no_inline_tags(
                        inline_rule, filename, line_num, "@context_rules"
                    )
                    live_model_state["context_rules"].append(inline_rule)
                continue

            if stripped.startswith("@persona_templates"):
                rest = stripped[len("@persona_templates") :].strip()
                if rest and not rest.startswith(":"):
                    raise ScriptCompileError(
                        filename,
                        line_num,
                        "Expected ':' after '@persona_templates' (write '@persona_templates:').",
                    )
                inline_entry = rest[1:].strip() if rest.startswith(":") else ""
                live_model_section = "persona_templates"
                live_model_state["has_persona_templates"] = True
                if inline_entry:
                    pkey, pdata = _parse_persona_template_line(
                        inline_entry, filename, line_num
                    )
                    live_model_state["persona_templates"][pkey] = pdata
                continue

            if stripped.startswith("@root_system_prompt"):
                rest = stripped[len("@root_system_prompt") :].strip()
                if rest and not rest.startswith(":"):
                    raise ScriptCompileError(
                        filename,
                        line_num,
                        "Expected ':' after '@root_system_prompt' (write '@root_system_prompt:').",
                    )
                inline_prompt = rest[1:].strip() if rest.startswith(":") else ""
                live_model_section = "root_system_prompt"
                live_model_state["has_root_system_prompt"] = True
                if inline_prompt:
                    _check_no_inline_tags(
                        inline_prompt, filename, line_num, "@root_system_prompt"
                    )
                    live_model_state["root_system_prompt_lines"].append(inline_prompt)
                continue

            if stripped.startswith("@await_user_input"):
                rest = stripped[len("@await_user_input") :].strip()
                if rest.startswith(":"):
                    rest = rest[1:].strip()
                val_lower = rest.lower()
                if val_lower not in {"true", "false"}:
                    raise ScriptCompileError(
                        filename,
                        line_num,
                        f"Invalid '@await_user_input' value '{rest}' — expected 'true' or 'false'.",
                    )
                live_model_state["await_user_input"] = val_lower == "true"
                live_model_section = None
                continue

            if stripped.startswith("@"):
                cmd = stripped.split()[0]
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Unknown or misplaced command '{cmd}' inside '@live_model' block (did you forget '@end_live_model'?).",
                )

            if live_model_section == "context_rules":
                _check_no_inline_tags(stripped, filename, line_num, "@context_rules")
                rule_text = (
                    stripped[1:].strip() if stripped.startswith("-") else stripped
                )
                if rule_text:
                    live_model_state["context_rules"].append(rule_text)
                continue

            if live_model_section == "persona_templates":
                pkey, pdata = _parse_persona_template_line(stripped, filename, line_num)
                if pkey in live_model_state["persona_templates"]:
                    raise ScriptCompileError(
                        filename,
                        line_num,
                        f"Duplicate persona template '{pkey}' inside '@persona_templates:'.",
                    )
                live_model_state["persona_templates"][pkey] = pdata
                continue

            if live_model_section == "root_system_prompt":
                _check_no_inline_tags(
                    stripped, filename, line_num, "@root_system_prompt"
                )
                prompt_line = (
                    stripped[1:].strip() if stripped.startswith("-") else stripped
                )
                if prompt_line:
                    live_model_state["root_system_prompt_lines"].append(prompt_line)
                continue

            raise ScriptCompileError(
                filename,
                line_num,
                f"Unexpected line '{stripped}' inside '@live_model' block — place entries under '@context_rules:', '@persona_templates:', or '@root_system_prompt:'.",
            )

        # Outside active blocks:
        if stripped in {
            "@end_live_model",
            "@end_boot_ascii",
            "@end_boot_jargon",
            "@end_terminal_cmd",
        }:
            raise ScriptCompileError(
                filename,
                line_num,
                f"Found '{stripped}' without a matching opening block directive.",
            )

        if stripped == "@boot_ascii" or stripped.startswith("@boot_ascii "):
            flush_clash(line_num)
            arg = stripped[len("@boot_ascii") :].strip()
            if arg:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "'@boot_ascii' opens a multi-line block terminated by '@end_boot_ascii' — place ASCII rows on subsequent lines.",
                )
            boot_ascii_state = {"rows": [], "line": line_num}
            continue

        if stripped == "@boot_jargon" or stripped.startswith("@boot_jargon "):
            flush_clash(line_num)
            arg = stripped[len("@boot_jargon") :].strip()
            if arg:
                nodes.append(_parse_boot_jargon_node(arg, filename, line_num))
            else:
                boot_jargon_block_line = line_num
            continue

        if stripped == "@boot_sinscript" or stripped.startswith("@boot_sinscript "):
            flush_clash(line_num)
            arg = stripped[len("@boot_sinscript") :].strip()
            bs_node = _parse_boot_sinscript_node(arg, filename, line_num)
            nodes.append(bs_node)
            boot_sinscript_nodes.append(bs_node)
            continue

        if stripped == "@boot_callout" or stripped.startswith("@boot_callout "):
            flush_clash(line_num)
            arg = stripped[len("@boot_callout") :].strip()
            nodes.append(_parse_boot_callout_node(arg, filename, line_num))
            continue

        if stripped == "@terminal_cmd" or stripped.startswith("@terminal_cmd "):
            flush_clash(line_num)
            arg = stripped[len("@terminal_cmd") :].strip()
            if arg:
                nodes.append(_parse_terminal_cmd_inline(arg, filename, line_num))
            else:
                terminal_cmd_state = {"fields": {}, "line": line_num}
            continue

        if stripped.startswith("@live_model"):
            flush_clash(line_num)
            arg = stripped[len("@live_model") :].strip()
            match = SPEAKER_HEADER_RE.fullmatch(arg)
            if not match:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "Expected speaker reference in brackets after '@live_model' (for example '@live_model [Speaker_ID]').",
                )
            speaker_id = match.group(1)
            if speaker_id not in speakers:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Undefined speaker '[{speaker_id}]' in '@live_model' — not found in 01_SPEAKERS.txt.",
                )
            live_model_state = {
                "speaker_id": speaker_id,
                "context_rules": [],
                "persona_templates": {},
                "has_persona_templates": False,
                "root_system_prompt_lines": [],
                "has_root_system_prompt": False,
                "await_user_input": True,
                "line": line_num,
            }
            live_model_section = None
            continue

        if stripped == "---":
            if clash_state is None:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    "Column divider '---' is only valid inside '@layout clash 2' or '@layout clash 3'.",
                )
            if len(clash_state["columns"]) >= clash_state["column_count"]:
                expected = clash_state["column_count"]
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Too many '---' dividers in '@layout clash {expected}' — maximum {expected} columns allowed.",
                )
            clash_state["columns"].append([])
            current_speaker = None
            continue

        if stripped.startswith("@"):
            kind, data = _parse_stage_directive(stripped, filename, line_num)
            if kind == "layout_single":
                flush_clash(line_num)
                current_layout = data["mode"]
                nodes.append(data)
            elif kind == "layout_clash":
                flush_clash(line_num)
                current_layout = "clash"
                current_speaker = None
                clash_state = {
                    "column_count": data["column_count"],
                    "line": data["line"],
                    "columns": [[]],
                }
            else:
                append_item(data)
            continue

        if stripped.startswith("[") and stripped.endswith("]") and "{{" not in stripped:
            match = SPEAKER_HEADER_RE.fullmatch(stripped)
            if not match:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Malformed speaker reference '{stripped}' — expected '[Speaker_ID]'.",
                )
            speaker_id = match.group(1)
            if speaker_id not in speakers:
                raise ScriptCompileError(
                    filename,
                    line_num,
                    f"Undefined speaker '[{speaker_id}]' — not declared in 01_SPEAKERS.txt.",
                )
            current_speaker = speaker_id
            continue

        # Dialogue utterance line
        if current_speaker is None:
            raise ScriptCompileError(
                filename,
                line_num,
                "Dialogue line appears before any '[Speaker_ID]' speaker tag.",
            )

        spans = parse_inline_spans(stripped, filename, line_num)
        utterance: dict = {
            "type": "utterance",
            "speaker_id": current_speaker,
            "spans": spans,
            "line": line_num,
        }
        if clash_state is None:
            utterance["layout"] = current_layout
        append_item(utterance)

    if boot_ascii_state is not None:
        raise ScriptCompileError(
            filename,
            boot_ascii_state["line"],
            "Unclosed '@boot_ascii' block — missing '@end_boot_ascii' before end of file.",
        )
    if boot_jargon_block_line is not None:
        raise ScriptCompileError(
            filename,
            boot_jargon_block_line,
            "Unclosed '@boot_jargon' block — missing '@end_boot_jargon' before end of file.",
        )
    if terminal_cmd_state is not None:
        raise ScriptCompileError(
            filename,
            terminal_cmd_state["line"],
            "Unclosed '@terminal_cmd' block — missing '@end_terminal_cmd' before end of file.",
        )
    if live_model_state is not None:
        raise ScriptCompileError(
            filename,
            live_model_state["line"],
            "Unclosed '@live_model' block — missing '@end_live_model' before end of file.",
        )

    if boot_sinscript_nodes:
        total_weight = sum(node["weight"] for node in boot_sinscript_nodes)
        if abs(total_weight - 1.0) > BOOT_SINSCRIPT_WEIGHT_TOLERANCE:
            raise ScriptCompileError(
                filename,
                boot_sinscript_nodes[0]["line"],
                f"'@boot_sinscript' weights must sum to 1.0 ± {BOOT_SINSCRIPT_WEIGHT_TOLERANCE} (got {total_weight:.6f}).",
            )

    last_line = lines[-1][0] if lines else 1
    flush_clash(last_line)

    return {
        "schema_version": SCHEMA_VERSION,
        "app_id": app_id,
        "source_file": filename,
        "nodes": nodes,
    }


def _write_validated_json(output_path: Path, payload: dict) -> None:
    serialized = json.dumps(payload, indent=2, ensure_ascii=False) + "\n"
    if "//" in serialized:
        raise RuntimeError(
            f"Firewall violation: '//' sequence detected in compiled output for {output_path.name}."
        )
    output_path.write_text(serialized, encoding="utf-8")


def compile_all(raw_dir: Path, out_dir: Path) -> dict[str, Path]:
    """Compile all `.txt` scripts in `raw_dir` into JSON bundles inside `out_dir`."""
    if not raw_dir.exists() or not raw_dir.is_dir():
        raise ScriptCompileError(
            str(raw_dir), 0, "Raw scripts folder does not exist."
        )

    shell_path = raw_dir / "00_PHONE_SHELL.txt"
    speakers_path = raw_dir / "01_SPEAKERS.txt"

    if not shell_path.is_file():
        raise ScriptCompileError(
            "00_PHONE_SHELL.txt", 0, "Required file '00_PHONE_SHELL.txt' is missing from raw_scripts/."
        )
    if not speakers_path.is_file():
        raise ScriptCompileError(
            "01_SPEAKERS.txt", 0, "Required file '01_SPEAKERS.txt' is missing from raw_scripts/."
        )

    all_txt_files = sorted(raw_dir.glob("*.txt"))
    app_files: list[Path] = []
    for txt_file in all_txt_files:
        if txt_file.name in {"00_PHONE_SHELL.txt", "01_SPEAKERS.txt"}:
            continue
        if txt_file.name.startswith("APP_") and len(txt_file.stem) > 4:
            app_files.append(txt_file)
        else:
            raise ScriptCompileError(
                txt_file.name,
                0,
                "Unexpected script filename — expected '00_PHONE_SHELL.txt', '01_SPEAKERS.txt', or 'APP_*.txt'.",
            )

    speakers_bundle = parse_speakers_file(speakers_path)
    speakers_map = speakers_bundle["speakers"]

    available_apps = {app_file.stem.lower() for app_file in app_files}
    shell_bundle = parse_phone_shell_file(shell_path, available_apps)

    compiled_apps: list[tuple[str, dict]] = []
    for app_file in app_files:
        app_bundle = parse_app_file(app_file, speakers_map)
        compiled_apps.append((app_bundle["app_id"], app_bundle))

    out_dir.mkdir(parents=True, exist_ok=True)
    written: dict[str, Path] = {}

    shell_out = out_dir / "phone_shell.json"
    _write_validated_json(shell_out, shell_bundle)
    written["phone_shell"] = shell_out

    speakers_out = out_dir / "speakers.json"
    _write_validated_json(speakers_out, speakers_bundle)
    written["speakers"] = speakers_out

    for app_id, app_bundle in compiled_apps:
        app_out = out_dir / f"{app_id}.json"
        _write_validated_json(app_out, app_bundle)
        written[app_id] = app_out

    return written


def main(argv: list[str] | None = None) -> int:
    args = argv if argv is not None else sys.argv[1:]
    repo_root = Path(__file__).resolve().parent.parent
    raw_dir = Path(args[0]) if len(args) >= 1 else repo_root / "raw_scripts"
    out_dir = (
        Path(args[1])
        if len(args) >= 2
        else repo_root / "app" / "src" / "main" / "assets" / "compiled"
    )

    try:
        written = compile_all(raw_dir, out_dir)
    except ScriptCompileError as err:
        print(f"SCRIPT COMPILE ERROR: {err}", file=sys.stderr)
        return 1

    print(f"Compiled {len(written)} JSON bundle(s) into {out_dir}:")
    for key, out_path in written.items():
        print(f"  - {key}: {out_path.name}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
