# ROADMAP.md — WITH_OR_WITHOUT_IT Master Execution Roadmap

- **Temporal State Tag:** `ACTIVE — CONTINUOUSLY RE-OPENABLE UPON NEW UPSTREAM STANDARDS OR EMPIRICAL EVIDENCE`
- **Authorizing Command:** `CMDUSREXE GOVREDUCE01 REPO_REDUCTION_PEER_INVERSION_M3E150_AND_GATE_LOCK`
- **Remote Git Origin:** `https://github.com/chronicsynergy/with-or-without-it.git` *(Branch: `main`, Public)*
- **Bindings:** `/docs/governance/END_USER_TOS.md` (`LEX-00`–`LEX-54` single source), `/docs/governance/MODEL_ALIGNMENT.md`, `/AGENTS.md`, `/docs/ARCHITECTURE_BLUEPRINT.md`, `/docs/PROMPT_STANDARD.md`, `/THIRD_PARTY_NOTICES.md`, `/PRIVACY_POLICY.md`

---

## 1. Completed Baseline (`ENG-P0` through `ENG-GOV-V06` at `b7a2ba5`)

- **`ENG-P0` (`DONE`):** Git repo, `.gitignore` privacy shield, Day-0 specs.
- **`ENG-M1` (`DONE`):** `tools/compile_scripts.py`, `tools/test_compiler.py`, `4` synthetic `.txt` -> `.json` bundles (`15/15` tests).
- **`ENG-M2` (`DONE` — `c35baba`):** Initial Compose shell, `5` `.ttf` fonts, `18 / 21 / 22` slots, `"SIM & Network"` gate.
- **`ENG-SYNC` (`DONE` — `b0ee999`..`c1d50c6`):** Initial governance placement & sync scripts (superseded by `GOV-REDUCE`).
- **`ENG-EXP` (`DONE` — `f447080`, `v1.0.1`):** Initial `ui/expressive/` pass (`19/19` tests); legacy `floor(uTime` / `drawOutline` / `ResponsivePhoneFrame` queued in `ENG-OS-M1` and `ENG-EXP-REBUILD`).
- **`ENG-GOV-V05` (`DONE` — `9114c6b`, `82be3bc`):** `/THIRD_PARTY_NOTICES.md` attribution ledger.
- **`ENG-OS-M0` (`DONE` — `82be3bc`):** `SDK 37.1`, `AGP 9.5.0`, `Gradle 9.6.1`, `Kotlin 2.4.21`, `Compose BOM 2026.11.01`, `Window 1.5.0`, `Adaptive 1.3.0`, `Haze 2.1.0`, `Robolectric 4.17`; `9`-item dead/deprecated purge; `NET_CAPABILITY_VALIDATED`; `AndroidKeyStore` `AES-256-GCM` (`24/24` tests, `assembleDebug` + `assembleRelease`).
- **`ENG-GOV-V06` (`DONE` — `b7a2ba5`):** Mutable `6, 12, 13, 18, 21, 22` `INV-07` registry, zero-key Firebase plan, `SYS.MIRROR` -> `Micro App 01` swap, agnostic cartridge hooks.

---

## 2. `10`-Pass Release-1 Critical Path (Prior to Google Play `.aab` Upload)

1. **`Pass 1: GOV-REDUCE` (`DONE`):** Delete redundant dual-map/MILA/sync files; rename `TECHNICAL_MAP.md` -> `ROADMAP.md`; reform `END_USER_TOS.md`; unify peer rules (`MODEL_ALIGNMENT.md`, `AGENTS.md`); update `ARCHITECTURE_BLUEPRINT.md` (`M3E 1.5.0`, `Compose 1.13.0`), `AUTHORING_STANDARD.md`, `PROMPT_STANDARD.md`, `PRIVACY_POLICY.md`, `THIRD_PARTY_NOTICES.md`, `.gitignore`, `README.md`, skills, and `tools/gate_check.py`.
2. **`Pass 2: ENG-OS-M1` (`NEXT`):** Delete `ResponsivePhoneFrame` `420dp` bezel; build `FakeOsWorldState` (`SavedStateHandle <= 16,384` bytes + `AtomicFile` JSON `ArgPersistenceRepository`), `WindowSizeClass.BREAKPOINTS_V2` + `FoldingFeature` + `Sensor.TYPE_HINGE_ANGLE`, `5` agnostic cartridge/minigame hooks, `Slot 03` (`STACK`), and reactive `ExpressiveTuningConfig` + OS theme/accent tokens.
3. **`Pass 3: ENG-OS-M2` (`PENDING`):** `Compact` Phone Fake OS (edge-to-edge `WindowInsetsControllerCompat`, `displayCutout`, `OnBackPressedDispatcher`, tap-lit status + `Back | Home | Recents` static cards, Shade, Drawer, movable unlocked icons vs. bolted slots `18`/`21`/`22`, `imePadding()` `DEF-06`).
4. **`Pass 4: ENG-OS-M3` (`PENDING`):** `Medium` Foldable / Tablet Fake OS (tablet grid + dock, full-screen default + optional crease-aware `SplitLeft`/`SplitRight`, live hinge-angle debug readout).
5. **`Pass 5: ENG-OS-M4` (`PENDING`):** `Expanded` Desktop / Googlebook Fake OS (`0` phone bezel, movable icons, Taskbar + Start Menu, notification stub `DEF-07`, hover states, movable/resizable `DesktopWindow` with `Minimize`/`Maximize`/`Close` + focus lock).
6. **`Pass 6: ENG-EXP-REBUILD` (`PENDING`):** `Material 3 Expressive 1.5.0` (`MaterialExpressiveTheme`, `MotionScheme.expressive()`, `MaterialShapes`, `FloatingToolbar`/`ButtonGroup`/`WavyProgressIndicator`/`LoadingIndicator`, `TextFieldState`, `DeferredAnimatedContent`) + `Haze 2.1.0` backdrop glass + draw-phase `120Hz` VSYNC + Magic-Pointer field + `SDF` 4-pointed star + 2D Slot `22` shader + `RetroWin95` (`BuildConfig.DEBUG` toggle) + live debug tuner. Enforce `--forbid-legacy-expressive --forbid-bezel`.
7. **`Pass 7: ENG-FONT-M0` (`PENDING`):** Bundle `sinscript.ttf` (`U+E000`–`U+E07F` CAD font) and `Monocraft` (`SIL OFL-1.1`) `galactic.ttf` (`U+EB40`–`U+EB5F`); update `tools/compile_scripts.py` for `{{sinscript: ...}}` PUA transcoding; bind `LineHeightStyle.Mode.PerLine` for mixed `sinscript.ttf` + `mono.ttf` lines.
8. **`Pass 8: ENG-M3` (`PENDING`):** `Micro App 02` (`SYS.MIRROR`) `#000000` stdout terminal (`mono.ttf`, flat ANSI prefixes, hard-step motion, ultra-fast jargon boot, `sys@m1rro8:~$ █`, `#FFFFFF` `5s` modal & `36dp`–`44dp` `[ REPORT AI ]` / `[ ? ]` bar) + Firebase BoM `35.2.0` (`firebase-ai`, `firebase-appcheck-playintegrity`, `firebase-firestore` `ai_reports`) + optional `"SIM & Network"` `AndroidKeyStore` override.
9. **`Pass 9: ENG-M4` (`PENDING`):** `Micro App 01` nameless `#000000` kinetic reader (`Name: NONE` -> `0` headers/avatars/chrome, `@layout`, `@pause`, `@space`, `@sound`/`@haptic`, `120Hz` every-tick `scramble N`, `redact N`, `bend`, `pronoun`, `pry`) across all `3` window modes.
10. **`Pass 10: ENG-M5` (`PENDING`):** `STACK` (`Slot 03`) `0%`-saturation `#0A0A0C`–`#FFFFFF` Liquid Expressive procedural `Canvas` `54`-card binder & `3D` pack opener (`100%` cards obtainable on zero-key free path) + Release-1 `bundleRelease` `.aab` seal.

---

## 3. Stage Group 2 & 3 (`CRT-01`–`CRT-05` & `APP_04+`)

- **`CRT-01`–`CRT-05` (`HELD — OPENS AFTER ENG-M5`):** Resolve `DEF-01`–`DEF-05`, author production `raw_scripts/*.txt` locally inside `Antigravity` (`0` spoken words altered in Kotlin), compile `.json` (`100%` `//` stripped), run privacy/secret scans, seal `v1.0.0-release1` `.aab` for Google Play Personal Developer Account (`$25`, `12`-tester / `14`-day closed test, `PRIVACY_POLICY.md` URL, Reviewer Notes).
- **Stage Group 3 (`APP_04+` — `LEX-52`):** Post-Release-1 decoupled micro-apps and `120Hz` cartridges start at `APP_04+`, mounting via `FakeOsWorldState` hooks without mutating `Micro App 01`, `SYS.MIRROR`, or `STACK`.

---

## 4. Open Deferred & Pending Register (`DEF-01`–`DEF-11`)

- **`DEF-01` (`CRT-01`):** `01_SPEAKERS.txt` identities, styles & `6, 12, 13, 18, 21, 22` links.
- **`DEF-02` (`CRT-01`):** Veiled recipient slots & `{{pronoun}}` choreography (`0` real names).
- **`DEF-03` (`CRT-01`):** `{{bend}}` lexical pairs & `{{pry}}` hidden inner thoughts.
- **`DEF-04` (`CRT-01`):** Placement rules for `scramble`, `redact`, `strike`, `backspace`, `system`.
- **`DEF-05` (`CRT-01`):** Literary scale, movement divisions & `6, 12, 13, 18, 21, 22` placements.
- **`DEF-06` (`ENG-OS-M2`):** Compact Phone `IME` keyboard vs. `Back | Home | Recents` bar behavior.
- **`DEF-07` (`ENG-OS-M4`):** `Expanded` Desktop notification flyout layout (ships stub first).
- **`DEF-08` (`ENG-EXP-REBUILD`):** Slot `22` 2D procedural corruption motif (`0` 1D stripes).
- **`DEF-09` (`ENG-EXP-REBUILD`):** `"SIM & Network"` per-element accent token assignment.
- **`DEF-10` (`ENG-EXP-REBUILD`):** Exact 4-pointed `SDF` star visibility & ignition keyframes.
- **`DEF-11` (`ENG-EXP-REBUILD`):** Release-build `RetroWin95` unlock (`BuildConfig.DEBUG` toggle first).

---

## 5. Revision Log (`REV-01`–`REV-07`)

- **`REV-01`–`REV-06` (`v0.1`–`v0.6`, `[2026-12-02]`–`[2026-12-04]`):** Dual-map governance, `M1` compiler, `M2` shell (`c35baba`), `ENG-EXP` (`f447080`), `ENG-GOV-V05` + `ENG-OS-M0` (`82be3bc`), `v0.6` (`b7a2ba5`).
- **`REV-07` (`GOV-REDUCE`, `[2026-12-04]`, `CMDUSREXE GOVREDUCE01`):** Retired dual-map/MILA/7-artifact sync; unified peer rules (`MODEL_ALIGNMENT.md`, `AGENTS.md`); reformed `END_USER_TOS.md`; upgraded `ARCHITECTURE_BLUEPRINT.md` (`M3E 1.5.0`, `Compose 1.13.0`, Firebase BoM `35.2.0`, `STACK`); added `PROMPT_STANDARD.md`, `PRIVACY_POLICY.md`, and `tools/gate_check.py`.
