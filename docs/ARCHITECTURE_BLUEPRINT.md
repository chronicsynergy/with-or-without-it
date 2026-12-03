# Native Android Build Blueprint (`WITH_OR_WITHOUT_IT` — Release 1)

## 1. Stack & Platform Target
- **Target:** Native Android Application (Kotlin + Jetpack Compose, minSdk 29, targetSdk 35) supporting both portrait phones and resizable desktop windows on `Googlebook OS`.
- **Offline Typography:** Bundle 5 open-licensed `.ttf`/`.otf` font families locally in `app/src/main/res/font/` mapping to `serif`, `sans`, `mono`, `pixel`, and `handwritten`.

## 2. Locked Release 1 Components (`BL-1` to `BL-8`)
1. **Two-Step Script Converter (`tools/compile_scripts.py` — `BL-1: B`):**
   - Reads `raw_scripts/*.txt`, strips 100% of `//` comments, validates all `@` directives, `[Speaker_ID]` blocks, and `{{...}}` spans, converts `{{omit: scramble N}}` to integer-only length fields, and emits clean JSON bundles into `app/src/main/assets/compiled/`.
2. **Fake Phone OS Shell (`BL-3: B`, `BL-4: B`, `BL-5: A`, `BL-6: A`):**
   - Custom dark-mode phone launcher inside the app window: top status bar (`18:18` default clock, mute/haptics toggle, network signal icon, `21` silent badge/build detail), home grid with `Micro App 01` (unlabeled dark bubble icon), `Micro App 02` (`SYS.MIRROR`), locked placeholder icons at slots `18` and `21`, and an unlabeled corrupted/ghost slot at `22`.
   - Mandatory Cloud AI SIM Gate (`BL-4: B`): Settings drawer lets the user paste/validate a live Gemini API key stored locally; without an active key and connection, opening Micro App 01 or 02 displays a diegetic `"NO NETWORK SIGNAL — INSERT SIM KEY"` screen.
3. **Micro App 01 — Nameless Dark-Mode Messenger / Reader (`BL-2: B`):**
   - Pitch-black canvas with zero contact names/avatars when `Name: NONE`.
   - Renders `@layout` modes (`stream`, `clash`, `crush`, `scatter`), timed `@pause`/`@interrupt`, `@space abyss`, `@screen shatter`, diegetic sounds/haptics (`BL-5: A`), and all inline `{{bend}}`, `{{pronoun}}`, `{{pry}}`, `{{anim}}`, and `{{omit}}` primitives at `60fps`.
4. **Micro App 02 — Live Responding Model Terminal (`BL-3: B`, `BL-4: B`):**
   - Streams live Gemini API responses over HTTPS governed by `APP_02_LIVE_TERMINAL.txt` rules and rendered in the designated `[Speaker_ID]` font, color, and cadence.

## 3. Strict 4-Milestone Build Sequence
- **Milestone 1 (`M1`):** Build `tools/compile_scripts.py` + synthetic test scripts (`0%` real story prose) + automated parser tests verifying `//` stripping and `scramble` integer-only output.
- **Milestone 2 (`M2`):** Scaffold the Native Android Jetpack Compose project + Fake Phone OS Shell + `18 / 21 / 22` silent grid/clock + Mute/Haptics toggle + `"SIM / Network Key"` Cloud AI validation gate.
- **Milestone 3 (`M3`):** Implement `Micro App 01` rendering engine (all layouts, animations, word-bending, prying, `60fps` `§k` scramble, sounds/haptics) verified against the synthetic test bundle.
- **Milestone 4 (`M4`):** Implement `Micro App 02` (`SYS.MIRROR` live streaming model terminal) and verify end-to-end APK build.
