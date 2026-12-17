package com.example.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Page Object страницы логина.
 * Все локаторы — CSS-селекторы, поля приватные.
 */
public class LoginPage extends BasePage<LoginPage> {

    private final SelenideElement usernameInput = $("#username");
    private final SelenideElement passwordInput = $("#password");
    private final SelenideElement loginButton = $("button[type='submit']");
    private final SelenideElement flashMessage = $("#flash");

    @Override
    protected void load() {
        open(BASE_URL + "/login");
    }

    @Override
    public void isLoaded() {
        usernameInput.shouldBe(visible);
    }

    @Step("Ввод имени пользователя: {username}")
    public LoginPage enterUsername(String username) {
        usernameInput.setValue(username);
        return this;
    }

    @Step("Ввод пароля")
    public LoginPage enterPassword(String password) {
        passwordInput.setValue(password);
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
        flashMessage.shouldBe(visible);
        return flashMessage.getText();
    }

    @Step("Проверка, что flash-сообщение содержит: {expectedText}")
    public LoginPage verifyFlashMessageContains(String expectedText) {
        flashMessage.shouldHave(text(expectedText));
        return this;
    }

    // Chain of Invocations: цепочка вызовов
    @Step("Вход с логином и паролем")
    public SecureAreaPage loginAs(String username, String password) {
        return enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }
}