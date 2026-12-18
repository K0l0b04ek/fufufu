package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.data.TestDataProvider;
import com.example.data.UserData;
import com.example.pages.LoginPage;
import com.example.pages.SecureAreaPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("The Internet UI")
@Feature("Login")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты логина")
class LoginTest extends BaseTest {

    @Tag(Tags.SMOKE)
    @Test
    @DisplayName("Вход с валидными данными успешен")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void loginWithValidCredentials() {
        UserData user = UserData.validUser();

        SecureAreaPage securePage = new LoginPage()
                .get()
                .loginAs(user.username(), user.password());

        assertAll(
                () -> assertTrue(securePage.getFlashMessage().contains("You logged into a secure area!")),
                () -> securePage.verifyLoginSuccess()
        );
    }

    @Tag(Tags.NEGATIVE)
    @Test
    @DisplayName("Вход с невалидными данными завершается ошибкой")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void loginWithInvalidCredentials() {
        UserData user = UserData.invalidUser();

        LoginPage loginPage = new LoginPage()
                .get()
                .enterUsername(user.username())
                .enterPassword(user.password())
                .clickLoginExpectingError();

        assertAll(
                () -> assertTrue(loginPage.getFlashMessage().contains("Your username is invalid!")),
                () -> loginPage.verifyFlashMessageContains("Your username is invalid!")
        );
    }

    @Tag(Tags.NEGATIVE)
    @ParameterizedTest(name = "Невалидный вход: логин=\"{0}\", пароль=\"{1}\", ожидание=\"{2}\"")
    @MethodSource("com.example.data.TestDataProvider#invalidLoginCredentials")
    @DisplayName("Параметризованные сценарии невалидного входа")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void loginWithVariousInvalidCredentials(String username, String password, String expectedMessage) {
        LoginPage loginPage = new LoginPage()
                .get()
                .enterUsername(username)
                .enterPassword(password)
                .clickLoginExpectingError();

        assertTrue(loginPage.getFlashMessage().contains(expectedMessage));
    }
}