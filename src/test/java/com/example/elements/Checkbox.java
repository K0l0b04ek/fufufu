package com.example.elements;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.checked;
import static com.codeborne.selenide.Condition.not;

/** Обёртка над чекбоксом: состояние скрыто за понятными методами. */
public class Checkbox extends BaseElement {

    public Checkbox(SelenideElement root) {
        super(root);
    }

    public void toggle() {
        root().click();
    }

    public void check() {
        if (!isChecked()) {
            toggle();
        }
    }

    public void uncheck() {
        if (isChecked()) {
            toggle();
        }
    }

    public boolean isChecked() {
        return root().isSelected();
    }

    /** Ожидает, что чекбокс окажется в нужном состоянии (с ожиданием Selenide). */
    public void shouldBeInState(boolean expected) {
        root().should(expected ? checked : not(checked));
    }
}
