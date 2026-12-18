package com.example.pages;

import com.example.elements.Button;
import com.example.elements.Label;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Page Object страницы динамической загрузки (пример 2:
 * элемент скрыт и появляется с задержкой).
 */
public class DynamicLoadingPage extends BasePage<DynamicLoadingPage> {

    private final Button startButton = new Button($("#start button"));
    private final Label finishText = new Label($("#finish h4"));

    @Override
    protected void load() {
        open(BASE_URL + "/dynamic_loading/2");
    }

    @Override
    public void isLoaded() {
        startButton.shouldBeVisible();
    }

    @Step("Нажатие кнопки Start")
    public DynamicLoadingPage startLoading() {
        startButton.click();
        return this;
    }

    @Step("Ожидание завершения загрузки и проверка текста: {expectedText}")
    public DynamicLoadingPage waitForCompletion(String expectedText) {
        finishText.shouldHaveText(expectedText);
        return this;
    }

    // Chain of Invocations
    @Step("Полный сценарий динамической загрузки")
    public DynamicLoadingPage loadAndVerify(String expectedText) {
        return startLoading().waitForCompletion(expectedText);
    }

    @Step("Проверка, что элемент результата отображается")
    public DynamicLoadingPage verifyFinishElementVisible() {
        finishText.shouldBeVisible();
        return this;
    }
}
