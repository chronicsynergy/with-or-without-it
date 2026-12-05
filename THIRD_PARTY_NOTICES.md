# THIRD_PARTY_NOTICES.md — WITH_OR_WITHOUT_IT Open-Source Software, Typography & Design Attribution

- **Document Classification:** `REPOSITORY THIRD-PARTY SOFTWARE, FONT BINARY & DESIGN ATTRIBUTION LEDGER`
- **Temporal State Tag:** `SEALED — CONTINUOUSLY RE-OPENABLE UPON NEW UPSTREAM STANDARDS OR EMPIRICAL EVIDENCE`
- **Authorizing Command:** `CMDUSREXE GOVREDUCE01 REPO_REDUCTION_PEER_INVERSION_M3E150_AND_GATE_LOCK`
- **Target Repository Path:** `/THIRD_PARTY_NOTICES.md`
- **Synchronized Governance & Roadmap Bindings:** `/ROADMAP.md`, `/AGENTS.md`, `/docs/ARCHITECTURE_BLUEPRINT.md`, `/docs/AUTHORING_STANDARD.md`, `/docs/PROMPT_STANDARD.md`, `/docs/governance/END_USER_TOS.md` (`QUOTED "TERMS OF SERVICE" NON-LEGAL COVENANT`), `/docs/governance/MODEL_ALIGNMENT.md`, `tools/gate_check.py`
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** Incorporates `LEX-00`–`LEX-54` verbatim by cross-reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`).
- **Normative Keyword Convention (`BCP 14`):** The key words `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`, `SHOULD`, `SHOULD NOT`, `RECOMMENDED`, `NOT RECOMMENDED`, `MAY`, and `OPTIONAL` in this document are to be interpreted as described in `BCP 14` (`RFC 2119`, `RFC 8174`) when, and only when, words appear in all capitals outside backticks. Backticked `ALL-CAPS` terms are governed by `LEX-00`–`LEX-54`.

---

## 1. Permanent Attribution & Anti-Plagiarism Rule (`ALL MILESTONES`)

1. **Mandatory Dual-Location Citation:** Every external open-source library, Maven dependency, Android Open Source Project (`AOSP`) / AndroidX sample, academic publication, mathematical or `AGSL`/`GLSL` shader formulation (including signed distance field [`SDF`] equations such as Inigo Quilez's 2D SDF articles), bundled typeface binary, or community UI technique adopted in this repository MUST be cited in two places inside the exact same milestone pass:
   - `/THIRD_PARTY_NOTICES.md` — recording the exact upstream project or typeface name, author/copyright holder, upstream repository or documentation URL, artifact coordinates/version (where applicable), and open license identifier; and
   - The top-level KDoc file header (`/** ... */`) of every Kotlin (`.kt`), Python (`.py`), or build file adapting or invoking that upstream pattern, sample, or mathematical formula.
2. **Prohibition on Uncredited Invention:** Presenting external open-source software, upstream SDK sample code, third-party font binaries, or published shader/mathematical formulas as uncredited original invention is prohibited (`0` unattributed external patterns permitted in repository commits).
3. **Zero Proprietary Asset Copying & Zero Raster Art (`INV-03`):** Visual and interaction references listed in Section 4 represent non-affiliated conceptual design lineage implemented from scratch using open-licensed dependencies, procedural Canvas/`AGSL` math, and bundled open-licensed fonts (`0` copied proprietary source files, `0` third-party brand logos, and `0` raster image assets in `app/src/main/res/`).

---

## 2. Bundled Offline Font Binaries (`app/src/main/res/font/`)

All `7` typeface binaries bundled inside `app/src/main/res/font/` were inspected directly via OpenType `name`-table binary extraction (`[2026-12-04]` audit; `0` runtime cloud font downloads):

### 2.1 `handwritten.ttf` — Kristi (`Medium`, `Version 1.003`)
- **Repository Path & Digest:** `app/src/main/res/font/handwritten.ttf` (`47,476` bytes; `SHA-256: 6c14164cd50b52d03d88728971285fe1dbf0d6ee8af6d29274b5d5026a0fb622`)
- **OpenType `name` Table Identity:** Family `Kristi`, Subfamily `Medium`, PostScript Name `Kristi`, Unique ID `Fontforge : Birgit Pulk : Kristi : 15-12-2010`
- **Author & Copyright:** `Copyright (c) 2010, Birgit Pulk (birgitpulk@gmail.com). All rights reserved.`
- **License:** SIL Open Font License, Version 1.1 (`OFL-1.1` — `https://scripts.sil.org/OFL`)

### 2.2 `mono.ttf` — DejaVu Sans Mono (`Book`, `Version 2.37`)
- **Repository Path & Digest:** `app/src/main/res/font/mono.ttf` (`343,140` bytes; `SHA-256: 54bf827eb99404e8f430c330ad30f063334f637eba0109b6a18d4f566a8e9dd8`)
- **OpenType `name` Table Identity:** Family `DejaVu Sans Mono`, Subfamily `Book`, PostScript Name `DejaVuSansMono`, Manufacturer `DejaVu fonts team` (`http://dejavu.sourceforge.net`)
- **Author & Copyright:** `Copyright (c) 2003 by Bitstream, Inc. All Rights Reserved. DejaVu changes are in public domain.`
- **License:** Bitstream Vera Fonts License + DejaVu Public Domain Dedication (`http://dejavu.sourceforge.net/wiki/index.php/License`; verbatim notice reproduced in Section 2.8)

### 2.3 `pixel.ttf` — DotGothic16 (`Regular`, `Version 1.101`)
- **Repository Path & Digest:** `app/src/main/res/font/pixel.ttf` (`2,068,764` bytes; `SHA-256: e2f30737db7f377e53dd1074820b1bea993de3e9b4eead06c059194aba211043`)
- **OpenType `name` Table Identity:** Family `DotGothic16`, Subfamily `Regular`, Full Name `DotGothic16 Regular`, PostScript Name `DotGothic16-Regular`, Unique ID `1.101;FWKS;DotGothic16-Regular`
- **Author, Foundry & Copyright:** `Fontworks Inc.` (`http://fontworks.co.jp/`); `Copyright 2020 The DotGothic16 Project Authors (https://github.com/fontworks-fonts/DotGothic16/)` (`DotGothic16` is a trademark of Fontworks Inc.)
- **License:** SIL Open Font License, Version 1.1 (`OFL-1.1` — `https://scripts.sil.org/OFL`)

### 2.4 `sans.ttf` — DejaVu Sans (`Book`, `Version 2.37`)
- **Repository Path & Digest:** `app/src/main/res/font/sans.ttf` (`759,720` bytes; `SHA-256: 57f73e11f51999432bf7ab22ce55b6f945d5eca1bf824404cfa9ec2e3718c84e`)
- **OpenType `name` Table Identity:** Family `DejaVu Sans`, Subfamily `Book`, PostScript Name `DejaVuSans`, Manufacturer `DejaVu fonts team` (`http://dejavu.sourceforge.net`)
- **Author & Copyright:** `Copyright (c) 2003 by Bitstream, Inc. All Rights Reserved. Copyright (c) 2006 by Tavmjong Bah. All Rights Reserved. DejaVu changes are in public domain.`
- **License:** Bitstream Vera Fonts License + Arev Fonts License (Tavmjong Bah) + DejaVu Public Domain Dedication (`http://dejavu.sourceforge.net/wiki/index.php/License`; verbatim notices reproduced in Section 2.8)

### 2.5 `serif.ttf` — DejaVu Serif (`Book`, `Version 2.37`)
- **Repository Path & Digest:** `app/src/main/res/font/serif.ttf` (`380,660` bytes; `SHA-256: 8cb29f7db250ebb2551a6ce2c1e0bfd5a0eb520e9e233370db0493e82e1f36f7`)
- **OpenType `name` Table Identity:** Family `DejaVu Serif`, Subfamily `Book`, PostScript Name `DejaVuSerif`, Manufacturer `DejaVu fonts team` (`http://dejavu.sourceforge.net`)
- **Author & Copyright:** `Copyright (c) 2003 by Bitstream, Inc. All Rights Reserved. DejaVu changes are in public domain.`
- **License:** Bitstream Vera Fonts License + DejaVu Public Domain Dedication (`http://dejavu.sourceforge.net/wiki/index.php/License`; verbatim notice reproduced in Section 2.8)

### 2.6 `sinscript.ttf` — Sinscript (`Regular`, `Version 1.000`, First-Party CAD Typeface)
- **Repository Path & Digest:** `app/src/main/res/font/sinscript.ttf` (`10,744` bytes; `SHA-256: d9cce7425aab0fbb6588578294f5862fccc14f672fd12a25a1f4018afd1dcf6e`)
- **OpenType `name` Table Identity:** Family `Sinscript`, Subfamily `Regular`, Full Name `Sinscript Regular`, PostScript Name `Sinscript-Regular`, Unique ID `1.000;CSYN;Sinscript-Regular`, Version `Version 1.000`
- **Author & Copyright:** `Copyright (c) 2026 ChronicSynergy. First-party original CAD typeface.`
- **Metrics & `cmap` Scope:** `1000` UPM, `600`-unit fixed advance width (`928/-236` vertical metrics matching `DejaVu Sans Mono`), exclusive Unicode Private Use Area `U+E000`–`U+E07F` + `U+0020` space (`0` ASCII `U+0021`–`U+007E` glyph mappings).

### 2.7 `galactic.ttf` — Monocraft (`Regular`, `v4.2.1` Standard Galactic Subset)
- **Repository Path & Digest:** `app/src/main/res/font/galactic.ttf` (`3,932` bytes; `SHA-256: d69ba95eb0c3bdb141ac8bf2a4acefa3444f7e89e4357feb948c3862059e51fd`)
- **OpenType `name` Table Identity:** Family `Monocraft`, Subfamily `Regular`, Full Name `Monocraft`, PostScript Name `Monocraft`, Unique ID `FontForge 2.0 : Monocraft : 6-12-2025`, Version `Version 4.2` (upstream release `v4.2.1`)
- **Author, Upstream & Copyright:** `Copyright (c) 2022, Idrees Hassan (https://github.com/IdreesInc/Monocraft)`
- **License:** SIL Open Font License, Version 1.1 (`OFL-1.1` — `https://scripts.sil.org/OFL`; verbatim notice reproduced in Section 2.8)
- **`cmap` Scope:** Subsetted via `fontTools.subset` to preserve Standard Galactic Alphabet Private Use glyphs `U+EB40`–`U+EB59` (within `U+EB40`–`U+EB5F`) + `U+0020` space (`0` codepoint overlap with `U+E000`–`U+E07F`), retaining all `SIL OFL-1.1` OpenType `name`-table copyright and license records (`0` Reserved Font Names declared in upstream `LICENSE`).

### 2.8 Verbatim Font License Notices Required for Redistribution (`SIL OFL 1.1`, `DejaVu` / `Bitstream Vera` / `Arev`)

- **SIL Open Font License 1.1 (`Kristi`, `DotGothic16`, and `Monocraft`):** Licensed under the SIL Open Font License, Version 1.1 (`https://scripts.sil.org/OFL`). Resource filenames (`handwritten.ttf`, `pixel.ttf`, `galactic.ttf`) satisfy Android `R.font.*` naming rules (`[a-z0-9_.]`). Full verbatim `Monocraft` copyright and `SIL OFL-1.1` license text:

```text
Copyright (c) 2022, Idrees Hassan (https://github.com/IdreesInc/Monocraft)

This Font Software is licensed under the SIL Open Font License, Version 1.1.
This license is copied below, and is also available with a FAQ at:
http://scripts.sil.org/OFL


-----------------------------------------------------------
SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007
-----------------------------------------------------------

PREAMBLE
The goals of the Open Font License (OFL) are to stimulate worldwide
development of collaborative font projects, to support the font creation
efforts of academic and linguistic communities, and to provide a free and
open framework in which fonts may be shared and improved in partnership
with others.

The OFL allows the licensed fonts to be used, studied, modified and
redistributed freely as long as they are not sold by themselves. The
fonts, including any derivative works, can be bundled, embedded,
redistributed and/or sold with any software provided that any reserved
names are not used by derivative works. The fonts and derivatives,
however, cannot be released under any other type of license. The
requirement for fonts to remain under this license does not apply
to any document created using the fonts or their derivatives.

DEFINITIONS
"Font Software" refers to the set of files released by the Copyright
Holder(s) under this license and clearly marked as such. This may
include source files, build scripts and documentation.

"Reserved Font Name" refers to any names specified as such after the
copyright statement(s).

"Original Version" refers to the collection of Font Software components as
distributed by the Copyright Holder(s).

"Modified Version" refers to any derivative made by adding to, deleting,
or substituting -- in part or in whole -- any of the components of the
Original Version, by changing formats or by porting the Font Software to a
new environment.

"Author" refers to any designer, engineer, programmer, technical
writer or other person who contributed to the Font Software.

PERMISSION & CONDITIONS
Permission is hereby granted, free of charge, to any person obtaining
a copy of the Font Software, to use, study, copy, merge, embed, modify,
redistribute, and sell modified and unmodified copies of the Font
Software, subject to the following conditions:

1) Neither the Font Software nor any of its individual components,
in Original or Modified Versions, may be sold by itself.

2) Original or Modified Versions of the Font Software may be bundled,
redistributed and/or sold with any software, provided that each copy
contains the above copyright notice and this license. These can be
included either as stand-alone text files, human-readable headers or
in the appropriate machine-readable metadata fields within text or
binary files as long as those fields can be easily viewed by the user.

3) No Modified Version of the Font Software may use the Reserved Font
Name(s) unless explicit written permission is granted by the corresponding
Copyright Holder. This restriction only applies to the primary font name as
presented to the users.

4) The name(s) of the Copyright Holder(s) or the Author(s) of the Font
Software shall not be used to promote, endorse or advertise any
Modified Version, except to acknowledge the contribution(s) of the
Copyright Holder(s) and the Author(s) or with their explicit written
permission.

5) The Font Software, modified or unmodified, in part or in whole,
must be distributed entirely under this license, and must not be
distributed under any other license. The requirement for fonts to
remain under this license does not apply to any document created
using the fonts or their derivatives.

TERMINATION
This license becomes null and void if any of the above conditions are
not met.

DISCLAIMER
THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF
MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT
OF COPYRIGHT, PATENT, TRADEMARK, OR OTHER RIGHT. IN NO EVENT SHALL
THE COPYRIGHT HOLDER BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, INCLUDING ANY GENERAL, SPECIAL, INDIRECT, INCIDENTAL, OR
CONSEQUENTIAL DAMAGES, WHETHER IN AN ACTION OF CONTRACT, TORT OR
OTHERWISE, ARISING FROM, OUT OF THE USE OR INABILITY TO USE THE FONT
SOFTWARE OR FROM OTHER DEALINGS IN THE FONT SOFTWARE.
```
- **Bitstream Vera & Arev Font Copyright Notices (`DejaVu Sans`, `DejaVu Sans Mono`, `DejaVu Serif`):**

```text
Fonts are (c) Bitstream (see below). DejaVu changes are in public domain.
Glyphs imported from Arev fonts are (c) Tavmjong Bah (see below).

Bitstream Vera Fonts Copyright
------------------------------
Copyright (c) 2003 by Bitstream, Inc. All Rights Reserved. Bitstream Vera is
a trademark of Bitstream, Inc.

Permission is hereby granted, free of charge, to any person obtaining a copy
of the fonts accompanying this license ("Fonts") and associated
documentation files (the "Font Software"), to reproduce and distribute the
Font Software, including without limitation the rights to use, copy, merge,
publish, distribute, and/or sell copies of the Font Software, and to permit
persons to whom the Font Software is furnished to do so, subject to the
following conditions:

The above copyright and trademark notices and this permission notice shall
be included in all copies of one or more of the Font Software typefaces.

The Font Software may be modified, altered, or added to, and in particular
the designs of glyphs or characters in the Fonts may be modified and
additional glyphs or characters may be added to the Fonts, only if the fonts
are renamed to names not containing either the words "Bitstream" or the word
"Vera".

This License becomes null and void to the extent applicable to Fonts or Font
Software that has been modified and is distributed under the "Bitstream
Vera" names.

The Font Software may be sold as part of a larger software package but no
copy of one or more of the Font Software typefaces may be sold by itself.

THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT OF COPYRIGHT, PATENT,
TRADEMARK, OR OTHER RIGHT. IN NO EVENT SHALL BITSTREAM OR THE GNOME
FOUNDATION BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, INCLUDING
ANY GENERAL, SPECIAL, INDIRECT, INCIDENTAL, OR CONSEQUENTIAL DAMAGES,
WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF
THE USE OR INABILITY TO USE THE FONT SOFTWARE OR FROM OTHER DEALINGS IN THE
FONT SOFTWARE.

Except as contained in this notice, the names of Gnome, the Gnome
Foundation, and Bitstream Inc., shall not be used in advertising or
otherwise to promote the sale, use or other dealings in this Font Software
without prior written authorization from the Gnome Foundation or Bitstream
Inc., respectively. For further information, contact: fonts at gnome dot org.

Arev Fonts Copyright
--------------------
Copyright (c) 2006 by Tavmjong Bah. All Rights Reserved.

Permission is hereby granted, free of charge, to any person obtaining a copy
of the fonts accompanying this license ("Fonts") and associated
documentation files (the "Font Software"), to reproduce and distribute the
modifications to the Bitstream Vera Font Software, including without
limitation the rights to use, copy, merge, publish, distribute, and/or sell
copies of the Font Software, and to permit persons to whom the Font Software
is furnished to do so, subject to the following conditions:

The above copyright and trademark notices and this permission notice shall
be included in all copies of one or more of the Font Software typefaces.

The Font Software may be modified, altered, or added to, and in particular
the designs of glyphs or characters in the Fonts may be modified and
additional glyphs or characters may be added to the Fonts, only if the fonts
are renamed to names not containing either the words "Tavmjong Bah" or the
word "Arev".

This License becomes null and void to the extent applicable to Fonts or Font
Software that has been modified and is distributed under the "Tavmjong Bah
Arev" names.

The Font Software may be sold as part of a larger software package but no
copy of one or more of the Font Software typefaces may be sold by itself.

THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT OF COPYRIGHT, PATENT,
TRADEMARK, OR OTHER RIGHT. IN NO EVENT SHALL TAVMJONG BAH BE LIABLE FOR ANY
CLAIM, DAMAGES OR OTHER LIABILITY, INCLUDING ANY GENERAL, SPECIAL, INDIRECT,
INCIDENTAL, OR CONSEQUENTIAL DAMAGES, WHETHER IN AN ACTION OF CONTRACT, TORT
OR OTHERWISE, ARISING FROM, OUT OF THE USE OR INABILITY TO USE THE FONT
SOFTWARE OR FROM OTHER DEALINGS IN THE FONT SOFTWARE.

Except as contained in this notice, the name of Tavmjong Bah shall not be
used in advertising or otherwise to promote the sale, use or other dealings
in this Font Software without prior written authorization from Tavmjong Bah.
For further information, contact: tavmjong @ free . fr.
```

---

## 3. Open-Source Software & Platform SDK Dependencies (`ENG-OS-M0` Active Stack)

### 3.1 Android Open Source Project (`AOSP`) & AndroidX Jetpack
- **Copyright Holder:** Copyright (C) The Android Open Source Project
- **Upstream URLs:** `https://source.android.com/`, `https://developer.android.com/jetpack`, `https://cs.android.com/androidx`
- **License:** Apache License, Version 2.0 (`https://www.apache.org/licenses/LICENSE-2.0`)
- **Attributed Artifacts & Platform Modules:**
  - **Android Gradle Plugin (`com.android.application`):** `9.5.0` (with AGP Built-In Kotlin on Gradle `9.6.1`).
  - **Jetpack Compose (`androidx.compose:compose-bom`, `ui`, `ui-graphics`, `ui-tooling-preview`, `animation`, `material3`):** `2026.11.01` (`material3` `1.5.0` governed directly by `compose-bom:2026.11.01`: `MaterialExpressiveTheme`, `MotionScheme.expressive()`, `MaterialShapes` `35`-polygon catalog, `*Emphasized` `Typography`, expanded `Shapes` `20dp`/`32dp`/`48dp`, `HorizontalFloatingToolbar`, `LinearWavyProgressIndicator`, `LoadingIndicator`; `ui`/`ui-graphics` `1.13.0`: `SharedTransitionLayout`, `FrameRateCategory.High` / `Modifier.preferredFrameRate`, `LayerOutsets`, `Modifier.dropShadow`, `Modifier.innerShadow`, `ImageVector` / `PathBuilder`).
  - **AndroidX Graphics-Shapes (`androidx.graphics:graphics-shapes`):** `1.1.0` (`RoundedPolygon`, `Morph`).
  - **AndroidX WindowManager (`androidx.window:window`):** `1.5.0` (`WindowSizeClass.BREAKPOINTS_V2`, `WindowMetricsCalculator`, `WindowInfoTracker`, `FoldingFeature` posture/crease bounds).
  - **Compose Material 3 Adaptive (`androidx.compose.material3.adaptive:adaptive`):** `1.3.0` (three-tier `Compact` / `Medium` / `Expanded` layout primitives).
  - **AndroidX Activity (`androidx.activity:activity-compose`):** `1.13.0` (`enableEdgeToEdge`, `OnBackPressedDispatcher` / `BackHandler`).
  - **AndroidX Lifecycle (`androidx.lifecycle:lifecycle-runtime-ktx`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-ktx`, `lifecycle-viewmodel-compose`):** `2.11.1` (`ViewModel`, `SavedStateHandle`, `createSavedStateHandle`, lifecycle-scoped `StateFlow` collection).
  - **AndroidX Core (`androidx.core:core-ktx`):** `1.19.1` (`androidx.core.util.AtomicFile`, `WindowInsetsControllerCompat`, `WindowInsetsCompat` (`displayCutout`, `ime`)).
  - **Android Platform Runtime APIs (`compileSdk 37.1` / `targetSdk 37` [Android 17]):** `android.graphics.RuntimeShader` (`AGSL`), `android.hardware.display.DisplayManager`, `android.media.SoundPool`, `android.os.VibratorManager` / `android.os.Vibrator` / `android.os.VibrationEffect.Composition` (`PRIMITIVE_CLICK`, `PRIMITIVE_TICK`, `PRIMITIVE_THUD`, `PRIMITIVE_LOW_TICK` + `createOneShot` fallback), `android.hardware.Sensor.TYPE_HINGE_ANGLE`, `java.security.KeyStore` + `android.security.keystore.KeyGenParameterSpec` (`AndroidKeyStore` hardware-backed `AES/GCM/NoPadding`), `android.net.ConnectivityManager` (`NET_CAPABILITY_INTERNET` + `NET_CAPABILITY_VALIDATED`).
  - **AndroidX Test (`androidx.test:core:1.7.0`, `androidx.test.ext:junit:1.3.0`, `androidx.compose.ui:ui-test-junit4`, `androidx.compose.ui:ui-test-manifest`):** Local JVM/UI verification harness (`src/test/`).

### 3.2 JetBrains Kotlin, Coroutines & Serialization
- **Copyright Holder:** Copyright (C) 2010–2026 JetBrains s.r.o. and Kotlin Programming Language contributors
- **Upstream URLs:** `https://github.com/JetBrains/kotlin`, `https://github.com/Kotlin/kotlinx.coroutines`, `https://github.com/Kotlin/kotlinx.serialization`
- **License:** Apache License, Version 2.0 (`https://www.apache.org/licenses/LICENSE-2.0`)
- **Attributed Artifacts:**
  - Kotlin Gradle Plugins & Standard Library (`org.jetbrains.kotlin.plugin.compose`, `org.jetbrains.kotlin.plugin.serialization`, AGP Built-In Kotlin — `2.4.21`).
  - Kotlin Coroutines (`org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0`, `org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0`).
  - Kotlinx Serialization JSON (`org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0`).

### 3.3 Chris Banes — `Haze`
- **Author & Copyright Holder:** Copyright (C) Chris Banes (`https://chrisbanes.me/`)
- **Upstream Repository:** `https://github.com/chrisbanes/haze`
- **License:** Apache License, Version 2.0 (`https://www.apache.org/licenses/LICENSE-2.0`)
- **Attributed Artifacts (`ENG-OS-M0` & `ENG-EXP-REBUILD` — Verified Maven Central Resolution):**
  - `dev.chrisbanes.haze:haze:2.1.0` (resolved Android AAR: `dev.chrisbanes.haze:haze-android:2.1.0`)
  - `dev.chrisbanes.haze:haze-glass:2.1.0` (resolved Android AAR: `dev.chrisbanes.haze:haze-glass-android:2.1.0`)
  - Transitive runtime utility: `dev.chrisbanes.haze:haze-utils:2.1.0` (resolved Android AAR: `dev.chrisbanes.haze:haze-utils-android:2.1.0`)
  - **Active APIs:** `rememberHazeState`, `Modifier.hazeSource`, `HazeInput.Sources`, `Modifier.hazeGlass`, `GlassStyle`, and `OpticalSizeValue.Fixed` — real Compose backdrop pixel sampling, multi-API frosted-glass blur containment, and progressive refraction layers inside `OsSkinMode.WhiteLightExpressive` (`0` foreground-only `Modifier.blur` glass fakes; `0` Haze blur when `OsSkinMode.RetroWin95` is active).

### 3.4 Local Unit & Robolectric Test Runners (`src/test/` Only — Not Packaged in Release APK)
- **JUnit 4 (`junit:junit:4.13.2`):** Copyright (C) JUnit Contributors (`https://junit.org/junit4/`), licensed under the Eclipse Public License 1.0 (`https://www.eclipse.org/legal/epl-v10.html`).
- **Robolectric (`org.robolectric:robolectric:4.17`):** Copyright (C) Robolectric Contributors (`https://github.com/robolectric/robolectric`), licensed under the MIT License (`https://opensource.org/licenses/MIT`).
- **Gradle Build Tool (`9.6.1` Wrapper):** Copyright (C) Gradle Inc. (`https://gradle.org/`), licensed under the Apache License, Version 2.0 (`https://www.apache.org/licenses/LICENSE-2.0`).
- **Python 3 Standard Library (`tools/compile_scripts.py`, `tools/gate_check.py`):** Copyright (C) Python Software Foundation (`https://www.python.org/`), Python Software Foundation License Version 2 (`0` third-party `pip` packages).

### 3.5 Cloud AI, Attestation, Moderation & Remote Config Dependencies (`ENG-M3` Active Stack)
- **Google Services Gradle Plugin (`com.google.gms:google-services:4.6.0`):**
  - **Copyright Holder:** Copyright (C) Google LLC
  - **Upstream URL:** `https://github.com/google/play-services-plugins`
  - **License:** Apache License, Version 2.0 (`https://www.apache.org/licenses/LICENSE-2.0`)
  - **Conditional Build Binding:** Declared in `/build.gradle.kts` (`apply false`) and applied in `/app/build.gradle.kts` strictly when untracked `app/google-services.json` is present on disk (`0` secret files tracked in Git).
- **Google Firebase Android SDK (`com.google.firebase:firebase-bom:35.2.0` — Verified Gradle Resolution):**
  - **Copyright Holder:** Copyright (C) Google LLC
  - **Upstream URLs:** `https://github.com/firebase/firebase-android-sdk`, `https://firebase.google.com/docs/ai-logic`, `https://firebase.google.com/docs/app-check`, `https://firebase.google.com/docs/remote-config`
  - **License:** Apache License, Version 2.0 (`https://www.apache.org/licenses/LICENSE-2.0`) for open-source `firebase-android-sdk` client modules; Google Play Services / Play Integrity provider artifacts governed by applicable Google APIs client distribution terms.
  - **Verified Resolved Artifacts (`ENG-M3`):**
    - `com.google.firebase:firebase-ai:18.2.0` (`Firebase.ai` / `TemplateGenerativeModel` server-managed Dotprompt templates)
    - `com.google.firebase:firebase-appcheck-playintegrity:20.1.0` (`PlayIntegrityAppCheckProviderFactory` for release attestation)
    - `com.google.firebase:firebase-appcheck-debug:20.1.0` (`DebugAppCheckProviderFactory`, instantiated strictly when `BuildConfig.DEBUG == true`)
    - `com.google.firebase:firebase-firestore:27.2.0` (write-only anonymized `ai_reports` moderation collection; `0` PII)
    - `com.google.firebase:firebase-config:24.0.1` (`Firebase.remoteConfig` optional `sys_mirror_live_overrides` non-compliance overlay)
  - **Architectural Binding (`INV-04`, `ENG-M3`):** Default zero-key cloud inference for `Micro App 02` (`SYS.MIRROR`) using `Play Integrity` attestation + replay protection, server-side `template-only` prompts, write-only Firestore `ai_reports`, and non-compliance Remote Config overrides (`0` hardcoded or embedded API keys in `.apk`/`.aab`/repository).

---

## 4. Conceptual Design Lineage, Literary Homage & Shader Mathematics

The following external design systems, literary works, and mathematical references inform architectural concepts in `WITH_OR_WITHOUT_IT` (`0` affiliation, endorsement, or copied proprietary code/assets):

1. **Optical Glass Containment & Pointer-Field Physics Inspiration:** Conceptual visual reference to Apple's Liquid Glass containment model (backdrop refraction + asymmetric directional contrast-shifted specular meniscus borders) and iPadOS pointer magnetic-field responsiveness, implemented exclusively via Chris Banes' Apache-2.0 `Haze` library and original Compose/`AGSL` vector math.
2. **Spring Physics & Hue-Shifted Spectral Energy Inspiration:** Conceptual reference to Google Material 3 Expressive spring physics (`MotionScheme`) and Google AI-Era hue-shifted spectral energy transitions (`https://m3.material.io/`), synthesized with dormant-at-rest white-light structural ignition (`"Sleeping Spark"` synthesis).
3. **Classic Beveled Desktop Windowing Inspiration (`RetroWin95` Theme Skin):** Conceptual reference to 1990s beveled desktop windowing (`0dp` corners, `2px` light/shadow 3D bevels, `0` blur, `0ms` snap transitions), rendered entirely via procedural Compose `Canvas` strokes and bundled `DotGothic16` (`OFL-1.1`).
4. ***Minecraft* End Poem & `§k` Scrambling Homage (`INV-02`, `INV-06`):** Literary homage to Julian Gough's *Minecraft* End Poem (dedicated to the public domain / `CC0` by Julian Gough in `2022`) and typographic homage to *Minecraft*'s width-matched `§k` obfuscated glyph cycling (`0` *Minecraft* assets, textures, or Mojang code included).
5. **2D Signed Distance Field (`SDF`) Shader Mathematics (`ENG-EXP-REBUILD` Active Attribution):** 2D `SDF` formulas implemented in `ExpressiveShaders.kt` (`sdStar4` 4-pointed star and `sdRoundedBox` 2D cellular aperture) and `FourPointSparkleBounce.kt` cite Inigo Quilez's published 2D distance function reference (`https://iquilezles.org/articles/distfunctions2d/`, Copyright Inigo Quilez, MIT License where reference code is adapted) in both `/THIRD_PARTY_NOTICES.md` and each implementing `.kt` file's top-level KDoc header.

---

## 5. Apache License, Version 2.0 Summary Notice

```text
Licensed under the Apache License, Version 2.0 (the "License");
you may not use Apache-2.0-licensed components except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
