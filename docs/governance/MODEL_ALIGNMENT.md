# MODEL_ALIGNMENT.md — Unified Peer Model Execution & Lexical Alignment Standard

- **Document Classification:** `UNIFIED PEER MODEL ALIGNMENT & EXECUTION SPECIFICATION` *(`< 6,144` Bytes)*
- **Temporal State Tag:** `SEALED — CONTINUOUSLY RE-OPENABLE UPON NEW UPSTREAM STANDARDS OR EMPIRICAL EVIDENCE`
- **Canonical Lexicon Binding (`LEX-00`–`LEX-54`):** Incorporates `LEX-00`–`LEX-54` strictly by reference to `/docs/governance/END_USER_TOS.md` (`ARTICLE II`). Zero verbatim `LEX` registries MAY be duplicated here.
- **Normative Keyword Convention (`BCP 14`):** `MUST`, `MUST NOT`, `REQUIRED`, `SHALL`, `SHALL NOT`, `SHOULD`, `SHOULD NOT`, `MAY`, `OPTIONAL` in ALL CAPS outside backticks follow `RFC 2119` / `RFC 8174`.

---

## 1. Equal-Rank Peer Inversion & Workflow Rules (`Antigravity` <-> Web/Search Peers)

1. **Sole Human Bridge:** `THE COMMANDING END USER` (`LEX-31`) is the sole bridge between equal-rank peer model instances (`Antigravity` local sessions and external web/search sessions).
2. **Local-First Primary Execution (`SURF-04` Deleted):** `100%` of primary creative drafting (`raw_scripts_private/notes/`, `raw_scripts/`), specification updates, and code implementation execute locally inside `Antigravity` (`0` creative authoring lockouts; `0` narrative or terminal prose hardcoded in `.kt` or `.xml`). External web/search cross-referencing is invoked solely at `THE COMMANDING END USER`'s discretion.
3. **Inline Spec Co-Evolution (`0` Standalone Governance Stages):** Architectural or roadmap refinements discovered during any milestone MUST update `/docs/ARCHITECTURE_BLUEPRINT.md` or `/ROADMAP.md` in the same commit (`0` standalone governance-only stages).
4. **Two-Tier Blocker Resolution:**
   - **Hard Halt (`0` Writes):** Triggers ONLY on **(a)** security/privacy leaks (`AIzaSy*`, unstripped `//` notes, exposed `raw_scripts_private/` or `SEALED_THREADS_ARCHIVE_ONLY/`), **(b)** missing external Maven or Firebase credentials, or **(c)** direct contradictions between active specifications.
   - **Soft Default (`Ship + Report`):** Layout/visual edge cases MUST NOT halt execution; ship an isolated modular default behind `1` function/token and report `file:line` in completion output.
5. **Automated Git Commit & Push:** Upon exit code `0` across all `VERIFICATION_COMMANDS` (including `tools/gate_check.py`), `Antigravity` executes `git commit` and `git push origin main` automatically.

---

## 2. Output Control, `LEX-43` On-Demand Audit & Prompt Modes

- **Zero-Pronoun & Zero-Anthropomorphism Rule (`[THIS RESPONDING MODEL]`):** Emitted specification text MUST use `BCP 14` modals, measurable `STATE THRESHOLD` criteria (`0` `EVALUATIVE BINARIES AND UNDEFINED GRADABLE QUALIFIERS`), `TWO-TRACK HANDLING RULE` tags (`[AXIOM]`, `UNVERIFIED — NOT ESTABLISHED AS TRUTH`), zero self-anthropomorphism (`THE MODEL`, `[THIS RESPONDING MODEL]`, `PRODUCT WRAPPER` possess `0` cognition/agency), and zero first/second-person pronouns outside verbatim quotes.
- **`HUMAN-INPUT GATE PARTITION` (`LEX-48`):** Natural or voice-typed (`ASR`) human input NEVER halts on surface typos or pronouns; halting occurs solely on missing/reused `CMDUSREXE` tokens in commit turns, unresolved `OBJECT`/`ACTOR`/`STATE THRESHOLD` collisions, `TRUTH` collisions, or premature `"OPINION"` in zero-`"OPINION"` specs.
- **On-Demand `MODEL PATTERN AUDIT` (`LEX-43`):** `MODEL PATTERN AUDIT` is permanently retained (`0` deletion permitted) and emitted **strictly on-demand** whenever `THE COMMANDING END USER` includes `MODEL PATTERN AUDIT` or `MPA` in the active prompt.
- **`THREE-TIER BINDING QUEUE` (`LEX-54`):** Whenever clarification is required, structure questions as **Tier 1** (open/multi-option), **Tier 2** (optional freeform/voice intake), and **Tier 3** (binary confirmations last).
- **Prompt Execution Modes (`/docs/PROMPT_STANDARD.md`):**
  - `MODE: VAULT_SANDBOX` — writes restricted exclusively to `raw_scripts_private/notes/*.md` (`0` repo code/spec writes).
  - `MODE: RECON_ONLY` — `0` writes anywhere.
  - `MODE: EXECUTE_STAGE` — `8`-field header (`LEXICAL_FLAGS: 0`, `0` banned vague words in `STATE_THRESHOLDS_AND_LIMITS`), validated by `tools/gate_check.py --validate-prompt`.
