package com.example.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.checked;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class CheckboxesPage extends BasePage<CheckboxesPage> {

    private final ElementsCollection checkboxes = $$("#checkboxes input[type='checkbox']");

    @Override
    protected void load() {
        open(BASE_URL + "/checkboxes");
    }

    @Override
    public void isLoaded() {
        checkboxes.first().shouldBe(visible);
    }

    @Step("Переключение чекбокса с индексом {index}")
    public CheckboxesPage toggleCheckbox(int index) {
        checkboxes.get(index).click();
        return this;
    }

    @Step("Проверка состояния чекбокса с индексом {index}, ожидается: {expected}")
    public CheckboxesPage verifyCheckboxState(int index, boolean expected) {
        SelenideElement checkbox = checkboxes.get(index);
        if (expected) {
            checkbox.shouldBe(checked);
        } else {
            checkbox.shouldNotBe(checked);
        }
        return this;
    }

    @Step("Получение количества чекбоксов")
    public int getCheckboxCount() {
        return checkboxes.size();
    }
}