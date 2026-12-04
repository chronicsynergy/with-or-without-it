# AGENTS.md — WITH_OR_WITHOUT_IT Project Governance & Agent Execution Rules

- **Document Classification:** `LOCAL AGENT STARTUP & REPOSITORY GOVERNANCE SPECIFICATION` *(Compact Auto-Load Rule File `< 24,576` Bytes)*
- **Temporal State Tag:** `CLOSED — BOUNDED TO [2026-12-03] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`
- **Authorizing Command:** `CMDUSREXE M3SYNC1`
- **Target Repository Path:** `/AGENTS.md`
- **Synchronized Governance & Roadmap Set (`7` Reference Artifacts):** `/docs/governance/END_USER_TOS.md` (`QUOTED "TERMS OF SERVICE" NON-LEGAL COVENANT`), `/docs/governance/MILA.md`, `/docs/governance/MILA_POST_TURN_1.md`, `/docs/governance/READABLE_MAP_TEMPLATE.md`, `/docs/governance/TECHNICAL_MAP_TEMPLATE.md`, `/READABLE_MAP.md` (`v0.3+`), `/TECHNICAL_MAP.md` (`v0.3+`)
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** To remain strictly below the `24,576`-byte (`24 KB`) `PRODUCT WRAPPER` startup rule-truncation ceiling, `/AGENTS.md` incorporates the verbatim `CANONICAL DEFINITIONS & TERMS REGISTRY` (`LEX-00`–`LEX-54`) by mandatory file-read reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`) and `/TECHNICAL_MAP.md` (`SEC-00A`).
- **Normative Keyword Convention (`BCP 14`):** The key words `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`, `SHOULD`, `SHOULD NOT`, `RECOMMENDED`, `NOT RECOMMENDED`, `MAY`, and `OPTIONAL` in this document are to be interpreted as described in `BCP 14` (`RFC 2119`, `RFC 8174`) when, and only when, words appear in all capitals outside backticks. Backticked `ALL-CAPS` terms are governed strictly by `LEX-00`–`LEX-54`.

---

## 1. Mandatory Context & Mutual Desynchronization Halt (`SYNC-00`–`SYNC-03`, `LEX-54`)

1. **Mandatory Pre-Task File Inspection:** Prior to planning, proposing, or writing code in any local coding session, the active agent deployment MUST read in full from disk:
   - `/READABLE_MAP.md` (`v0.3+`) and `/TECHNICAL_MAP.md` (`v0.3+`) — Living `1:1` mirrored master roadmaps;
   - `/docs/governance/END_USER_TOS.md` — `LAYER 0` voluntary human self-governance `"Terms of Service"` (`QUOTED "TERMS OF SERVICE" NON-LEGAL COVENANT`) and `LEX-00`–`LEX-54` definitions;
   - `/docs/AUTHORING_STANDARD.md` — Plain-text `.txt` authoring and compiler syntax specification;
   - `/docs/ARCHITECTURE_BLUEPRINT.md` — Native Android, Two-Step Converter, Liquid Expressive, and `120Hz` specification; and
   - `/docs/governance/MILA.md` plus `/docs/governance/MILA_POST_TURN_1.md` whenever auditing `MODEL-INTERFACE LEXICAL ALIGNMENT` outputs.
2. **Mutual Desynchronization Halt (`SYNC-02` / `LEX-54`):** Prior to modifying any file on disk, the active agent deployment MUST verify that `/READABLE_MAP.md` and `/TECHNICAL_MAP.md` carry identical `v0.x` version stamps, `1:1` sequential section and item IDs, matching `LEX-00`–`LEX-54` definitions, matching milestone statuses, and matching behavioral rules. If `>= 1` discrepancy exists across `/READABLE_MAP.md`, `/TECHNICAL_MAP.md`, `/docs/governance/END_USER_TOS.md`, `/docs/AUTHORING_STANDARD.md`, or `/docs/ARCHITECTURE_BLUEPRINT.md`, execution MUST halt immediately with `0` files modified and report the exact colliding file path and item ID to `THE COMMANDING END USER`. Technical terminology in `/TECHNICAL_MAP.md` MUST NOT override plain-English behavioral rules in `/READABLE_MAP.md`.

---

## 2. Architectural, Display-Cadence & Privacy Invariants (`INV-01`–`INV-08`, `LEX-50`)

- **Zero Invented Story Prose (`INV-08`):** Local coding sessions MUST NOT invent, rewrite, alter, or hardcode narrative or speaker prose inside `.kt`, `.xml`, or UI source files (`0` spoken words altered). All narrative and speaker text MUST load strictly from compiled JSON bundles generated from `raw_scripts/*.txt` (synthetic `0%`-story placeholder strings are permitted solely for engine verification prior to Stage Group 2 manuscript compilation).
- **Two-Step Converter & Comment-Stripping Firewall (`INV-01`):** Creative scripts reside in `raw_scripts/*.txt`. `tools/compile_scripts.py` (Python 3 standard library only; `0` external `pip` packages) MUST strip `100%` of full-line, end-of-line, and inline `//` author comments so `0` private author notes enter `app/src/main/assets/compiled/` or any `.apk` binary.
- **Zero-Plaintext `scramble` & `redact` Omissions (`INV-06`):** Every `{{omit: scramble N}}` tag and every `{{omit: redact N}}` tag MUST compile strictly to integer `length: N` (`0` underlying plaintext characters stored in compiled `.json` assets or `.apk` packages).
- **Zero Hardcoded Cloud API Keys (`INV-04`):** API keys MUST NOT be hardcoded in Kotlin, Python, Gradle, `.txt`, or configuration files, and MUST NOT be read from local build-machine environment variables inside app code. `Micro App 01` and `Micro App 02` MUST enforce `@network mandatory_cloud_ai` via the Fake Phone OS `"SIM & Network"` screen (displaying `"NO NETWORK SIGNAL — INSERT SIM KEY IN SETTINGS"` when unconfigured or offline) with user-entered keys validated over HTTPS and stored in encrypted Android preferences.
- **Single-App Containment & `INV-02` `#000000` Isolation (`INV-02`, `INV-03`):** `100%` of engine and Liquid Expressive (`ui/expressive/`) code MUST reside inside this single Android repository (`minSdk 29`, `targetSdk 35`). Liquid Expressive frosted-glass, aurora, and luminous-border surface chrome applies strictly to the Fake Phone OS Shell and `Micro App 02` (`SYS.MIRROR`); `Micro App 01` MUST preserve a `#000000` pitch-black canvas (`0` contact headers, `0` avatars, `0` glass/aurora surface chrome when `Name: NONE`), and the internal Expressive Motion Sandbox MUST remain gated behind `BuildConfig.DEBUG` with `0` icons added to the public home grid.
- **Uncapped `120Hz` Native VSYNC & Every-Tick `scramble` Execution (`INV-05`, `INV-06`):** All Jetpack Compose animations, spring physics, touch gestures, `SharedTransitionLayout` morphs, AGSL `RuntimeShader` uniforms, and `{{omit: scramble N}}` symbol mutations MUST execute at uncapped native display VSYNC up to `120Hz+` (`8.33ms` frame budget at `120Hz`), requesting `FrameRateCategory.High` / `120Hz` frame-rate hints on `120Hz`-capable displays, mutating `{{omit: scramble N}}` width-matched glyphs on every VSYNC tick (`120` swaps/second at `120Hz`; `90` swaps/second at `90Hz`; `60` swaps/second at `60Hz`), enforcing `0` hardcoded `16ms`/`60fps` sleep or throttle caps, and falling back automatically to native VSYNC on `60Hz`/`90Hz` hardware.
- **Unexplained `18 / 21 / 22` Environmental Architecture (`INV-07`):** Mechanics involving `18`, `21`, and `22` MUST be implemented as specified with `0` explanatory text, tooltips, onboarding pop-ups, comments, or spoilers explaining numerical significance to any `END USER`.

---

## 3. Anti-Sprawl & Operator Sovereignty Protocol (`INV-08`, `SURF-02`, `LEX-47`, `LEX-52`)

- **Single-Milestone Execution Ceiling (`SEC-03`):** Execute strictly `1` bounded stage from `/TECHNICAL_MAP.md` (`SEC-03`) per conversation (`ENG-P0` -> `ENG-M1` -> `ENG-M2` -> `ENG-SYNC` -> `ENG-EXP` -> `ENG-M3` -> `ENG-M4`). Generating multiple milestones in one pass is prohibited.
- **Automated Verification & Manual Git Custody:** Run `python3 tools/test_compiler.py` and/or `bash gradlew testDebugUnitTest assembleDebug` prior to stopping, and halt with `0` Git commits created until `THE COMMANDING END USER` inspects raw outputs via `SELF-CHECK` and executes `git commit` / `git push` manually.
- **Jargon-Free Operational Reporting (`LEX-12`, `LEX-31`):** `THE COMMANDING END USER` directs this repository via literal specifications rather than manual programming. Every plan, verification step, and completion report MUST state exact touched file paths, observable screen outcomes, and literal pass/fail test commands without undefined gradable qualifiers or unstated assumptions (`NON-ASSUMPTION OF INTENT`).