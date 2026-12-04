# ARCHITECTURE_BLUEPRINT.md — WITH_OR_WITHOUT_IT Adaptive Fake OS & Engine Specification

- **Document Classification:** `RELEASE-1 THREE-TIER ADAPTIVE FAKE OS, COMPILER, SLEEPING-SPARK & STATIC MICRO-APP SPECIFICATION`
- **Temporal State Tag:** `CLOSED — BOUNDED TO [2026-12-04] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`
- **Authorizing Command:** `CMDUSREXE GOVV05 GOVERNANCE_HARDENING_ATTRIBUTION_AND_V05_MAP_REARCHITECTURE` *(re-architecting `v0.3` `CMDUSREXE M3SYNC1` and Day-0 `CMDUSREXE LCK0` baseline for `v0.5` Three-Tier Adaptive Fake OS & `[2026-12-04]` audit hardening)*
- **Target Repository Path:** `/docs/ARCHITECTURE_BLUEPRINT.md`
- **Synchronized Governance & Roadmap Bindings:** `/READABLE_MAP.md` (`v0.5+`), `/TECHNICAL_MAP.md` (`v0.5+`), `/AGENTS.md`, `/THIRD_PARTY_NOTICES.md`, `/docs/AUTHORING_STANDARD.md`, `/docs/governance/END_USER_TOS.md` (`QUOTED "TERMS OF SERVICE" NON-LEGAL COVENANT`), `/docs/governance/MILA.md`, `/docs/governance/MILA_POST_TURN_1.md`
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** Incorporates `LEX-00`–`LEX-54` verbatim by cross-reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`) and `/TECHNICAL_MAP.md` (`SEC-00A`).
- **Normative Keyword Convention (`BCP 14`):** The key words `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`, `SHOULD`, `SHOULD NOT`, `RECOMMENDED`, `NOT RECOMMENDED`, `MAY`, and `OPTIONAL` in this document are to be interpreted as described in `BCP 14` (`RFC 2119`, `RFC 8174`) when, and only when, words appear in all capitals outside backticks. Backticked `ALL-CAPS` terms are governed by `LEX-00`–`LEX-54`.

---

## 1. Platform Stack, Hardware Keystore, Typography & `120Hz` Draw-Phase Execution (`INV-03`–`INV-06`)

1. **Single-Repository Android 17 Target (`INV-03`):**
   - `100%` of Fake OS Shell, window-management, expressive shader, and micro-app code MUST reside inside `1` Native Android Application repository (`minSdk 29`, `compileSdk 37`, `targetSdk 37`, `resizeableActivity="true"`) built with Android Gradle Plugin `9.5.0` and Kotlin `2.2+`.
   - Core library stack (attributed in `/THIRD_PARTY_NOTICES.md`):
     - Jetpack Compose BOM `2026.11.01` (`LayerOutsets`, `Modifier.dropShadow`, `Modifier.innerShadow`, `SharedTransitionLayout`);
     - `androidx.window:window:1.5.0` (`WindowSizeClass.BREAKPOINTS_V2` + `FoldingFeature` hinge/occlusion geometry);
     - `androidx.compose.material3.adaptive:adaptive:1.3.0`;
     - Android platform `Sensor.TYPE_HINGE_ANGLE` (`0.0°–180.0°` live posture angle);
     - Chris Banes' `Haze` (`dev.chrisbanes.haze:haze:2.1.0` + `dev.chrisbanes.haze:haze-glass:2.1.0`, Apache License 2.0) for real Compose backdrop pixel sampling (`0` empty-node `RenderEffect` blurs).
   - Zero raster image files (`.png`, `.jpg`, `.jpeg`, `.webp`) are permitted in `app/src/main/res/`. All non-text chrome MUST render via procedural `AGSL`/`Canvas` math, `Haze` backdrop glass, `1px`–`2px` geometric borders/dithering, and `<= 24dp` single-layer geometric `ImageVector` glyphs.
2. **Hardware-Backed `AndroidKeyStore` & Validated Network Contract (`INV-04`):**
   - `SimPreferencesRepository` MUST encrypt user-entered Gemini API keys directly via hardware-backed `AndroidKeyStore` (`AES/GCM/NoPadding`, `256`-bit key, fresh `12`-byte `SecureRandom` IV per write) with `0` deprecated `EncryptedSharedPreferences` dependencies and `0` catch-all plaintext `SharedPreferences` fallbacks in production code (constructor-injected test doubles reside exclusively in `src/test/`).
   - Network reachability MUST verify both `NET_CAPABILITY_INTERNET` and `NET_CAPABILITY_VALIDATED` via `ConnectivityManager` (`0` unvalidated captive-portal false positives).
3. **Offline Bundled Typography (`INV-05`):**
   - Bundle `5` open-licensed `.ttf` font binaries locally in `app/src/main/res/font/` mapped `1:1` to `handwritten` (`Kristi`), `mono` (`DejaVu Sans Mono`), `pixel` (`DotGothic16`), `sans` (`DejaVu Sans`), and `serif` (`DejaVu Serif`) as recorded in `/THIRD_PARTY_NOTICES.md` (`0` runtime cloud font downloads).
4. **Uncapped `120Hz` VSYNC & Draw-Phase Discipline (`INV-05`, `INV-06`):**
   - All Jetpack Compose kinetic text, spring physics, touch gestures (`{{pry}}`), `SharedTransitionLayout` container morphs, and `AGSL` `RuntimeShader` clocks MUST step at uncapped native hardware VSYNC up to `120Hz+` (`8.33ms` frame budget at `120Hz`), requesting `FrameRateCategory.High` / `120Hz` frame-rate hints on `120Hz`-capable displays with automatic native VSYNC fallback on `60Hz`/`90Hz` displays (`0` hardcoded `16ms`/`60fps` caps; `0` shader time quantization such as `floor(uTime * 16.0)`).
   - `100%` of continuous `120Hz` VSYNC frame reads MUST execute inside Compose draw (`drawWithCache` / `DrawScope`), `graphicsLayer`, or `AGSL` shader-uniform phases (`0` per-frame `State` reads inside `@Composable` composition scope; `0` per-frame `Brush` or `ShaderBrush` heap allocations).
   - `{{omit: scramble N}}` width-matched `§k` symbol cycling MUST mutate glyphs on every active display VSYNC tick (`120` swaps/second at `120Hz`; `90` swaps/second at `90Hz`; `60` swaps/second at `60Hz`).

---

## 2. Central ARG State & Multi-Form-Factor Window Manager (`FakeOsWorldState`)

`FakeOsWorldState` serves as the single `SavedStateHandle`-backed source of truth across process recreation and configuration changes:
1. **Multi-Mode App & Window Graph:** Tracks active Fake OS app instances across `Fullscreen` (single-surface phone/tablet presentation), `SplitLeft` / `SplitRight` (crease-aware `FoldingFeature` 2-pane split-screen), and movable/resizable `DesktopWindow` records (`x`, `y`, `width`, `height`, `zIndex`, `Minimize`, `Maximize/Fullscreen`, `Close`).
2. **Home-Grid Slot Ledger (`INV-07`):** Stores persistent grid coordinates so unlocked icons (`Micro App 01`, `Micro App 02`, `"SIM & Network"`, and future unlocked modules) are user-movable across slots while locked ARG slots `18` (`"UPDATING..."`), `21` (`"PENDING"`), and `22` (unlabeled `ghost`) remain bolted down at fixed coordinates (`0` explanatory tooltips or spoilers).
3. **Posture, Hinge & Puzzle State:** Streams `WindowSizeClass.BREAKPOINTS_V2`, `FoldingFeature` state/bounds, and live `Sensor.TYPE_HINGE_ANGLE` (`0.0°–180.0°`), paired with a persistent ARG puzzle/unlock ledger.
4. **Reactive Visual Tuning (`ExpressiveTuningConfig`):** Exposes all visual and physics parameters via `CompositionLocal` + `StateFlow` so `0` tuning constants are hardcoded inside UI widget composables and `BuildConfig.DEBUG` sliders mutate live OS chrome without recomposition thrashing.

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
     - **`WhiteLightExpressive` (Default — "Sleeping Spark" Synthesis):** Unites Apple-inspired optical glass containment (`Haze 2.1.0` real backdrop refraction + asymmetric directional contrast-shifted specular meniscus borders using Compose `LayerOutsets`, `dropShadow`, and `innerShadow`; `0` concentric alpha-stroke glow loops) with Google AI-Era hue-shifted spectral energy, a Magic-Pointer electromagnetic field wallpaper spanning `100%` of viewport dimensions (replacing static uniform dot grids), and the **White-Light Living Engine** (dormant internal grain at rest; color-capable 4-pointed `SDF` star + incandescent white-light ignition firing strictly on structural transitions: OS unlock, icon-to-app morph, Shade/Drawer/Start Menu open, and SIM validation, with exact 4-pointed star visibility moments flagged `PENDING`; Dark Mode incandescent bloom vs. Light Mode dense refractive glass), plus a rebuilt 2D Slot `22` corruption shader (`0` 1D horizontal sine stripes; exact corruption motif flagged `PENDING`).
     - **`RetroWin95` (Alternate Skin):** `0dp` sharp corners, `2px` raised/sunken 3D bevels, `0` backdrop blur, `0ms` snap transitions, and bundled `DotGothic16` (`pixel.ttf`) font — toggleable immediately under `BuildConfig.DEBUG`, and gated behind an undecided ARG puzzle flag (`PENDING`) in release builds.
2. **Two-Step Script Converter (`tools/compile_scripts.py` — `INV-01`, `INV-06`):**
   - Python 3 standard library only (`0` external `pip` packages). Strips `100%` of full-line, end-of-line, and inline `//` author comments, validates all `@`, `[Speaker_ID]`, and `{{...}}` constructs against `/docs/AUTHORING_STANDARD.md`, compiles `{{omit: scramble N}}` and `{{omit: redact N}}` strictly to integer `length: N` (`0` underlying plaintext characters), and emits `.json` bundles into `app/src/main/assets/compiled/`.
3. **Static Micro-App Chrome Isolation (Exempt from OS Light/Dark & Theme Skins — `INV-02`, `INV-03`, `INV-04`):**
   - **`Micro App 01` — Nameless `#000000` Kinetic Reader (`INV-02`, `INV-05`, `INV-06`):** Locked permanently to a `#000000` pitch-black canvas across all OS Light/Dark polarities and Theme Skins (`0` contact headers, `0` avatars, `0` speaker nameplates, and `0` OS/glass/aurora chrome whenever `Name: NONE` is set in `speakers.json`), executing `@layout`, pacing, Mute-governed `@sound` + `@haptic`, and `120Hz` inline `{{...}}` primitives inside the OS window manager.
   - **`Micro App 02` — `SYS.MIRROR` Minimal Computer Terminal (`INV-02`, `INV-03`, `INV-04`):** Locked permanently as a minimal computer terminal (`0` frosted-glass blur, `0` aurora/halftone shaders, `0` luminous gradient input pills, `0` polygon morphing indicators), streaming live HTTPS Gemini API replies governed by `APP_02_LIVE_TERMINAL.txt` using the `AndroidKeyStore`-encrypted SIM key and `[Speaker_ID]` `Color`, `Font`, `Size`, and `Align` at uncapped `120Hz` VSYNC.

---

## 5. Stage Group 1 Execution Sequence (`SEC-03` `Path B: OS Skeleton First`)

- **`ENG-P0` (`COMPLETED`):** Git repository, `.gitignore` privacy shield, and Day-0 baseline specifications.
- **`ENG-M1` (`COMPLETED`):** `tools/compile_scripts.py`, `tools/test_compiler.py`, and synthetic `0%`-story `.txt` -> `.json` compilation (`15/15` tests).
- **`ENG-M2` (`COMPLETED`):** Initial Compose shell, `5` bundled `.ttf` fonts, `18 / 21 / 22` slots, and SIM gate (`c35baba`).
- **`ENG-SYNC` (`COMPLETED`):** `/docs/governance/` `5`-file suite, tandem maps, and `7`-artifact `tools/sync_governance.py` verifier (`b0ee999`, `902738f`, `28b14d0`, `M4SYNC1`).
- **`ENG-EXP` (`COMPLETED — REMEDIATION SCHEDULED IN ENG-OS-M0..ENG-EXP-REBUILD`):** Initial `ui/expressive/` pass at `f447080` (`19/19` verified on-disk JVM/Robolectric `@Test` methods; `[2026-12-04]` audit findings queued for structural replacement).
- **`ENG-GOV-V05` (`COMPLETED IN WORKING TREE — PENDING USER COMMIT`):** `/THIRD_PARTY_NOTICES.md`, hardened `/AGENTS.md`, `/docs/ARCHITECTURE_BLUEPRINT.md`, and `v0.5` tandem maps.
- **`ENG-OS-M0` (`PENDING — NEXT IN QUEUE`):** Toolchain upgrade (`AGP 9.5.0`, `Kotlin 2.2+`, `compileSdk 37`, `targetSdk 37`, Compose BOM `2026.11.01`, `WindowManager 1.5.0`, `Adaptive 1.3.0`, `Haze 2.1.0`), `100%` dead/deprecated code purge (`9` audited items), `NET_CAPABILITY_VALIDATED` fix, and direct `AndroidKeyStore` `AES-256-GCM` `SimPreferencesRepository` rewrite.
- **`ENG-OS-M1` (`PENDING`):** Remove `ResponsivePhoneFrame` `420dp` bezel; implement `FakeOsWorldState`, multi-window/split-screen state graph, slot/puzzle ledger, `WindowSizeClass` + `FoldingFeature` + `Sensor.TYPE_HINGE_ANGLE` stream, and reactive `ExpressiveTuningConfig` + OS theme/accent tokens.
- **`ENG-OS-M2` (`PENDING`):** `Compact` Phone OS Skeleton (immersive edge-to-edge + `displayCutout`, `OnBackPressedDispatcher`, tap-lit status + `Back | Home | Recents` static open-app cards, wallpaper swipe-down Shade & swipe-up Drawer, movable unlocked icons vs. bolted-down slots `18`/`21`/`22`, and `imePadding()` hardware check).
- **`ENG-OS-M3` (`PENDING`):** `Medium` Foldable / Tablet OS Skeleton (tablet grid + dock, full-screen default + optional crease-aware 2-pane split-screen, live hinge-angle debug inspector).
- **`ENG-OS-M4` (`PENDING`):** `Expanded` Desktop / Googlebook OS Skeleton (desktop icons, bottom Taskbar + Start Menu, desktop notification stub, mouse/trackpad hover states, movable/resizable windows with `Minimize`, `Maximize/Fullscreen`, `Close`).
- **`ENG-EXP-REBUILD` (`PENDING`):** Draw-phase-only `120Hz` VSYNC clock, `Haze 2.1.0` real backdrop glass + directional specular meniscus borders with `LayerOutsets`, Magic-Pointer electromagnetic field wallpaper, color-capable 4-pointed `SDF` star + structural-only white-light ignition, rebuilt 2D Slot `22` shader, `RetroWin95` theme skin (`BuildConfig.DEBUG` toggle), and production `Debug` live-slider/preset tuner + `Release` `120Hz` verification.
- **`ENG-M3` (`PENDING — GATED BEHIND ENG-EXP-REBUILD`):** `Micro App 01` `#000000` kinetic reader inside the multi-form-factor OS window manager.
- **`ENG-M4` (`PENDING — GATED BEHIND ENG-M3`):** `Micro App 02` (`SYS.MIRROR`) minimal computer terminal (`0` glass/aurora chrome) & Release-1 Empty Engine APK verification.
