package com.example.elements;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.enabled;

/** Обёртка над кнопкой или ссылкой-кнопкой. */
public class Button extends BaseElement {

    public Button(SelenideElement root) {
        super(root);
    }

    public void click() {
        root().shouldBe(enabled).click();
    }

    public String label() {
        return root().getText();
    }
}
