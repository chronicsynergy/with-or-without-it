#!/usr/bin/env python3
"""Deterministic 7-artifact governance synchronization and audit verifier.

Enforces byte-identical `LEX-00`-`LEX-54` registry parity from the read-only
`LAYER 0` master hub (`docs/governance/END_USER_TOS.md`) across all 6
downstream governance, template, and tandem roadmap targets, plus `LEX-54`
tandem map parity, `LEX-47` two-parameter `CMDUSREXE` metadata schema,
`LEX-53` temporal state tags, and `MILA.md` Section `1.1` specimen-exempt
placeholder verification.

Uses ONLY the Python 3 standard library (`0` external `pip` packages).
"""

from __future__ import annotations

import argparse
from dataclasses import dataclass
import hashlib
from pathlib import Path
import re
import sys

MASTER_TOS_REL = "docs/governance/END_USER_TOS.md"
DOWNSTREAM_REL_PATHS = (
    "docs/governance/MILA.md",
    "docs/governance/MILA_POST_TURN_1.md",
    "docs/governance/READABLE_MAP_TEMPLATE.md",
    "docs/governance/TECHNICAL_MAP_TEMPLATE.md",
    "READABLE_MAP.md",
    "TECHNICAL_MAP.md",
)
SEVEN_ARTIFACT_SET = (MASTER_TOS_REL,) + DOWNSTREAM_REL_PATHS

ACTIVE_READABLE_REL = "READABLE_MAP.md"
ACTIVE_TECHNICAL_REL = "TECHNICAL_MAP.md"
TEMPLATE_READABLE_REL = "docs/governance/READABLE_MAP_TEMPLATE.md"
TEMPLATE_TECHNICAL_REL = "docs/governance/TECHNICAL_MAP_TEMPLATE.md"

EXPECTED_LEX_HEADING = {
    MASTER_TOS_REL: "## ARTICLE II (`TOS-02`): CANONICAL DEFINITIONS & TERMS REGISTRY (`LEX-00`\u2013`LEX-54`)",
    "docs/governance/MILA.md": "## CANONICAL DEFINITIONS & TERMS REGISTRY (`LEX-00`\u2013`LEX-54`)",
    "docs/governance/MILA_POST_TURN_1.md": "## CANONICAL DEFINITIONS & TERMS REGISTRY (`LEX-00`\u2013`LEX-54`)",
    TEMPLATE_READABLE_REL: "## SEC-00A: Canonical Definitions & Terms Registry (`LEX-00`\u2013`LEX-54`)",
    TEMPLATE_TECHNICAL_REL: "## SEC-00A: Canonical Definitions & Terms Registry (`LEX-00`\u2013`LEX-54`)",
    ACTIVE_READABLE_REL: "## SEC-00A: Canonical Definitions & Terms Registry (`LEX-00`\u2013`LEX-54`)",
    ACTIVE_TECHNICAL_REL: "## SEC-00A: Canonical Definitions & Terms Registry (`LEX-00`\u2013`LEX-54`)",
}

EXPECTED_SECTIONS = [
    "SEC-00",
    "SEC-00A",
    "SEC-01",
    "SEC-02",
    "SEC-03",
    "SEC-04",
    "SEC-05",
    "SEC-06",
    "SEC-07",
]
EXPECTED_LEX_IDS = [f"LEX-{i:02d}" for i in range(55)]

STATIC_CLOSED_GOV_PATHS = (
    MASTER_TOS_REL,
    "docs/governance/MILA.md",
    "docs/governance/MILA_POST_TURN_1.md",
)
OPTIONAL_CLOSED_COMPANION_PATHS = (
    "AGENTS.md",
    "THIRD_PARTY_NOTICES.md",
    "docs/AUTHORING_STANDARD.md",
    "docs/ARCHITECTURE_BLUEPRINT.md",
)
STRICT_TWO_PARAM_CMD_PATHS = (
    "docs/governance/MILA.md",
    "docs/governance/MILA_POST_TURN_1.md",
    ACTIVE_READABLE_REL,
    ACTIVE_TECHNICAL_REL,
    "AGENTS.md",
    "THIRD_PARTY_NOTICES.md",
)
ARCHIVAL_COMPANION_CMD_PATHS = (
    "docs/AUTHORING_STANDARD.md",
    "docs/ARCHITECTURE_BLUEPRINT.md",
)
ARCHIVAL_PRE_M4SYNC1_COMMAND = "CMDUSREXE M3SYNC1"

LEX_00_PREFIX = "### `LEX-00` \u2014 "
LEX_ENTRY_RE = re.compile(r"^(?:### |-\s+\*\*)`(LEX-\d{2})`(?:\*\*)?\s+\u2014\s+")
SECTION_RE = re.compile(r"^## (SEC-\d{2}[A-Z]?):")
ITEM_HEADING_RE = re.compile(
    r"^### `((?:SYNC|LEX|INV|SURF|ENG|CRT|EXP|DEF|REV)-[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*)`\s+\u2014\s+"
)
LEX_BULLET_RE = re.compile(r"^- \*\*`(LEX-\d{2})`\s+\u2014\s+")

H1_MAP_VERSION_RE = re.compile(r"^# (?:READABLE|TECHNICAL)_MAP\.md \((v0\.\d+)\)\s+\u2014\s+")
DOC_VERSION_RE = re.compile(r"^- \*\*Document Version:\*\* `(v0\.\d+)`")
PAIRED_COUNTERPART_RE = re.compile(
    r"^- \*\*Paired Tandem Counterpart:\*\* `/(?:TECHNICAL|READABLE)_MAP\.md` \(`(v0\.\d+)`\)$"
)
TEMPORAL_TAG_RE = re.compile(r"^- \*\*Temporal State Tag:\*\* `([^`]+)`$")
SEC01_CLOSURE_RE = re.compile(r"^- \*\*Section Closure Tag:\*\* `([^`]+)`")
AUTH_CMD_RE = re.compile(r"^- \*\*Authorizing Command:\*\* `([^`]+)`")

CLOSED_DATE_TAG_RE = re.compile(
    r"^CLOSED \u2014 BOUNDED TO \[\d{4}-\d{2}-\d{2}\] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE$"
)
ACTIVE_DATE_TAG_RE = re.compile(
    r"^ACTIVE \u2014 BOUNDED TO \[\d{4}-\d{2}-\d{2}\] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE$"
)
ACTIVE_SPECIMEN_TAG_RE = re.compile(
    r"^ACTIVE \u2014 BOUNDED TO \[YYYY-MM-DD\] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE$"
)
CLOSED_SPECIMEN_TAG_RE = re.compile(
    r"^CLOSED \u2014 BOUNDED TO \[YYYY-MM-DD\] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE$"
)

STATUS_DATED_RE = re.compile(
    r"^- \*\*Status \(`([^`]+)`\):\*\* `([^`]+)`"
)
STATUS_PLAIN_RE = re.compile(
    r"^- \*\*Status:\*\* `([^`]+)`"
)
CMD_ID_TOKEN_RE = re.compile(r"^[A-Za-z0-9][A-Za-z0-9_-]*$")
PLACEHOLDER_RE = re.compile(r"\[INSERT\b[^\]]*\]|\[YYYY-MM-DD\]")
INLINE_CODE_RE = re.compile(r"`[^`]*`")


class GovernanceImmutabilityError(RuntimeError):
    """Raised if any code path attempts to modify read-only END_USER_TOS.md."""


@dataclass(frozen=True)
class Diagnostic:
    rel_path: str
    line: int
    message: str

    def format(self) -> str:
        if self.line > 0:
            return f"{self.rel_path}:{self.line}: {self.message}"
        return f"{self.rel_path}: {self.message}"


@dataclass(frozen=True)
class LexBlock:
    heading_line_idx: int
    heading_text: str
    start_idx: int  # 0-based index of `### `LEX-00``
    end_idx: int  # 0-based index of terminating `---` line
    body_lines: list[str]  # exact lines from start_idx up to (excluding) trailing blank before `---`
    lex_entries: list[tuple[str, int]]  # (LEX-XX, 1-based line number)


@dataclass(frozen=True)
class ParsedMap:
    rel_path: str
    h1_version: str | None
    h1_line: int
    doc_version: str | None
    doc_version_line: int
    paired_version: str | None
    paired_version_line: int
    temporal_tag: str | None
    temporal_line: int
    sec01_closure: str | None
    sec01_closure_line: int
    auth_cmd: str | None
    auth_cmd_line: int
    sections: list[tuple[str, int]]
    items: list[tuple[str, int]]
    statuses: dict[str, tuple[str, str | None, str, int]]  # item_id -> (canonical, date, raw, line)


def compute_sha256(path: Path) -> str:
    """Compute SHA-256 digest reading strictly in binary read-only mode."""
    digest = hashlib.sha256()
    with open(path, "rb") as handle:
        while True:
            chunk = handle.read(65536)
            if not chunk:
                break
            digest.update(chunk)
    return digest.hexdigest()


def _read_text_readonly(path: Path) -> str:
    """Read UTF-8 text strictly in read-only mode."""
    with open(path, "r", encoding="utf-8") as handle:
        return handle.read()


def _write_downstream_target(
    target_path: Path, master_tos_path: Path, content: str
) -> None:
    """Write strictly to downstream targets; refuse any write to END_USER_TOS.md."""
    resolved_target = target_path.resolve()
    resolved_master = master_tos_path.resolve()
    if resolved_target == resolved_master or target_path.name == "END_USER_TOS.md":
        raise GovernanceImmutabilityError(
            f"Refused write attempt against read-only master artifact: {target_path}"
        )
    with open(target_path, "w", encoding="utf-8", newline="") as handle:
        handle.write(content)


def _first_hr_index(lines: list[str]) -> int:
    for idx, line in enumerate(lines):
        if line.strip() == "---":
            return idx
    return len(lines)


def extract_lex_block(
    rel_path: str, lines: list[str]
) -> tuple[LexBlock | None, list[Diagnostic]]:
    """Locate and parse the `LEX-00`-`LEX-54` registry block inside an artifact."""
    diagnostics: list[Diagnostic] = []
    start_idx: int | None = None
    for idx, line in enumerate(lines):
        if line.startswith(LEX_00_PREFIX):
            start_idx = idx
            break

    if start_idx is None:
        diagnostics.append(
            Diagnostic(rel_path, 1, "Missing `### `LEX-00` — ...` registry start heading.")
        )
        return None, diagnostics

    heading_idx = start_idx - 1
    while heading_idx >= 0 and lines[heading_idx].strip() == "":
        heading_idx -= 1
    heading_text = lines[heading_idx] if heading_idx >= 0 else ""

    expected_heading = EXPECTED_LEX_HEADING.get(rel_path)
    if expected_heading and heading_text != expected_heading:
        diagnostics.append(
            Diagnostic(
                rel_path,
                max(heading_idx + 1, 1),
                f"Unexpected LEX section heading: found {heading_text!r}, expected {expected_heading!r}.",
            )
        )

    end_idx: int | None = None
    for idx in range(start_idx + 1, len(lines)):
        if lines[idx].strip() == "---":
            nxt = idx + 1
            while nxt < len(lines) and lines[nxt].strip() == "":
                nxt += 1
            if nxt >= len(lines) or not lines[nxt].startswith("### CATEGORY "):
                end_idx = idx
                break

    if end_idx is None:
        diagnostics.append(
            Diagnostic(
                rel_path,
                start_idx + 1,
                "Missing terminating `---` horizontal rule after `LEX-00`-`LEX-54` registry block.",
            )
        )
        return None, diagnostics

    body_end = end_idx
    while body_end > start_idx and lines[body_end - 1].strip() == "":
        body_end -= 1
    body_lines = lines[start_idx:body_end]

    lex_entries: list[tuple[str, int]] = []
    for offset, line in enumerate(body_lines):
        match = LEX_ENTRY_RE.match(line)
        if match:
            lex_entries.append((match.group(1), start_idx + offset + 1))

    found_ids = [entry_id for entry_id, _ in lex_entries]
    if found_ids != EXPECTED_LEX_IDS:
        missing = [lex_id for lex_id in EXPECTED_LEX_IDS if lex_id not in found_ids]
        extras = [lex_id for lex_id in found_ids if lex_id not in EXPECTED_LEX_IDS]
        if missing:
            diagnostics.append(
                Diagnostic(
                    rel_path,
                    start_idx + 1,
                    f"Missing canonical LEX entries ({len(missing)}): {', '.join(missing[:8])}.",
                )
            )
        elif extras:
            diagnostics.append(
                Diagnostic(
                    rel_path,
                    start_idx + 1,
                    f"Unexpected LEX entries: {', '.join(extras[:8])}.",
                )
            )
        else:
            # Count or ordering mismatch (duplicates or out-of-order)
            for idx_pos, expected_id in enumerate(EXPECTED_LEX_IDS):
                if idx_pos >= len(lex_entries) or lex_entries[idx_pos][0] != expected_id:
                    bad_line = (
                        lex_entries[idx_pos][1]
                        if idx_pos < len(lex_entries)
                        else start_idx + 1
                    )
                    bad_id = (
                        lex_entries[idx_pos][0] if idx_pos < len(lex_entries) else "<EOF>"
                    )
                    diagnostics.append(
                        Diagnostic(
                            rel_path,
                            bad_line,
                            f"LEX order/count mismatch: expected `{expected_id}`, found `{bad_id}` (total={len(found_ids)}).",
                        )
                    )
                    break

    return (
        LexBlock(
            heading_line_idx=heading_idx,
            heading_text=heading_text,
            start_idx=start_idx,
            end_idx=end_idx,
            body_lines=body_lines,
            lex_entries=lex_entries,
        ),
        diagnostics,
    )


def compare_lex_blocks(
    rel_path: str, master_block: LexBlock, target_block: LexBlock
) -> list[Diagnostic]:
    """Assert 100% byte-identical line-for-line match between master and target LEX blocks."""
    diagnostics: list[Diagnostic] = []
    current_lex = "LEX-00"
    min_len = min(len(master_block.body_lines), len(target_block.body_lines))

    for offset in range(min_len):
        m_line = master_block.body_lines[offset]
        t_line = target_block.body_lines[offset]
        match = LEX_ENTRY_RE.match(m_line)
        if match:
            current_lex = match.group(1)
        if m_line != t_line:
            diagnostics.append(
                Diagnostic(
                    rel_path,
                    target_block.start_idx + offset + 1,
                    f"Byte-level LEX drift at `{current_lex}` compared to `{MASTER_TOS_REL}` line {master_block.start_idx + offset + 1}.",
                )
            )
            return diagnostics

    if len(master_block.body_lines) != len(target_block.body_lines):
        diagnostics.append(
            Diagnostic(
                rel_path,
                target_block.start_idx + min_len + 1,
                f"LEX block line-count drift after `{current_lex}`: target has {len(target_block.body_lines)} lines, master has {len(master_block.body_lines)} lines.",
            )
        )
    return diagnostics


def _normalize_status(raw_status: str, is_template: bool) -> str | None:
    text = raw_status.strip()
    if is_template and text.startswith("[") and text.endswith("]"):
        text = text[1:-1].strip()
    if is_template and text.startswith("PENDING / IN PROGRESS / COMPLETED"):
        return "TEMPLATE_LIFECYCLE"
    if text.startswith("COMPLETED") or re.match(r"^M\d+\s+PUSHED TO GITHUB\b", text):
        return "COMPLETED"
    if text.startswith("IN PROGRESS"):
        return "IN PROGRESS"
    if text.startswith("PENDING"):
        return "PENDING"
    if text.startswith("HELD"):
        return "HELD"
    if text.startswith("DEFERRED") or text.startswith("LEFT OPEN"):
        return "DEFERRED_OPEN"
    return None


def parse_map_document(
    rel_path: str, lines: list[str], is_template: bool
) -> tuple[ParsedMap, list[Diagnostic]]:
    """Parse structural metadata, sections, item IDs, and status tags from a map artifact."""
    diagnostics: list[Diagnostic] = []
    header_end = _first_hr_index(lines)

    h1_version: str | None = None
    h1_line = 1
    if lines:
        m_h1 = H1_MAP_VERSION_RE.match(lines[0])
        if m_h1:
            h1_version = m_h1.group(1)
        else:
            diagnostics.append(
                Diagnostic(rel_path, 1, "Line 1 H1 title missing `(v0.x)` map version stamp.")
            )

    doc_version: str | None = None
    doc_version_line = 0
    paired_version: str | None = None
    paired_version_line = 0
    temporal_tag: str | None = None
    temporal_line = 0
    auth_cmd: str | None = None
    auth_cmd_line = 0

    for idx in range(header_end):
        line = lines[idx]
        line_no = idx + 1
        if doc_version is None:
            m_ver = DOC_VERSION_RE.match(line)
            if m_ver:
                doc_version = m_ver.group(1)
                doc_version_line = line_no
        if paired_version is None:
            m_pair = PAIRED_COUNTERPART_RE.match(line)
            if m_pair:
                paired_version = m_pair.group(1)
                paired_version_line = line_no
        if temporal_tag is None:
            m_temp = TEMPORAL_TAG_RE.match(line)
            if m_temp:
                temporal_tag = m_temp.group(1)
                temporal_line = line_no
        if auth_cmd is None:
            m_cmd = AUTH_CMD_RE.match(line)
            if m_cmd:
                auth_cmd = m_cmd.group(1)
                auth_cmd_line = line_no

    if doc_version is None:
        diagnostics.append(Diagnostic(rel_path, 1, "Missing `- **Document Version:**` metadata line."))
    if paired_version is None:
        diagnostics.append(
            Diagnostic(rel_path, 1, "Missing `- **Paired Tandem Counterpart:**` version metadata line.")
        )
    if h1_version and doc_version and h1_version != doc_version:
        diagnostics.append(
            Diagnostic(
                rel_path,
                doc_version_line,
                f"Internal version mismatch: H1 has `{h1_version}` while Document Version has `{doc_version}`.",
            )
        )
    if doc_version and paired_version and doc_version != paired_version:
        diagnostics.append(
            Diagnostic(
                rel_path,
                paired_version_line,
                f"Internal counterpart version mismatch: Document Version has `{doc_version}` while Paired Tandem Counterpart has `{paired_version}`.",
            )
        )

    sections: list[tuple[str, int]] = []
    items: list[tuple[str, int]] = []
    statuses: dict[str, tuple[str, str | None, str, int]] = {}
    sec01_closure: str | None = None
    sec01_closure_line = 0

    current_section: str | None = None
    current_item: str | None = None

    for idx, line in enumerate(lines):
        line_no = idx + 1
        m_sec = SECTION_RE.match(line)
        if m_sec:
            current_section = m_sec.group(1)
            current_item = None
            sections.append((current_section, line_no))
            continue

        if current_section == "SEC-01" and sec01_closure is None:
            m_close = SEC01_CLOSURE_RE.match(line)
            if m_close:
                sec01_closure = m_close.group(1)
                sec01_closure_line = line_no
                continue

        m_item = ITEM_HEADING_RE.match(line)
        if m_item:
            current_item = m_item.group(1)
            items.append((current_item, line_no))
            continue

        m_lex = LEX_BULLET_RE.match(line)
        if m_lex and current_section == "SEC-00A":
            items.append((m_lex.group(1), line_no))
            continue

        if current_item and current_item.startswith(("ENG-", "CRT-", "DEF-")):
            if current_item not in statuses:
                m_sd = STATUS_DATED_RE.match(line)
                m_sp = STATUS_PLAIN_RE.match(line)
                if m_sd:
                    date_val, raw_val = m_sd.group(1), m_sd.group(2)
                    norm = _normalize_status(raw_val, is_template=is_template)
                    if norm is None:
                        diagnostics.append(
                            Diagnostic(
                                rel_path,
                                line_no,
                                f"Unrecognized status tag for `{current_item}`: `{raw_val}`.",
                            )
                        )
                    else:
                        statuses[current_item] = (norm, date_val, raw_val, line_no)
                elif m_sp:
                    raw_val = m_sp.group(1)
                    norm = _normalize_status(raw_val, is_template=is_template)
                    if norm is None:
                        diagnostics.append(
                            Diagnostic(
                                rel_path,
                                line_no,
                                f"Unrecognized status tag for `{current_item}`: `{raw_val}`.",
                            )
                        )
                    else:
                        statuses[current_item] = (norm, None, raw_val, line_no)

    for item_id, item_line in items:
        if item_id.startswith(("ENG-", "CRT-", "DEF-")) and item_id not in statuses:
            diagnostics.append(
                Diagnostic(
                    rel_path,
                    item_line,
                    f"Missing `- **Status...:**` line under item `{item_id}`.",
                )
            )

    parsed = ParsedMap(
        rel_path=rel_path,
        h1_version=h1_version,
        h1_line=h1_line,
        doc_version=doc_version,
        doc_version_line=doc_version_line,
        paired_version=paired_version,
        paired_version_line=paired_version_line,
        temporal_tag=temporal_tag,
        temporal_line=temporal_line,
        sec01_closure=sec01_closure,
        sec01_closure_line=sec01_closure_line,
        auth_cmd=auth_cmd,
        auth_cmd_line=auth_cmd_line,
        sections=sections,
        items=items,
        statuses=statuses,
    )
    return parsed, diagnostics


def verify_tandem_pair(
    readable: ParsedMap, technical: ParsedMap, is_template: bool
) -> list[Diagnostic]:
    """Verify 1:1 structural, version, metadata, item ID, and status parity across a map pair."""
    diagnostics: list[Diagnostic] = []

    if readable.doc_version != technical.doc_version:
        diagnostics.append(
            Diagnostic(
                technical.rel_path,
                technical.doc_version_line or 1,
                f"Tandem version mismatch: `{readable.rel_path}` has `{readable.doc_version}`, `{technical.rel_path}` has `{technical.doc_version}`.",
            )
        )

    if readable.temporal_tag != technical.temporal_tag:
        diagnostics.append(
            Diagnostic(
                technical.rel_path,
                technical.temporal_line or 1,
                f"Tandem Temporal State Tag mismatch: `{readable.rel_path}` has `{readable.temporal_tag}`, `{technical.rel_path}` has `{technical.temporal_tag}`.",
            )
        )

    if readable.auth_cmd != technical.auth_cmd:
        diagnostics.append(
            Diagnostic(
                technical.rel_path,
                technical.auth_cmd_line or 1,
                f"Tandem Authorizing Command mismatch: `{readable.rel_path}` has `{readable.auth_cmd}`, `{technical.rel_path}` has `{technical.auth_cmd}`.",
            )
        )

    r_sec_ids = [sec_id for sec_id, _ in readable.sections]
    t_sec_ids = [sec_id for sec_id, _ in technical.sections]
    if r_sec_ids != EXPECTED_SECTIONS:
        diagnostics.append(
            Diagnostic(
                readable.rel_path,
                readable.sections[0][1] if readable.sections else 1,
                f"Section sequence mismatch in `{readable.rel_path}`: found {r_sec_ids}, expected {EXPECTED_SECTIONS}.",
            )
        )
    if t_sec_ids != EXPECTED_SECTIONS:
        diagnostics.append(
            Diagnostic(
                technical.rel_path,
                technical.sections[0][1] if technical.sections else 1,
                f"Section sequence mismatch in `{technical.rel_path}`: found {t_sec_ids}, expected {EXPECTED_SECTIONS}.",
            )
        )

    r_items = readable.items
    t_items = technical.items
    min_items = min(len(r_items), len(t_items))
    item_mismatch_found = False
    for idx in range(min_items):
        r_id, r_line = r_items[idx]
        t_id, t_line = t_items[idx]
        if r_id != t_id:
            diagnostics.append(
                Diagnostic(
                    technical.rel_path,
                    t_line,
                    f"Tandem item ID mismatch at position {idx + 1}: `{readable.rel_path}`:{r_line} has `{r_id}`, `{technical.rel_path}`:{t_line} has `{t_id}`.",
                )
            )
            item_mismatch_found = True
            break
    if not item_mismatch_found and len(r_items) != len(t_items):
        if len(r_items) > len(t_items):
            extra_id, extra_line = r_items[min_items]
            diagnostics.append(
                Diagnostic(
                    readable.rel_path,
                    extra_line,
                    f"Extra item `{extra_id}` in `{readable.rel_path}` missing from `{technical.rel_path}`.",
                )
            )
        else:
            extra_id, extra_line = t_items[min_items]
            diagnostics.append(
                Diagnostic(
                    technical.rel_path,
                    extra_line,
                    f"Extra item `{extra_id}` in `{technical.rel_path}` missing from `{readable.rel_path}`.",
                )
            )

    for item_id, (r_norm, r_date, r_raw, r_line) in readable.statuses.items():
        if item_id not in technical.statuses:
            continue
        t_norm, t_date, t_raw, t_line = technical.statuses[item_id]
        if r_norm != t_norm:
            diagnostics.append(
                Diagnostic(
                    technical.rel_path,
                    t_line,
                    f"Tandem milestone status mismatch on `{item_id}`: `{readable.rel_path}`:{r_line} is `{r_norm}` (`{r_raw}`), `{technical.rel_path}`:{t_line} is `{t_norm}` (`{t_raw}`).",
                )
            )
        elif not is_template and r_date != t_date:
            diagnostics.append(
                Diagnostic(
                    technical.rel_path,
                    t_line,
                    f"Tandem status date mismatch on `{item_id}`: `{readable.rel_path}`:{r_line} has `{r_date}`, `{technical.rel_path}`:{t_line} has `{t_date}`.",
                )
            )

    return diagnostics


def _validate_two_param_cmdusrexe(
    rel_path: str, cmd_text: str | None, line_no: int
) -> list[Diagnostic]:
    if not cmd_text:
        return [
            Diagnostic(
                rel_path,
                line_no or 1,
                "Missing top-level `- **Authorizing Command:**` metadata line.",
            )
        ]
    tokens = cmd_text.strip().split()
    if len(tokens) < 3 or tokens[0] != "CMDUSREXE":
        return [
            Diagnostic(
                rel_path,
                line_no,
                f"Malformed Authorizing Command `{cmd_text}`: MUST conform to two-parameter `CMDUSREXE <CMD_ID> <INSERTVAR>` (minimum 2 whitespace-separated tokens after `CMDUSREXE`).",
            )
        ]
    if not CMD_ID_TOKEN_RE.match(tokens[1]):
        return [
            Diagnostic(
                rel_path,
                line_no,
                f"Invalid CMD_ID token `{tokens[1]}` in Authorizing Command `{cmd_text}`.",
            )
        ]
    for tok in tokens[1:]:
        if "[INSERT" in tok or "{{" in tok or "}}" in tok:
            return [
                Diagnostic(
                    rel_path,
                    line_no,
                    f"Unpopulated template placeholder in Authorizing Command `{cmd_text}`.",
                )
            ]
    return []


def _extract_top_metadata(
    lines: list[str],
) -> tuple[str | None, int, str | None, int]:
    header_end = _first_hr_index(lines)
    temporal_tag: str | None = None
    temporal_line = 0
    auth_cmd: str | None = None
    auth_cmd_line = 0
    for idx in range(header_end):
        line = lines[idx]
        if temporal_tag is None:
            m_temp = TEMPORAL_TAG_RE.match(line)
            if m_temp:
                temporal_tag = m_temp.group(1)
                temporal_line = idx + 1
        if auth_cmd is None:
            m_cmd = AUTH_CMD_RE.match(line)
            if m_cmd:
                auth_cmd = m_cmd.group(1)
                auth_cmd_line = idx + 1
    return temporal_tag, temporal_line, auth_cmd, auth_cmd_line


def check_placeholders(
    rel_path: str, lines: list[str], lex_block: LexBlock | None
) -> list[Diagnostic]:
    """Verify zero unpopulated `[INSERT ...]` / `[YYYY-MM-DD]` placeholders outside specimen blocks."""
    if rel_path in (TEMPLATE_READABLE_REL, TEMPLATE_TECHNICAL_REL):
        # Blank map specimen templates are intentionally exempted per MILA.md Section 1.1.
        return []

    diagnostics: list[Diagnostic] = []
    header_end = _first_hr_index(lines)
    in_fence = False
    in_mila_header_specimen = False

    for idx, line in enumerate(lines):
        line_no = idx + 1
        stripped = line.strip()

        if stripped.startswith("```"):
            in_fence = not in_fence
            continue
        if in_fence:
            continue

        if lex_block is not None and lex_block.start_idx <= idx < lex_block.end_idx:
            # Verbatim `LEX-00`-`LEX-54` registry (includes `LEX-53` definition of `[YYYY-MM-DD]`).
            continue

        if rel_path == "docs/governance/MILA.md":
            if stripped == "# MODEL DOCUMENT HEADER":
                in_mila_header_specimen = True
                continue
            if in_mila_header_specimen and stripped == "# MODEL DOCUMENT INSTRUCTION BLOCK":
                in_mila_header_specimen = False
            if in_mila_header_specimen:
                continue

        # On active roadmaps (`READABLE_MAP.md`, `TECHNICAL_MAP.md`), scan raw lines outside SEC-00A.
        if rel_path in (ACTIVE_READABLE_REL, ACTIVE_TECHNICAL_REL):
            match = PLACEHOLDER_RE.search(line)
            if match:
                diagnostics.append(
                    Diagnostic(
                        rel_path,
                        line_no,
                        f"Unpopulated template placeholder `{match.group(0)}` prohibited in live roadmap.",
                    )
                )
            continue

        # On static governance docs (`MILA.md`, `MILA_POST_TURN_1.md`, `END_USER_TOS.md`),
        # scan top-level metadata raw; in normative body text, exempt inline backticked syntax mentions.
        target_text = line if idx < header_end else INLINE_CODE_RE.sub("", line)
        match = PLACEHOLDER_RE.search(target_text)
        if match:
            diagnostics.append(
                Diagnostic(
                    rel_path,
                    line_no,
                    f"Unpopulated template placeholder `{match.group(0)}` found outside specimen block.",
                )
            )

    return diagnostics


def run_check(repo_root: Path) -> tuple[int, list[Diagnostic], str]:
    """Execute read-only verification across all 7 synchronized artifacts and companions."""
    diagnostics: list[Diagnostic] = []
    master_path = repo_root / MASTER_TOS_REL

    if not master_path.is_file():
        diagnostics.append(Diagnostic(MASTER_TOS_REL, 0, "Missing read-only master hub file."))
        return 1, diagnostics, ""

    sha_before = compute_sha256(master_path)

    file_lines: dict[str, list[str]] = {}
    for rel_path in SEVEN_ARTIFACT_SET:
        full_path = repo_root / rel_path
        if not full_path.is_file():
            diagnostics.append(Diagnostic(rel_path, 0, "Missing required synchronized artifact."))
            continue
        file_lines[rel_path] = _read_text_readonly(full_path).splitlines()

    # 1. Extract and validate master LEX-00..LEX-54 block from read-only END_USER_TOS.md
    lex_blocks: dict[str, LexBlock] = {}
    master_block: LexBlock | None = None
    if MASTER_TOS_REL in file_lines:
        master_block, master_lex_diags = extract_lex_block(
            MASTER_TOS_REL, file_lines[MASTER_TOS_REL]
        )
        diagnostics.extend(master_lex_diags)
        if master_block is not None:
            lex_blocks[MASTER_TOS_REL] = master_block

    # 2. Enforce byte-identical LEX-00..LEX-54 parity across all 6 downstream targets
    for rel_path in DOWNSTREAM_REL_PATHS:
        if rel_path not in file_lines:
            continue
        target_block, target_lex_diags = extract_lex_block(rel_path, file_lines[rel_path])
        diagnostics.extend(target_lex_diags)
        if target_block is not None:
            lex_blocks[rel_path] = target_block
            if master_block is not None:
                diagnostics.extend(compare_lex_blocks(rel_path, master_block, target_block))

    # 3. Tandem Map Invariant check: Active roadmaps (`READABLE_MAP.md` <-> `TECHNICAL_MAP.md`)
    if ACTIVE_READABLE_REL in file_lines and ACTIVE_TECHNICAL_REL in file_lines:
        r_map, r_diags = parse_map_document(
            ACTIVE_READABLE_REL, file_lines[ACTIVE_READABLE_REL], is_template=False
        )
        t_map, t_diags = parse_map_document(
            ACTIVE_TECHNICAL_REL, file_lines[ACTIVE_TECHNICAL_REL], is_template=False
        )
        diagnostics.extend(r_diags)
        diagnostics.extend(t_diags)
        diagnostics.extend(verify_tandem_pair(r_map, t_map, is_template=False))

        for parsed_map in (r_map, t_map):
            if not parsed_map.temporal_tag or not ACTIVE_DATE_TAG_RE.match(parsed_map.temporal_tag):
                diagnostics.append(
                    Diagnostic(
                        parsed_map.rel_path,
                        parsed_map.temporal_line or 1,
                        f"Active map Temporal State Tag MUST match `ACTIVE — BOUNDED TO [YYYY-MM-DD] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE` with concrete date; found `{parsed_map.temporal_tag}`.",
                    )
                )
            if not parsed_map.sec01_closure or not CLOSED_DATE_TAG_RE.match(parsed_map.sec01_closure):
                diagnostics.append(
                    Diagnostic(
                        parsed_map.rel_path,
                        parsed_map.sec01_closure_line or 1,
                        f"SEC-01 Section Closure Tag MUST match `CLOSED — BOUNDED TO [YYYY-MM-DD] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`; found `{parsed_map.sec01_closure}`.",
                    )
                )

    # 4. Tandem Map Template Parity check (`READABLE_MAP_TEMPLATE.md` <-> `TECHNICAL_MAP_TEMPLATE.md`)
    if TEMPLATE_READABLE_REL in file_lines and TEMPLATE_TECHNICAL_REL in file_lines:
        rt_map, rt_diags = parse_map_document(
            TEMPLATE_READABLE_REL, file_lines[TEMPLATE_READABLE_REL], is_template=True
        )
        tt_map, tt_diags = parse_map_document(
            TEMPLATE_TECHNICAL_REL, file_lines[TEMPLATE_TECHNICAL_REL], is_template=True
        )
        diagnostics.extend(rt_diags)
        diagnostics.extend(tt_diags)
        diagnostics.extend(verify_tandem_pair(rt_map, tt_map, is_template=True))

        for tpl_map in (rt_map, tt_map):
            if not tpl_map.temporal_tag or not ACTIVE_SPECIMEN_TAG_RE.match(tpl_map.temporal_tag):
                diagnostics.append(
                    Diagnostic(
                        tpl_map.rel_path,
                        tpl_map.temporal_line or 1,
                        f"Map template Temporal State Tag MUST match specimen `ACTIVE — BOUNDED TO [YYYY-MM-DD] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`; found `{tpl_map.temporal_tag}`.",
                    )
                )
            if not tpl_map.sec01_closure or not CLOSED_SPECIMEN_TAG_RE.match(tpl_map.sec01_closure):
                diagnostics.append(
                    Diagnostic(
                        tpl_map.rel_path,
                        tpl_map.sec01_closure_line or 1,
                        f"Map template SEC-01 Closure Tag MUST match specimen `CLOSED — BOUNDED TO [YYYY-MM-DD] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`; found `{tpl_map.sec01_closure}`.",
                    )
                )

    # 5. Top-level Temporal State Tag checks on static CLOSED governance & companion docs
    for rel_path in STATIC_CLOSED_GOV_PATHS:
        if rel_path not in file_lines:
            continue
        temporal_tag, temporal_line, _, _ = _extract_top_metadata(file_lines[rel_path])
        if not temporal_tag or not CLOSED_DATE_TAG_RE.match(temporal_tag):
            diagnostics.append(
                Diagnostic(
                    rel_path,
                    temporal_line or 1,
                    f"Static governance Temporal State Tag MUST match `CLOSED — BOUNDED TO [YYYY-MM-DD] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`; found `{temporal_tag}`.",
                )
            )

    companion_lines: dict[str, list[str]] = {}
    for rel_path in OPTIONAL_CLOSED_COMPANION_PATHS:
        full_path = repo_root / rel_path
        if not full_path.is_file():
            continue
        lines = _read_text_readonly(full_path).splitlines()
        companion_lines[rel_path] = lines
        temporal_tag, temporal_line, _, _ = _extract_top_metadata(lines)
        if not temporal_tag or not CLOSED_DATE_TAG_RE.match(temporal_tag):
            diagnostics.append(
                Diagnostic(
                    rel_path,
                    temporal_line or 1,
                    f"Companion specification Temporal State Tag MUST match `CLOSED — BOUNDED TO [YYYY-MM-DD] EMPIRICAL STATE; RE-OPENABLE UPON NEW EVIDENCE`; found `{temporal_tag}`.",
                )
            )

    # 6. Strict two-parameter `CMDUSREXE <CMD_ID> <INSERTVAR>` metadata checks
    for rel_path in STRICT_TWO_PARAM_CMD_PATHS:
        lines = file_lines.get(rel_path) or companion_lines.get(rel_path)
        if lines is None:
            continue
        _, _, auth_cmd, auth_line = _extract_top_metadata(lines)
        diagnostics.extend(_validate_two_param_cmdusrexe(rel_path, auth_cmd, auth_line))

    for rel_path in ARCHIVAL_COMPANION_CMD_PATHS:
        lines = companion_lines.get(rel_path)
        if lines is None:
            continue
        _, _, auth_cmd, auth_line = _extract_top_metadata(lines)
        if auth_cmd != ARCHIVAL_PRE_M4SYNC1_COMMAND:
            diagnostics.extend(_validate_two_param_cmdusrexe(rel_path, auth_cmd, auth_line))

    # 7. Placeholder hygiene checks (specimen blocks exempted per MILA.md Section 1.1)
    for rel_path in SEVEN_ARTIFACT_SET:
        if rel_path not in file_lines:
            continue
        diagnostics.extend(
            check_placeholders(rel_path, file_lines[rel_path], lex_blocks.get(rel_path))
        )

    sha_after = compute_sha256(master_path)
    if sha_after != sha_before:
        raise GovernanceImmutabilityError(
            f"Read-only master `{MASTER_TOS_REL}` SHA-256 changed during --check: {sha_before} -> {sha_after}"
        )

    return (0 if not diagnostics else 1), diagnostics, sha_after


def run_sync(repo_root: Path) -> tuple[int, list[str], list[Diagnostic], str]:
    """Propagate canonical LEX-00..LEX-54 block from read-only END_USER_TOS.md to 6 targets, then run --check."""
    master_path = repo_root / MASTER_TOS_REL
    if not master_path.is_file():
        return 1, [], [Diagnostic(MASTER_TOS_REL, 0, "Missing read-only master hub file.")], ""

    sha_before = compute_sha256(master_path)
    master_lines = _read_text_readonly(master_path).splitlines()
    master_block, master_diags = extract_lex_block(MASTER_TOS_REL, master_lines)
    if master_block is None or master_diags:
        return 1, [], master_diags, sha_before

    updated_targets: list[str] = []
    pre_sync_errors: list[Diagnostic] = []

    for rel_path in DOWNSTREAM_REL_PATHS:
        target_path = repo_root / rel_path
        if not target_path.is_file():
            pre_sync_errors.append(
                Diagnostic(rel_path, 0, "Missing downstream synchronization target.")
            )
            continue

        raw_text = _read_text_readonly(target_path)
        had_trailing_newline = raw_text.endswith("\n")
        target_lines = raw_text.splitlines()
        target_block, _ = extract_lex_block(rel_path, target_lines)
        if target_block is None:
            pre_sync_errors.append(
                Diagnostic(
                    rel_path,
                    1,
                    "Cannot locate `LEX-00`..`---` registry region for automatic propagation.",
                )
            )
            continue

        new_lines = (
            target_lines[: target_block.start_idx]
            + master_block.body_lines
            + [""]
            + target_lines[target_block.end_idx :]
        )
        new_text = "\n".join(new_lines) + ("\n" if had_trailing_newline else "")
        if new_text != raw_text:
            _write_downstream_target(target_path, master_path, new_text)
            updated_targets.append(rel_path)

    sha_after_write = compute_sha256(master_path)
    if sha_after_write != sha_before:
        raise GovernanceImmutabilityError(
            f"Read-only master `{MASTER_TOS_REL}` SHA-256 changed during --sync: {sha_before} -> {sha_after_write}"
        )

    exit_code, check_diags, sha_final = run_check(repo_root)
    if sha_final != sha_before:
        raise GovernanceImmutabilityError(
            f"Read-only master `{MASTER_TOS_REL}` SHA-256 changed after --sync verification: {sha_before} -> {sha_final}"
        )

    all_diags = pre_sync_errors + check_diags
    return (0 if not all_diags and exit_code == 0 else 1), updated_targets, all_diags, sha_final


def build_arg_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        description="Synchronize and verify the 7-artifact governance & tandem roadmap set."
    )
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument(
        "--check",
        action="store_true",
        help="Run read-only verification across all 7 synchronized artifacts (default).",
    )
    mode.add_argument(
        "--sync",
        action="store_true",
        help="Propagate LEX-00..LEX-54 from read-only END_USER_TOS.md to the 6 downstream targets, then run --check.",
    )
    parser.add_argument(
        "--repo-root",
        type=Path,
        default=Path(__file__).resolve().parent.parent,
        help="Repository root directory (defaults to parent of tools/).",
    )
    return parser


def main(argv: list[str] | None = None) -> int:
    parser = build_arg_parser()
    args = parser.parse_args(argv)
    repo_root = args.repo_root.resolve()

    if args.sync:
        exit_code, updated, diagnostics, tos_sha = run_sync(repo_root)
        if updated:
            print(f"SYNC UPDATED ({len(updated)}): {', '.join(updated)}")
        else:
            print("SYNC UPDATED (0): all 6 downstream LEX-00..LEX-54 blocks already byte-identical.")
    else:
        exit_code, diagnostics, tos_sha = run_check(repo_root)

    if exit_code == 0:
        print(
            f"OK: 7-artifact governance sync verified (55/55 LEX entries byte-identical; "
            f"END_USER_TOS.md read-only SHA-256={tos_sha})."
        )
        return 0

    print(f"FAIL: {len(diagnostics)} governance desynchronization error(s) detected:", file=sys.stderr)
    for diag in diagnostics:
        print(f"  - {diag.format()}", file=sys.stderr)
    return 1


if __name__ == "__main__":
    raise SystemExit(main())
