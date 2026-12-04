# AUTHORING_STANDARD.md — WITH_OR_WITHOUT_IT Plain-Text Script & Compiler Specification

- **Document Classification:** `PLAIN-TEXT SCRIPT AUTHORING, DIRECTIVE & COMPILER SCHEMA SPECIFICATION`
- **Temporal State Tag:** `CLOSED — BOUNDED TO [2026-12-04] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`
- **Authorizing Command:** `CMDUSREXE GOVV06 TANDEM_V06_ROADMAP_ARCHITECTURE_ATTRIBUTION_AND_GOVERNANCE_SYNC` *(advancing `v0.3` `CMDUSREXE M3SYNC1` and Day-0 `CMDUSREXE LCK0` baseline for `v0.6` synchronization)*
- **Target Repository Path:** `/docs/AUTHORING_STANDARD.md`
- **Synchronized Governance & Roadmap Bindings:** `/READABLE_MAP.md` (`v0.6+`), `/TECHNICAL_MAP.md` (`v0.6+`), `/AGENTS.md`, `/THIRD_PARTY_NOTICES.md`, `/docs/ARCHITECTURE_BLUEPRINT.md`, `/docs/governance/END_USER_TOS.md` (`QUOTED "TERMS OF SERVICE" NON-LEGAL COVENANT`), `/docs/governance/MILA.md`, `/docs/governance/MILA_POST_TURN_1.md`
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** Incorporates `LEX-00`–`LEX-54` verbatim by cross-reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`) and `/TECHNICAL_MAP.md` (`SEC-00A`).
- **Normative Keyword Convention (`BCP 14`):** The key words `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`, `SHOULD`, `SHOULD NOT`, `RECOMMENDED`, `NOT RECOMMENDED`, `MAY`, and `OPTIONAL` in this document are to be interpreted as described in `BCP 14` (`RFC 2119`, `RFC 8174`) when, and only when, words appear in all capitals outside backticks. Backticked `ALL-CAPS` terms are governed strictly by `LEX-00`–`LEX-54`.

---

## 1. Script File Inventory & `//` Comment-Stripping Firewall (`INV-01`, `INV-06`)

- Creative and test scripts MUST reside in UTF-8 `.txt` files inside `raw_scripts/` and compile into `app/src/main/assets/compiled/` via `tools/compile_scripts.py` (Python 3 standard library only; `0` external `pip` dependencies).
- `tools/compile_scripts.py` MUST strip `100%` of full-line, end-of-line, and inline `//` author comments prior to tokenization so `0` private author notes enter compiled `.json` assets or `.apk` binaries.
- Standard script files:
  - `00_PHONE_SHELL.txt` — Fake OS lock screen, status-bar defaults, silent `6, 12, 13, 18, 21, 22` clues (mutable registry per `INV-07`), home-screen icon grid, mandatory validated cloud gate, and optional `"SIM & Network"` power-user override.
  - `01_SPEAKERS.txt` — Master Speaker Registry (`[Speaker_ID]`, `Name: NONE` or handle, `Color`, `Font` [`serif`|`sans`|`mono`|`pixel`|`handwritten`], `Size` [`whisper`|`small`|`normal`|`large`|`shout`|`screen`], `Align` [`left`|`center`|`right`], `Speed` [`instant`|`slow`|`measured`|`fast`|`frantic`]).
  - `APP_02_LIVE_TERMINAL.txt` — Persona and runtime rules for `Micro App 02` (`SYS.MIRROR` `#000000` single-column stdout terminal built first in `ENG-M3` with `sys@m1rro8:~$ █` prompt).
  - `APP_01_END_READER.txt` — Script for `Micro App 01` (Nameless `#000000` Kinetic Reader built second in `ENG-M4`).
  - `APP_03_<NAME>.txt`+ — Decoupled post-Release-1 expansion micro apps and agnostic cartridge scripts (`LEX-52`; `0` hardcoded story prose in `.kt` files).

---

## 2. Shell, Stage, Pacing, Audio & Haptic Directives (`@` Lines — `INV-04`–`INV-07`)

- **Shell & Status Directives:** `@network mandatory_cloud_ai`, `@notifications <count>`, `@sound_default <bool>`, `@app_slot <slot_id> ...`, `@clock 18:18` | `@clock 18:22`, `@timestamp <label>`.
- **Layout & Pacing Directives:** `@layout stream` | `@layout clash 2` (or `3`, columns separated by `---`) | `@layout crush` | `@layout scatter`, `@pause <seconds>s`, `@space small` | `@space normal` | `@space large` | `@space abyss`, `@require tap`, `@interrupt <seconds>s`, `@screen shatter` | `@screen clear`.
- **Audio & Haptic Directives:** `@sound tick` | `@sound latch-shut` | `@sound static` (governed by the Fake Phone OS status-bar Mute toggle, emitting `0` audio when muted) and `@haptic pulse` | `@haptic heartbeat`.

---

## 3. Inline Kinetic, Pronoun & Omission Spans (`{{...}}` — `INV-05`, `INV-06`)

- **Kinetic & Pronoun Primitives (`120Hz` Native VSYNC Cadence):**
  - `{{bend: wordA | wordB}}` — Dual-meaning word split/oscillation rendered at uncapped native display VSYNC up to `120Hz+` (`FrameRateCategory.High` / `120Hz` hints on `120Hz`-capable displays, `0` hardcoded `16ms`/`60fps` caps, automatic native VSYNC fallback on `60Hz`/`90Hz` displays).
  - `{{pronoun: I / you / he / she / they / we / it}}` — Cycles across listed pronouns (tap to lock/unlock; literal tag syntax example exempt from prose `LEX-16` drift).
  - `{{pry: surface phrase || hidden inner thought}}` — Hold or two-finger spread parts the surface span to reveal the inner span.
  - `{{anim: tremble|breathe|glitch|fade | phrase}}` and `{{size: whisper|small|normal|large|shout|screen | phrase}}`.
- **Three Omission Mechanisms (`0` Plaintext Stored for `scramble` / `redact`):**
  - `{{omit: scramble N}}` — Width-matched symbol cycling executing at uncapped native display VSYNC up to `120Hz+` and mutating glyphs on every display VSYNC tick (`120` swaps/second on `120Hz` panels; `90` swaps/second on `90Hz` panels; `60` swaps/second on `60Hz` panels), storing strictly integer `length: N` (`0` underlying plaintext characters).
  - `{{omit: redact N}}` — Static `N`-character cutout bar storing strictly integer `length: N` (`0` underlying plaintext characters; `100%` of `//` comments stripped at compile time).
  - `{{omit: strike | phrase}}` | `{{omit: backspace | first -> kept}}` | `{{omit: system "[DELETED BY SYSTEM — SLOT 22]"}}`.

---

## 4. Live Cloud AI Terminal Block (`INV-04`)

- `@live_model [Speaker_ID]` ... `@context_rules:` ... `@await_user_input: true` ... `@end_live_model` routes live responses by default through **Firebase AI Logic + Firebase App Check** (`Play Integrity` + server-side `template-only` prompts, rate limits, and spend caps, with optional `AndroidKeyStore`-encrypted `"SIM & Network"` power-user API key override and diegetic AI output reporting hook; `0` hardcoded or embedded API keys).
