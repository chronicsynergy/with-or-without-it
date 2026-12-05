---
name: stage-gate
description: >-
  Executes and verifies bounded MODE: EXECUTE_STAGE passes using
  tools/gate_check.py, unit tests, and Gradle builds, then auto-commits and
  pushes to origin main upon exit code 0 across all VERIFICATION_COMMANDS.
---

# `stage-gate` — Bounded Stage Verification & Auto-Commit Runbook

1. For `Pass 2: ENG-OS-M1` onward, validate the prompt header with:
   `python3 -B tools/gate_check.py --validate-prompt <file_or_->`
2. Implement only files inside `ALLOWED_WRITE_PATHS`, updating `/docs/ARCHITECTURE_BLUEPRINT.md` or `/ROADMAP.md` in the same commit if architectural refinements are discovered.
3. Run `VERIFICATION_COMMANDS` in order:
   - `python3 -B tools/test_compiler.py`
   - `python3 -B tools/test_gate_check.py`
   - `python3 -B tools/gate_check.py --mode EXECUTE_STAGE --allow <ALLOWED_WRITE_PATHS...>` (adding `--forbid-bezel` after `ENG-OS-M1` and `--forbid-legacy-expressive` from `ENG-EXP-REBUILD` onward)
   - `bash gradlew testDebugUnitTest assembleDebug` (whenever Android/Gradle files are touched)
4. Upon exit code `0` across all `VERIFICATION_COMMANDS`, run `git add -A && git commit -m "..." && git push origin main`.
