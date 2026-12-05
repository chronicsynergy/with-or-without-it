---
name: vault-sandbox
description: >-
  Creative drafting and private note-taking mode restricted exclusively to
  raw_scripts_private/notes/*.md with zero repository code, build, or
  governance writes. Use when the prompt specifies MODE: VAULT_SANDBOX.
---

# `vault-sandbox` — Private Creative Vault Mode

1. Verify `MODE: VAULT_SANDBOX` is active.
2. Restrict all file creations and edits **exclusively** to `raw_scripts_private/notes/*.md`.
3. Do NOT modify any file under `app/`, `docs/`, `tools/`, `raw_scripts/`, `SEALED_THREADS_ARCHIVE_ONLY/`, or repository root.
4. Do NOT run `git commit` or `git push` (`raw_scripts_private/` is gitignored).
