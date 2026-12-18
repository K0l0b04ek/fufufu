package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.pages.JsAlertsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@Epic("The Internet UI")
@Feature("JS Alerts")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты JavaScript Alerts")
class JsAlertsTest extends BaseTest {

    @Tag(Tags.SMOKE)
    @Test
    @DisplayName("Alert: принятие отображает сообщение об успехе")
    void acceptAlert() {
        new JsAlertsPage()
                .get()
                .acceptAlert()
                .verifyResult("You successfully clicked an alert");
    }

    @Nested
    @DisplayName("Confirm")
    class ConfirmDialog {

        @Test
        @DisplayName("Принятие: результат «You clicked: Ok»")
        void acceptConfirm() {
            new JsAlertsPage()
                    .get()
                    .acceptConfirm()
                    .verifyResult("You clicked: Ok");
        }

        @Test
        @DisplayName("Отклонение: результат «You clicked: Cancel»")
        void dismissConfirm() {
            new JsAlertsPage()
                    .get()
                    .dismissConfirm()
                    .verifyResult("You clicked: Cancel");
        }
    }

    @Nested
    @DisplayName("Prompt")
    class PromptDialog {

        @ParameterizedTest(name = "Ввод текста: {0}")
        @MethodSource("com.example.data.TestDataProvider#promptInputs")
        @DisplayName("Введённый текст отображается в результате")
        void fillPrompt(String input) {
            new JsAlertsPage()
                    .get()
                    .fillPrompt(input)
                    .verifyResult("You entered: " + input);
        }

        @Test
        @DisplayName("Отклонение: результат «You entered: null»")
        void dismissPrompt() {
            new JsAlertsPage()
                    .get()
                    .dismissPrompt()
                    .verifyResult("You entered: null");
        }
    }
}
