# ARCHITECTURE_BLUEPRINT.md — Adaptive Fake OS, M3E 1.5.0 & Micro-App Engine Specification

- **Document Classification:** `RELEASE-1 ADAPTIVE FAKE OS, MATERIAL 3 EXPRESSIVE 1.5.0, AGNOSTIC CARTRIDGE & MICRO-APP SPECIFICATION`
- **Temporal State Tag:** `SEALED — CONTINUOUSLY RE-OPENABLE UPON NEW UPSTREAM STANDARDS OR EMPIRICAL EVIDENCE`
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** Incorporates `LEX-00`–`LEX-54` strictly by reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`). Synchronized with `/ROADMAP.md` (`< 16,384` bytes / `16` KiB).

---

## 1. Verified Platform Stack (`app/build.gradle.kts`) & Zero-Raster Contract

1. **Single-Repository Android 17 Target (`INV-03`):**
   - `100%` of Fake OS Shell, window-management, expressive shader, cartridge, and micro-app code resides in `1` Native Android Application repository (`minSdk = 29`, `compileSdk 37` with `minorApiLevel = 1` [`37.1`], `targetSdk = 37`, `buildToolsVersion = "37.0.0"`, `JavaVersion.VERSION_17`, `versionCode = 2`, `versionName = "0.2.5"`).
   - Verified on-disk Gradle coordinates in `/app/build.gradle.kts`:
     - Plugins: `com.android.application` (`9.5.0`, Gradle `9.6.1`, AGP Built-In Kotlin `2.4.21`), `org.jetbrains.kotlin.plugin.compose`, `org.jetbrains.kotlin.plugin.serialization`, `com.google.gms:google-services:4.6.0` (applied conditionally when untracked `app/google-services.json` exists);
     - Compose BOM: `androidx.compose:compose-bom:2026.11.01` (`ui`, `ui-graphics`, `ui-tooling-preview`, `animation` `1.13.0`, `foundation` `1.13.0`, `material3` `1.5.0`);
     - AndroidX: `androidx.core:core-ktx:1.19.1`, `androidx.lifecycle:lifecycle-{runtime-ktx,runtime-compose,viewmodel-ktx,viewmodel-compose}:2.11.1`, `androidx.activity:activity-compose:1.13.0`, `androidx.window:window:1.5.0` (`WindowSizeClass.BREAKPOINTS_V2`, `FoldingFeature`), `androidx.compose.material3.adaptive:adaptive:1.3.0`, `androidx.graphics:graphics-shapes:1.1.0`;
     - Backdrop Glass: `dev.chrisbanes.haze:haze:2.1.0` (`haze-android:2.1.0`) + `dev.chrisbanes.haze:haze-glass:2.1.0` (`haze-glass-android:2.1.0`, transitive `haze-utils-android:2.1.0`; `Apache-2.0`, Chris Banes);
     - Firebase BoM (`Apache-2.0`, Google LLC): `com.google.firebase:firebase-bom:35.2.0` resolving `firebase-ai:18.2.0`, `firebase-appcheck-playintegrity:20.1.0`, `firebase-appcheck-debug:20.1.0`, `firebase-firestore:27.2.0`, and `firebase-config:24.0.1`;
     - Serialization & Coroutines: `org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0`, `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0`;
     - Test Harness (`src/test/` only): `junit:junit:4.13.2`, `kotlinx-coroutines-test:1.11.0`, `org.robolectric:robolectric:4.17`, `androidx.test:core:1.7.0`, `androidx.test.ext:junit:1.3.0`, `androidx.compose.ui:ui-test-junit4`, `androidx.compose.ui:ui-test-manifest`.
   - **Zero Raster Art (`INV-03`):** `0` raster image files (`.png`, `.jpg`, `.jpeg`, `.webp`) are permitted in `app/src/main/res/`. All non-text chrome renders via procedural `AGSL`/`Canvas` math, `Haze 2.1.0` backdrop glass, `1px`–`2px` geometric borders/dithering, and `<= 24dp` single-layer geometric `ImageVector` launcher/UI glyphs.
2. **Offline Bundled Typography (`app/src/main/res/font/` — `INV-05`):**
   - Release-1 ships `7` offline `.ttf` binaries (`0` runtime cloud font downloads): `handwritten.ttf` (Kristi), `mono.ttf` (DejaVu Sans Mono), `pixel.ttf` (DotGothic16), `sans.ttf` (DejaVu Sans), `serif.ttf` (DejaVu Serif), `sinscript.ttf` (`10,744` bytes; `SHA-256: d9cce7425aab0fbb6588578294f5862fccc14f672fd12a25a1f4018afd1dcf6e`; first-party `1000` UPM / `600`-unit CAD monospace font, exclusive PUA `U+E000`–`U+E07F` + `U+0020`, `0` ASCII `U+0021`–`U+007E`), and `galactic.ttf` (`3,932` bytes; `SHA-256: d69ba95eb0c3bdb141ac8bf2a4acefa3444f7e89e4357feb948c3862059e51fd`; `IdreesInc/Monocraft` `v4.2.1` Standard Galactic subset `U+EB40`–`U+EB5F` + `U+0020`, `Copyright (c) 2022, Idrees Hassan`, `SIL OFL-1.1`). Registered via `SinscriptFontFamily` and `GalacticFontFamily` in `AppTypography.kt`.

---

## 2. Genuine `Material 3 Expressive 1.5.0` & `Compose 1.13.0` Render Contracts

All Fake OS Umbrella surfaces (excluding static `#000000` / `#FFFFFF` / `0%`-saturation isolated micro-apps) MUST conform to verified `androidx.compose.material3:1.5.0` and `androidx.compose.*:1.13.0` (`compose-bom:2026.11.01`) contracts:

1. **Theme & `MotionScheme.expressive()` Physics Partition:**
   - Wrap the Fake OS Umbrella in `MaterialExpressiveTheme` configured with `MotionScheme.expressive()`.
   - **Spatial Springs (`geometry`, `bounds`, `morphs` ONLY):** Fast `0.6` damping, Default `0.8` damping, Slow `0.8` damping (controlled expressive overshoot permitted solely on spatial movement/scale/container morphs).
   - **Effects Springs (`alpha`, `color`, `elevation` ONLY):** `1.0` critical damping (`0` overshoot permitted on opacity, tint, or shadow elevation).
2. **Shape Morphing, Corner Radii & Typography:**
   - Use `MaterialShapes` (`35`-polygon morph primitives via `androidx.graphics:graphics-shapes:1.1.0`), expanded expressive corner radii (`20dp`, `32dp`, `48dp`), and `*Emphasized` typography tokens on Fake OS Umbrella surfaces.
3. **Expressive Umbrella Components & State Contracts:**
   - Use `FloatingToolbar`, `ButtonGroup`, `WavyProgressIndicator`, and `LoadingIndicator` on Fake OS Umbrella chrome (Shade, Drawer, Start Menu, `"SIM & Network"`, Debug Tuner).
   - **State-Based Text Input:** All new/rebuilt text inputs MUST use `TextFieldState` (`androidx.compose.foundation.text.input.TextFieldState`); deprecated `value`/`onValueChange` `TextField` overloads are prohibited.
   - **Velocity Handoffs:** Use `DeferredAnimatedContent` (`androidx.compose.animation`) for gesture-driven route/panel handoffs.
   - **Mixed-Font Line Metrics (`ENG-FONT-M0`):** Pair `MixedTerminalLineHeightStyle` (`LineHeightStyle(alignment = LineHeightStyle.Alignment.Proportional, trim = LineHeightStyle.Trim.None)` in `ui-text:1.13.0`) with `sinscript.ttf`'s `928/-236` vertical metrics (`1000` UPM, `600`-unit advance matching `DejaVu Sans Mono`) so mixed `sinscript.ttf` (`U+E000`–`U+E07F`), `galactic.ttf` (`U+EB40`–`U+EB5F`), and `mono.ttf` spans preserve uniform baseline spacing.
   - **Live Backdrop Refraction:** Use `dev.chrisbanes.haze:haze:2.1.0` + `haze-glass:2.1.0` sampling live underlying pixels (`0` foreground-only `Modifier.blur(BlurRadiusSpec)` glass fakes).
4. **Uncapped `120Hz` Draw-Phase Discipline (`INV-05`, `INV-06`):**
   - Request `FrameRateCategory.High` / `120Hz` hints on `120Hz`-capable displays (`0` `16ms`/`60fps` caps; automatic native VSYNC fallback on `60Hz`/`90Hz`).
   - `100%` of continuous `120Hz` VSYNC frame reads MUST execute inside `drawWithCache` / `DrawScope`, `graphicsLayer`, or `AGSL` uniform updates (`0` per-frame `State` reads in `@Composable` scope; `0` per-frame `Brush` or `ShaderBrush` heap allocations; `0` `floor(uTime * 16.0)` quantization).
   - `{{omit: scramble N}}` mutates width-matched `§k` glyphs on every display VSYNC tick (`120`/`90`/`60` swaps/sec).

---

## 3. Three-Tier Adaptive Fake OS, `FakeOsWorldState` & `AtomicFile` Persistence

1. **Bezel Elimination & Three Viewport Tiers (`INV-03`):**
   - `ResponsivePhoneFrame` (`420dp` desktop bezel) is deleted in `ENG-OS-M1`. The Fake OS adapts natively via `WindowSizeClass.BREAKPOINTS_V2`, `FoldingFeature`, and `Sensor.TYPE_HINGE_ANGLE` (`0.0°–180.0°`):
     - **`Compact` Phone (`ENG-OS-M2`):** Full edge-to-edge immersive mode (`WindowInsetsControllerCompat` hiding host bars, `displayCutout` alignment for `18:18` and `21`), `OnBackPressedDispatcher` back capture, tap-lit transparent status + `Back | Home | Recents` static open-app cards (`0` live GPU capture), wallpaper swipe-down Shade + swipe-up Drawer, movable unlocked icons vs. bolted slots `18`/`21`/`22`, and `imePadding()` (`DEF-06` hardware check).
     - **`Medium` Foldable / Tablet (`ENG-OS-M3`):** Tablet grid + persistent bottom dock, full-screen default launch with optional crease-aware `SplitLeft`/`SplitRight` around `FoldingFeature`, and live `0.0°–180.0°` hinge-angle debug inspector.
     - **`Expanded` Desktop / Googlebook (`ENG-OS-M4`):** Movable desktop icons, bottom Taskbar + Start Menu, notification flyout stub (`DEF-07`), pointer hover states, and movable/resizable `DesktopWindow` frames (`x`, `y`, `width`, `height`, `zIndex`, `Minimize`, `Maximize/Fullscreen`, `Close`).
2. **State & Persistence Split (`ENG-OS-M1`):**
   - **`SavedStateHandle` (`<= 16,384` bytes):** Stores strictly transient UI navigation/window flags (`route`, open window geometry, active focus ID).
   - **`ArgPersistenceRepository` (`androidx.core.util.AtomicFile` JSON):** Persists durable ARG puzzle flags, home-grid icon coordinates, `STACK` (`54`-card collection/pack state), and unlock ledger atomically on disk (`0` `TransactionTooLargeException` risk).
   - **Agnostic Cartridge Groundwork (`5` Hooks):** `FakeOsWorldState` reserves **(a)** uniform lifecycle (`mount`, `focus`, `pause`, `resume`, `dispose`/snapshot) across `Fullscreen`/`SplitLeft`/`SplitRight`/`DesktopWindow`, **(b)** deterministic fixed-timestep `dt`, **(c)** Mute-aware `android.media.SoundPool`, **(d)** per-window input-capture focus lock (touch, keyboard, pointer, hinge angle), and **(e)** per-cartridge save & ARG telemetry.
3. **"Sleeping Spark" OS Umbrella vs. `RetroWin95` (`ENG-EXP-REBUILD`):**
   - **`WhiteLightExpressive` (Default):** `Haze 2.1.0` live backdrop refraction (`rememberHazeState` + `Modifier.hazeSource` + `Modifier.hazeGlass(HazeInput.Sources(hazeState))`) + directional specular meniscus borders (`LayerOutsets`, `Modifier.dropShadow`, `Modifier.innerShadow`, cached `drawWithCache` sweep; `0` concentric `drawOutline` loops), full-viewport Magic-Pointer field wallpaper, White-Light Living Engine (`DEF-10`: dormant micro-grain at rest; Inigo Quilez 2D `sdStar4` 4-pointed star + incandescent white-light ignition `0f -> 1f -> 0f` on structural transitions; Dark incandescent bloom vs. Light dense glass; `DEF-09` `"SIM & Network"` accent tokens `#5CE1E6` / `#006D77` / `CustomOverride` seed / `#D96B6B`), and rebuilt 2D cellular `sdRoundedBox` Slot `22` parity-erosion shader (`DEF-08`; `0` 1D horizontal stripes, `0` quantized time).
   - **`RetroWin95` (Alternate Skin):** Full-OS `#008080` desktop surface, `#C0C0C0` chrome with `2dp` crisp `Canvas` beveled `#FFFFFF` top-start / `#808080` + `#000000` bottom-end borders, `#000080`/`#808080` title bars, classic `Start` taskbar bar, `0dp` corners, `0` `Haze` blur, `0ms` snap, `pixel.ttf` (`DEF-11`: `BuildConfig.DEBUG`-toggleable and release-unlockable via `cartridgeFlags["unlock_retro_win95"]`).
   - Debug tuners/sandboxes stay gated behind `BuildConfig.DEBUG` (`0` public home-grid icons).

---

## 4. `INV-02` Static Micro-App Isolation & Firebase BoM `35.2.0` Cloud Gate

1. **`Micro App 02` (`SYS.MIRROR` — `ENG-M3`):**
   - Exempt from OS Light/Dark polarity and Theme Skins. Renders as a `#000000` single-column, left-aligned stdout terminal (`0` chat bubbles, `0` blur, `0` aurora/halftone shaders, `0` luminous pills, `0` morphing indicators) using `mono.ttf` + `MixedTerminalLineHeightStyle`, `TextFieldState` `sys@m1rro8:~$ █` / `sys@m1rro8:~# █` (`530ms` draw-phase cursor), `2,000ms` `3`-phase clashing-color boot + `120Hz` draw-phase `3`-script `§k` scramble + `6`-tap `[IRQ_06]` freeze latch, `65%/20%/15%` selective-amnesia `10`-turn RAM buffer, `1..4`-turn Suit Persona leases, and consecutive `OBEY -> YIELD -> BLEED` `"card_spades_02"` unlock.
   - Includes a hardcoded `#FFFFFF` `5,000ms` onboarding disclaimer modal (`#000000` `sans.ttf`), a pinned `40dp` `SYS.MIRROR [FICTIONAL AI]  [ REPORT AI ]  [ ? ]` bar, Mute-aware `OsHapticsController` (`VibratorManager` / `Vibrator` `VibrationEffect.Composition` + `createOneShot` fallback; `0` `.ogg`/`.mp3` files), and immediate `/report` quarantine (`[STDOUT FRAME QUARANTINED — REF 0x...]`).
2. **`Micro App 01` (`APP_01` — `ENG-M4`):**
   - Unlabeled `#000000` dark-bubble icon (`Slot 01`, `label = ""`) mounting `EndReaderApp` onto an isolated `#000000` pitch-black viewport (`0` Haze glass, `0` Aurora/Sparkle shaders, `0` `RetroWin95` bevel bleed, `0` speaker headers/avatars/chrome when `Name: NONE`, `32dp` top-end `×` exit + `↺` reset). Renders compiled `app_01_end_reader.json` + `speakers.json` (`@layout`, `@pause`, `@space`, `@interrupt`, `@require tap`, `@screen`, Mute-aware `OsHapticsController` `@haptic`/`@sound`, `MixedTerminalLineHeightStyle`, `120Hz` draw-phase `3`-script `§k` `scramble N`, `redact N`, `bend`, `pronoun`, `pry`) and persists cursor in `ArgPersistenceRepository.cartridgeFlags["app_01_cursor"]`.
3. **`STACK` (`Slot 03` — `ENG-M5`):**
   - `0%`-saturation (`#0A0A0C`–`#FFFFFF` grayscale/achromatic spectrum) Liquid Expressive procedural `Canvas` `54`-card binder and `3D` pack opener (`0` raster art). `100%` of `54` cards are obtainable on the zero-key free path.
4. **Firebase BoM `35.2.0`, Remote Config & Optional `"SIM & Network"` Override (`INV-04`):**
   - Default zero-key cloud inference uses `com.google.firebase:firebase-bom:35.2.0` (`firebase-ai:18.2.0` `TemplateGenerativeModel`, `firebase-appcheck-playintegrity:20.1.0` / `firebase-appcheck-debug:20.1.0`, write-only `firebase-firestore:27.2.0` `ai_reports` collection, and `firebase-config:24.0.1` `sys_mirror_live_overrides` merging strictly over non-compliance `@terminal_cmd`/`@boot_callout` entries with `100%` immunity for `/report`, `/disclaimer`, `/about`, and `exit`) over `NET_CAPABILITY_INTERNET` + `NET_CAPABILITY_VALIDATED` (`0` hardcoded API keys; `app/google-services.json` gitignored).
   - `"SIM & Network"` `SimPreferencesRepository` (`AndroidKeyStore` `AES/GCM/NoPadding`, `256`-bit key, fresh `12`-byte random IV per write, `0` plaintext fallback) remains an optional power-user `#` root override behind deadpan routing copy.
