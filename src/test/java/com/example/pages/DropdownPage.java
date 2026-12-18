package com.example.pages;

import com.example.elements.Dropdown;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class DropdownPage extends BasePage<DropdownPage> {

    private final Dropdown dropdown = new Dropdown($("#dropdown"));

    @Override
    protected void load() {
        open(BASE_URL + "/dropdown");
    }

    @Override
    public void isLoaded() {
        dropdown.shouldBeVisible();
    }

    @Step("Выбор опции в выпадающем списке: {option}")
    public DropdownPage selectOption(String option) {
        dropdown.select(option);
        return this;
    }

    @Step("Получение текущей выбранной опции")
    public String getSelectedOption() {
        return dropdown.selectedText();
    }

    @Step("Проверка, что выбрана опция: {expected}")
    public DropdownPage verifySelectedOption(String expected) {
        dropdown.shouldHaveSelected(expected);
        return this;
    }
}
