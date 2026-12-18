package com.example.pages;

import com.codeborne.selenide.ElementsCollection;
import com.example.elements.Button;
import io.qameta.allure.Step;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class AddRemoveElementsPage extends BasePage<AddRemoveElementsPage> {

    private final Button addButton = new Button($("button[onclick='addElement()']"));
    private final ElementsCollection deleteButtons = $$("#elements button.added-manually");

    @Override
    protected void load() {
        open(BASE_URL + "/add_remove_elements/");
    }

    @Override
    public void isLoaded() {
        addButton.shouldBeVisible();
    }

    @Step("Добавление элементов: {count}")
    public AddRemoveElementsPage addElements(int count) {
        for (int i = 0; i < count; i++) {
            addButton.click();
        }
        return this;
    }

    @Step("Удаление элемента с индексом {index}")
    public AddRemoveElementsPage deleteElement(int index) {
        new Button(deleteButtons.get(index)).click();
        return this;
    }

    @Step("Удаление всех добавленных элементов")
    public AddRemoveElementsPage deleteAllElements() {
        while (deleteButtons.size() > 0) {
            deleteElement(0);
        }
        return this;
    }

    @Step("Проверка количества кнопок Delete: {expected}")
    public AddRemoveElementsPage verifyElementCount(int expected) {
        deleteButtons.shouldHave(size(expected));
        return this;
    }
}
