#!/usr/bin/env python3
"""Automated unittest suite for tools/compile_scripts.py (Milestone 1).

Uses ONLY the Python 3 standard library (`json`, `re`, `pathlib`, `unittest`, `sys`).
"""

import json
from pathlib import Path
import re
import sys
import unittest

TOOLS_DIR = Path(__file__).resolve().parent
REPO_ROOT = TOOLS_DIR.parent
if str(TOOLS_DIR) not in sys.path:
    sys.path.insert(0, str(TOOLS_DIR))

import compile_scripts as compiler  # noqa: E402


def _remove_tree(target: Path) -> None:
    if not target.exists():
        return
    for child in target.iterdir():
        if child.is_dir():
            _remove_tree(child)
        else:
            child.unlink()
    target.rmdir()


class CompilerSyntheticSuiteTests(unittest.TestCase):
    """Tests against the repository's synthetic `raw_scripts/` bundle."""

    def setUp(self) -> None:
        self.raw_dir = REPO_ROOT / "raw_scripts"
        self.temp_root = Path("/tmp/wowi_m1_test_suite")
        _remove_tree(self.temp_root)
        self.out_dir = self.temp_root / "compiled"

    def tearDown(self) -> None:
        _remove_tree(self.temp_root)

    def test_valid_compilation_emits_all_expected_json_bundles(self) -> None:
        written = compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(
            set(written.keys()),
            {
                "phone_shell",
                "speakers",
                "app_01_end_reader",
                "app_02_live_terminal",
            },
        )
        for out_path in written.values():
            self.assertTrue(out_path.is_file(), f"Missing output {out_path}")
            parsed = json.loads(out_path.read_text(encoding="utf-8"))
            self.assertEqual(parsed["schema_version"], 1)

    def test_zero_comment_leakage_in_compiled_bytes(self) -> None:
        written = compiler.compile_all(self.raw_dir, self.out_dir)
        # Verify raw_scripts actually contain SECRET_DO_NOT_LEAK so test is meaningful
        raw_concat = b"".join(p.read_bytes() for p in self.raw_dir.glob("*.txt"))
        self.assertIn(b"SECRET_DO_NOT_LEAK", raw_concat)

        for name, out_path in written.items():
            raw_bytes = out_path.read_bytes()
            self.assertNotIn(
                b"SECRET_DO_NOT_LEAK",
                raw_bytes,
                f"Private author comment leaked into {name} ({out_path.name})!",
            )
            self.assertNotIn(
                b"//",
                raw_bytes,
                f"Unstripped '//' token found in {name} ({out_path.name})!",
            )

    def test_phone_shell_slots_and_silent_18_21_22_states(self) -> None:
        written = compiler.compile_all(self.raw_dir, self.out_dir)
        shell = json.loads(written["phone_shell"].read_text(encoding="utf-8"))

        self.assertEqual(shell["network"], "mandatory_cloud_ai")
        self.assertEqual(shell["clock_default"], "18:18")
        self.assertEqual(shell["notifications"], {"mode": "silent", "badge_count": 21})
        self.assertEqual(shell["sound_default"], "on")

        slots_by_id = {slot["slot"]: slot for slot in shell["app_slots"]}
        self.assertEqual(set(slots_by_id.keys()), {"01", "02", "03", "18", "21", "22"})

        self.assertEqual(slots_by_id["01"]["state"], "active")
        self.assertEqual(slots_by_id["01"]["app_id"], "app_01_end_reader")
        self.assertIsNone(slots_by_id["01"]["label"])

        self.assertEqual(slots_by_id["02"]["state"], "active")
        self.assertEqual(slots_by_id["02"]["app_id"], "app_02_live_terminal")
        self.assertEqual(slots_by_id["02"]["label"], "SYS.MIRROR")

        self.assertEqual(slots_by_id["03"]["state"], "active")
        self.assertEqual(slots_by_id["03"]["app_id"], "app_03_stack")
        self.assertEqual(slots_by_id["03"]["label"], "STACK")
        self.assertEqual(slots_by_id["03"]["icon"], "stack")

        self.assertEqual(slots_by_id["18"]["state"], "locked")
        self.assertIsNone(slots_by_id["18"]["app_id"])
        self.assertIsNone(slots_by_id["18"]["label"])

        self.assertEqual(slots_by_id["21"]["state"], "locked")
        self.assertIsNone(slots_by_id["21"]["app_id"])
        self.assertIsNone(slots_by_id["21"]["label"])

        self.assertEqual(slots_by_id["22"]["state"], "ghost")
        self.assertIsNone(slots_by_id["22"]["app_id"])
        self.assertIsNone(slots_by_id["22"]["label"])

    def test_speakers_registry_fields(self) -> None:
        written = compiler.compile_all(self.raw_dir, self.out_dir)
        speakers = json.loads(written["speakers"].read_text(encoding="utf-8"))[
            "speakers"
        ]

        self.assertIn("Speaker_Alpha", speakers)
        self.assertIsNone(speakers["Speaker_Alpha"]["name"])
        self.assertEqual(speakers["Speaker_Alpha"]["font"], "serif")
        self.assertEqual(speakers["Speaker_Alpha"]["align"], "left")
        self.assertEqual(speakers["Speaker_Alpha"]["speed"], "measured")

        self.assertEqual(speakers["Speaker_Terminal"]["name"], "SYS.MIRROR")
        self.assertEqual(speakers["Speaker_Terminal"]["font"], "mono")
        self.assertTrue(
            re.fullmatch(r"^#[0-9A-F]{6}$", speakers["Speaker_Terminal"]["color"])
        )

    def test_scramble_and_redact_store_strictly_integer_length(self) -> None:
        written = compiler.compile_all(self.raw_dir, self.out_dir)
        app01 = json.loads(written["app_01_end_reader"].read_text(encoding="utf-8"))

        omit_spans: list[dict] = []
        for node in app01["nodes"]:
            if node["type"] == "utterance":
                for span in node["spans"]:
                    if span["type"] == "omit" and span["mode"] in {
                        "scramble",
                        "redact",
                    }:
                        omit_spans.append(span)

        self.assertEqual(len(omit_spans), 2)
        scramble_span = next(s for s in omit_spans if s["mode"] == "scramble")
        redact_span = next(s for s in omit_spans if s["mode"] == "redact")

        # Strict schema check: ONLY {"type", "mode", "length"} with integer value
        self.assertEqual(set(scramble_span.keys()), {"type", "mode", "length"})
        self.assertIs(type(scramble_span["length"]), int)
        self.assertEqual(scramble_span["length"], 9)

        self.assertEqual(set(redact_span.keys()), {"type", "mode", "length"})
        self.assertIs(type(redact_span["length"]), int)
        self.assertEqual(redact_span["length"], 7)

    def test_multi_column_clash_2_and_3_and_all_inline_tags(self) -> None:
        written = compiler.compile_all(self.raw_dir, self.out_dir)
        app01 = json.loads(written["app_01_end_reader"].read_text(encoding="utf-8"))
        nodes = app01["nodes"]

        clash_nodes = [n for n in nodes if n["type"] == "clash"]
        self.assertEqual(len(clash_nodes), 2)

        clash2, clash3 = clash_nodes[0], clash_nodes[1]
        self.assertEqual(clash2["column_count"], 2)
        self.assertEqual(len(clash2["columns"]), 2)
        self.assertEqual(
            clash2["columns"][0]["items"][0]["speaker_id"], "Speaker_Alpha"
        )
        self.assertEqual(
            clash2["columns"][1]["items"][0]["speaker_id"], "Speaker_Beta"
        )

        self.assertEqual(clash3["column_count"], 3)
        self.assertEqual(len(clash3["columns"]), 3)
        self.assertEqual(
            clash3["columns"][2]["items"][0]["speaker_id"], "Speaker_Gamma"
        )

        # Verify all inline span types exist and parsed cleanly
        seen_span_types: set[str] = set()
        seen_omit_modes: set[str] = set()
        for node in nodes:
            if node["type"] == "utterance":
                for span in node["spans"]:
                    seen_span_types.add(span["type"])
                    if span["type"] == "omit":
                        seen_omit_modes.add(span["mode"])

        self.assertEqual(
            seen_span_types,
            {"text", "bend", "pronoun", "pry", "anim", "size", "omit"},
        )
        self.assertEqual(
            seen_omit_modes,
            {"scramble", "redact", "strike", "backspace", "system"},
        )

    def test_live_model_block_in_app_02(self) -> None:
        written = compiler.compile_all(self.raw_dir, self.out_dir)
        app02 = json.loads(written["app_02_live_terminal"].read_text(encoding="utf-8"))
        live_nodes = [n for n in app02["nodes"] if n["type"] == "live_model"]
        self.assertEqual(len(live_nodes), 1)
        live = live_nodes[0]
        self.assertEqual(live["speaker_id"], "Speaker_Terminal")
        self.assertTrue(live["await_user_input"])
        self.assertEqual(len(live["context_rules"]), 2)


class CompilerErrorHandlingTests(unittest.TestCase):
    """Tests line-accurate plain-English errors on malformed scripts."""

    def setUp(self) -> None:
        self.temp_root = Path("/tmp/wowi_m1_error_tests")
        _remove_tree(self.temp_root)
        self.raw_dir = self.temp_root / "raw_scripts"
        self.out_dir = self.temp_root / "compiled"
        self.raw_dir.mkdir(parents=True, exist_ok=True)

        # Minimal valid base files that individual error tests override
        (self.raw_dir / "00_PHONE_SHELL.txt").write_text(
            "@network mandatory_cloud_ai\n"
            "@clock 18:18\n"
            "@notifications silent 21\n"
            "@sound_default on\n"
            "@app_slot 01 | active | APP_01_TEST | label: NONE | icon: dark_bubble\n",
            encoding="utf-8",
        )
        (self.raw_dir / "01_SPEAKERS.txt").write_text(
            "[Voice_One]\n"
            "Name: NONE\n"
            "Color: #FFFFFF\n"
            "Font: serif\n"
            "Size: normal\n"
            "Align: left\n"
            "Speed: measured\n",
            encoding="utf-8",
        )
        (self.raw_dir / "APP_01_TEST.txt").write_text(
            "@layout stream\n[Voice_One]\nSynthetic valid line.\n",
            encoding="utf-8",
        )

    def tearDown(self) -> None:
        _remove_tree(self.temp_root)

    def test_unclosed_inline_tag_reports_filename_and_line_number(self) -> None:
        (self.raw_dir / "APP_01_TEST.txt").write_text(
            "@layout stream\n"
            "[Voice_One]\n"
            "Line three valid.\n"
            "Line four {{bend: left | right\n",
            encoding="utf-8",
        )
        with self.assertRaises(compiler.ScriptCompileError) as ctx:
            compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(ctx.exception.filename, "APP_01_TEST.txt")
        self.assertEqual(ctx.exception.line_number, 4)
        self.assertIn("Unclosed", str(ctx.exception))

    def test_unclosed_tag_with_secret_comment_does_not_leak_secret_in_error(self) -> None:
        (self.raw_dir / "APP_01_TEST.txt").write_text(
            "@layout stream\n"
            "[Voice_One]\n"
            "Broken redact {{omit: redact 6 // SECRET_DO_NOT_LEAK_ERR\n",
            encoding="utf-8",
        )
        with self.assertRaises(compiler.ScriptCompileError) as ctx:
            compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(ctx.exception.filename, "APP_01_TEST.txt")
        self.assertEqual(ctx.exception.line_number, 3)
        self.assertNotIn("SECRET_DO_NOT_LEAK_ERR", str(ctx.exception))

    def test_scramble_rejects_plaintext_words_without_echoing_secret(self) -> None:
        (self.raw_dir / "APP_01_TEST.txt").write_text(
            "@layout stream\n"
            "[Voice_One]\n"
            "Forbidden word {{omit: scramble TOP_SECRET_WORD}} test.\n",
            encoding="utf-8",
        )
        with self.assertRaises(compiler.ScriptCompileError) as ctx:
            compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(ctx.exception.filename, "APP_01_TEST.txt")
        self.assertEqual(ctx.exception.line_number, 3)
        self.assertNotIn("TOP_SECRET_WORD", str(ctx.exception))

    def test_unknown_at_command_reports_filename_and_line_number(self) -> None:
        (self.raw_dir / "APP_01_TEST.txt").write_text(
            "@layout stream\n"
            "@teleport_nowhere\n"
            "[Voice_One]\n"
            "Synthetic line.\n",
            encoding="utf-8",
        )
        with self.assertRaises(compiler.ScriptCompileError) as ctx:
            compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(ctx.exception.filename, "APP_01_TEST.txt")
        self.assertEqual(ctx.exception.line_number, 2)
        self.assertIn("@teleport_nowhere", str(ctx.exception))

    def test_undefined_speaker_reports_filename_and_line_number(self) -> None:
        (self.raw_dir / "APP_01_TEST.txt").write_text(
            "@layout stream\n"
            "// comment line to verify line counter accuracy\n"
            "[Missing_Speaker]\n"
            "Synthetic line.\n",
            encoding="utf-8",
        )
        with self.assertRaises(compiler.ScriptCompileError) as ctx:
            compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(ctx.exception.filename, "APP_01_TEST.txt")
        self.assertEqual(ctx.exception.line_number, 3)
        self.assertIn("Missing_Speaker", str(ctx.exception))

    def test_clash_wrong_column_count_reports_error(self) -> None:
        (self.raw_dir / "APP_01_TEST.txt").write_text(
            "@layout clash 3\n"
            "[Voice_One]\n"
            "Only column one.\n"
            "---\n"
            "[Voice_One]\n"
            "Only column two.\n"
            "@layout stream\n",
            encoding="utf-8",
        )
        with self.assertRaises(compiler.ScriptCompileError) as ctx:
            compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(ctx.exception.filename, "APP_01_TEST.txt")
        self.assertEqual(ctx.exception.line_number, 1)
        self.assertIn("clash 3", str(ctx.exception))

    def test_stray_divider_outside_clash_reports_line_number(self) -> None:
        (self.raw_dir / "APP_01_TEST.txt").write_text(
            "@layout stream\n"
            "[Voice_One]\n"
            "Normal line.\n"
            "---\n",
            encoding="utf-8",
        )
        with self.assertRaises(compiler.ScriptCompileError) as ctx:
            compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(ctx.exception.filename, "APP_01_TEST.txt")
        self.assertEqual(ctx.exception.line_number, 4)

    def test_unclosed_live_model_reports_opening_line_number(self) -> None:
        (self.raw_dir / "APP_01_TEST.txt").write_text(
            "@layout stream\n"
            "@live_model [Voice_One]\n"
            "@context_rules:\n"
            "- Synthetic rule.\n"
            "@await_user_input: true\n",
            encoding="utf-8",
        )
        with self.assertRaises(compiler.ScriptCompileError) as ctx:
            compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(ctx.exception.filename, "APP_01_TEST.txt")
        self.assertEqual(ctx.exception.line_number, 2)
        self.assertIn("@end_live_model", str(ctx.exception))

    def test_procedural_native_stack_target_compiles_while_unknown_missing_app_fails(self) -> None:
        (self.raw_dir / "00_PHONE_SHELL.txt").write_text(
            "@network mandatory_cloud_ai\n"
            "@clock 18:18\n"
            "@notifications silent 21\n"
            "@sound_default on\n"
            "@app_slot 01 | active | APP_01_TEST | label: NONE | icon: dark_bubble\n"
            "@app_slot 03 | active | APP_03_STACK | label: STACK | icon: stack\n",
            encoding="utf-8",
        )
        written = compiler.compile_all(self.raw_dir, self.out_dir)
        shell = json.loads(written["phone_shell"].read_text(encoding="utf-8"))
        slots_by_id = {slot["slot"]: slot for slot in shell["app_slots"]}
        self.assertEqual(slots_by_id["03"]["app_id"], "app_03_stack")
        self.assertEqual(slots_by_id["03"]["label"], "STACK")

        (self.raw_dir / "00_PHONE_SHELL.txt").write_text(
            "@network mandatory_cloud_ai\n"
            "@clock 18:18\n"
            "@notifications silent 21\n"
            "@sound_default on\n"
            "@app_slot 04 | active | APP_99_MISSING | label: NONE | icon: dark_bubble\n",
            encoding="utf-8",
        )
        with self.assertRaises(compiler.ScriptCompileError) as ctx:
            compiler.compile_all(self.raw_dir, self.out_dir)
        self.assertEqual(ctx.exception.filename, "00_PHONE_SHELL.txt")
        self.assertIn("APP_99_MISSING", str(ctx.exception))


if __name__ == "__main__":
    unittest.main()
