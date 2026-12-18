package com.example.elements;

import com.codeborne.selenide.SelenideElement;

import com.codeborne.selenide.Condition;
import static com.codeborne.selenide.Condition.visible;

/** Обёртка над текстовым элементом (заголовок, абзац, результат операции). */
public class Label extends BaseElement {

    public Label(SelenideElement root) {
        super(root);
    }

    public String text() {
        return root().shouldBe(visible).getText();
    }

    public void shouldHaveText(String expected) {
        root().shouldBe(visible).shouldHave(Condition.text(expected));
    }
}
