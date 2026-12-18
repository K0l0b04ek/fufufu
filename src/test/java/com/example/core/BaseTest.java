package com.example.core;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static com.codeborne.selenide.Selenide.closeWebDriver;

/**
 * Базовый класс тестов: единая настройка Selenide и слушателя Allure.
 */
public abstract class BaseTest {

    private static final String ALLURE_LISTENER = "AllureSelenide";

    @BeforeAll
    static void configureSelenide() {
        Configuration.baseUrl = "https://the-internet.herokuapp.com";
        Configuration.timeout = 10_000;
        Configuration.browserSize = "1920x1080";
        // headless не задаём: его определяет selenide.headless из build.gradle.kts,
        // поэтому локально можно запустить с -Dselenide.headless=false
    }

    @BeforeEach
    void startSession() {
        SelenideLogger.addListener(ALLURE_LISTENER,
                new AllureSelenide().screenshots(true).savePageSource(true));
    }

    @AfterEach
    void stopSession() {
        SelenideLogger.removeListener(ALLURE_LISTENER);
        closeWebDriver();
    }
}