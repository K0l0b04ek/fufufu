package com.example.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class SecureAreaPage extends BasePage<SecureAreaPage> {

    private final SelenideElement flashMessage = $("#flash");
    private final SelenideElement logoutButton = $("a[href='/logout']");

    @Override
    public void isLoaded() {
        logoutButton.shouldBe(visible);
    }

    @Step("Получение flash-сообщения защищённой зоны")
    public String getFlashMessage() {
        return flashMessage.getText();
    }

    @Step("Проверка сообщения об успешном входе")
    public SecureAreaPage verifyLoginSuccess() {
        flashMessage.shouldHave(text("You logged into a secure area!"));
        return this;
    }

    @Step("Нажатие кнопки выхода")
    public LoginPage logout() {
        logoutButton.click();
        return new LoginPage();
    }
}