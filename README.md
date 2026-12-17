# The Internet — UI Automation Tests

[![UI Automation Tests](https://github.com/K0l0b04ek/fufufu/actions/workflows/ci.yml/badge.svg)](https://github.com/K0l0b04ek/fufufu/actions/workflows/ci.yml)

Автоматизированные UI-тесты учебного веб-приложения [The Internet](https://the-internet.herokuapp.com/). Проект предназначен для демонстрации подходов к UI test automation на Java: Page Object, повторно используемые компоненты, тестовые данные, проверки пользовательских сценариев и запуск тестов в CI.

## Технологический стек

| Технология | Назначение |
|---|---|
| Java 17 | Язык реализации тестов |
| Gradle Kotlin DSL | Сборка и управление зависимостями |
| Selenide 7.17.0 | Браузерная UI-автоматизация |
| JUnit 5.11.4 | Организация и запуск тестов |
| Allure 2.35.x | Отчёты о выполнении тестов |
| GitHub Actions | CI pipeline |
| Python 3 | Сбор метрик из Gradle JUnit XML и ведение истории запусков |

## Покрытие UI-сценариев

Текущая матрица покрытия находится в [`docs/coverage-matrix.md`](docs/coverage-matrix.md). По ней автоматизированы следующие сценарии:

| Раздел сайта | Сценарии |
|---|---|
| Login | Успешная авторизация, неверные учётные данные, выход из системы |
| Checkboxes | Изменение состояния checkbox |
| Dropdown | Выбор Option 1 и Option 2 |
| Dynamic Loading | Ожидание появления динамического элемента |

В матрице также перечислены примеры сценариев, которые пока не автоматизированы. Статус покрытия следует обновлять вместе с тестовым набором.

## Структура проекта

```text
.
├── .github/
│   └── workflows/
│       └── ci.yml              # GitHub Actions pipeline
├── docs/
│   └── coverage-matrix.md      # Матрица функционального покрытия
├── scripts/
│   └── collect_metrics.py      # Сбор метрик и история запусков
├── src/
│   └── test/                   # UI-тесты, Page Objects и тестовая инфраструктура
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew
```

## Архитектурные подходы

- **Page Object** — локаторы и действия страницы инкапсулируются в отдельных классах страниц.
- **Base Page / общая инфраструктура** — повторно используемое поведение выносится из конкретных тестов.
- **Test Data Provider / Value Object** — тестовые данные отделяются от логики сценариев.
- **JUnit 5** — используются жизненный цикл тестов, группировка и параметризация, проверки нескольких условий и динамические тесты там, где это оправдано.

Тесты должны описывать пользовательское поведение, а Page Objects — предоставлять понятные операции над страницей. Не следует помещать бизнес-проверки внутрь Page Objects.

## Запуск локально

Требования: JDK 17, Google Chrome и доступ к интернету.

Linux / macOS:

```bash
./gradlew clean test
```

Windows:

```bat
gradlew.bat clean test
```

Тесты настроены на Chrome в headless-режиме через Gradle. Для просмотра стандартного Gradle HTML-отчёта после выполнения:

```text
build/reports/tests/test/index.html
```

## Allure report

После выполнения тестов сгенерируйте Allure-отчёт:

```bash
./gradlew allureReport
```

В CI результаты тестов, Allure report и дополнительные отчёты сохраняются как GitHub Actions artifact. Откройте нужный workflow run и скачайте artifact `test-reports-*`.

## CI pipeline

Workflow расположен в `.github/workflows/ci.yml` и запускается:

- при push в `main`, `master` или `develop`;
- при создании или обновлении pull request;
- вручную через `workflow_dispatch`.

Pipeline выполняет следующие шаги:

1. Получает исходный код.
2. Устанавливает JDK 17 и настраивает Gradle.
3. Устанавливает Chrome.
4. Восстанавливает историю метрик и Allure из GitHub Actions cache.
5. Запускает UI-тесты.
6. Генерирует Allure report и переносит историю предыдущего отчёта.
7. Собирает метрики и публикует Markdown-сводку в GitHub Actions Job Summary.
8. Сохраняет историю для следующего запуска и загружает отчёты как artifact.

Результат тестов не скрывается: даже если тесты упали, шаги формирования отчётов и метрик выполняются, после чего workflow завершается с ошибкой.

## Метрики и история запусков

Скрипт `scripts/collect_metrics.py` читает Gradle JUnit XML из `build/test-results/test/` и формирует:

| Файл | Содержание |
|---|---|
| `summary.json` | Сводные метрики текущего запуска |
| `summary.md` | Читаемый Markdown-отчёт |
| `test-details.csv` | Статус и длительность каждого теста |
| `history.json` | История последних 20 запусков |
| `history.csv` | История запусков в табличном формате |

Собираемые показатели:

- общее количество тестов;
- passed, failed, errors и skipped;
- success rate среди выполненных (не skipped) тестов;
- общая и средняя длительность;
- пять самых медленных тестов;
- средний success rate по сохранённой истории;
- P95 суммарной длительности тестов по сохранённой истории (это не wall-clock длительность всего CI job).

История хранится в GitHub Actions cache отдельно для каждой ветки. Это удобно для учебного проекта, но cache не является долговременным хранилищем: GitHub может удалять неиспользуемые cache entries. Для постоянного аудита историю следует дополнительно сохранять как artifact или переносить в отдельное хранилище.

Метрики отражают результаты тестового набора, а не процент покрытия исходного кода приложения. Flaky rate отдельно не рассчитывается: для достоверной оценки flaky-тестов нужна повторная стратегия запуска и анализ разных исходов одного и того же теста.

## Где смотреть результаты

1. **GitHub Actions → конкретный запуск → Summary** — краткая таблица метрик и история.
2. **GitHub Actions → Artifacts → `test-reports-*`** — JUnit XML, Gradle HTML report, Allure report и файлы метрик.
3. **Локально** — `build/reports/metrics/` и `build/reports/tests/test/`.

## Примечание

Это UI automation project. API REST и JSON Schema contract tests не включены, поскольку основной объект проверки — пользовательские сценарии веб-интерфейса The Internet.
