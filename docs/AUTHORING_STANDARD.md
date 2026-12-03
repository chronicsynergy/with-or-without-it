# Pre-Existing Plain-Text Authoring Standard (`LCK0`)

All creative writing lives in UTF-8 `.txt` files inside `raw_scripts/` and compiles into `app/src/main/assets/compiled/` via `tools/compile_scripts.py`.

## 1. Standard Script Files
- `00_PHONE_SHELL.txt` — Fake Phone OS lock screen, status-bar defaults, silent `18 / 21 / 22` clues, home-screen icon grid, and `"SIM / Network Key"` cloud gate.
- `01_SPEAKERS.txt` — Master Speaker Registry (`[Speaker_ID]`, `Name: NONE` or handle, `Color`, `Font` [`serif`|`sans`|`mono`|`pixel`|`handwritten`], `Size` [`whisper`|`small`|`normal`|`large`|`shout`|`screen`], `Align` [`left`|`center`|`right`], `Speed` [`instant`|`slow`|`measured`|`fast`|`frantic`]).
- `APP_01_END_READER.txt` — Script for Micro App 01 (Nameless Dark-Mode Messenger / *End Poem* Speaker Reader).
- `APP_02_LIVE_TERMINAL.txt` — Persona & rules for Micro App 02 (Live Responding Model Terminal).
- `APP_03_[NAME].txt`+ — Future self-contained expansion micro apps.

## 2. Stage & Pacing Directives (`@` Lines)
- `@layout stream` | `@layout clash 2` (or `3`, columns separated by `---`) | `@layout crush` | `@layout scatter`
- `@pause <seconds>s` | `@space abyss` | `@space large` | `@require tap` | `@interrupt <seconds>s`
- `@screen shatter` | `@screen clear`
- `@sound tick` | `@sound latch-shut` | `@sound static` (respects Fake Phone Mute toggle)
- `@haptic pulse` | `@haptic heartbeat`
- `@clock 18:18` | `@clock 18:22` | `@timestamp <label>`

## 3. Inline Word-Bending, Pronouns & Omissions (`{{...}}`)
- `{{bend: wordA | wordB}}` — Oscillates or touch-splits between two simultaneous meanings.
- `{{pronoun: I / you / he / she / they / we / it}}` — Cycles across listed pronouns (tap to lock/unlock).
- `{{pry: surface phrase || hidden inner thought}}` — Hold or two-finger spread parts the surface line to reveal the inner thought.
- `{{anim: tremble|breathe|glitch|fade | phrase}}` and `{{size: whisper|shout | phrase}}`
- `{{omit: scramble N}}` — Live `60fps` `§k` width-matched symbol cycling storing integer `N` only.
- `{{omit: redact N}}` — Static `N`-character solid redaction bar. All `//` comments are permanently stripped during compilation.
- `{{omit: strike | phrase}}` | `{{omit: backspace | first -> kept}}` | `{{omit: system "[DELETED BY SYSTEM — SLOT 22]"}}`

## 4. Live Cloud AI Block (`BL-4: B`)
- `@network mandatory_cloud_ai` in `00_PHONE_SHELL.txt` gates micro apps behind an active Cloud AI SIM key.
- `@live_model [Speaker_ID]` ... `@context_rules:` ... `@await_user_input: true` ... `@end_live_model` streams live model replies in `[Speaker_ID]` styling.
