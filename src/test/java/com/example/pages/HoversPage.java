package com.example.pages;

import com.codeborne.selenide.ElementsCollection;
import com.example.elements.HoverCard;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class HoversPage extends BasePage<HoversPage> {

    private final ElementsCollection cards = $$(".figure");

    @Override
    protected void load() {
        open(BASE_URL + "/hovers");
    }

    @Override
    public void isLoaded() {
        card(0).shouldBeVisible();
    }

    private HoverCard card(int index) {
        return new HoverCard(cards.get(index));
    }

    @Step("Наведение курсора на карточку {index}")
    public HoversPage hoverOverCard(int index) {
        card(index).hover();
        return this;
    }

    @Step("Проверка подписи карточки {index}: {expected}")
    public HoversPage verifyCaption(int index, String expected) {
        card(index).shouldHaveCaption(expected);
        return this;
    }

    @Step("Проверка, что подпись карточки {index} скрыта")
    public HoversPage verifyCaptionHidden(int index) {
        card(index).shouldHideCaption();
        return this;
    }
}
