package com.example.core;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;

/**
 * Паттерн LoadableComponent: инкапсулирует загрузку страницы
 * и проверку её готовности.
 *
 * Логика get():
 *   1. Пытаемся проверить, загружена ли страница.
 *   2. Если проверка не прошла (AssertionError) — загружаем и проверяем снова.
 *   3. Если WebDriver ещё не создан (IllegalStateException) — сразу загружаем.
 */
public abstract class LoadablePage<T extends LoadablePage<T>> {

    protected abstract SelenideElement rootElement();

    protected abstract void load();

    @SuppressWarnings("unchecked")
    public T get() {
        try {
            isLoaded();
        } catch (AssertionError | IllegalStateException e) {
            load();
            isLoaded();
        }
        return (T) this;
    }

    public void isLoaded() {
        rootElement().shouldBe(visible);
    }
}