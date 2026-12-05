# AUTHORING_STANDARD.md — Plain-Text Script & Compiler Specification

- **Scope:** Loaded ONLY when editing `raw_scripts/` or `tools/compile_scripts.py` (`< 4,096` Bytes).
- **Temporal State Tag:** `SEALED — CONTINUOUSLY RE-OPENABLE UPON NEW UPSTREAM STANDARDS OR EMPIRICAL EVIDENCE`

---

## 1. Script Files & `//` Comment-Stripping Firewall (`INV-01`, `INV-06`)

- Author UTF-8 `.txt` scripts in `raw_scripts/` and compile via `tools/compile_scripts.py` (Python 3 stdlib only) to `app/src/main/assets/compiled/*.json`.
- `tools/compile_scripts.py` strips `100%` of full-line, end-of-line, and inline `//` comments prior to tokenization (`0` notes in `.json` or `.apk`).
- Standard files: `00_PHONE_SHELL.txt`, `01_SPEAKERS.txt`, `APP_02_LIVE_TERMINAL.txt` (`SYS.MIRROR`), `APP_01_END_READER.txt` (`Micro App 01`), `APP_03_STACK.txt` (`STACK`), and `APP_04+` expansions.

---

## 2. Shell, Stage, Audio & Haptic Directives (`@` Lines)

- **Shell:** `@network mandatory_cloud_ai`, `@clock 18:18` | `18:22`, `@notifications <mode> <count>`, `@sound_default <bool>`, `@app_slot <slot_id> | <state> | <target> | label: <val> | icon: <val>`, `@timestamp <label>`.
- **Stage & Pacing:** `@layout stream` | `clash 2` | `clash 3` (`---` separator) | `crush` | `scatter`, `@pause <n>s`, `@space small|normal|large|abyss`, `@require tap`, `@interrupt <n>s`, `@screen shatter|clear`.
- **Audio & Haptics (Mute-governed):** `@sound tick|latch-shut|static`, `@haptic pulse|heartbeat`.

---

## 3. Inline Spans (`{{...}}`) & PUA Transcoding

- `{{bend: wordA | wordB}}` — dual-meaning oscillation at native VSYNC (`120Hz+`).
- `{{pronoun: I / you / he / she / they / we / it}}` — tap-locked pronoun cycle.
- `{{pry: surface || hidden}}` — hold/spread hidden inner thought.
- `{{anim: tremble|breathe|glitch|fade | phrase}}`, `{{size: whisper|small|normal|large|shout|screen | phrase}}`.
- `{{omit: scramble N}}` — stores integer `length: N` only (`0` plaintext); mutates width-matched glyphs every VSYNC tick (`120`/`90`/`60` swaps/sec).
- `{{omit: redact N}}` — stores integer `length: N` only (`0` plaintext).
- `{{omit: strike | phrase}}`, `{{omit: backspace | erased -> kept}}`, `{{omit: system "LABEL"}}`.
- `{{sinscript: ...}}` (`ENG-FONT-M0`) — transcodes ASCII/script tokens into `sinscript.ttf` PUA `U+E000`–`U+E07F` (`galactic.ttf` uses `U+EB40`–`U+EB5F`).

---

## 4. `APP_02_LIVE_TERMINAL.txt` (`SYS.MIRROR`) Schemas

- `@boot_jargon`: ultra-fast unreadable jargon lines emitted during `#000000` stdout boot.
- `@boot_ascii`: monospaced ASCII block (`<= 34` columns wide per line so `mono.ttf` never wraps on `Compact` viewports).
- `@boot_sinscript`: `{{sinscript: ...}}` PUA boot line rendered with `LineHeightStyle.Mode.PerLine`.
- `@boot_callout`: flat ANSI-prefixed status/warning callout line.
- `@terminal_cmd`: local deterministic command handler entry (e.g., `/report`, `help`, `clear`).
- `@live_model [Speaker_ID]` ... `@context_rules:` ... `@await_user_input: true` ... `@end_live_model`: live Firebase AI Logic (`BoM 35.2.0`) + App Check session block (`0` hardcoded API keys).
