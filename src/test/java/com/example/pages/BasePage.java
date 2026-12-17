package com.example.pages;

import com.codeborne.selenide.SelenideElement;
import com.example.core.LoadablePage;

import static com.codeborne.selenide.Selenide.$;

/**
 * Базовый класс для всех Page Object.
 * Локаторы — только CSS-селекторы.
 * Поля приватные, поведение публичное (высокая инкапсуляция).
 */
public abstract class BasePage<T extends BasePage<T>> extends LoadablePage<T> {

    protected static final String BASE_URL = "https://the-internet.herokuapp.com";

    @Override
    protected SelenideElement rootElement() {
        return $("body");
    }

    @Override
    protected void load() {
        // переопределяется в наследниках при необходимости
    }
}