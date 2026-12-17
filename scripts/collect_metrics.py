#!/usr/bin/env python3
"""Collect Gradle JUnit XML metrics and maintain a cross-run history."""

import argparse
import csv
import json
import math
import xml.etree.ElementTree as ET
from datetime import datetime, timezone
from pathlib import Path

RESULTS_DIR = Path("build/test-results/test")
OUTPUT_DIR = Path("build/reports/metrics")
DEFAULT_HISTORY = Path(".metrics-history/history.json")


def percentile(values, percentile_value):
    if not values:
        return 0.0
    ordered = sorted(values)
    index = max(0, math.ceil((percentile_value / 100) * len(ordered)) - 1)
    return round(ordered[index], 3)


def collect_test_results():
    summary = {
        "total": 0,
        "passed": 0,
        "failed": 0,
        "errors": 0,
        "skipped": 0,
        "duration_seconds": 0.0,
    }
    details = []

    xml_files = sorted(RESULTS_DIR.glob("TEST-*.xml")) if RESULTS_DIR.exists() else []
    for xml_file in xml_files:
        try:
            root = ET.parse(xml_file).getroot()
        except ET.ParseError as exc:
            print(f"WARNING: Cannot parse {xml_file}: {exc}")
            continue

        for testcase in root.findall(".//testcase"):
            failure = testcase.find("failure")
            error = testcase.find("error")
            skipped = testcase.find("skipped")
            duration = float(testcase.attrib.get("time", 0) or 0)

            summary["total"] += 1
            summary["duration_seconds"] += duration
            if failure is not None:
                status = "FAILED"
                summary["failed"] += 1
            elif error is not None:
                status = "ERROR"
                summary["errors"] += 1
            elif skipped is not None:
                status = "SKIPPED"
                summary["skipped"] += 1
            else:
                status = "PASSED"
                summary["passed"] += 1

            details.append({
                "class": testcase.attrib.get("classname", ""),
                "name": testcase.attrib.get("name", ""),
                "status": status,
                "duration_seconds": round(duration, 3),
            })

    executed = summary["total"] - summary["skipped"]
    summary["success_rate"] = round(summary["passed"] / executed * 100, 2) if executed else 0.0
    summary["duration_seconds"] = round(summary["duration_seconds"], 3)
    summary["average_duration_seconds"] = round(
        summary["duration_seconds"] / executed, 3
    ) if executed else 0.0
    summary["generated_at"] = datetime.now(timezone.utc).isoformat()
    summary["tests_found"] = bool(xml_files)

    return summary, details


def update_history(summary, history_file):
    history_file.parent.mkdir(parents=True, exist_ok=True)
    history = []
    if history_file.exists():
        try:
            history = json.loads(history_file.read_text(encoding="utf-8"))
            if not isinstance(history, list):
                history = []
        except (json.JSONDecodeError, OSError):
            print("WARNING: Existing metrics history is invalid; starting a new history.")
            history = []

    # Avoid adding an identical run twice if the workflow is retried with the same run id.
    run_record = {
        "generated_at": summary["generated_at"],
        "run_id": __import__("os").environ.get("GITHUB_RUN_ID", "local"),
        "run_attempt": __import__("os").environ.get("GITHUB_RUN_ATTEMPT", "1"),
        "branch": __import__("os").environ.get("GITHUB_REF_NAME", "local"),
        "total": summary["total"],
        "passed": summary["passed"],
        "failed": summary["failed"],
        "errors": summary["errors"],
        "skipped": summary["skipped"],
        "success_rate": summary["success_rate"],
        "duration_seconds": summary["duration_seconds"],
    }
    history = [item for item in history if not (
        str(item.get("run_id")) == str(run_record["run_id"])
        and str(item.get("run_attempt")) == str(run_record["run_attempt"])
    )]
    history.append(run_record)
    history = history[-20:]
    history_file.write_text(json.dumps(history, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    return history


def write_reports(summary, details, history):
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    (OUTPUT_DIR / "summary.json").write_text(
        json.dumps(summary, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
    )

    with (OUTPUT_DIR / "test-details.csv").open("w", newline="", encoding="utf-8") as file:
        writer = csv.DictWriter(file, fieldnames=["class", "name", "status", "duration_seconds"])
        writer.writeheader()
        writer.writerows(details)

    with (OUTPUT_DIR / "history.json").open("w", encoding="utf-8") as file:
        json.dump(history, file, indent=2, ensure_ascii=False)
        file.write("\n")

    with (OUTPUT_DIR / "history.csv").open("w", newline="", encoding="utf-8") as file:
        fields = ["generated_at", "run_id", "run_attempt", "branch", "total", "passed",
                  "failed", "errors", "skipped", "success_rate", "duration_seconds"]
        writer = csv.DictWriter(file, fieldnames=fields)
        writer.writeheader()
        writer.writerows(history)

    slowest = sorted(details, key=lambda item: item["duration_seconds"], reverse=True)[:5]
    durations = [item["duration_seconds"] for item in history]
    rates = [item["success_rate"] for item in history]
    lines = [
        "# UI test execution metrics", "",
        f"- Generated at (UTC): {summary['generated_at']}",
        f"- Total tests: {summary['total']}",
        f"- Passed: {summary['passed']}",
        f"- Failed: {summary['failed']}",
        f"- Errors: {summary['errors']}",
        f"- Skipped: {summary['skipped']}",
        f"- Success rate: {summary['success_rate']}%",
        f"- Total duration: {summary['duration_seconds']} sec",
        f"- Average executed-test duration: {summary['average_duration_seconds']} sec",
        "", "## Last 20 runs", "",
        f"- Runs in history: {len(history)}",
        f"- Average success rate: {round(sum(rates) / len(rates), 2) if rates else 0}%",
        f"- P95 aggregate test duration: {percentile(durations, 95)} sec",
        "", "## Five slowest tests", "",
        "| Test | Duration (sec) | Status |", "|---|---:|---|",
    ]
    if slowest:
        lines.extend(f"| `{item['name']}` | {item['duration_seconds']} | {item['status']} |" for item in slowest)
    else:
        lines.append("| No test results found | — | — |")
    (OUTPUT_DIR / "summary.md").write_text("\n".join(lines) + "\n", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--history-file", type=Path, default=DEFAULT_HISTORY)
    args = parser.parse_args()

    summary, details = collect_test_results()
    if not summary["tests_found"] or summary["total"] == 0:
        print("WARNING: No Gradle JUnit XML test results were found.")
    history = update_history(summary, args.history_file)
    write_reports(summary, details, history)
    print(json.dumps(summary, indent=2, ensure_ascii=False))


if __name__ == "__main__":
    main()
