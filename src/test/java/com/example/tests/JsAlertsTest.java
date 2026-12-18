package com.example.tests;

import com.example.core.BaseTest;
import com.example.pages.JsAlertsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.concurrent.TimeUnit;

@Tag("ui")
@Timeout(value = 30, unit = TimeUnit.SECONDS)
@DisplayName("Тесты JavaScript Alerts")
class JsAlertsTest extends BaseTest {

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
