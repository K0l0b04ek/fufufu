#!/usr/bin/env python3
"""Сбор метрик покрытия и стабильности UI-тестов.

Источники данных:
  * Gradle JUnit XML (build/test-results/test/TEST-*.xml) — результаты запуска.
    При включённых повторах (org.gradle.test-retry) один тест может встречаться
    несколько раз: каждая попытка — отдельный <testcase>.
  * docs/coverage-matrix.md — матрица функционального покрытия.

Выход (build/reports/metrics/):
  summary.json, summary.md, test-details.csv, history.json, history.csv

Статус теста (итоговый, по последней попытке):
  PASSED  — прошёл с первой попытки
  FLAKY   — упал, но прошёл при повторе
  FAILED  — итоговое падение assertion
  ERROR   — итоговая ошибка (исключение)
  SKIPPED — пропущен

Код возврата: 1, если нарушен один из заданных порогов (quality gate).
"""

import argparse
import csv
import json
import math
import os
import xml.etree.ElementTree as ET
from collections import OrderedDict, defaultdict
from datetime import datetime, timezone
from pathlib import Path

RESULTS_DIR = Path("build/test-results/test")
OUTPUT_DIR = Path("build/reports/metrics")
DEFAULT_HISTORY = Path(".metrics-history/history.json")
DEFAULT_MATRIX = Path("docs/coverage-matrix.md")
HISTORY_LIMIT = 100

# Короткие коды статусов для компактного хранения истории по каждому тесту
CODE = {"PASSED": "P", "FLAKY": "X", "FAILED": "F", "ERROR": "E", "SKIPPED": "S"}
BAD_CODES = {"F", "E", "X"}


# --------------------------------------------------------------------------- #
# Вспомогательное
# --------------------------------------------------------------------------- #
def percentile(values, percentile_value):
    if not values:
        return 0.0
    ordered = sorted(values)
    index = max(0, math.ceil((percentile_value / 100) * len(ordered)) - 1)
    return round(ordered[index], 3)


def pct(part, whole):
    return round(part / whole * 100, 2) if whole else 0.0


# --------------------------------------------------------------------------- #
# Результаты тестов (стабильность)
# --------------------------------------------------------------------------- #
def attempt_status(testcase):
    if testcase.find("failure") is not None:
        return "FAILED"
    if testcase.find("error") is not None:
        return "ERROR"
    if testcase.find("skipped") is not None:
        return "SKIPPED"
    return "PASSED"


def collect_test_results(results_dir=RESULTS_DIR):
    xml_files = sorted(results_dir.glob("TEST-*.xml")) if results_dir.exists() else []
    attempts = OrderedDict()  # (class, name) -> [ {status, duration}, ... ]

    for xml_file in xml_files:
        try:
            root = ET.parse(xml_file).getroot()
        except ET.ParseError as exc:
            print(f"WARNING: Cannot parse {xml_file}: {exc}")
            continue
        for testcase in root.findall(".//testcase"):
            key = (testcase.attrib.get("classname", ""), testcase.attrib.get("name", ""))
            attempts.setdefault(key, []).append({
                "status": attempt_status(testcase),
                "duration": float(testcase.attrib.get("time", 0) or 0),
            })

    details = []
    for (classname, name), runs in attempts.items():
        final = runs[-1]["status"]
        earlier_failed = any(r["status"] in ("FAILED", "ERROR") for r in runs[:-1])
        status = "FLAKY" if final == "PASSED" and earlier_failed else final
        details.append({
            "class": classname,
            "name": name,
            "status": status,
            "attempts": len(runs),
            "duration_seconds": round(sum(r["duration"] for r in runs), 3),
        })

    def count(status):
        return sum(1 for d in details if d["status"] == status)

    total = len(details)
    skipped = count("SKIPPED")
    executed = total - skipped
    passed, flaky = count("PASSED"), count("FLAKY")
    duration = round(sum(d["duration_seconds"] for d in details), 3)

    summary = {
        "total": total,
        "executed": executed,
        "passed": passed,
        "flaky": flaky,
        "failed": count("FAILED"),
        "errors": count("ERROR"),
        "skipped": skipped,
        # итоговый успех: тест, прошедший с повтора, считается пройденным
        "success_rate": pct(passed + flaky, executed),
        # стабильность: доля тестов, прошедших с первой попытки
        "first_attempt_pass_rate": pct(passed, executed),
        "flaky_rate": pct(flaky, executed),
        "retried_attempts": sum(d["attempts"] - 1 for d in details),
        "duration_seconds": duration,
        "average_duration_seconds": round(duration / executed, 3) if executed else 0.0,
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "tests_found": bool(xml_files),
    }
    return summary, details


# --------------------------------------------------------------------------- #
# Функциональное покрытие (по матрице)
# --------------------------------------------------------------------------- #
def parse_coverage_matrix(path=DEFAULT_MATRIX):
    rows = []
    if not Path(path).exists():
        return rows
    for line in Path(path).read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line.startswith("|"):
            continue
        cells = [c.strip() for c in line.strip("|").split("|")]
        if len(cells) < 4 or set(cells[0]) <= set("-: ") or cells[0].lower() == "feature":
            continue
        rows.append({
            "feature": cells[0],
            "scenario": cells[1],
            "automated": cells[2].lower() in ("yes", "да", "true"),
        })
    return rows


def functional_coverage(rows):
    by_feature = OrderedDict()
    for row in rows:
        item = by_feature.setdefault(row["feature"], {"total": 0, "automated": 0})
        item["total"] += 1
        item["automated"] += 1 if row["automated"] else 0
    for item in by_feature.values():
        item["percent"] = pct(item["automated"], item["total"])
    total = len(rows)
    automated = sum(1 for r in rows if r["automated"])
    return {
        "total_scenarios": total,
        "automated_scenarios": automated,
        "percent": pct(automated, total),
        "by_feature": by_feature,
        "not_automated": [f"{r['feature']}: {r['scenario']}" for r in rows if not r["automated"]],
    }


# --------------------------------------------------------------------------- #
# История и стабильность во времени
# --------------------------------------------------------------------------- #
def load_history(history_file):
    if not history_file.exists():
        return []
    try:
        data = json.loads(history_file.read_text(encoding="utf-8"))
        return data if isinstance(data, list) else []
    except (json.JSONDecodeError, OSError):
        print("WARNING: Existing metrics history is invalid; starting a new history.")
        return []


def update_history(summary, details, coverage, history_file):
    history_file.parent.mkdir(parents=True, exist_ok=True)
    history = load_history(history_file)

    run_id = os.environ.get("GITHUB_RUN_ID", "local")
    run_attempt = os.environ.get("GITHUB_RUN_ATTEMPT", "1")
    record = {
        "generated_at": summary["generated_at"],
        "run_id": run_id,
        "run_attempt": run_attempt,
        "branch": os.environ.get("GITHUB_REF_NAME", "local"),
        "total": summary["total"],
        "passed": summary["passed"],
        "flaky": summary["flaky"],
        "failed": summary["failed"],
        "errors": summary["errors"],
        "skipped": summary["skipped"],
        "success_rate": summary["success_rate"],
        "first_attempt_pass_rate": summary["first_attempt_pass_rate"],
        "flaky_rate": summary["flaky_rate"],
        "functional_coverage": coverage["percent"],
        "duration_seconds": summary["duration_seconds"],
        "tests": {f"{d['class']}.{d['name']}": CODE[d["status"]] for d in details},
    }
    history = [h for h in history if not (
        str(h.get("run_id")) == str(run_id) and str(h.get("run_attempt")) == str(run_attempt)
    )]
    history.append(record)
    history = history[-HISTORY_LIMIT:]
    history_file.write_text(json.dumps(history, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    return history


def unstable_tests(history, top=5):
    """Тесты с наибольшей долей нестабильных прогонов (упал или потребовался повтор)."""
    stats = defaultdict(lambda: {"runs": 0, "bad": 0})
    for run in history:
        for test_id, code in run.get("tests", {}).items():
            if code == "S":
                continue
            stats[test_id]["runs"] += 1
            stats[test_id]["bad"] += 1 if code in BAD_CODES else 0
    rows = [
        {"test": t, "runs": s["runs"], "unstable_runs": s["bad"],
         "instability_percent": pct(s["bad"], s["runs"])}
        for t, s in stats.items() if s["bad"] > 0
    ]
    rows.sort(key=lambda r: (-r["instability_percent"], -r["unstable_runs"], r["test"]))
    return rows[:top]


def history_stats(history):
    def avg(values):
        return round(sum(values) / len(values), 2) if values else 0.0

    previous = history[-2] if len(history) >= 2 else None
    return {
        "runs": len(history),
        "avg_success_rate": avg([h["success_rate"] for h in history]),
        "avg_first_attempt_pass_rate": avg(
            [h.get("first_attempt_pass_rate", h["success_rate"]) for h in history]),
        "avg_flaky_rate": avg([h.get("flaky_rate", 0.0) for h in history]),
        "p95_duration_seconds": percentile([h["duration_seconds"] for h in history], 95),
        "success_rate_delta": (round(history[-1]["success_rate"] - previous["success_rate"], 2)
                               if previous else None),
        "unstable_tests": unstable_tests(history),
    }


# --------------------------------------------------------------------------- #
# Quality gate
# --------------------------------------------------------------------------- #
def evaluate_gate(summary, coverage, args):
    checks = []
    if args.min_success_rate is not None:
        checks.append(("Success rate", summary["success_rate"], ">=", args.min_success_rate,
                       summary["success_rate"] >= args.min_success_rate))
    if args.max_flaky_rate is not None:
        checks.append(("Flaky rate", summary["flaky_rate"], "<=", args.max_flaky_rate,
                       summary["flaky_rate"] <= args.max_flaky_rate))
    if args.min_coverage is not None:
        checks.append(("Functional coverage", coverage["percent"], ">=", args.min_coverage,
                       coverage["percent"] >= args.min_coverage))
    return checks


# --------------------------------------------------------------------------- #
# Отчёты
# --------------------------------------------------------------------------- #
def write_reports(summary, details, coverage, history, stats, gate):
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    full_summary = dict(summary, functional_coverage=coverage, history=stats)
    (OUTPUT_DIR / "summary.json").write_text(
        json.dumps(full_summary, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    with (OUTPUT_DIR / "test-details.csv").open("w", newline="", encoding="utf-8") as file:
        writer = csv.DictWriter(file, fieldnames=["class", "name", "status", "attempts", "duration_seconds"])
        writer.writeheader()
        writer.writerows(details)

    (OUTPUT_DIR / "history.json").write_text(
        json.dumps(history, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    with (OUTPUT_DIR / "history.csv").open("w", newline="", encoding="utf-8") as file:
        fields = ["generated_at", "run_id", "run_attempt", "branch", "total", "passed", "flaky", "failed",
                  "errors", "skipped", "success_rate", "first_attempt_pass_rate", "flaky_rate",
                  "functional_coverage", "duration_seconds"]
        writer = csv.DictWriter(file, fieldnames=fields, extrasaction="ignore")
        writer.writeheader()
        writer.writerows(history)

    delta = stats["success_rate_delta"]
    delta_text = "нет предыдущего запуска" if delta is None else f"{delta:+.2f} п.п. к предыдущему запуску"
    lines = [
        "# UI test metrics", "",
        f"_Generated at (UTC): {summary['generated_at']}_", "",
        "## Результат запуска", "",
        "| Метрика | Значение |", "|---|---:|",
        f"| Всего тестов | {summary['total']} |",
        f"| Passed (с 1-й попытки) | {summary['passed']} |",
        f"| Flaky (прошли с повтора) | {summary['flaky']} |",
        f"| Failed | {summary['failed']} |",
        f"| Errors | {summary['errors']} |",
        f"| Skipped | {summary['skipped']} |",
        f"| Success rate | {summary['success_rate']}% ({delta_text}) |",
        f"| Длительность | {summary['duration_seconds']} сек |",
        "", "## Стабильность", "",
        "| Метрика | Этот запуск | Среднее за историю |", "|---|---:|---:|",
        f"| Прошли с первой попытки | {summary['first_attempt_pass_rate']}% | "
        f"{stats['avg_first_attempt_pass_rate']}% |",
        f"| Flaky rate | {summary['flaky_rate']}% | {stats['avg_flaky_rate']}% |",
        f"| Success rate | {summary['success_rate']}% | {stats['avg_success_rate']}% |",
        f"| Повторных попыток | {summary['retried_attempts']} | — |",
        "",
        f"Запусков в истории: {stats['runs']} (максимум {HISTORY_LIMIT}); "
        f"P95 суммарной длительности тестов: {stats['p95_duration_seconds']} сек.",
        "", "### Самые нестабильные тесты (по истории)", "",
    ]
    if stats["unstable_tests"]:
        lines += ["| Тест | Нестабильных прогонов | Доля |", "|---|---:|---:|"]
        lines += [f"| `{t['test']}` | {t['unstable_runs']} из {t['runs']} | {t['instability_percent']}% |"
                  for t in stats["unstable_tests"]]
    else:
        lines.append("Нестабильных тестов в истории нет.")

    lines += ["", "## Функциональное покрытие", "",
              f"Автоматизировано **{coverage['automated_scenarios']} из {coverage['total_scenarios']}** "
              f"сценариев (**{coverage['percent']}%**) — по `docs/coverage-matrix.md`.", "",
              "| Раздел | Автоматизировано | Покрытие |", "|---|---:|---:|"]
    lines += [f"| {f} | {v['automated']} / {v['total']} | {v['percent']}% |"
              for f, v in coverage["by_feature"].items()]
    if coverage["not_automated"]:
        lines += ["", "Не автоматизировано: " + "; ".join(coverage["not_automated"])]

    lines += ["", "## Пять самых медленных тестов", "", "| Тест | Сек | Статус |", "|---|---:|---|"]
    slowest = sorted(details, key=lambda d: d["duration_seconds"], reverse=True)[:5]
    lines += [f"| `{d['name']}` | {d['duration_seconds']} | {d['status']} |" for d in slowest] \
        or ["| Результаты не найдены | — | — |"]

    if gate:
        lines += ["", "## Quality gate", "", "| Проверка | Факт | Порог | Итог |", "|---|---:|---:|---|"]
        lines += [f"| {n} | {v}% | {op} {t}% | {'✅' if ok else '❌'} |" for n, v, op, t, ok in gate]

    lines += ["", "> Метрики описывают результаты UI-набора и функциональное покрытие по матрице, "
                  "а не покрытие кода приложения."]
    (OUTPUT_DIR / "summary.md").write_text("\n".join(lines) + "\n", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--history-file", type=Path, default=DEFAULT_HISTORY)
    parser.add_argument("--matrix", type=Path, default=DEFAULT_MATRIX)
    parser.add_argument("--min-success-rate", type=float, help="Порог success rate, %%")
    parser.add_argument("--max-flaky-rate", type=float, help="Максимальный flaky rate, %%")
    parser.add_argument("--min-coverage", type=float, help="Порог функционального покрытия, %%")
    args = parser.parse_args()

    summary, details = collect_test_results()
    if not summary["tests_found"] or summary["total"] == 0:
        print("WARNING: No Gradle JUnit XML test results were found.")
    coverage = functional_coverage(parse_coverage_matrix(args.matrix))
    history = update_history(summary, details, coverage, args.history_file)
    stats = history_stats(history)
    gate = evaluate_gate(summary, coverage, args)
    write_reports(summary, details, coverage, history, stats, gate)

    print(json.dumps(summary, indent=2, ensure_ascii=False))
    print(f"Functional coverage: {coverage['percent']}%")
    failed_checks = [c for c in gate if not c[4]]
    for name, value, op, threshold, _ in failed_checks:
        print(f"QUALITY GATE FAILED: {name} = {value}% (нужно {op} {threshold}%)")
    return 1 if failed_checks else 0


if __name__ == "__main__":
    raise SystemExit(main())
