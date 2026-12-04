---
name: sync-artifacts
description: >-
  Synchronizes and verifies the 7-artifact governance and tandem roadmap set
  against the read-only END_USER_TOS.md master hub using tools/sync_governance.py,
  executes governance and script-compiler unit tests, verifies END_USER_TOS.md
  SHA-256 immutability, and halts before git commit for human SELF-CHECK. Use
  whenever modifying or auditing docs/governance/*, READABLE_MAP.md,
  TECHNICAL_MAP.md, or AGENTS.md.
---

# `sync-artifacts` — `7`-Artifact Governance & Tandem Map Verification Runbook

## Immutable Master Hub Invariant
- `docs/governance/END_USER_TOS.md` (`QUOTED "TERMS OF SERVICE" NON-LEGAL COVENANT`, `LAYER 0`) MUST remain `100%` read-only (`0` bytes modified).
- Downstream targets (`6` files) verified alongside `docs/governance/END_USER_TOS.md` (`0` artifacts skipped):
  1. `docs/governance/MILA.md`
  2. `docs/governance/MILA_POST_TURN_1.md`
  3. `docs/governance/READABLE_MAP_TEMPLATE.md`
  4. `docs/governance/TECHNICAL_MAP_TEMPLATE.md`
  5. `READABLE_MAP.md`
  6. `TECHNICAL_MAP.md`

## Ordered Execution Steps

1. Record the pre-run SHA-256 hash of `docs/governance/END_USER_TOS.md`:
   `sha256sum docs/governance/END_USER_TOS.md`
2. When propagating the canonical `LEX-00`–`LEX-54` registry block from `docs/governance/END_USER_TOS.md` into the `6` downstream targets, run:
   `python3 tools/sync_governance.py --sync`
3. Execute read-only verification across all `7` synchronized artifacts (MUST exit `0`):
   `python3 tools/sync_governance.py --check`
4. Run the governance verifier unit test suite (MUST pass `100%` of cases):
   `python3 tools/test_sync_governance.py`
5. Run the plain-text script compiler test suite (MUST pass `100%` of cases):
   `python3 tools/test_compiler.py`
6. Confirm `0` modified bytes in `docs/governance/END_USER_TOS.md` and inspect repository diffs:
   - `sha256sum docs/governance/END_USER_TOS.md` (MUST match Step 1 byte-for-byte)
   - `git diff docs/governance/END_USER_TOS.md` (MUST return empty output)
   - `git status --short --branch`
   - `git diff --stat`
7. **STOP BEFORE `git commit`** (`0` commits created) and report exact command outputs so `THE COMMANDING END USER` executes independent `SELF-CHECK`, `git commit`, and `git push`.
