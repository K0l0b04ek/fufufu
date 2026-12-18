plugins {
    java
    id("io.qameta.allure") version "4.3.0"
    // Повторный запуск упавших тестов (измерение flaky-тестов)
    id("org.gradle.test-retry") version "1.6.2"
}

group = "com.example"
version = "1.0.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("com.codeborne:selenide:7.17.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("io.qameta.allure:allure-selenide:2.35.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}


tasks.test {
    // Наборы запуска по тегам (см. com.example.core.Tags):
    //   ./gradlew test -Ptags=smoke
    //   ./gradlew test -Ptags="regression & !negative"
    //   ./gradlew test -PexcludeTags=negative
    useJUnitPlatform {
        project.findProperty("tags")?.toString()?.takeIf { it.isNotBlank() }?.let { includeTags(it) }
        project.findProperty("excludeTags")?.toString()?.takeIf { it.isNotBlank() }?.let { excludeTags(it) }
    }

    // Настройки Selenide
    systemProperty("selenide.browser", "chrome")
    systemProperty("selenide.headless", "true")
    systemProperty("selenide.timeout", "10000")

    // Для стабильности UI-тестов
    maxParallelForks = 1

    // Повторы только в CI (там переменная CI=true); локально тесты не перезапускаются.
    // Тест, прошедший с повтора, считается flaky: в отчёте это видно, сборка не падает.
    retry {
        maxRetries.set(if (System.getenv("CI") == "true") 2 else 0)
        maxFailures.set(10)
        failOnPassedAfterRetry.set(false)
    }

    // JUnit XML и HTML-отчёты
    reports {
        junitXml.required.set(true)
        html.required.set(true)
    }

    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat =
            org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStandardStreams = true
    }
}


allure {
    version = "2.35.1"
    adapter {
        allureJavaVersion.set("2.35.1")
        autoconfigure.set(true)
    }
}