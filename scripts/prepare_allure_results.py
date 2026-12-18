#!/usr/bin/env python3
"""Подготовка build/allure-results перед генерацией Allure-отчёта.

Добавляет в каталог результатов то, что превращает отчёт в дашборд:
  * environment.properties — виджет Environment (браузер, ветка, метрики запуска);
  * executor.json          — виджет Executors (ссылка на CI-запуск и на отчёт);
  * categories.json        — классификация падений (таймауты, локаторы, дефекты);
  * history/               — история прошлых запусков (Trend, Duration, Retries).

Запускать после тестов и после scripts/collect_metrics.py.
"""

import argparse
import json
import os
import platform
import shutil
from pathlib import Path

RESULTS_DIR = Path("build/allure-results")
SUMMARY_FILE = Path("build/reports/metrics/summary.json")
CATEGORIES_SRC = Path("allure/categories.json")


def load_summary():
    if SUMMARY_FILE.exists():
        try:
            return json.loads(SUMMARY_FILE.read_text(encoding="utf-8"))
        except (json.JSONDecodeError, OSError):
            pass
    return {}


def write_environment(summary):
    env = {
        "Browser": "Chrome (headless)",
        "Base.URL": "https://the-internet.herokuapp.com",
        "Java": os.environ.get("JAVA_VERSION", "17"),
        "OS": platform.platform(),
        "Branch": os.environ.get("GITHUB_REF_NAME", "local"),
        "Commit": os.environ.get("GITHUB_SHA", "local")[:8],
        "Retries.in.CI": "2",
    }
    if summary:
        coverage = summary.get("functional_coverage", {})
        env.update({
            "Functional.Coverage": f"{coverage.get('percent', 0)}% "
                                   f"({coverage.get('automated_scenarios', 0)}/{coverage.get('total_scenarios', 0)})",
            "Success.Rate": f"{summary.get('success_rate', 0)}%",
            "First.Attempt.Pass.Rate": f"{summary.get('first_attempt_pass_rate', 0)}%",
            "Flaky.Tests": str(summary.get("flaky", 0)),
        })
    lines = [f"{key}={value}" for key, value in env.items()]
    (RESULTS_DIR / "environment.properties").write_text("\n".join(lines) + "\n", encoding="utf-8")


def write_executor():
    server = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    repo = os.environ.get("GITHUB_REPOSITORY")
    run_id = os.environ.get("GITHUB_RUN_ID")
    run_number = os.environ.get("GITHUB_RUN_NUMBER", "0")

    if repo and run_id:
        owner, _, name = repo.partition("/")
        executor = {
            "name": "GitHub Actions",
            "type": "github",
            "url": f"{server}/{repo}",
            "buildOrder": int(run_number),
            "buildName": f"{os.environ.get('GITHUB_WORKFLOW', 'CI')} #{run_number}",
            "buildUrl": f"{server}/{repo}/actions/runs/{run_id}",
            "reportName": "Allure Report",
            "reportUrl": f"https://{owner}.github.io/{name}/",
        }
    else:
        executor = {"name": "Local run", "type": "local", "buildName": "local", "buildOrder": 0}
    (RESULTS_DIR / "executor.json").write_text(
        json.dumps(executor, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def copy_categories():
    if CATEGORIES_SRC.exists():
        shutil.copy(CATEGORIES_SRC, RESULTS_DIR / "categories.json")
    else:
        print(f"WARNING: {CATEGORIES_SRC} not found; failure categories will not be shown.")


def restore_history(history_dir):
    if history_dir and history_dir.is_dir() and any(history_dir.iterdir()):
        target = RESULTS_DIR / "history"
        shutil.copytree(history_dir, target, dirs_exist_ok=True)
        print(f"Allure history restored from {history_dir}")
    else:
        print("No previous Allure history found; trends will start with this run.")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--history-dir", type=Path, default=Path(".allure-history"))
    args = parser.parse_args()

    if not RESULTS_DIR.exists():
        print(f"{RESULTS_DIR} does not exist: no Allure results to prepare.")
        return 0

    summary = load_summary()
    write_environment(summary)
    write_executor()
    copy_categories()
    restore_history(args.history_dir)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

