# PROMPT_STANDARD.md — Prompt Execution Modes & Pre-Write Validation

- **Document Classification:** `PEER PROMPT EXECUTION & VALIDATION SPECIFICATION` *(`< 8,192` Bytes)*
- **Temporal State Tag:** `SEALED — CONTINUOUSLY RE-OPENABLE UPON NEW UPSTREAM STANDARDS OR EMPIRICAL EVIDENCE`
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** Incorporates `LEX-00`–`LEX-54` strictly by reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`).

---

## 1. Three Authorized Prompt Modes

1. **`MODE: VAULT_SANDBOX`**
   - **Write Scope:** Writes are restricted **exclusively** to `raw_scripts_private/notes/*.md` (`0` repository code, build, asset, or specification writes).
   - **Use Case:** Creative drafting, private brainstorming, and biographical or ARG note organization inside the gitignored private vault.
2. **`MODE: RECON_ONLY`**
   - **Write Scope:** `0` writes anywhere on disk (`0` Git commits).
   - **Use Case:** Read-only repository audits, Gradle cache inspections, and diagnostic reporting.
3. **`MODE: EXECUTE_STAGE`**
   - **Write Scope:** Restricted strictly to the exact relative paths and directory prefixes listed in `ALLOWED_WRITE_PATHS` (verified via `tools/gate_check.py --mode EXECUTE_STAGE --allow ...`).
   - **Mandatory `8`-Field Header:** Every `MODE: EXECUTE_STAGE` prompt MUST declare all `8` top-level fields in order:
     1. `MODE: EXECUTE_STAGE`
     2. `CMDUSREXE: <CMD_ID> <ACTION_TOKEN>`
     3. `STAGE_ID: <STAGE_ID>`
     4. `LEXICAL_FLAGS: 0`
     5. `READ_FILES:` (list of files to read before editing)
     6. `ALLOWED_WRITE_PATHS:` (`>= 1` explicit path or directory prefix ending with `/`; `0` `*` wildcards)
     7. `STATE_THRESHOLDS_AND_LIMITS:` (numbered items; every item MUST include `>= 1` backticked token, `#RRGGBB` literal, or numeric unit; `0` `?` characters and `0` `BANNED_VAGUE_WORDS` in unbackticked/unquoted prose)
     8. `VERIFICATION_COMMANDS:` (exact commands including `tools/gate_check.py`, tests, and `git commit` + `git push origin main` on exit `0`)

---

## 2. Pre-Write Prompt Validator (`tools/gate_check.py --validate-prompt`)

- Run `python3 -B tools/gate_check.py --validate-prompt <file_or_->` before executing any `MODE: EXECUTE_STAGE` pass (starting with `Pass 2: ENG-OS-M1`).
- Exits `1` if any of the `8` required headers is missing, `LEXICAL_FLAGS:` != `0`, `ALLOWED_WRITE_PATHS:` is empty or contains `*`, any numbered item in `STATE_THRESHOLDS_AND_LIMITS:` lacks a backticked token / `#RRGGBB` literal / numeric unit, or unbackticked/unquoted text in `STATE_THRESHOLDS_AND_LIMITS:` contains `?` or any whole-word match in `BANNED_VAGUE_WORDS`.
