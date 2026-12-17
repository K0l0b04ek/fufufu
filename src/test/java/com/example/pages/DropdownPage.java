package com.example.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class DropdownPage extends BasePage<DropdownPage> {

    private final SelenideElement dropdown = $("#dropdown");

    @Override
    protected void load() {
        open(BASE_URL + "/dropdown");
    }

    @Override
    public void isLoaded() {
        dropdown.shouldBe(visible);
    }

    @Step("Выбор опции в выпадающем списке: {option}")
    public DropdownPage selectOption(String option) {
        dropdown.selectOption(option);
        return this;
    }

    @Step("Получение текущей выбранной опции")
    public String getSelectedOption() {
        return dropdown.getSelectedOption().getText();
    }

    @Step("Проверка, что выбрана опция: {expected}")
    public DropdownPage verifySelectedOption(String expected) {
        dropdown.getSelectedOption().shouldHave(text(expected));
        return this;
    }
}