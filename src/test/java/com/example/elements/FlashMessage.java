package com.example.elements;

import com.codeborne.selenide.SelenideElement;

import com.codeborne.selenide.Condition;
import static com.codeborne.selenide.Condition.visible;

/** Обёртка над баннером с сообщением (#flash). */
public class FlashMessage extends BaseElement {

    public FlashMessage(SelenideElement root) {
        super(root);
    }

    public String text() {
        return root().shouldBe(visible).getText();
    }

    public void shouldContain(String expected) {
        root().shouldHave(Condition.text(expected));
    }
}
