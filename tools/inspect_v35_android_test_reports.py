#!/usr/bin/env python3
"""Summarize Android connected-test JUnit XML from a CI artifact ZIP or directory.

Usage:
  python3 tools/inspect_v35_android_test_reports.py StudyForge-android-connected-test-reports.zip
  python3 tools/inspect_v35_android_test_reports.py app/build/outputs/androidTest-results/connected/debug

Counts are deduplicated by (classname, test name). Conflicting duplicate outcomes
are reported as conflicts and are never silently treated as a pass.
"""
from __future__ import annotations
import argparse
import collections
import pathlib
import sys
import zipfile
import xml.etree.ElementTree as ET


def local(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def parse_xml(data: bytes, source: str):
    try:
        root = ET.fromstring(data)
    except ET.ParseError as exc:
        return [], [f"{source}: invalid XML: {exc}"]
    cases = []
    for node in root.iter():
        if local(node.tag) != "testcase":
            continue
        name = node.attrib.get("name", "<unnamed>")
        classname = node.attrib.get("classname", "<unknown>")
        children = [local(c.tag) for c in node]
        outcome = "failed" if "failure" in children else "error" if "error" in children else "skipped" if "skipped" in children else "passed"
        detail = ""
        if outcome in ("failed", "error"):
            child_tag = "failure" if outcome == "failed" else "error"
            child = next(c for c in node if local(c.tag) == child_tag)
            detail = (child.attrib.get("message", "") + " " + (child.text or "")).strip()
        cases.append(((classname, name), outcome, source, detail))
    return cases, []


def collect(path: pathlib.Path):
    cases, errors = [], []
    if path.is_dir():
        files = sorted(path.rglob("*.xml"))
        for file in files:
            found, problems = parse_xml(file.read_bytes(), str(file))
            cases.extend(found); errors.extend(problems)
    elif zipfile.is_zipfile(path):
        with zipfile.ZipFile(path) as archive:
            for name in sorted(n for n in archive.namelist() if n.lower().endswith(".xml")):
                found, problems = parse_xml(archive.read(name), name)
                cases.extend(found); errors.extend(problems)
    elif path.is_file() and path.suffix.lower() == ".xml":
        found, problems = parse_xml(path.read_bytes(), str(path))
        cases.extend(found); errors.extend(problems)
    else:
        raise ValueError("Input must be a JUnit XML file, report directory, or ZIP containing XML files")
    return cases, errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("path", type=pathlib.Path)
    args = parser.parse_args()
    if not args.path.exists():
        parser.error(f"input does not exist: {args.path}")
    try:
        cases, errors = collect(args.path)
    except (OSError, zipfile.BadZipFile, ValueError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr); return 2
    if errors:
        for error in errors: print(f"ERROR: {error}")
    if not cases:
        print("No JUnit testcase records found."); return 2
    grouped = collections.defaultdict(list)
    for key, outcome, source, detail in cases:
        grouped[key].append((outcome, source, detail))
    counts = collections.Counter()
    conflicts = []
    failures = []
    for key, records in grouped.items():
        outcomes = {r[0] for r in records}
        if len(outcomes) > 1:
            conflicts.append((key, sorted(outcomes), records))
            counts["conflict"] += 1
        else:
            outcome = records[0][0]
            counts[outcome] += 1
            if outcome in ("failed", "error"):
                failures.append((key, records[0]))
    print(f"XML testcase records: {len(cases)}")
    print(f"Unique test cases: {len(grouped)}")
    print(f"Duplicate testcase records: {len(cases) - len(grouped)}")
    print("Deduplicated outcomes: " + ", ".join(f"{k}={counts[k]}" for k in ("passed", "failed", "error", "skipped", "conflict")))
    print(f"XML parse errors: {len(errors)}")
    for key, (outcome, source, detail) in failures:
        print(f"FAILURE [{outcome}] {key[0]}.{key[1]} source={source}")
        if detail: print("  " + detail[:1200].replace("\n", " "))
    for key, outcomes, records in conflicts:
        print(f"CONFLICT {key[0]}.{key[1]} outcomes={','.join(outcomes)} sources={','.join(r[1] for r in records)}")
    print("Interpretation: retries/duplicate XML records are deduplicated; mixed outcomes remain conflicts, not passes.")
    return 1 if errors or counts["failed"] or counts["error"] or counts["conflict"] else 0

if __name__ == "__main__":
    raise SystemExit(main())
