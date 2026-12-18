package com.example.elements;

import com.codeborne.selenide.SelenideElement;

/** Обёртка над текстовым полем. */
public class TextInput extends BaseElement {

    public TextInput(SelenideElement root) {
        super(root);
    }

    /** Очищает поле и вводит значение; пустая строка оставляет поле пустым. */
    public void type(String value) {
        root().setValue(value);
    }

    public String value() {
        return root().getValue();
    }
}
