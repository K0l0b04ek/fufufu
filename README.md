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
├── allure/
│   └── categories.json         # Категории падений для Allure
├── docs/
│   ├── coverage-matrix.md      # Матрица функционального покрытия
│   └── quality-metrics.md      # Описание метрик покрытия и стабильности
├── scripts/
│   ├── collect_metrics.py      # Метрики покрытия и стабильности, quality gate
│   └── prepare_allure_results.py  # Environment/Executor/Categories/history для Allure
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

## Теги и наборы запуска

Теги описаны в `com.example.core.Tags` (константы, чтобы не ошибиться в названии):

| Тег | Что входит |
|---|---|
| `ui` | все UI-тесты |
| `regression` | полный набор: все тестовые классы |
| `smoke` | быстрый набор критичных сценариев (валидный логин, Basic Auth, удаление элемента, JS Alert, чекбокс) |
| `negative` | негативные сценарии (неверный логин) |

Запуск наборов:

```bash
./gradlew test -Ptags=smoke                      # только smoke
./gradlew test -Ptags=regression                 # полный регресс
./gradlew test -Ptags="regression & !negative"   # регресс без негативных
./gradlew test -Ptags="smoke | negative"         # smoke или negative
./gradlew test -PexcludeTags=negative            # исключить тег

./gradlew test --tests "com.example.tests.LoginTest"        # один класс
./gradlew test --tests "com.example.tests.*"                # пакет
./gradlew test --tests "*LoginTest.loginWithValidCredentials"  # один метод
```

В CI набор можно выбрать при ручном запуске: Actions → The Internet Automation Tests → Run workflow → поле `tags`. Пустое поле означает все тесты. Теги также видны в Allure у каждого теста.

### Таймауты

Глобальные таймауты заданы в `src/test/resources/junit-platform.properties`: 45 секунд на тест, 30 секунд на lifecycle-методы (`@BeforeAll`, `@AfterEach` и т. п.). Аннотация `@Timeout` на классе или методе переопределяет их: например, `FileUploadTest` разрешает 60 секунд, а `LoginTest` ограничивает тесты 30 секундами. К динамическим тестам (`@TestFactory`) таймауты JUnit не применяются.

### Отключённые тесты

Тест, заблокированный известным дефектом, помечается `@Disabled("BUG-NNN: ...")`. Список дефектов и шаблон баг-репорта — в [`docs/known-issues.md`](docs/known-issues.md). Такие тесты попадают в отчёты как skipped и не учитываются в success rate.

## Allure-дашборд

После тестов отчёт собирается командой:

```bash
python3 scripts/collect_metrics.py            # метрики (нужны для виджета Environment)
python3 scripts/prepare_allure_results.py     # environment, executor, categories, история
./gradlew allureReport
```

Готовый отчёт лежит в `build/reports/allure-report/allureReport/`. Открывать `index.html` через `file://` нельзя (браузер блокирует загрузку данных), поэтому смотрите отчёт из CI на GitHub Pages либо локально: `./gradlew allureServe`.

В CI дашборд публикуется на GitHub Pages: `https://<owner>.github.io/<repo>/` (ссылка есть в Job Summary).
**Один раз включите:** Settings → Pages → Source: **GitHub Actions**. Если деплой отклоняется правилами environment, добавьте `main` в Settings → Environments → `github-pages` → Deployment branches.

Что показывает дашборд:

| Виджет / вкладка | Источник |
|---|---|
| Overview: статусы, Trend, Duration, Retries | результаты + `history/` из прошлых запусков |
| Behaviors | аннотации `@Epic("The Internet UI")` и `@Feature(...)` на тестовых классах |
| Categories | `allure/categories.json`: таймауты, «элемент не найден», дефекты продукта, дефекты тестов |
| Environment | браузер, ветка, коммит, функциональное покрытие, success rate, число flaky |
| Executors | ссылка на конкретный запуск в GitHub Actions |
| Graph / Timeline | стандартные виджеты Allure |

## CI pipeline

Workflow `.github/workflows/ci.yml` запускается при push в `main`/`master`/`develop`, на pull request, вручную и **каждую ночь (03:00 UTC)** — ночные прогоны накапливают историю стабильности.

1. Получает код, ставит JDK 17, Gradle и Chrome.
2. Восстанавливает историю метрик и Allure из GitHub Actions cache.
3. Запускает UI-тесты. В CI упавшие тесты перезапускаются до 2 раз (`org.gradle.test-retry`); тест, прошедший с повтора, считается **flaky**.
4. `scripts/collect_metrics.py` считает метрики покрытия и стабильности и проверяет quality gate.
5. `scripts/prepare_allure_results.py` добавляет в результаты Environment, Executor, Categories и историю.
6. `./gradlew allureReport` строит отчёт; история сохраняется для следующего запуска.
7. Метрики попадают в Job Summary, всё загружается как artifact `test-reports-*`.
8. На ветке по умолчанию отчёт публикуется на GitHub Pages отдельным job `deploy-report` (даже если тесты упали).

Результат тестов не скрывается: шаги отчётов выполняются всегда, после чего workflow завершается ошибкой, если упали тесты или не прошёл quality gate.

## Метрики покрытия и стабильности

Подробности и формулы — в [`docs/quality-metrics.md`](docs/quality-metrics.md). Кратко:

| Метрика | Как считается |
|---|---|
| Функциональное покрытие | автоматизированные сценарии / все сценарии в `docs/coverage-matrix.md` |
| Success rate | (passed + flaky) / выполненные |
| Первая попытка (stability) | passed без повторов / выполненные |
| Flaky rate | прошли только с повтора / выполненные |
| Нестабильные тесты | доля прогонов, где тест упал или потребовал повтор (последние 20 запусков) |

Пороги quality gate задаются в `ci.yml`: success rate ≥ 90%, flaky rate ≤ 10%, функциональное покрытие ≥ 50%.

Локально метрики и отчёты находятся в `build/reports/metrics/` (`summary.md`, `summary.json`, `test-details.csv`, `history.csv`).

Важно: это функциональное покрытие по матрице, а не покрытие кода приложения; для сайта, который тестируется снаружи, покрытие кода неприменимо. История хранится в GitHub Actions cache, который GitHub может очистить; для долговременного хранения используйте artifact.

## Где смотреть результаты

1. **Allure-дашборд на GitHub Pages** — основной отчёт с трендами.
2. **GitHub Actions → запуск → Summary** — таблицы покрытия и стабильности.
3. **GitHub Actions → Artifacts → `test-reports-*`** — JUnit XML, Gradle HTML, Allure, метрики.
4. **Локально** — `build/reports/metrics/`, `build/reports/tests/test/`.

## Примечание

Это UI automation project. API REST и JSON Schema contract tests не включены, поскольку основной объект проверки — пользовательские сценарии веб-интерфейса The Internet.
