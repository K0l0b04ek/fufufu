package com.example.pages;

import com.example.elements.Button;
import com.example.elements.FlashMessage;
import com.example.elements.TextInput;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Page Object страницы логина.
 * Работает с компонентами-обёртками, а не с «сырыми» SelenideElement.
 */
public class LoginPage extends BasePage<LoginPage> {

    private final TextInput usernameInput = new TextInput($("#username"));
    private final TextInput passwordInput = new TextInput($("#password"));
    private final Button loginButton = new Button($("button[type='submit']"));
    private final FlashMessage flashMessage = new FlashMessage($("#flash"));

    @Override
    protected void load() {
        open(BASE_URL + "/login");
    }

    @Override
    public void isLoaded() {
        usernameInput.shouldBeVisible();
    }

    @Step("Ввод имени пользователя: {username}")
    public LoginPage enterUsername(String username) {
        usernameInput.type(username);
        return this;
    }

    @Step("Ввод пароля")
    public LoginPage enterPassword(String password) {
        passwordInput.type(password);
        return this;
    }

    @Step("Нажатие кнопки входа")
    public SecureAreaPage clickLogin() {
        loginButton.click();
        return new SecureAreaPage();
    }

    @Step("Нажатие кнопки входа (ожидается ошибка)")
    public LoginPage clickLoginExpectingError() {
        loginButton.click();
        return this;
    }

    @Step("Получение flash-сообщения")
    public String getFlashMessage() {
        return flashMessage.text();
    }

    @Step("Проверка, что flash-сообщение содержит: {expectedText}")
    public LoginPage verifyFlashMessageContains(String expectedText) {
        flashMessage.shouldContain(expectedText);
        return this;
    }

    // Chain of Invocations
    @Step("Вход с логином и паролем")
    public SecureAreaPage loginAs(String username, String password) {
        return enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }
}
