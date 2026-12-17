plugins {
    java
    id("io.qameta.allure") version "4.3.0"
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
    useJUnitPlatform()

    // Настройки Selenide
    systemProperty("selenide.browser", "chrome")
    systemProperty("selenide.headless", "true")
    systemProperty("selenide.timeout", "10000")

    // Для стабильности UI-тестов
    maxParallelForks = 1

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