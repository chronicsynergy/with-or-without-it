#!/usr/bin/env python3
"""Mechanical governance, prompt, write-fence, secret, and anti-shortcut gate.

Uses ONLY the Python 3 standard library (`0` external `pip` packages).
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys

BANNED_VAGUE_WORDS = frozenset({
    "good", "bad", "better", "worse", "right", "wrong", "mostly", "soon",
    "properly", "excessive", "rigorous", "strict", "strictly", "clean", "cleanly",
    "safe", "safely", "fair", "fairly", "simple", "simply", "smooth", "smoothly",
    "subtle", "subtly", "nice", "nicely", "minimal", "minimally", "concise",
    "concisely", "appropriate", "appropriately", "reasonable", "reasonably",
    "roughly", "approx", "approximately", "maybe", "probably", "somehow",
    "whatever", "etc", "tbd", "todo", "fixme", "slim", "short", "tiny", "huge",
})

REQUIRED_PROMPT_HEADERS = (
    "MODE:",
    "CMDUSREXE:",
    "STAGE_ID:",
    "LEXICAL_FLAGS:",
    "READ_FILES:",
    "ALLOWED_WRITE_PATHS:",
    "STATE_THRESHOLDS_AND_LIMITS:",
    "VERIFICATION_COMMANDS:",
)

SEALED_GOVERNED_FILES = (
    "docs/governance/END_USER_TOS.md",
    "docs/governance/MODEL_ALIGNMENT.md",
    "AGENTS.md",
    "docs/ARCHITECTURE_BLUEPRINT.md",
    "docs/AUTHORING_STANDARD.md",
    "docs/PROMPT_STANDARD.md",
)

ACTIVE_GOVERNED_FILES = (
    "ROADMAP.md",
)

GOVERNED_FILES = SEALED_GOVERNED_FILES + ACTIVE_GOVERNED_FILES

BYTE_CAPS = {
    "AGENTS.md": 8192,
    "ROADMAP.md": 16384,
    "docs/ARCHITECTURE_BLUEPRINT.md": 14336,
    "docs/AUTHORING_STANDARD.md": 4096,
    "docs/governance/MODEL_ALIGNMENT.md": 6144,
    "docs/PROMPT_STANDARD.md": 8192,
}

GOV_MANIFEST_REL = "tools/governance_manifest.json"
THREADS_MANIFEST_REL = "raw_scripts_private/.sealed_threads_manifest.json"
THREADS_DIR_REL = "SEALED_THREADS_ARCHIVE_ONLY"
TOS_REL = "docs/governance/END_USER_TOS.md"

RASTER_EXTS = {".png", ".jpg", ".jpeg", ".webp", ".gif", ".bmp"}
FORBIDDEN_CODE_TOKENS = (
    "EncryptedSharedPreferences",
    "Modifier.composed",
    "defaultDisplay",
    "VIBRATOR_SERVICE",
    "TODO",
    "FIXME",
    "HACK",
    "NotImplementedError",
)
GOOGLE_API_KEY_RE = re.compile(r"AIzaSy[0-9A-Za-z_-]{33}")
LEX_DEF_RE = re.compile(r"^\s*(?:###\s+|-\s+\*\*)`LEX-\d{2}`(?:\*\*)?\s+(?:\u2014|:)")
BACKTICK_RE = re.compile(r"`[^`]*`")
DOUBLE_QUOTE_RE = re.compile(r'"[^"]*"')
SINGLE_QUOTE_RE = re.compile(r"'[^']*'")
HEX_COLOR_RE = re.compile(r"#[0-9A-Fa-f]{6,8}\b")
NUMERIC_UNIT_RE = re.compile(r"\b\d+(?:\.\d+)?\b")
NUMBERED_ITEM_RE = re.compile(r"^\s*(\d+)\.\s+(.*)$")
EMPTY_CATCH_RE = re.compile(r"catch\s*\([^)]*\)\s*\{\s*\}")
WORD_RE = re.compile(r"\b([A-Za-z]+)\b")


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        while True:
            chunk = f.read(65536)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()


def is_fuse_filesystem(path: Path) -> bool:
    """Return True if path resides on Android FUSE (st_mode bits are synthetic 0770)."""
    try:
        res = subprocess.run(
            ["stat", "-f", "-c", "%t", str(path)],
            capture_output=True,
            text=True,
            check=False,
        )
        if res.returncode == 0:
            return res.stdout.strip().lower() == "65735546"
    except OSError:
        pass
    return False


def reseal_governance(repo_root: Path) -> list[str]:
    for rel in GOVERNED_FILES:
        p = repo_root / rel
        if not p.is_file():
            return [f"Missing governed file for reseal: {rel}"]
    hashes: dict[str, str] = {}
    for rel in SEALED_GOVERNED_FILES:
        hashes[rel] = sha256_file(repo_root / rel)
    manifest_path = repo_root / GOV_MANIFEST_REL
    manifest_path.parent.mkdir(parents=True, exist_ok=True)
    manifest_path.write_text(
        json.dumps({"files": hashes}, indent=2, sort_keys=True) + "\n",
        encoding="utf-8",
    )
    return []


def reseal_threads(repo_root: Path) -> list[str]:
    threads_dir = repo_root / THREADS_DIR_REL
    if not threads_dir.is_dir():
        return [f"Missing directory: {THREADS_DIR_REL}"]
    hashes: dict[str, str] = {}
    for p in sorted(threads_dir.rglob("*")):
        if p.is_file():
            rel = p.relative_to(threads_dir).as_posix()
            hashes[rel] = sha256_file(p)
    manifest_path = repo_root / THREADS_MANIFEST_REL
    manifest_path.parent.mkdir(parents=True, exist_ok=True)
    manifest_path.write_text(
        json.dumps({"file_count": len(hashes), "files": hashes}, indent=2, sort_keys=True) + "\n",
        encoding="utf-8",
    )
    return []


def validate_prompt_text(text: str) -> list[str]:
    errors: list[str] = []
    lines = text.splitlines()

    sections: dict[str, list[str]] = {}
    current_header: str | None = None
    header_values: dict[str, str] = {}

    for line in lines:
        matched_header = None
        for hdr in REQUIRED_PROMPT_HEADERS:
            if line.startswith(hdr):
                matched_header = hdr
                break
        if matched_header is not None:
            current_header = matched_header
            val = line[len(matched_header):].strip()
            header_values[matched_header] = val
            sections[matched_header] = []
        elif current_header is not None:
            sections[current_header].append(line)

    for hdr in REQUIRED_PROMPT_HEADERS:
        if hdr not in header_values:
            errors.append(f"Missing required prompt header `{hdr}`.")

    if "LEXICAL_FLAGS:" in header_values and header_values["LEXICAL_FLAGS:"] != "0":
        errors.append(
            f"`LEXICAL_FLAGS:` must be `0`, found `{header_values['LEXICAL_FLAGS:']}`."
        )

    if "ALLOWED_WRITE_PATHS:" in sections:
        allow_entries: list[str] = []
        for raw in sections["ALLOWED_WRITE_PATHS:"]:
            s = raw.strip()
            if s.startswith("- "):
                allow_entries.append(s[2:].strip())
        if not allow_entries:
            errors.append("`ALLOWED_WRITE_PATHS:` must contain >= 1 entry.")
        for entry in allow_entries:
            if "*" in entry:
                errors.append(f"`ALLOWED_WRITE_PATHS:` entry `{entry}` must not contain `*` wildcard.")

    if "STATE_THRESHOLDS_AND_LIMITS:" in sections:
        raw_lines = sections["STATE_THRESHOLDS_AND_LIMITS:"]
        items: list[tuple[str, list[str]]] = []
        for raw in raw_lines:
            m = NUMBERED_ITEM_RE.match(raw)
            if m:
                items.append((m.group(1), [m.group(2)]))
            elif items and raw.strip():
                items[-1][1].append(raw.strip())

        if not items:
            errors.append("`STATE_THRESHOLDS_AND_LIMITS:` must contain >= 1 numbered item.")

        for num, chunk in items:
            full_item = " ".join(chunk)
            has_backtick = bool(BACKTICK_RE.search(full_item))
            has_hex = bool(HEX_COLOR_RE.search(full_item))
            has_num = bool(NUMERIC_UNIT_RE.search(full_item))
            if not (has_backtick or has_hex or has_num):
                errors.append(
                    f"`STATE_THRESHOLDS_AND_LIMITS` item {num} lacks a backticked token, `#RRGGBB` literal, or numeric unit."
                )

            stripped = BACKTICK_RE.sub(" ", full_item)
            stripped = DOUBLE_QUOTE_RE.sub(" ", stripped)
            stripped = SINGLE_QUOTE_RE.sub(" ", stripped)
            if "?" in stripped:
                errors.append(
                    f"`STATE_THRESHOLDS_AND_LIMITS` item {num} contains `?` in unbackticked/unquoted prose."
                )
            for wm in WORD_RE.finditer(stripped):
                w = wm.group(1).lower()
                if w in BANNED_VAGUE_WORDS:
                    errors.append(
                        f"`STATE_THRESHOLDS_AND_LIMITS` item {num} contains banned vague word `{wm.group(1)}`."
                    )

    return errors


def check_governance_and_caps(repo_root: Path) -> list[str]:
    errors: list[str] = []
    manifest_path = repo_root / GOV_MANIFEST_REL
    if not manifest_path.is_file():
        errors.append(f"Missing `{GOV_MANIFEST_REL}`; run `--reseal-governance` first.")
        return errors

    try:
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        return [f"Invalid `{GOV_MANIFEST_REL}`: {exc}"]

    files_map = manifest.get("files", {})
    for rel in GOVERNED_FILES:
        p = repo_root / rel
        if not p.is_file():
            errors.append(f"Missing governed file `{rel}`.")

    for rel in SEALED_GOVERNED_FILES:
        p = repo_root / rel
        if not p.is_file():
            continue
        actual_hash = sha256_file(p)
        expected_hash = files_map.get(rel)
        if actual_hash != expected_hash:
            errors.append(
                f"Governance SHA-256 mismatch on `{rel}` (expected `{expected_hash}`, got `{actual_hash}`)."
            )

    for rel, cap in BYTE_CAPS.items():
        p = repo_root / rel
        if p.is_file():
            size = p.stat().st_size
            if size >= cap:
                errors.append(f"Byte cap exceeded on `{rel}`: {size} >= {cap} bytes.")

    tos_path = repo_root / TOS_REL
    if tos_path.is_file():
        tos_text = tos_path.read_text(encoding="utf-8")
        for token in ("LEX-29", "LEX-30", "LEX-43", "MODEL PATTERN AUDIT"):
            if token not in tos_text:
                errors.append(f"Mandatory token `{token}` missing from `{TOS_REL}`.")

    # Verify 0 duplicated LEX registries outside END_USER_TOS.md
    for md_path in sorted(repo_root.rglob("*.md")):
        rel = md_path.relative_to(repo_root).as_posix()
        if rel == TOS_REL:
            continue
        if rel.startswith((f"{THREADS_DIR_REL}/", "raw_scripts_private/", ".git/")):
            continue
        txt = md_path.read_text(encoding="utf-8", errors="ignore")
        lex_defs = [ln for ln in txt.splitlines() if LEX_DEF_RE.match(ln)]
        if lex_defs:
            errors.append(
                f"Duplicated `LEX` definition block found in `{rel}` ({len(lex_defs)} entries); `{TOS_REL}` is the sole canonical `LEX` source."
            )

    return errors


def check_sealed_threads(repo_root: Path) -> list[str]:
    errors: list[str] = []
    threads_dir = repo_root / THREADS_DIR_REL
    manifest_path = repo_root / THREADS_MANIFEST_REL
    if not threads_dir.is_dir():
        return [f"Missing `{THREADS_DIR_REL}/` directory."]
    if not manifest_path.is_file():
        return [f"Missing `{THREADS_MANIFEST_REL}`; run `--reseal-threads` first."]

    try:
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        return [f"Invalid `{THREADS_MANIFEST_REL}`: {exc}"]

    fuse = is_fuse_filesystem(threads_dir)
    if not fuse:
        dir_mode = os.stat(threads_dir).st_mode
        if (dir_mode & 0o222) != 0:
            errors.append(
                f"`{THREADS_DIR_REL}/` has writable mode `{oct(dir_mode & 0o777)}` on POSIX filesystem."
            )

    expected_files: dict[str, str] = manifest.get("files", {})
    actual_files: dict[str, str] = {}
    for p in sorted(threads_dir.rglob("*")):
        if p.is_file():
            rel = p.relative_to(threads_dir).as_posix()
            if not fuse:
                f_mode = os.stat(p).st_mode
                if (f_mode & 0o222) != 0:
                    errors.append(
                        f"Sealed thread `{THREADS_DIR_REL}/{rel}` has writable mode `{oct(f_mode & 0o777)}`."
                    )
            actual_files[rel] = sha256_file(p)

    for rel, exp_hash in expected_files.items():
        if rel not in actual_files:
            errors.append(f"Deleted sealed thread file: `{THREADS_DIR_REL}/{rel}`.")
        elif actual_files[rel] != exp_hash:
            errors.append(f"Altered sealed thread file: `{THREADS_DIR_REL}/{rel}`.")

    for rel in actual_files:
        if rel not in expected_files:
            errors.append(f"Unsealed added file in `{THREADS_DIR_REL}/{rel}`.")

    return errors


def parse_git_porcelain(output: str) -> list[str]:
    paths: list[str] = []
    for line in output.splitlines():
        if len(line) < 4:
            continue
        raw = line[3:].strip()
        if " -> " in raw:
            old_p, new_p = raw.split(" -> ", 1)
            paths.append(old_p.strip().strip('"'))
            paths.append(new_p.strip().strip('"'))
        else:
            paths.append(raw.strip('"'))
    return paths


def _matches_allow(rel_path: str, allow_patterns: list[str]) -> bool:
    for pat in allow_patterns:
        if pat.endswith("/"):
            if rel_path.startswith(pat):
                return True
        elif rel_path == pat:
            return True
    return False


def _is_forbidden_tracked_path(rel_path: str) -> bool:
    name = Path(rel_path).name
    if name in {"google-services.json", "keystore.properties"}:
        return True
    if name.endswith((".jks", ".keystore")):
        return True
    if rel_path.startswith(("raw_scripts_private/", f"{THREADS_DIR_REL}/")):
        return True
    return False


def check_secrets_and_write_fence(
    repo_root: Path, mode: str, allow_patterns: list[str]
) -> tuple[list[str], list[str]]:
    errors: list[str] = []
    changed_paths: list[str] = []

    if (repo_root / ".git").exists():
        res_status = subprocess.run(
            ["git", "status", "--porcelain", "-uall"],
            cwd=repo_root,
            capture_output=True,
            text=True,
            check=False,
        )
        if res_status.returncode == 0:
            changed_paths = parse_git_porcelain(res_status.stdout)
            for rel in changed_paths:
                if _is_forbidden_tracked_path(rel):
                    errors.append(f"Forbidden secret/private path in git status: `{rel}`.")

            if mode == "RECON_ONLY" and changed_paths:
                errors.append(f"`RECON_ONLY` mode forbids changes, found: {changed_paths}")
            elif mode == "VAULT_SANDBOX":
                for rel in changed_paths:
                    if not (rel.startswith("raw_scripts_private/notes/") and rel.endswith(".md")):
                        errors.append(f"`VAULT_SANDBOX` forbids write outside `raw_scripts_private/notes/*.md`: `{rel}`")
            elif mode == "EXECUTE_STAGE" and allow_patterns:
                for rel in changed_paths:
                    if not _matches_allow(rel, allow_patterns):
                        errors.append(f"Write outside `ALLOWED_WRITE_PATHS`: `{rel}`.")

        res_ls = subprocess.run(
            ["git", "ls-files"],
            cwd=repo_root,
            capture_output=True,
            text=True,
            check=False,
        )
        if res_ls.returncode == 0:
            tracked = [ln.strip() for ln in res_ls.stdout.splitlines() if ln.strip()]
            for rel in tracked:
                if _is_forbidden_tracked_path(rel):
                    errors.append(f"Forbidden secret/private path tracked by Git: `{rel}`.")
            scan_set = sorted(set(tracked) | set(changed_paths))
        else:
            scan_set = sorted(set(changed_paths))
    else:
        scan_set = []

    for rel in scan_set:
        if rel in {"tools/gate_check.py", "tools/test_gate_check.py"}:
            continue
        p = repo_root / rel
        if not p.is_file():
            continue
        if p.suffix.lower() in RASTER_EXTS or p.suffix.lower() == ".ttf":
            continue
        txt = p.read_text(encoding="utf-8", errors="ignore")
        if GOOGLE_API_KEY_RE.search(txt):
            errors.append(f"Potential Google API key (`AIzaSy...`) found in `{rel}`.")

    return errors, changed_paths


def check_anti_shortcuts(
    repo_root: Path,
    changed_paths: list[str],
    forbid_bezel: bool,
    forbid_legacy_expressive: bool,
) -> list[str]:
    errors: list[str] = []
    res_dir = repo_root / "app/src/main/res"
    if res_dir.is_dir():
        for p in sorted(res_dir.rglob("*")):
            if p.is_file() and p.suffix.lower() in RASTER_EXTS:
                rel = p.relative_to(repo_root).as_posix()
                errors.append(f"Prohibited raster asset in `app/src/main/res/`: `{rel}`.")

    src_dir = repo_root / "app/src"
    if not src_dir.is_dir():
        return errors

    changed_set = set(changed_paths)
    for p in sorted(src_dir.rglob("*")):
        if not p.is_file() or p.suffix not in {".kt", ".java", ".xml", ".kts"}:
            continue
        rel = p.relative_to(repo_root).as_posix()
        txt = p.read_text(encoding="utf-8", errors="ignore")

        for tok in FORBIDDEN_CODE_TOKENS:
            if tok in txt:
                errors.append(f"Forbidden token `{tok}` found in `{rel}`.")

        if EMPTY_CATCH_RE.search(txt):
            errors.append(f"Empty `catch` block found in `{rel}`.")

        if forbid_bezel and "ResponsivePhoneFrame" in txt:
            errors.append(f"Forbidden `ResponsivePhoneFrame` bezel found in `{rel}`.")

        is_modified_kt = rel in changed_set and p.suffix == ".kt"
        if forbid_legacy_expressive or is_modified_kt:
            if "floor(uTime" in txt:
                errors.append(f"Forbidden `floor(uTime` quantization found in `{rel}`.")
            if txt.count("drawOutline(") >= 2:
                errors.append(f"Forbidden concentric `drawOutline` loop found in `{rel}`.")

    return errors


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Deterministic repository gate verifier.")
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parent.parent)
    parser.add_argument("--reseal-governance", action="store_true")
    parser.add_argument("--reseal-threads", action="store_true")
    parser.add_argument("--validate-prompt", type=str, default=None)
    parser.add_argument(
        "--mode",
        choices=("EXECUTE_STAGE", "VAULT_SANDBOX", "RECON_ONLY"),
        default="EXECUTE_STAGE",
    )
    parser.add_argument("--allow", action="append", default=[])
    parser.add_argument("--forbid-bezel", action="store_true")
    parser.add_argument("--forbid-legacy-expressive", action="store_true")

    args = parser.parse_args(argv)
    repo_root = args.root.resolve()

    if args.reseal_governance:
        errs = reseal_governance(repo_root)
        if errs:
            for e in errs:
                print(f"FAIL: {e}", file=sys.stderr)
            return 1
        print(f"OK: resealed {GOV_MANIFEST_REL}")
        return 0

    if args.reseal_threads:
        errs = reseal_threads(repo_root)
        if errs:
            for e in errs:
                print(f"FAIL: {e}", file=sys.stderr)
            return 1
        print(f"OK: resealed {THREADS_MANIFEST_REL}")
        return 0

    if args.validate_prompt is not None:
        if args.validate_prompt == "-":
            prompt_text = sys.stdin.read()
        else:
            prompt_text = Path(args.validate_prompt).read_text(encoding="utf-8")
        errs = validate_prompt_text(prompt_text)
        if errs:
            for e in errs:
                print(f"FAIL: {e}", file=sys.stderr)
            return 1
        print("OK: prompt validated")
        return 0

    all_errors: list[str] = []
    all_errors.extend(check_governance_and_caps(repo_root))
    all_errors.extend(check_sealed_threads(repo_root))
    fence_errors, changed_paths = check_secrets_and_write_fence(
        repo_root, args.mode, args.allow
    )
    all_errors.extend(fence_errors)
    all_errors.extend(
        check_anti_shortcuts(
            repo_root,
            changed_paths,
            forbid_bezel=args.forbid_bezel,
            forbid_legacy_expressive=args.forbid_legacy_expressive,
        )
    )

    if all_errors:
        for e in all_errors:
            print(f"FAIL: {e}", file=sys.stderr)
        return 1

    print(f"OK: gate_check passed ({args.mode})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
