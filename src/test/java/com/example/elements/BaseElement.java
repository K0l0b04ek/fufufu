package com.example.elements;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;

/**
 * Паттерн Page Element (Wrapper): оборачивает {@link SelenideElement}
 * и открывает наружу только осмысленные для компонента операции.
 * Страницы и тесты не работают с «сырым» SelenideElement напрямую.
 */
public abstract class BaseElement {

    private final SelenideElement root;

    protected BaseElement(SelenideElement root) {
        this.root = root;
    }

    /** Доступ к корневому элементу только для наследников. */
    protected SelenideElement root() {
        return root;
    }

    public boolean isDisplayed() {
        return root.is(visible);
    }

    public void shouldBeVisible() {
        root.shouldBe(visible);
    }
}
