package com.example.elements;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.text;

/** Обёртка над нативным &lt;select&gt;. */
public class Dropdown extends BaseElement {

    public Dropdown(SelenideElement root) {
        super(root);
    }

    public void select(String optionText) {
        root().selectOption(optionText);
    }

    public String selectedText() {
        return root().getSelectedOptionText();
    }

    public void shouldHaveSelected(String expected) {
        root().getSelectedOption().shouldHave(text(expected));
    }
}
