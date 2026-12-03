# WITH_OR_WITHOUT_IT — Project Governance & Agent Rules

## 1. Mandatory Context Before Any Task
Before planning or writing code in any conversation, ALWAYS read:
1. `docs/AUTHORING_STANDARD.md` (locked plain-text `.txt` script standard)
2. `docs/ARCHITECTURE_BLUEPRINT.md` (locked Native Android & Two-Step Converter spec)

## 2. Non-Negotiable Architecture & Privacy Invariants
- **Zero Invented Story Prose:** NEVER invent, rewrite, or hardcode story prose inside Kotlin or UI files. All narrative/speaker text comes strictly from compiled assets generated from `raw_scripts/*.txt` (synthetic placeholder lines are permitted solely for engine testing prior to final manuscript drop-in).
- **Two-Step Converter Firewall (`BL-1: B`):** Raw scripts live in `raw_scripts/*.txt`. The converter script (`tools/compile_scripts.py`) MUST strip 100% of `//` full-line and inline author comments so zero private notes ever enter `app/src/main/assets/compiled/` or any `.apk`.
- **Zero-Plaintext `scramble` Omission:** Any `{{omit: scramble N}}` tag MUST compile ONLY the integer `N` (never underlying words) so zero hidden English words exist in compiled app assets.
- **Zero Hardcoded Cloud API Keys (`BL-4: B`):** NEVER hardcode Gemini or cloud API keys in source files. Enforce mandatory live Cloud AI connectivity via the diegetic Fake Phone OS `"SIM / Network Key"` screen stored locally in encrypted user preferences.
- **Silent `18 / 21 / 22` Lore (`BL-6: A`):** Implement `18`, `21`, and `22` environmental and UI mechanics exactly as specified with ZERO explanatory text, tooltips, or spoilers telling the user what the numbers mean.

## 3. Anti-Sprawl Execution Protocol
- **One Milestone Per Task:** Execute strictly ONE milestone from `docs/ARCHITECTURE_BLUEPRINT.md` at a time (`M1` -> `M2` -> `M3` -> `M4`). Never attempt to generate the entire app in one pass.
- **Verify Before Stopping:** Run tests or build checks after each milestone and stop for human approval before creating a Git commit.
- **Plain-English Communication:** The Project Director has no programming background. Explain all plans, test commands, and verification steps in clear, jargon-free plain English.
