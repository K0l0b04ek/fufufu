package com.example.pages;

import com.codeborne.selenide.ElementsCollection;
import com.example.elements.Checkbox;
import io.qameta.allure.Step;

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
        checkbox(0).shouldBeVisible();
    }

    private Checkbox checkbox(int index) {
        return new Checkbox(checkboxes.get(index));
    }

    @Step("Переключение чекбокса с индексом {index}")
    public CheckboxesPage toggleCheckbox(int index) {
        checkbox(index).toggle();
        return this;
    }

    @Step("Проверка состояния чекбокса с индексом {index}, ожидается: {expected}")
    public CheckboxesPage verifyCheckboxState(int index, boolean expected) {
        checkbox(index).shouldBeInState(expected);
        return this;
    }

    @Step("Получение количества чекбоксов")
    public int getCheckboxCount() {
        return checkboxes.size();
    }
}
