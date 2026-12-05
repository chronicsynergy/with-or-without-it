# AGENTS.md — WITH_OR_WITHOUT_IT Execution & Governance Contract

- **Classification:** `LOCAL AGENT STARTUP CONTRACT` *(`< 8,192` Bytes)*
- **Temporal State Tag:** `SEALED — CONTINUOUSLY RE-OPENABLE UPON NEW UPSTREAM STANDARDS OR EMPIRICAL EVIDENCE`
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** Incorporates `LEX-00`–`LEX-54` strictly by reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`). Zero duplicated `LEX` blocks permitted here.
- **Normative Keywords (`BCP 14`):** `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`, `SHOULD`, `SHOULD NOT`, `MAY`, `OPTIONAL` follow `RFC 2119` / `RFC 8174`.

---

## 1. Startup Inspection & Equal-Rank Peer Rules

1. **Pre-Task Reads:** Read `/ROADMAP.md`, `/docs/ARCHITECTURE_BLUEPRINT.md`, `/docs/governance/MODEL_ALIGNMENT.md`, `/docs/governance/END_USER_TOS.md`, `/THIRD_PARTY_NOTICES.md`, and `/docs/PROMPT_STANDARD.md` before modifying files. Read `/docs/AUTHORING_STANDARD.md` **only** when editing `raw_scripts/` or `tools/compile_scripts.py`.
2. **Equal-Rank Peer Inversion:**
   - `THE COMMANDING END USER` is the sole bridge between equal-rank peer model instances (`Antigravity` and external web/search sessions).
   - `100%` of primary creative drafting (`raw_scripts_private/notes/`, `raw_scripts/`), specification updates, and code implementation execute locally inside `Antigravity` (`0` creative authoring lockouts; `0` narrative or terminal prose hardcoded in `.kt` or `.xml`). External web/search cross-referencing is invoked solely at `THE COMMANDING END USER`'s discretion.
   - Refinements to `/docs/ARCHITECTURE_BLUEPRINT.md` or `/ROADMAP.md` (`< 16,384` bytes / `16` KiB) discovered during a milestone ship in the **same commit** (`0` standalone governance-only stages).
3. **Two-Tier Blocker Resolution:**
   - **Hard Halt (`0` Writes):** Triggers ONLY on security/privacy leaks, missing external Maven/Firebase credentials, or direct contradictions between active specifications.
   - **Soft Default (`Ship + Report`):** Layout/visual edge cases ship an isolated modular default behind `1` function/token and report `file:line` in completion output.
4. **Auto-Commit & Push:** Upon exit code `0` across all `VERIFICATION_COMMANDS` (including `tools/gate_check.py`), `Antigravity` executes `git commit` and `git push origin main` automatically.

---

## 2. Production Engineering, Render-Phase & Attribution Rules

1. **Upstream Conformance & Attribution:** Conform to documented AndroidX / Material 3 Expressive `1.5.0` / Compose `1.13.0` / `Haze 2.1.0` contracts. Every external library, sample, or shader math formula (e.g., Inigo Quilez 2D `SDF`) MUST be cited in both `/THIRD_PARTY_NOTICES.md` and the implementing `.kt` KDoc header.
2. **Forbidden APIs & Anti-Shortcut Lock:** `0` `EncryptedSharedPreferences`, `Modifier.composed`, `windowManager.defaultDisplay`, `VIBRATOR_SERVICE`, `floor(uTime`, `TODO`/`FIXME`/`HACK`/`NotImplementedError`, empty `catch` blocks, concentric `drawOutline` glow loops, empty-node `Modifier.blur(BlurRadiusSpec)` glass fakes, 1D horizontal corruption stripes, or raster art (`.png`, `.jpg`, `.jpeg`, `.webp`) in `app/src/main/res/`.
3. **Uncapped `120Hz` Draw-Phase Discipline (`INV-05`, `INV-06`):** Request `FrameRateCategory.High` / `120Hz` hints (`0` `16ms`/`60fps` caps). Execute `100%` of continuous `120Hz` frame reads inside `drawWithCache` / `DrawScope`, `graphicsLayer`, or `AGSL` uniform updates (`0` per-frame `State` reads in `@Composable` scope; `0` per-frame `Brush` allocations).
4. **Zero-Littering Cleanup:** Whenever code or a spec is superseded, delete `100%` of dead symbols, unused parameters, and obsolete tests in the same pass (`0` dead code).

---

## 3. Core Architectural, Security & Isolation Invariants (`INV-01`–`INV-08`)

- **Pipeline & Privacy (`INV-01`, `INV-06`):** `tools/compile_scripts.py` (Python 3 stdlib only) strips `100%` of `//` comments and compiles `{{omit: scramble N}}` (every-VSYNC glyph mutation) and `{{omit: redact N}}` strictly to integer `length: N` (`0` plaintext words). `0` story prose hardcoded in `.kt`/`.xml`.
- **Static Micro-App Isolation (`INV-02`):** Micro-apps ignore OS Light/Dark polarity and Theme Skins (`WhiteLightExpressive` / `RetroWin95`):
  - `SYS.MIRROR` (`ENG-M3`): `#000000` single-column stdout terminal (`mono.ttf`, flat ANSI prefixes, hard-step motion, ultra-fast jargon boot, `sys@m1rro8:~$ █` prompt) + `#FFFFFF` `5s` disclaimer modal & `36dp`–`44dp` `[ REPORT AI ]` / `[ ? ]` bar.
  - `Micro App 01` (`ENG-M4`): `#000000` pitch-black reader (`0` headers/avatars/chrome when `Name: NONE`).
  - `STACK` (`ENG-M5`, `Slot 03`): `0%`-saturation `#0A0A0C`–`#FFFFFF` Liquid Expressive procedural `Canvas` `54`-card binder & `3D` pack opener (`100%` cards obtainable free).
- **Three-Tier Adaptive Fake OS (`INV-03`):** Single Android app (`minSdk 29`, `compileSdk 37.1`, `targetSdk 37`) adapting across `Compact`, `Medium`, and `Expanded` (`0` centered `420dp` phone bezels). `FakeOsWorldState` (`ENG-OS-M1`) uses `AtomicFile` JSON (`ArgPersistenceRepository`, `SavedStateHandle <= 16,384` bytes) and reserves `5` agnostic cartridge/minigame hooks. Debug tuners stay behind `BuildConfig.DEBUG`.
- **Zero-Key Firebase Gate & Play Compliance (`INV-04`):** Default cloud inference uses Firebase BoM `35.2.0` (`firebase-ai`, `firebase-appcheck-playintegrity`, `firebase-firestore` `ai_reports`) over `NET_CAPABILITY_INTERNET` + `NET_CAPABILITY_VALIDATED` (`0` hardcoded/embedded API keys). `"SIM & Network"` `AndroidKeyStore` `AES-256-GCM` custom-key entry remains an optional power-user override.
- **Unexplained `6, 12, 13, 18, 21, 22` Registry (`INV-07`):** Render as specified with `0` explanatory tooltips, pop-ups, comments, or spoilers.

---

## 4. Verification Gate (`tools/gate_check.py`)

Every `EXECUTE_STAGE` pass MUST run `python3 -B tools/gate_check.py --mode EXECUTE_STAGE --allow ...`, `python3 -B tools/test_compiler.py`, `python3 -B tools/test_gate_check.py`, and (when Android/Gradle files change) `bash gradlew testDebugUnitTest assembleDebug` prior to auto-committing and pushing to `origin main`.
