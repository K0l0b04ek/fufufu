
import csv
import json
import xml.etree.ElementTree as ET
from pathlib import Path
from datetime import datetime, timezone

RESULTS_DIR = Path("build/test-results/test")
OUTPUT_DIR = Path("build/reports/metrics")

OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

summary = {
    "total": 0,
    "passed": 0,
    "failed": 0,
    "errors": 0,
    "skipped": 0,
    "duration_seconds": 0.0
}

test_details = []

for xml_file in RESULTS_DIR.glob("TEST-*.xml"):
    root = ET.parse(xml_file).getroot()

    for test in root.findall(".//testcase"):
        failure = test.find("failure")
        error = test.find("error")
        skipped = test.find("skipped")

        duration = float(test.attrib.get("time", 0))

        summary["total"] += 1
        summary["duration_seconds"] += duration

        if failure is not None:
            summary["failed"] += 1
            status = "FAILED"
        elif error is not None:
            summary["errors"] += 1
            status = "ERROR"
        elif skipped is not None:
            summary["skipped"] += 1
            status = "SKIPPED"
        else:
            summary["passed"] += 1
            status = "PASSED"

        test_details.append({
            "class": test.attrib.get("classname", ""),
            "name": test.attrib.get("name", ""),
            "status": status,
            "duration_seconds": round(duration, 3)
        })

slowest_tests = sorted(
    test_details,
    key=lambda test: test["duration_seconds"],
    reverse=True
)[:5]

executed = summary["total"] - summary["skipped"]

summary["success_rate"] = (
    round(summary["passed"] / executed * 100, 2)
    if executed else 0
)

summary["average_duration_seconds"] = (
    round(summary["duration_seconds"] / summary["total"], 3)
    if summary["total"] else 0
)

summary["duration_seconds"] = round(
    summary["duration_seconds"], 3
)

summary["generated_at"] = datetime.now(
    timezone.utc
).isoformat()

# JSON report
with open(OUTPUT_DIR / "summary.json", "w", encoding="utf-8") as file:
    json.dump(summary, file, indent=4, ensure_ascii=False)

# CSV report
with open(
    OUTPUT_DIR / "test-details.csv",
    "w",
    newline="",
    encoding="utf-8"
) as file:
    writer = csv.DictWriter(
        file,
        fieldnames=[
            "class",
            "name",
            "status",
            "duration_seconds"
        ]
    )
    writer.writeheader()
    writer.writerows(test_details)

# Markdown report
with open(
    OUTPUT_DIR / "summary.md",
    "w",
    encoding="utf-8"
) as file:
    file.write("# Test execution metrics\n\n")
    file.write(f"- Total: {summary['total']}\n")
    file.write(f"- Passed: {summary['passed']}\n")
    file.write(f"- Failed: {summary['failed']}\n")
    file.write(f"- Errors: {summary['errors']}\n")
    file.write(f"- Skipped: {summary['skipped']}\n")
    file.write(f"- Success rate: {summary['success_rate']}%\n")
    file.write(
        f"- Total duration: {summary['duration_seconds']} sec\n"
    )
    file.write(
        f"- Average duration: "
        f"{summary['average_duration_seconds']} sec\n"
    )
    file.write("\n## Top 5 slowest tests\n\n")
    file.write("| Test | Duration | Status |\n")
    file.write("|---|---:|---|\n")

    for test in slowest_tests:
        file.write(
            f"| {test['name']} "
            f"| {test['duration_seconds']} sec "
            f"| {test['status']} |\n"
        )

print(json.dumps(summary, indent=4, ensure_ascii=False))
