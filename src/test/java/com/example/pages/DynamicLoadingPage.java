package com.example.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Page Object страницы динамической загрузки (пример 2:
 * элемент скрыт и появляется с задержкой).
 */
public class DynamicLoadingPage extends BasePage<DynamicLoadingPage> {

    private final SelenideElement startButton = $("#start button");
    private final SelenideElement finishText = $("#finish h4");

    @Override
    protected void load() {
        open(BASE_URL + "/dynamic_loading/2");
    }

    @Override
    public void isLoaded() {
        startButton.shouldBe(visible);
    }

    @Step("Нажатие кнопки Start")
    public DynamicLoadingPage startLoading() {
        startButton.click();
        return this;
    }

    @Step("Ожидание завершения загрузки и проверка текста: {expectedText}")
    public DynamicLoadingPage waitForCompletion(String expectedText) {
        finishText.shouldBe(visible).shouldHave(text(expectedText));
        return this;
    }

    // Chain of Invocations
    @Step("Полный сценарий динамической загрузки")
    public DynamicLoadingPage loadAndVerify(String expectedText) {
        return startLoading().waitForCompletion(expectedText);
    }

    @Step("Проверка, что элемент результата отображается")
    public DynamicLoadingPage verifyFinishElementVisible() {
        finishText.shouldBe(visible);
        return this;
    }
}