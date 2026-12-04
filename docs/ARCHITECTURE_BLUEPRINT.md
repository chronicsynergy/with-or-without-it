# ARCHITECTURE_BLUEPRINT.md — WITH_OR_WITHOUT_IT Native Android & Engine Specification

- **Document Classification:** `RELEASE-1 NATIVE ANDROID, COMPILER & LIQUID EXPRESSIVE ARCHITECTURE SPECIFICATION`
- **Temporal State Tag:** `CLOSED — BOUNDED TO [2026-12-03] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`
- **Authorizing Command:** `CMDUSREXE M3SYNC1` *(updating Day-0 `CMDUSREXE LCK0` baseline for `v0.3` & `120Hz` synchronization)*
- **Target Repository Path:** `/docs/ARCHITECTURE_BLUEPRINT.md`
- **Synchronized Governance & Roadmap Bindings:** `/READABLE_MAP.md` (`v0.3+`), `/TECHNICAL_MAP.md` (`v0.3+`), `/AGENTS.md`, `/docs/AUTHORING_STANDARD.md`, `/docs/governance/END_USER_TOS.md` (`QUOTED "TERMS OF SERVICE" NON-LEGAL COVENANT`), `/docs/governance/MILA.md`, `/docs/governance/MILA_POST_TURN_1.md`
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** Incorporates `LEX-00`–`LEX-54` verbatim by cross-reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`) and `/TECHNICAL_MAP.md` (`SEC-00A`).
- **Normative Keyword Convention (`BCP 14`):** The key words `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`, `SHOULD`, `SHOULD NOT`, `RECOMMENDED`, `NOT RECOMMENDED`, `MAY`, and `OPTIONAL` in this document are to be interpreted as described in `BCP 14` (`RFC 2119`, `RFC 8174`) when, and only when, words appear in all capitals outside backticks. Backticked `ALL-CAPS` terms are governed strictly by `LEX-00`–`LEX-54`.

---

## 1. Platform Stack, Typography & `120Hz` Display Execution (`INV-03`, `INV-05`, `INV-06`)

- **Single-App Native Target (`INV-03`):** `100%` of application and design-system code MUST reside inside `1` Native Android Application repository (`Kotlin` + `Jetpack Compose`, `minSdk 29`, `targetSdk 35`, `resizeableActivity="true"`) supporting portrait Android phones and resizable desktop windows on `Googlebook OS` (rendering a centered proportional phone frame on wide desktop viewports). Splitting visual and functional layers across `2` applications is prohibited.
- **Offline Typography (`INV-05`):** Bundle `5` open-licensed `.ttf`/`.otf` font files locally inside `app/src/main/res/font/` mapped `1:1` to `serif`, `sans`, `mono`, `pixel`, and `handwritten` (`0` runtime cloud font downloads).
- **Uncapped `120Hz` VSYNC & Frame-Rate Hint Contract (`INV-05`, `INV-06`):**
  1. All Jetpack Compose kinetic text, spring physics, touch gestures (`{{pry}}`), `SharedTransitionLayout` container morphs, and AGSL `RuntimeShader` frame clocks MUST step at uncapped native hardware VSYNC up to `120Hz+` (`8.33ms` frame budget at `120Hz`) with `0` hardcoded `16ms`/`60fps` sleep loops or refresh caps.
  2. Active animated composables MUST issue `120Hz` / `FrameRateCategory.High` frame-rate hints on `120Hz`-capable (`LTPO` / high-refresh) Android and `Googlebook OS` panels (`API 30+` / Compose UI `1.7+`, with automatic no-op native VSYNC fallback on `API 29` and `60Hz`/`90Hz` displays).
  3. `{{omit: scramble N}}` width-matched `§k` symbol cycling MUST mutate glyphs on every active display VSYNC tick (`120` swaps/second on `120Hz` panels; `90` swaps/second on `90Hz` panels; `60` swaps/second on `60Hz` panels).

---

## 2. Locked Release-1 Components (`INV-01`–`INV-08`)

1. **Two-Step Script Converter (`tools/compile_scripts.py` — `INV-01`, `INV-06`):**
   - Python 3 standard library only (`0` external `pip` packages). Reads UTF-8 `raw_scripts/*.txt`, strips `100%` of full-line, end-of-line, and inline `//` author comments prior to tokenization, validates all `@` directives, `[Speaker_ID]` blocks, and `{{...}}` spans against `/docs/AUTHORING_STANDARD.md`, converts both `{{omit: scramble N}}` and `{{omit: redact N}}` strictly to integer-only `length: N` fields (`0` underlying plaintext characters), and writes schema-validated `.json` bundles (`0` `//` comments, `0` unparsed raw lines) into `app/src/main/assets/compiled/`.
2. **Fake Phone OS Shell & Liquid Expressive Chrome (`INV-03`, `INV-04`, `INV-05`, `INV-07`):**
   - Custom dark-mode phone launcher inside the app window: top status bar (`18:18` default clock, global Mute/Haptics toggle, network signal indicator, `21` badge counter), home grid mounting `Micro App 01` at Slot `01` (unlabeled dark bubble icon, `label: ""`), `Micro App 02` at Slot `02` (`SYS.MIRROR`), locked `"UPDATING..."` icon at Slot `18`, locked `"PENDING"` icon at Slot `21`, and unlabeled `ghost` icon at Slot `22` (`0` explanatory text for `18 / 21 / 22`).
   - Mandatory Cloud AI SIM Gate (`INV-04`): `"Settings -> SIM & Network"` accepts an `END USER`-supplied Gemini API key, validates connectivity over live HTTPS, and stores the key locally in encrypted Android preferences (`androidx.security:security-crypto` / Android Keystore; `0` hardcoded keys in source). Launching `Micro App 01` or `Micro App 02` offline or without a validated key MUST render `"NO NETWORK SIGNAL — INSERT SIM KEY IN SETTINGS"`.
   - Single-App Liquid Expressive Package (`ui/expressive/`): Provides Material 3 Expressive spring `MotionScheme` tokens, `androidx.graphics:graphics-shapes` (`RoundedPolygon` + `Morph`) indicators, luminous sweep/linear gradient pill borders, `SharedTransitionLayout` icon-to-app morphs, `API 31+` `RenderEffect` frosted-glass blur (`API 29–30` translucent tonal fallback), `API 33+` AGSL `RuntimeShader` aurora/halftone/Slot-`22` shaders (`API 29–32` Compose `Canvas`/gradient fallback), and an internal `BuildConfig.DEBUG`-only Motion Sandbox (`0` public home-grid icons).
3. **`Micro App 01` — Nameless `#000000` Messenger / Reader (`INV-02`, `INV-05`, `INV-06`):**
   - Stark `#000000` pitch-black canvas rendering `0` contact headers, `0` avatars, `0` speaker nameplates, and `0` Liquid Expressive frosted-glass or aurora surface chrome whenever `Name: NONE` is set in `speakers.json`.
   - Executes `@layout` modes (`stream`, `clash 2`, `clash 3`, `crush`, `scatter`), `@pause`, `@interrupt`, `@space` (`small`, `normal`, `large`, `abyss`), `@require tap`, `@screen shatter`/`clear`, `@clock`/`@timestamp`, Mute-governed `@sound` + `@haptic`, and inline `{{bend}}`, `{{pronoun}}`, `{{pry}}`, `{{anim}}`, `{{size}}`, and `{{omit}}` primitives at uncapped native display VSYNC up to `120Hz+` (`120` swaps/second `scramble N` at `120Hz`).
4. **`Micro App 02` — `SYS.MIRROR` Live Liquid-Expressive Responding Model Terminal (`INV-03`, `INV-04`):**
   - Applies `ui/expressive/` luminous gradient input pills, `graphics-shapes` morphing indicators, frosted-glass controls, and dark aurora/halftone backdrops while streaming live HTTPS Gemini API token cards governed by `APP_02_LIVE_TERMINAL.txt` using the encrypted SIM key and styled in `[Speaker_ID]` `Color`, `Font`, `Size`, and `Align` at uncapped native VSYNC up to `120Hz+`.

---

## 3. Stage Group 1 Execution Sequence (`SEC-03` Alignment)

- **`ENG-P0` (`Phase 0`):** Initialize local Git repository, Private GitHub remote, `/.gitignore` firewall, and Day-0 baseline docs.
- **`ENG-M1` (`Milestone 1` / `M1`):** Implement `tools/compile_scripts.py`, `tools/test_compiler.py`, and synthetic `0%`-story `raw_scripts/*.txt` -> `app/src/main/assets/compiled/*.json` bundles verifying `100%` `//` comment stripping and integer-only `scramble`/`redact` compilation.
- **`ENG-M2` (`Milestone 2` / `M2`):** Scaffold Native Android Jetpack Compose project, `5` bundled fonts, Fake Phone OS Shell, silent `18 / 21 / 22` grid/clock, Mute/Haptics toggle, and encrypted `"SIM & Network"` live HTTPS validation gate.
- **`ENG-SYNC` (`Governance & Tandem Map Sync`):** Commit `/docs/governance/` suite (`5` files), root `/READABLE_MAP.md` + `/TECHNICAL_MAP.md`, and synchronized Day-0 specifications (`/AGENTS.md`, `/docs/ARCHITECTURE_BLUEPRINT.md`, `/docs/AUTHORING_STANDARD.md`, `/README.md`) enforcing `SYNC-02` (`MUTUAL DESYNCHRONIZATION HALT`).
- **`ENG-EXP` (`Milestone 2.5` — Liquid Expressive & `120Hz` Sandbox):** Implement `ui/expressive/` components, `API 31/33` fallbacks, `120Hz` `FrameRateCategory.High` VSYNC execution, `BuildConfig.DEBUG`-gated Motion Sandbox (`0` public grid icons), and Fake Phone Shell upgrade while preserving `INV-02` `#000000` chrome exclusion on `Micro App 01`.
- **`ENG-M3` (`Milestone 3` / `M3`):** Implement `Micro App 01` `#000000` kinetic text, layout, sound/haptic, and `120Hz` every-tick `§k` `scramble` rendering engine verified against synthetic compiled assets.
- **`ENG-M4` (`Milestone 4` / `M4`):** Implement `Micro App 02` (`SYS.MIRROR` live Liquid-Expressive streaming model terminal) at uncapped `120Hz` VSYNC and verify the complete `0%`-prose Release-1 Empty Android Engine `.apk`.