package com.example.pages;

import com.codeborne.selenide.ElementsCollection;
import com.example.elements.HoverCard;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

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

    @Step("Переход в профиль по ссылке View profile карточки {index}")
    public HoversPage openProfile(int index) {
        card(index).hover();
        card(index).openProfile();
        return this;
    }

    @Step("Проверка, что открылась страница профиля пользователя {userId}")
    public HoversPage verifyProfilePageOpened(int userId) {
        webdriver().shouldHave(urlContaining("/users/" + userId));
        $("body").shouldNotHave(text("Not Found"));
        return this;
    }
}
