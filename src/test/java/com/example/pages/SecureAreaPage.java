package com.example.pages;

import com.example.elements.Button;
import com.example.elements.FlashMessage;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;

public class SecureAreaPage extends BasePage<SecureAreaPage> {

    private final FlashMessage flashMessage = new FlashMessage($("#flash"));
    private final Button logoutButton = new Button($("a[href='/logout']"));

    @Override
    public void isLoaded() {
        logoutButton.shouldBeVisible();
    }

    @Step("Получение flash-сообщения защищённой зоны")
    public String getFlashMessage() {
        return flashMessage.text();
    }

    @Step("Проверка сообщения об успешном входе")
    public SecureAreaPage verifyLoginSuccess() {
        flashMessage.shouldContain("You logged into a secure area!");
        return this;
    }

    @Step("Нажатие кнопки выхода")
    public LoginPage logout() {
        logoutButton.click();
        return new LoginPage();
    }
}
