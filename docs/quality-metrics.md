# Метрики качества: покрытие и стабильность

Метрики считает `scripts/collect_metrics.py` после каждого запуска. Источники: JUnit XML Gradle и матрица `docs/coverage-matrix.md`.

## Статусы теста

При повторах (`org.gradle.test-retry`, только в CI) каждая попытка — отдельный `<testcase>`. Итоговый статус определяется по последней попытке:

| Статус | Условие |
|---|---|
| PASSED | прошёл с первой попытки |
| FLAKY | упал, но прошёл при повторе |
| FAILED | итоговое падение assertion |
| ERROR | итоговое исключение |
| SKIPPED | пропущен (`@Disabled`) |

## Формулы

`executed = total − skipped`

| Метрика | Формула |
|---|---|
| Success rate | (PASSED + FLAKY) / executed |
| First-attempt pass rate | PASSED / executed |
| Flaky rate | FLAKY / executed |
| Функциональное покрытие | сценарии с `Automated = Yes` / все сценарии матрицы |
| Нестабильность теста | прогоны с F/E/X / прогоны, где тест выполнялся (последние 20 запусков) |

## Как читать

* **Success rate высокий, first-attempt низкий** — тесты «зеленеют» только за счёт повторов; это скрытая нестабильность, смотрите список flaky.
* **Нестабильные тесты** — кандидаты на переработку ожиданий и локаторов.
* **Покрытие** растёт только когда в матрицу добавлены сценарии и они автоматизированы. Матрица — это план: добавляйте в неё новые сценарии со статусом `No`, иначе метрика искусственно достигнет 100%.

## Quality gate

Пороги указаны в `.github/workflows/ci.yml` (аргументы `--min-success-rate`, `--max-flaky-rate`, `--min-coverage`). Нарушение делает шаг метрик красным, а итоговый шаг workflow — падающим.

## Локальный запуск

```bash
./gradlew clean test
python3 scripts/collect_metrics.py --min-success-rate 90 --max-flaky-rate 10 --min-coverage 50
python3 scripts/prepare_allure_results.py
./gradlew allureReport
```
