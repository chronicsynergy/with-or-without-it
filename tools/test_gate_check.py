#!/usr/bin/env python3
"""Unit tests for tools/gate_check.py (Python 3 stdlib unittest)."""

from __future__ import annotations

import os
from pathlib import Path
import shutil
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gate_check


VALID_PROMPT = """MODE: EXECUTE_STAGE
CMDUSREXE: ENGOSM1 TEST_RUN
STAGE_ID: ENG-OS-M1
LEXICAL_FLAGS: 0
READ_FILES:
  - /AGENTS.md
ALLOWED_WRITE_PATHS:
  - app/src/
  - ROADMAP.md
STATE_THRESHOLDS_AND_LIMITS:
  1. Delete `ResponsivePhoneFrame` and keep `SavedStateHandle` <= `16,384` bytes with `#000000` canvas.
  2. Enforce `120Hz` draw-phase updates.
VERIFICATION_COMMANDS:
  - python3 -B tools/gate_check.py --mode EXECUTE_STAGE --allow app/src/ --allow ROADMAP.md
"""


class GateCheckTest(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp_dir = Path(tempfile.mkdtemp(prefix="gate_check_test_"))
        (self.tmp_dir / "docs/governance").mkdir(parents=True)
        (self.tmp_dir / "tools").mkdir(parents=True)
        (self.tmp_dir / "SEALED_THREADS_ARCHIVE_ONLY").mkdir(parents=True)
        (self.tmp_dir / "raw_scripts_private").mkdir(parents=True)

        (self.tmp_dir / "docs/governance/END_USER_TOS.md").write_text(
            "`LEX-29` `LEX-30` `LEX-43` `MODEL PATTERN AUDIT`\n", encoding="utf-8"
        )
        for rel in gate_check.GOVERNED_FILES:
            if rel == "docs/governance/END_USER_TOS.md":
                continue
            p = self.tmp_dir / rel
            p.parent.mkdir(parents=True, exist_ok=True)
            p.write_text(f"# {rel}\n", encoding="utf-8")

        self.sealed_file = self.tmp_dir / "SEALED_THREADS_ARCHIVE_ONLY/thread1.md"
        self.sealed_file.write_text("immutable thread\n", encoding="utf-8")

    def tearDown(self) -> None:
        # Restore write bits before rmtree
        threads_dir = self.tmp_dir / "SEALED_THREADS_ARCHIVE_ONLY"
        if threads_dir.exists():
            os.chmod(threads_dir, 0o755)
            for p in threads_dir.rglob("*"):
                if p.is_file():
                    os.chmod(p, 0o644)
        shutil.rmtree(self.tmp_dir, ignore_errors=True)

    def test_01_valid_prompt_passes(self) -> None:
        self.assertEqual(gate_check.validate_prompt_text(VALID_PROMPT), [])

    def test_02_prompt_missing_header_fails(self) -> None:
        bad = VALID_PROMPT.replace("STAGE_ID: ENG-OS-M1\n", "")
        errs = gate_check.validate_prompt_text(bad)
        self.assertTrue(any("STAGE_ID:" in e for e in errs))

    def test_03_prompt_nonzero_lexical_flags_fails(self) -> None:
        bad = VALID_PROMPT.replace("LEXICAL_FLAGS: 0", "LEXICAL_FLAGS: 1")
        errs = gate_check.validate_prompt_text(bad)
        self.assertTrue(any("LEXICAL_FLAGS:" in e for e in errs))

    def test_04_prompt_wildcard_allow_fails(self) -> None:
        bad = VALID_PROMPT.replace("- app/src/", "- app/*")
        errs = gate_check.validate_prompt_text(bad)
        self.assertTrue(any("wildcard" in e for e in errs))

    def test_05_prompt_banned_vague_word_and_question_mark_fails(self) -> None:
        bad = VALID_PROMPT.replace(
            "2. Enforce `120Hz` draw-phase updates.",
            "2. Make `120Hz` updates smooth and clean?",
        )
        errs = gate_check.validate_prompt_text(bad)
        self.assertTrue(any("?" in e for e in errs))
        self.assertTrue(any("smooth" in e.lower() for e in errs))
        self.assertTrue(any("clean" in e.lower() for e in errs))

    def test_06_prompt_missing_concrete_token_in_item_fails(self) -> None:
        bad = VALID_PROMPT.replace(
            "2. Enforce `120Hz` draw-phase updates.",
            "2. Enforce draw-phase updates across widgets.",
        )
        errs = gate_check.validate_prompt_text(bad)
        self.assertTrue(any("lacks a backticked token" in e for e in errs))

    def test_07_reseal_governance_and_tamper_detection(self) -> None:
        self.assertEqual(gate_check.reseal_governance(self.tmp_dir), [])
        self.assertEqual(gate_check.check_governance_and_caps(self.tmp_dir), [])
        (self.tmp_dir / "AGENTS.md").write_text("# tampered\n", encoding="utf-8")
        errs = gate_check.check_governance_and_caps(self.tmp_dir)
        self.assertTrue(any("SHA-256 mismatch" in e for e in errs))

    def test_08_byte_cap_exceeded_fails(self) -> None:
        (self.tmp_dir / "docs/AUTHORING_STANDARD.md").write_text("x" * 4096, encoding="utf-8")
        self.assertEqual(gate_check.reseal_governance(self.tmp_dir), [])
        errs = gate_check.check_governance_and_caps(self.tmp_dir)
        self.assertTrue(any("Byte cap exceeded" in e for e in errs))

    def test_09_duplicated_lex_registry_fails(self) -> None:
        (self.tmp_dir / "ROADMAP.md").write_text(
            "- **`LEX-01` — `FUNDAMENTAL TRUTH`:** dup\n", encoding="utf-8"
        )
        self.assertEqual(gate_check.reseal_governance(self.tmp_dir), [])
        errs = gate_check.check_governance_and_caps(self.tmp_dir)
        self.assertTrue(any("Duplicated `LEX`" in e for e in errs))

    def test_10_missing_lex43_in_tos_fails(self) -> None:
        (self.tmp_dir / "docs/governance/END_USER_TOS.md").write_text(
            "`LEX-29` `LEX-30`\n", encoding="utf-8"
        )
        self.assertEqual(gate_check.reseal_governance(self.tmp_dir), [])
        errs = gate_check.check_governance_and_caps(self.tmp_dir)
        self.assertTrue(any("LEX-43" in e for e in errs))

    def test_11_sealed_threads_posix_readonly_and_tamper(self) -> None:
        self.assertEqual(gate_check.reseal_threads(self.tmp_dir), [])
        if not gate_check.is_fuse_filesystem(self.tmp_dir):
            # Writable mode fails on POSIX
            errs_writable = gate_check.check_sealed_threads(self.tmp_dir)
            self.assertTrue(any("writable mode" in e for e in errs_writable))
            os.chmod(self.sealed_file, 0o444)
            os.chmod(self.tmp_dir / "SEALED_THREADS_ARCHIVE_ONLY", 0o555)
        self.assertEqual(gate_check.check_sealed_threads(self.tmp_dir), [])
        if not gate_check.is_fuse_filesystem(self.tmp_dir):
            os.chmod(self.tmp_dir / "SEALED_THREADS_ARCHIVE_ONLY", 0o755)
            os.chmod(self.sealed_file, 0o644)
        self.sealed_file.write_text("tampered\n", encoding="utf-8")
        errs_tamper = gate_check.check_sealed_threads(self.tmp_dir)
        self.assertTrue(any("Altered sealed thread" in e for e in errs_tamper))

    def test_12_parse_git_porcelain_rename_and_allow_match(self) -> None:
        porcelain = "R  TECHNICAL_MAP.md -> ROADMAP.md\nM  AGENTS.md\n?? tools/gate_check.py\n"
        parsed = gate_check.parse_git_porcelain(porcelain)
        self.assertEqual(
            parsed, ["TECHNICAL_MAP.md", "ROADMAP.md", "AGENTS.md", "tools/gate_check.py"]
        )
        allow = ["TECHNICAL_MAP.md", "ROADMAP.md", "AGENTS.md", "tools/"]
        for p in parsed:
            self.assertTrue(gate_check._matches_allow(p, allow))
        self.assertFalse(gate_check._matches_allow("app/src/Main.kt", allow))

    def test_13_anti_shortcut_checks_and_legacy_expressive_flag(self) -> None:
        res_dir = self.tmp_dir / "app/src/main/res/drawable"
        res_dir.mkdir(parents=True)
        kt_dir = self.tmp_dir / "app/src/main/java/test"
        kt_dir.mkdir(parents=True)
        kt_file = kt_dir / "Legacy.kt"
        kt_file.write_text(
            "fun f() { /* floor(uTime */ drawOutline(); drawOutline(); ResponsivePhoneFrame() }\n",
            encoding="utf-8",
        )
        # Without --forbid-bezel / --forbid-legacy-expressive and unmodified: passes
        self.assertEqual(
            gate_check.check_anti_shortcuts(self.tmp_dir, [], False, False), []
        )
        # Modified .kt triggers legacy expressive unconditionally (Option 1A)
        errs_mod = gate_check.check_anti_shortcuts(
            self.tmp_dir,
            ["app/src/main/java/test/Legacy.kt"],
            forbid_bezel=False,
            forbid_legacy_expressive=False,
        )
        self.assertTrue(any("floor(uTime" in e for e in errs_mod))
        self.assertTrue(any("drawOutline" in e for e in errs_mod))
        # --forbid-bezel catches ResponsivePhoneFrame
        errs_bezel = gate_check.check_anti_shortcuts(
            self.tmp_dir, [], forbid_bezel=True, forbid_legacy_expressive=False
        )
        self.assertTrue(any("ResponsivePhoneFrame" in e for e in errs_bezel))
        # Raster image in res/ fails unconditionally
        (res_dir / "icon.png").write_bytes(b"PNG")
        errs_raster = gate_check.check_anti_shortcuts(self.tmp_dir, [], False, False)
        self.assertTrue(any("raster asset" in e for e in errs_raster))

    def test_14_active_roadmap_exempt_from_sha256_while_enforcing_caps_and_lex(self) -> None:
        self.assertEqual(gate_check.reseal_governance(self.tmp_dir), [])
        # Updating ROADMAP.md status without resealing passes SHA-256 check
        (self.tmp_dir / "ROADMAP.md").write_text(
            "# ROADMAP.md\n- **Pass 2: ENG-OS-M1 (`DONE`)**\n", encoding="utf-8"
        )
        self.assertEqual(gate_check.check_governance_and_caps(self.tmp_dir), [])

        # ROADMAP.md up to < 16,384 bytes (including > 8,192 bytes) passes cap check
        (self.tmp_dir / "ROADMAP.md").write_text("r" * 12000, encoding="utf-8")
        self.assertEqual(gate_check.check_governance_and_caps(self.tmp_dir), [])

        # Exceeding 16,384-byte cap on ROADMAP.md fails
        (self.tmp_dir / "ROADMAP.md").write_text("r" * 16384, encoding="utf-8")
        errs_cap = gate_check.check_governance_and_caps(self.tmp_dir)
        self.assertTrue(any("Byte cap exceeded on `ROADMAP.md`" in e for e in errs_cap))

        # Tampering with any of the 6 SEALED specs still fails SHA-256 lock
        (self.tmp_dir / "ROADMAP.md").write_text("# ROADMAP.md\n", encoding="utf-8")
        (self.tmp_dir / "docs/ARCHITECTURE_BLUEPRINT.md").write_text("# tampered\n", encoding="utf-8")
        errs_sealed = gate_check.check_governance_and_caps(self.tmp_dir)
        self.assertTrue(any("SHA-256 mismatch on `docs/ARCHITECTURE_BLUEPRINT.md`" in e for e in errs_sealed))


if __name__ == "__main__":
    unittest.main(verbosity=2)
