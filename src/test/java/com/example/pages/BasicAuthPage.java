package com.example.pages;

import com.example.data.UserData;
import com.example.elements.Label;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Страница с Basic Auth. Учётные данные передаются в URL (user:pass@host),
 * это работает для навигации верхнего уровня в Chrome.
 */
public class BasicAuthPage extends BasePage<BasicAuthPage> {

    private final UserData credentials;
    private final Label message = new Label($("div.example p"));

    public BasicAuthPage(UserData credentials) {
        this.credentials = credentials;
    }

    @Override
    protected void load() {
        String authority = credentials.username() + ":" + credentials.password() + "@";
        open(BASE_URL.replace("https://", "https://" + authority) + "/basic_auth");
    }

    @Override
    public void isLoaded() {
        message.shouldBeVisible();
    }

    @Step("Получение текста страницы после авторизации")
    public String getMessage() {
        return message.text();
    }

    @Step("Проверка текста страницы: {expected}")
    public BasicAuthPage verifyMessage(String expected) {
        message.shouldHaveText(expected);
        return this;
    }
}
