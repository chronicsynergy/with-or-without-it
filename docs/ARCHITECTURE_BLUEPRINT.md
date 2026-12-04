# ARCHITECTURE_BLUEPRINT.md — WITH_OR_WITHOUT_IT Adaptive Fake OS & Engine Specification

- **Document Classification:** `RELEASE-1 THREE-TIER ADAPTIVE FAKE OS, AGNOSTIC CARTRIDGE, ZERO-KEY FIREBASE CLOUD, SLEEPING-SPARK & STATIC MICRO-APP SPECIFICATION`
- **Temporal State Tag:** `CLOSED — BOUNDED TO [2026-12-04] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`
- **Authorizing Command:** `CMDUSREXE GOVV06 TANDEM_V06_ROADMAP_ARCHITECTURE_ATTRIBUTION_AND_GOVERNANCE_SYNC` *(advancing `v0.5` `CMDUSREXE GOVV05 GOVERNANCE_HARDENING_ATTRIBUTION_AND_V05_MAP_REARCHITECTURE`, `v0.3` `CMDUSREXE M3SYNC1`, and Day-0 `CMDUSREXE LCK0` baseline)*
- **Target Repository Path:** `/docs/ARCHITECTURE_BLUEPRINT.md`
- **Synchronized Governance & Roadmap Bindings:** `/READABLE_MAP.md` (`v0.6+`), `/TECHNICAL_MAP.md` (`v0.6+`), `/AGENTS.md`, `/THIRD_PARTY_NOTICES.md`, `/docs/AUTHORING_STANDARD.md`, `/docs/governance/END_USER_TOS.md` (`QUOTED "TERMS OF SERVICE" NON-LEGAL COVENANT`), `/docs/governance/MILA.md`, `/docs/governance/MILA_POST_TURN_1.md`
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** Incorporates `LEX-00`–`LEX-54` verbatim by cross-reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`) and `/TECHNICAL_MAP.md` (`SEC-00A`).
- **Normative Keyword Convention (`BCP 14`):** The key words `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`, `SHOULD`, `SHOULD NOT`, `RECOMMENDED`, `NOT RECOMMENDED`, `MAY`, and `OPTIONAL` in this document are to be interpreted as described in `BCP 14` (`RFC 2119`, `RFC 8174`) when, and only when, words appear in all capitals outside backticks. Backticked `ALL-CAPS` terms are governed by `LEX-00`–`LEX-54`.

---

## 1. Platform Stack, Zero-Key Firebase Cloud Gate, Typography & `120Hz` Draw-Phase Execution (`INV-03`–`INV-06`)

1. **Single-Repository Android 17 Target (`INV-03`):**
   - `100%` of Fake OS Shell, window-management, agnostic cartridge, expressive shader, and micro-app code MUST reside inside `1` Native Android Application repository (`minSdk 29`, `compileSdk 37` / `minorApiLevel = 1` [`37.1`], `targetSdk 37`, `resizeableActivity="true"`) built with Android Gradle Plugin `9.5.0`, Gradle `9.6.1`, and AGP Built-In Kotlin `2.4.21`.
   - Core library stack (`ENG-OS-M0` `82be3bc`, attributed in `/THIRD_PARTY_NOTICES.md`):
     - Jetpack Compose BOM `2026.11.01` (`LayerOutsets`, `Modifier.dropShadow`, `Modifier.innerShadow`, `SharedTransitionLayout`);
     - `androidx.window:window:1.5.0` (`WindowSizeClass.BREAKPOINTS_V2` + `FoldingFeature` hinge/occlusion geometry);
     - `androidx.compose.material3.adaptive:adaptive:1.3.0`;
     - Android platform `Sensor.TYPE_HINGE_ANGLE` (`0.0°–180.0°` live posture angle) and `android.media.SoundPool`;
     - Chris Banes' `Haze` (`dev.chrisbanes.haze:haze:2.1.0` + `dev.chrisbanes.haze:haze-glass:2.1.0`, Apache License 2.0) for real Compose backdrop pixel sampling (`0` empty-node `RenderEffect` blurs).
   - Zero raster image files (`.png`, `.jpg`, `.jpeg`, `.webp`) are permitted in `app/src/main/res/`. All non-text chrome MUST render via procedural `AGSL`/`Canvas` math, `Haze` backdrop glass, `1px`–`2px` geometric borders/dithering, and `<= 24dp` single-layer geometric `ImageVector` glyphs.
2. **Default Zero-Key Firebase AI Logic + App Check, Optional `"SIM & Network"` Override & Play Store Indie Compliance (`INV-04`):**
   - **Default Zero-Key Cloud Path (`ENG-M3`):** Replaces the mandatory user-entered API key gate with **Firebase AI Logic + Firebase App Check** (`Play Integrity` device/app attestation + replay protection, server-side `template-only` prompts, per-user rate limits, spend caps, and `0` hardcoded or embedded API keys in `.apk`, `.aab`, or repository files). Exact Firebase Maven coordinates MUST be verified against Google Maven prior to modifying `app/build.gradle.kts` in `ENG-M3` (halting immediately under `/AGENTS.md` Section 2.1 if any coordinate or project-config detail requires confirmation).
   - **Optional `"SIM & Network"` Power-User Override:** `SimPreferencesRepository` encrypts user-entered API keys directly via hardware-backed `AndroidKeyStore` (`AES/GCM/NoPadding`, `256`-bit key, fresh `12`-byte `SecureRandom` IV per write, `0` deprecated `EncryptedSharedPreferences`, `0` catch-all plaintext `SharedPreferences` fallbacks; constructor-injected test doubles reside exclusively in `src/test/`) and is retained solely as an **optional power-user override** behind intimidating, deadpan routing/override copy so casual users are discouraged from tampering without blocking power users.
   - **Validated Network Contract:** Network reachability MUST verify both `NET_CAPABILITY_INTERNET` and `NET_CAPABILITY_VALIDATED` via `ConnectivityManager` (`0` unvalidated captive-portal false positives).
   - **Google Play Store Indie Distribution & Generative AI Compliance:** Release builds target a Google Play **Personal Developer Account** (`$25` one-time registration fee, `12`-tester / `14`-day closed testing track), signed `.aab` Android App Bundles, a live public Privacy Policy URL, Play Console Reviewer Notes explaining the Fake OS / ARG premise and optional override screen, and a diegetic in-app AI output reporting hook (such as `/report` or Settings toggle).
3. **Offline Bundled Typography (`INV-05`):**
   - Bundle `5` open-licensed `.ttf` font binaries locally in `app/src/main/res/font/` mapped `1:1` to `handwritten` (`Kristi`), `mono` (`DejaVu Sans Mono`), `pixel` (`DotGothic16`), `sans` (`DejaVu Sans`), and `serif` (`DejaVu Serif`) as recorded in `/THIRD_PARTY_NOTICES.md` (`0` runtime cloud font downloads).
4. **Uncapped `120Hz` VSYNC & Draw-Phase Discipline (`INV-05`, `INV-06`):**
   - All Jetpack Compose kinetic text, spring physics, touch gestures (`{{pry}}`), `SharedTransitionLayout` container morphs, and `AGSL` `RuntimeShader` clocks MUST step at uncapped native hardware VSYNC up to `120Hz+` (`8.33ms` frame budget at `120Hz`), requesting `FrameRateCategory.High` / `120Hz` frame-rate hints on `120Hz`-capable displays with automatic native VSYNC fallback on `60Hz`/`90Hz` displays (`0` hardcoded `16ms`/`60fps` caps; `0` shader time quantization such as `floor(uTime * 16.0)`).
   - `100%` of continuous `120Hz` VSYNC frame reads MUST execute inside Compose draw (`drawWithCache` / `DrawScope`), `graphicsLayer`, or `AGSL` shader-uniform phases (`0` per-frame `State` reads inside `@Composable` composition scope; `0` per-frame `Brush` or `ShaderBrush` heap allocations).
   - `{{omit: scramble N}}` width-matched `§k` symbol cycling MUST mutate glyphs on every active display VSYNC tick (`120` swaps/second at `120Hz`; `90` swaps/second at `90Hz`; `60` swaps/second at `60Hz`).

---

## 2. Central ARG State, Multi-Form-Factor Window Manager & Agnostic Cartridge Groundwork (`FakeOsWorldState`)

`FakeOsWorldState` serves as the single `SavedStateHandle`-backed source of truth across process recreation and configuration changes:
1. **Multi-Mode App & Window Graph:** Tracks active Fake OS app/cartridge instances across `Fullscreen` (single-surface phone/tablet presentation), `SplitLeft` / `SplitRight` (crease-aware `FoldingFeature` 2-pane split-screen), and movable/resizable `DesktopWindow` records (`x`, `y`, `width`, `height`, `zIndex`, `Minimize`, `Maximize/Fullscreen`, `Close`).
2. **Home-Grid Slot Ledger & Mutable `6, 12, 13, 18, 21, 22` Registry (`INV-07`):** Stores persistent grid coordinates so unlocked icons (`Micro App 01`, `Micro App 02`, `"SIM & Network"`, and future unlocked modules) are user-movable across slots while locked ARG slots `18` (`"UPDATING..."`), `21` (`"PENDING"`), and `22` (unlabeled `ghost`) remain bolted down at fixed coordinates inside the unexplained **`6, 12, 13, 18, 21, 22`** numbers architecture (mutable by `THE COMMANDING END USER` under `LEX-53`; `0` explanatory tooltips or spoilers).
3. **Posture, Hinge & Puzzle State:** Streams `WindowSizeClass.BREAKPOINTS_V2`, `FoldingFeature` state/bounds, and live `Sensor.TYPE_HINGE_ANGLE` (`0.0°–180.0°`), paired with a persistent ARG puzzle/unlock ledger.
4. **Reactive Visual Tuning (`ExpressiveTuningConfig`):** Exposes all visual and physics parameters via `CompositionLocal` + `StateFlow` so `0` tuning constants are hardcoded inside UI widget composables and `BuildConfig.DEBUG` sliders mutate live OS chrome without recomposition thrashing.
5. **Agnostic Cartridge & `120Hz` Minigame Groundwork (`ENG-OS-M1` Reserve Hooks):** Supports diverse micro-app formats (hijacked software formats, mechanical toys, and `120Hz` minigames) without forcing every micro-app into a text-reader template while keeping `0` hardcoded story prose (`INV-01` / `INV-08`). Reserves `5` explicit hooks in `FakeOsWorldState`:
   - **(a) Uniform Cartridge Lifecycle:** Standardized mount, focus, pause, resume, and snapshot-restore transitions across `Fullscreen`, `SplitLeft`/`SplitRight`, and `DesktopWindow`;
   - **(b) Deterministic Fixed-Timestep `dt`:** Fixed-step simulation accumulator decoupled from variable display refresh rates (`60Hz` / `90Hz` / `120Hz+`);
   - **(c) Mute-Aware Low-Latency Audio:** `android.media.SoundPool` sample/synthesis routing obeying the Fake OS global Mute switch (`0` audio emitted when muted);
   - **(d) Per-Window Input-Capture Focus Lock:** Exclusive routing of touch, hardware keyboard, mouse/trackpad pointer, and `0.0°–180.0°` foldable hinge-angle events to the focused cartridge window without leaking drags or keystrokes to background windows or OS launcher gestures; and
   - **(e) Per-Cartridge Save & ARG Telemetry:** Isolated per-cartridge persistent state and cross-OS ARG puzzle flag emission.

---

## 3. Three-Tier Adaptive Fake OS Shell (`Path B: OS Skeleton First`)

The centered `420dp` desktop phone-frame bezel (`ResponsivePhoneFrame`) is eliminated (`0` simulated hardware bezels). The Fake OS adapts natively across `3` viewport tiers:

1. **Tier 1 — `Compact` Phone:**
   - Full edge-to-edge immersive mode (`WindowInsetsControllerCompat` hiding host Android status and navigation bars), aligning the Fake OS `18:18` clock and `21` counter with `displayCutout` insets;
   - `OnBackPressedDispatcher` Fake-OS back-stack capture;
   - Transparent top status bar and bottom `Back | Home | Recents` 3-button navigation bar illuminating strictly on tap (`Recents` renders static icon+title cards of open Fake OS apps supporting tap-to-resume and swipe-to-close with `0` live GPU screen-capture);
   - Pixel-Launcher-style home-wallpaper vertical swipe-down opening the Notification / Quick-Settings Shade and vertical swipe-up opening the App Drawer;
   - `imePadding()` integration (exact visual interaction between the Fake OS 3-button bar and the host IME software keyboard is flagged `PENDING` for live hardware inspection).
2. **Tier 2 — `Medium` Foldable / Tablet:**
   - Tablet-proportioned home grid and persistent bottom dock;
   - Full-screen micro-app presentation by default with optional crease-aware 2-pane split-screen (`SplitLeft` / `SplitRight` partitioned around `FoldingFeature` hinge/occlusion bounds);
   - Live `Sensor.TYPE_HINGE_ANGLE` (`0.0°–180.0°`) stream wired for spatial/posture ARG triggers and inspectable inside the `BuildConfig.DEBUG` overlay.
3. **Tier 3 — `Expanded` Desktop / Googlebook:**
   - Full freeform desktop workspace (`0` phone bezel) with movable desktop icons, bottom Taskbar + Start Menu (replacing the mobile App Drawer), desktop notification flyout stub (detailed layout flagged `PENDING`), mouse/trackpad hover states, and movable/resizable `DesktopWindow` frames (`Minimize`, `Maximize/Fullscreen`, `Close`).

---

## 4. "Sleeping Spark" OS Umbrella, Theme Skins & Static Micro-App Isolation (`INV-01`–`INV-04`)

1. **OS Umbrella Polarity, Accents & Theme Skins:**
   - The Fake OS Shell owns Light/Dark polarity, accent modes (`SystemDynamic` | `CustomOverride` | `Monochrome`; exact `"SIM & Network"` per-element accent assignment flagged `PENDING`), and global Theme Skins:
     - **`WhiteLightExpressive` (Default — "Sleeping Spark" Synthesis):** Unites Apple-inspired optical glass containment (`Haze 2.1.0` real backdrop refraction + asymmetric directional contrast-shifted specular meniscus borders using Compose `LayerOutsets`, `dropShadow`, and `innerShadow`; `0` concentric alpha-stroke glow loops) with Google AI-Era hue-shifted spectral energy, a Magic-Pointer electromagnetic field wallpaper spanning `100%` of viewport dimensions (replacing static uniform dot grids), and the **White-Light Living Engine** (dormant internal grain at rest; color-capable 4-pointed `SDF` star + incandescent white-light ignition firing strictly on structural transitions: OS unlock, icon-to-app morph, Shade/Drawer/Start Menu open, and SIM override/network validation, with exact 4-pointed star visibility moments flagged `PENDING`; Dark Mode incandescent bloom vs. Light Mode dense refractive glass), plus a rebuilt 2D Slot `22` corruption shader (`0` 1D horizontal sine stripes; exact corruption motif flagged `PENDING`).
     - **`RetroWin95` (Alternate Skin):** `0dp` sharp corners, `2px` raised/sunken 3D bevels, `0` backdrop blur, `0ms` snap transitions, and bundled `DotGothic16` (`pixel.ttf`) font — toggleable immediately under `BuildConfig.DEBUG`, and gated behind an undecided ARG puzzle flag (`PENDING`) in release builds.
2. **Two-Step Script Converter (`tools/compile_scripts.py` — `INV-01`, `INV-06`):**
   - Python 3 standard library only (`0` external `pip` packages). Strips `100%` of full-line, end-of-line, and inline `//` author comments, validates all `@`, `[Speaker_ID]`, and `{{...}}` constructs against `/docs/AUTHORING_STANDARD.md`, compiles `{{omit: scramble N}}` and `{{omit: redact N}}` strictly to integer `length: N` (`0` underlying plaintext characters), and emits `.json` bundles into `app/src/main/assets/compiled/`.
3. **Static Micro-App Chrome Isolation & Swapped Build Order (Exempt from OS Light/Dark & Theme Skins — `INV-02`, `INV-03`, `INV-04`):**
   - **`ENG-M3` (`Micro App 02` — `SYS.MIRROR` Pure `#000000` Stdout Terminal — Built First):** Locked permanently across all OS Light/Dark polarities and Theme Skins as a pure `#000000` pitch-black single-column, left-aligned stdout computer terminal (`0` chat bubbles/chrome, `0` frosted-glass blur, `0` aurora/halftone shaders, `0` luminous gradient pills, `0` scalloped polygon morphing indicators), using bundled `DejaVu Sans Mono` (`mono.ttf`), restrained flat ANSI-style color prefixes, hard-step zero-flair motion at native `120Hz` VSYNC, an intentionally ultra-fast/unreadable `"fake loading"` computer-jargon boot sequence, and the exact **`sys@m1rro8:~$ █`** prompt. Streams live replies governed by `APP_02_LIVE_TERMINAL.txt` over default zero-key **Firebase AI Logic + Firebase App Check** (`Play Integrity`, server-side `template-only` prompts, rate limits, spend caps) with `"SIM & Network"` `AndroidKeyStore` custom key entry retained solely as an optional power-user override and an in-app diegetic AI output reporting hook.
   - **`ENG-M4` (`Micro App 01` — Nameless `#000000` Kinetic Reader — Built Second):** Locked permanently to a `#000000` pitch-black canvas across all OS Light/Dark polarities and Theme Skins (`0` contact headers, `0` avatars, `0` speaker nameplates, and `0` OS/glass/aurora chrome whenever `Name: NONE` is set in `speakers.json`), executing `@layout`, pacing, Mute-governed `@sound` + `@haptic`, and `120Hz` inline `{{...}}` primitives inside the OS window manager.

---

## 5. Stage Group 1 Execution Sequence (`SEC-03` `Path B: OS Skeleton First`)

- **`ENG-P0` (`COMPLETED`):** Git repository, `.gitignore` privacy shield, and Day-0 baseline specifications.
- **`ENG-M1` (`COMPLETED`):** `tools/compile_scripts.py`, `tools/test_compiler.py`, and synthetic `0%`-story `.txt` -> `.json` compilation (`15/15` tests).
- **`ENG-M2` (`COMPLETED`):** Initial Compose shell, `5` bundled `.ttf` fonts, `18 / 21 / 22` slots, and SIM gate (`c35baba`).
- **`ENG-SYNC` (`COMPLETED`):** `/docs/governance/` `5`-file suite, tandem maps, and `7`-artifact `tools/sync_governance.py` verifier (`b0ee999`, `902738f`, `28b14d0`, `c1d50c6`).
- **`ENG-EXP` (`COMPLETED — REMEDIATION IN PROGRESS: ENG-OS-M0 DONE AT 82be3bc; SHELL/SHADERS IN ENG-OS-M1..ENG-EXP-REBUILD`):** Initial `ui/expressive/` pass at `f447080` (`19/19` verified on-disk JVM/Robolectric `@Test` methods).
- **`ENG-GOV-V05` (`COMPLETED — commits 9114c6b, 82be3bc`):** `/THIRD_PARTY_NOTICES.md`, hardened `/AGENTS.md`, `/docs/ARCHITECTURE_BLUEPRINT.md`, and `v0.5` tandem maps.
- **`ENG-OS-M0` (`COMPLETED — commit 82be3bc`):** Toolchain upgrade (`SDK 37 / 37.1`, `AGP 9.5.0`, `Gradle 9.6.1`, `Kotlin 2.4.21`, `Compose BOM 2026.11.01`, `Window 1.5.0`, `Adaptive 1.3.0`, `Haze 2.1.0`, `Robolectric 4.17`), `100%` dead/deprecated code purge (`9` items), `NET_CAPABILITY_VALIDATED`, direct `AndroidKeyStore` `AES-256-GCM` `SimPreferencesRepository` rewrite, `24/24` passing tests, and `assembleDebug` + `assembleRelease`.
- **`ENG-GOV-V06` (`COMPLETED IN WORKING TREE — PENDING USER COMMIT`):** Tandem `v0.6` map bump (`REV-06`), mutable `6, 12, 13, 18, 21, 22` `INV-07` registry, zero-key Firebase AI Logic + App Check + optional `"SIM & Network"` override + Play indie compliance (`INV-04`), `ENG-M3` (`SYS.MIRROR`) <-> `ENG-M4` (`Micro App 01`) swap, and `ENG-OS-M1` agnostic cartridge/minigame hooks.
- **`ENG-OS-M1` (`PENDING — NEXT IN QUEUE`):** Remove `ResponsivePhoneFrame` `420dp` bezel; implement `FakeOsWorldState`, multi-window/split-screen state graph, slot/puzzle ledger, `WindowSizeClass` + `FoldingFeature` + `Sensor.TYPE_HINGE_ANGLE` stream, `5` agnostic cartridge & `120Hz` minigame hooks, and reactive `ExpressiveTuningConfig` + OS theme/accent tokens.
- **`ENG-OS-M2` (`PENDING`):** `Compact` Phone OS Skeleton (immersive edge-to-edge + `displayCutout`, `OnBackPressedDispatcher`, tap-lit status + `Back | Home | Recents` static open-app cards, wallpaper swipe-down Shade & swipe-up Drawer, movable unlocked icons vs. bolted-down slots `18`/`21`/`22`, and `imePadding()` hardware check).
- **`ENG-OS-M3` (`PENDING`):** `Medium` Foldable / Tablet OS Skeleton (tablet grid + dock, full-screen default + optional crease-aware 2-pane split-screen, live hinge-angle debug inspector).
- **`ENG-OS-M4` (`PENDING`):** `Expanded` Desktop / Googlebook OS Skeleton (desktop icons, bottom Taskbar + Start Menu, desktop notification stub, mouse/trackpad hover states, movable/resizable windows with `Minimize`, `Maximize/Fullscreen`, `Close`, and focus lock).
- **`ENG-EXP-REBUILD` (`PENDING`):** Draw-phase-only `120Hz` VSYNC clock, `Haze 2.1.0` real backdrop glass + directional specular meniscus borders with `LayerOutsets`, Magic-Pointer electromagnetic field wallpaper, color-capable 4-pointed `SDF` star + structural-only white-light ignition, rebuilt 2D Slot `22` shader, `RetroWin95` theme skin (`BuildConfig.DEBUG` toggle), and production `Debug` live-slider/preset tuner + `Release` `120Hz` verification.
- **`ENG-M3` (`PENDING — GATED BEHIND ENG-EXP-REBUILD`):** `Micro App 02` (`SYS.MIRROR`) pure `#000000` single-column stdout terminal (`DejaVu Sans Mono`, flat ANSI prefixes, hard-step motion, ultra-fast unreadable jargon boot sequence, `sys@m1rro8:~$ █` prompt) + zero-key Firebase AI Logic + App Check + optional `"SIM & Network"` override + diegetic AI reporting hook.
- **`ENG-M4` (`PENDING — GATED BEHIND ENG-M3`):** `Micro App 01` nameless `#000000` kinetic reader inside the multi-form-factor OS window manager & Release-1 Empty Engine `.apk`/`.aab` verification.
