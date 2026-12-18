package com.example.pages;

import com.example.elements.Button;
import com.example.elements.Label;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.confirm;
import static com.codeborne.selenide.Selenide.dismiss;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.prompt;

/** Страница JavaScript Alerts: работа с alert, confirm и prompt. */
public class JsAlertsPage extends BasePage<JsAlertsPage> {

    private static final String ALERT_TEXT = "I am a JS Alert";
    private static final String CONFIRM_TEXT = "I am a JS Confirm";
    private static final String PROMPT_TEXT = "I am a JS prompt";

    private final Button alertButton = new Button($("button[onclick='jsAlert()']"));
    private final Button confirmButton = new Button($("button[onclick='jsConfirm()']"));
    private final Button promptButton = new Button($("button[onclick='jsPrompt()']"));
    private final Label result = new Label($("#result"));

    @Override
    protected void load() {
        open(BASE_URL + "/javascript_alerts");
    }

    @Override
    public void isLoaded() {
        alertButton.shouldBeVisible();
    }

    @Step("JS Alert: открыть и принять")
    public JsAlertsPage acceptAlert() {
        alertButton.click();
        confirm(ALERT_TEXT);
        return this;
    }

    @Step("JS Confirm: открыть и принять (OK)")
    public JsAlertsPage acceptConfirm() {
        confirmButton.click();
        confirm(CONFIRM_TEXT);
        return this;
    }

    @Step("JS Confirm: открыть и отклонить (Cancel)")
    public JsAlertsPage dismissConfirm() {
        confirmButton.click();
        dismiss(CONFIRM_TEXT);
        return this;
    }

    @Step("JS Prompt: открыть и ввести текст «{input}»")
    public JsAlertsPage fillPrompt(String input) {
        promptButton.click();
        prompt(PROMPT_TEXT, input);
        return this;
    }

    @Step("JS Prompt: открыть и отклонить (Cancel)")
    public JsAlertsPage dismissPrompt() {
        promptButton.click();
        dismiss(PROMPT_TEXT);
        return this;
    }

    @Step("Получение текста результата")
    public String getResult() {
        return result.text();
    }

    @Step("Проверка результата: {expected}")
    public JsAlertsPage verifyResult(String expected) {
        result.shouldHaveText(expected);
        return this;
    }
}
