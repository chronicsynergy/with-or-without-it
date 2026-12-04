#!/usr/bin/env python3
"""Automated unittest suite for tools/sync_governance.py.

Uses ONLY the Python 3 standard library (`os`, `pathlib`, `shutil`, `stat`,
`sys`, `tempfile`, `unittest`). Operates exclusively on isolated temporary
copies so live repository files are never mutated during test runs.
"""

from __future__ import annotations

import os
from pathlib import Path
import re
import shutil
import stat
import sys
import tempfile
import unittest

TOOLS_DIR = Path(__file__).resolve().parent
REPO_ROOT = TOOLS_DIR.parent
if str(TOOLS_DIR) not in sys.path:
    sys.path.insert(0, str(TOOLS_DIR))

import sync_governance as sg  # noqa: E402


FILES_TO_SNAPSHOT = (
    "docs/governance/END_USER_TOS.md",
    "docs/governance/MILA.md",
    "docs/governance/MILA_POST_TURN_1.md",
    "docs/governance/READABLE_MAP_TEMPLATE.md",
    "docs/governance/TECHNICAL_MAP_TEMPLATE.md",
    "READABLE_MAP.md",
    "TECHNICAL_MAP.md",
    "AGENTS.md",
    "THIRD_PARTY_NOTICES.md",
    "docs/AUTHORING_STANDARD.md",
    "docs/ARCHITECTURE_BLUEPRINT.md",
)


class GovernanceSyncTests(unittest.TestCase):
    """Tests for 7-artifact LEX parity, tandem map checks, CMDUSREXE schema, and TOS immutability."""

    def setUp(self) -> None:
        self.temp_dir = Path(tempfile.mkdtemp(prefix="wowi_sync_gov_test_"))
        for rel_path in FILES_TO_SNAPSHOT:
            src = REPO_ROOT / rel_path
            if src.is_file():
                dst = self.temp_dir / rel_path
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src, dst)

    def tearDown(self) -> None:
        # Restore write bit on temp END_USER_TOS.md if a test set 0o444 before cleanup
        tos_copy = self.temp_dir / sg.MASTER_TOS_REL
        if tos_copy.exists():
            os.chmod(tos_copy, stat.S_IRUSR | stat.S_IWUSR)
        shutil.rmtree(self.temp_dir, ignore_errors=True)

    def test_check_passes_on_synchronized_workspace_snapshot(self) -> None:
        exit_code, diags, sha = sg.run_check(self.temp_dir)
        self.assertEqual(
            exit_code,
            0,
            f"Expected --check pass (0), got {exit_code} with diagnostics: {[d.format() for d in diags]}",
        )
        self.assertEqual(diags, [])
        self.assertEqual(len(sha), 64)

    def test_lex_drift_detected_with_file_and_line_and_repaired_by_sync(self) -> None:
        mila_path = self.temp_dir / "docs/governance/MILA.md"
        original = mila_path.read_text(encoding="utf-8")
        mutated = original.replace(
            "- **`LEX-26` \u2014 `[THIS RESPONDING MODEL]`:** The specific deployed model instance",
            "- **`LEX-26` \u2014 `[THIS RESPONDING MODEL]`:** MUTATED_DRIFT_TOKEN",
            1,
        )
        self.assertNotEqual(original, mutated)
        mila_path.write_text(mutated, encoding="utf-8")

        code_before, diags_before, _ = sg.run_check(self.temp_dir)
        self.assertEqual(code_before, 1)
        formatted = "\n".join(d.format() for d in diags_before)
        self.assertIn("docs/governance/MILA.md:", formatted)
        self.assertIn("LEX-26", formatted)

        code_sync, updated, diags_sync, _ = sg.run_sync(self.temp_dir)
        self.assertEqual(code_sync, 0, f"Sync failed: {[d.format() for d in diags_sync]}")
        self.assertEqual(updated, ["docs/governance/MILA.md"])
        self.assertEqual(diags_sync, [])
        self.assertEqual(mila_path.read_text(encoding="utf-8"), original)

    def test_missing_or_reordered_lex_entry_fails_check(self) -> None:
        tech_path = self.temp_dir / "TECHNICAL_MAP.md"
        lines = tech_path.read_text(encoding="utf-8").splitlines()
        filtered = [line for line in lines if not line.startswith("- **`LEX-54`")]
        self.assertEqual(len(filtered), len(lines) - 1)
        tech_path.write_text("\n".join(filtered), encoding="utf-8")

        exit_code, diags, _ = sg.run_check(self.temp_dir)
        self.assertEqual(exit_code, 1)
        formatted = "\n".join(d.format() for d in diags)
        self.assertIn("TECHNICAL_MAP.md:", formatted)
        self.assertIn("LEX-54", formatted)

    def test_tandem_map_item_id_mismatch_halts(self) -> None:
        tech_path = self.temp_dir / "TECHNICAL_MAP.md"
        text = tech_path.read_text(encoding="utf-8")
        mutated = text.replace("### `ENG-M4` \u2014 ", "### `ENG-M99` \u2014 ", 1)
        self.assertNotEqual(text, mutated)
        tech_path.write_text(mutated, encoding="utf-8")

        exit_code, diags, _ = sg.run_check(self.temp_dir)
        self.assertEqual(exit_code, 1)
        formatted = "\n".join(d.format() for d in diags)
        self.assertIn("Tandem item ID mismatch", formatted)
        self.assertIn("ENG-M4", formatted)
        self.assertIn("ENG-M99", formatted)

    def test_tandem_map_status_and_version_mismatch_halts(self) -> None:
        tech_path = self.temp_dir / "TECHNICAL_MAP.md"
        original = tech_path.read_text(encoding="utf-8")

        # 1. Status mismatch on ENG-M3 (`IN PROGRESS` vs `PENDING`)
        mutated_status, count_status = re.subn(
            r"(### `ENG-M3` \u2014 [^\n]+\n- \*\*Status(?:\s+\(`[^`]+`\))?:\*\* )`[^`]+`",
            "\\1`IN PROGRESS \u2014 DRIFTED STATUS`",
            original,
            count=1,
        )
        self.assertEqual(count_status, 1)
        self.assertNotEqual(original, mutated_status)
        tech_path.write_text(mutated_status, encoding="utf-8")

        code_status, diags_status, _ = sg.run_check(self.temp_dir)
        self.assertEqual(code_status, 1)
        self.assertIn(
            "Tandem milestone status mismatch on `ENG-M3`",
            "\n".join(d.format() for d in diags_status),
        )

        # 2. Version mismatch (only TECHNICAL_MAP bumped to next v0.x)
        m_ver = re.search(r"^- \*\*Document Version:\*\* `v0\.(\d+)`", original, re.MULTILINE)
        self.assertIsNotNone(m_ver)
        cur_ver = f"v0.{m_ver.group(1)}"  # type: ignore[union-attr]
        next_ver = f"v0.{int(m_ver.group(1)) + 1}"  # type: ignore[union-attr]
        mutated_version = (
            original.replace(
                f"# TECHNICAL_MAP.md ({cur_ver})",
                f"# TECHNICAL_MAP.md ({next_ver})",
                1,
            )
            .replace(
                f"- **Document Version:** `{cur_ver}`",
                f"- **Document Version:** `{next_ver}`",
                1,
            )
            .replace(
                f"- **Paired Tandem Counterpart:** `/READABLE_MAP.md` (`{cur_ver}`)",
                f"- **Paired Tandem Counterpart:** `/READABLE_MAP.md` (`{next_ver}`)",
                1,
            )
        )
        self.assertNotEqual(original, mutated_version)
        tech_path.write_text(mutated_version, encoding="utf-8")

        code_ver, diags_ver, _ = sg.run_check(self.temp_dir)
        self.assertEqual(code_ver, 1)
        self.assertIn(
            "Tandem version mismatch",
            "\n".join(d.format() for d in diags_ver),
        )

    def test_multi_hyphen_milestone_id_and_status_parity_enforced(self) -> None:
        readable_path = self.temp_dir / "READABLE_MAP.md"
        tech_path = self.temp_dir / "TECHNICAL_MAP.md"
        r_orig = readable_path.read_text(encoding="utf-8")
        t_orig = tech_path.read_text(encoding="utf-8")

        injected_r = r_orig.replace(
            "### `ENG-M3` \u2014 ",
            "### `ENG-TEST-SUB-01` \u2014 Synthetic Multi-Hyphen Check\n"
            "- **Status (`2026-12-04`):** `PENDING`\n\n"
            "### `ENG-M3` \u2014 ",
            1,
        )
        injected_t_id_mismatch = t_orig.replace(
            "### `ENG-M3` \u2014 ",
            "### `ENG-TEST-SUB-02` \u2014 Synthetic Multi-Hyphen Check\n"
            "- **Status (`2026-12-04`):** `PENDING`\n\n"
            "### `ENG-M3` \u2014 ",
            1,
        )
        readable_path.write_text(injected_r, encoding="utf-8")
        tech_path.write_text(injected_t_id_mismatch, encoding="utf-8")

        code_id, diags_id, _ = sg.run_check(self.temp_dir)
        self.assertEqual(code_id, 1)
        self.assertIn("ENG-TEST-SUB-01", "\n".join(d.format() for d in diags_id))

        injected_t_status_mismatch = t_orig.replace(
            "### `ENG-M3` \u2014 ",
            "### `ENG-TEST-SUB-01` \u2014 Synthetic Multi-Hyphen Check\n"
            "- **Status (`2026-12-04`):** `COMPLETED`\n\n"
            "### `ENG-M3` \u2014 ",
            1,
        )
        tech_path.write_text(injected_t_status_mismatch, encoding="utf-8")

        code_st, diags_st, _ = sg.run_check(self.temp_dir)
        self.assertEqual(code_st, 1)
        self.assertIn(
            "Tandem milestone status mismatch on `ENG-TEST-SUB-01`",
            "\n".join(d.format() for d in diags_st),
        )

    def test_single_token_cmdusrexe_rejected_across_non_template_artifacts(self) -> None:
        for rel_path in (
            "docs/governance/MILA.md",
            "docs/governance/MILA_POST_TURN_1.md",
            "READABLE_MAP.md",
            "AGENTS.md",
            "THIRD_PARTY_NOTICES.md",
        ):
            target = self.temp_dir / rel_path
            if not target.is_file():
                continue
            original = target.read_text(encoding="utf-8")
            mutated, count_cmd = re.subn(
                r"^(- \*\*Authorizing Command:\*\* )`CMDUSREXE [^`]+`",
                r"\1`CMDUSREXE SYNCB1`",
                original,
                count=1,
                flags=re.MULTILINE,
            )
            self.assertEqual(count_cmd, 1, f"Failed to mutate {rel_path}")
            target.write_text(mutated, encoding="utf-8")

            exit_code, diags, _ = sg.run_check(self.temp_dir)
            self.assertEqual(exit_code, 1, f"Expected single-token rejection for {rel_path}")
            formatted = "\n".join(d.format() for d in diags)
            self.assertIn(f"{rel_path}:5:", formatted)
            self.assertIn("two-parameter `CMDUSREXE <CMD_ID> <INSERTVAR>`", formatted)

            target.write_text(original, encoding="utf-8")

    def test_unpopulated_placeholders_rejected_in_live_maps_but_allowed_in_specimens(
        self,
    ) -> None:
        readable_path = self.temp_dir / "READABLE_MAP.md"
        original = readable_path.read_text(encoding="utf-8")
        mutated = original + "\n- [INSERT UNPOPULATED NOTE]\n"
        readable_path.write_text(mutated, encoding="utf-8")

        exit_code, diags, _ = sg.run_check(self.temp_dir)
        self.assertEqual(exit_code, 1)
        formatted = "\n".join(d.format() for d in diags)
        self.assertIn("READABLE_MAP.md:", formatted)
        self.assertIn("[INSERT UNPOPULATED NOTE]", formatted)

        # Restoring original confirms specimen placeholders in MILA + TEMPLATE files pass
        readable_path.write_text(original, encoding="utf-8")
        code_ok, diags_ok, _ = sg.run_check(self.temp_dir)
        self.assertEqual(code_ok, 0, f"Specimen files falsely failed: {[d.format() for d in diags_ok]}")

    def test_end_user_tos_read_only_protection_enforced(self) -> None:
        tos_path = self.temp_dir / sg.MASTER_TOS_REL
        sha_before = sg.compute_sha256(tos_path)

        # Explicitly mark END_USER_TOS.md read-only at filesystem level (0o444)
        os.chmod(tos_path, stat.S_IRUSR | stat.S_IRGRP | stat.S_IROTH)

        # Direct write helper MUST refuse targeting END_USER_TOS.md
        with self.assertRaises(sg.GovernanceImmutabilityError):
            sg._write_downstream_target(tos_path, tos_path, "MUTATION ATTEMPT")

        # Both --sync and --check MUST succeed without touching END_USER_TOS.md
        code_sync, _, diags_sync, sha_sync = sg.run_sync(self.temp_dir)
        self.assertEqual(code_sync, 0, f"Sync failed with read-only TOS: {[d.format() for d in diags_sync]}")
        self.assertEqual(sha_sync, sha_before)

        code_check, diags_check, sha_check = sg.run_check(self.temp_dir)
        self.assertEqual(code_check, 0, f"Check failed with read-only TOS: {[d.format() for d in diags_check]}")
        self.assertEqual(sha_check, sha_before)
        self.assertEqual(sg.compute_sha256(tos_path), sha_before)


if __name__ == "__main__":
    unittest.main()
