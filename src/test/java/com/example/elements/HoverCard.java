package com.example.elements;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;

/** Карточка пользователя на странице Hovers: подпись появляется при наведении. */
public class HoverCard extends BaseElement {

    private static final String CAPTION_CSS = ".figcaption h5";
    private static final String PROFILE_LINK_CSS = ".figcaption a";

    public HoverCard(SelenideElement root) {
        super(root);
    }

    public void hover() {
        root().hover();
    }

    public void shouldHaveCaption(String expected) {
        root().$(CAPTION_CSS).shouldBe(visible).shouldHave(Condition.exactText(expected));
    }

    public void openProfile() {
        root().$(PROFILE_LINK_CSS).shouldBe(visible).click();
    }

    public void shouldHideCaption() {
        root().$(CAPTION_CSS).shouldNotBe(visible);
    }
}
