package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.pages.CheckboxesPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("The Internet UI")
@Feature("Checkboxes")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты чекбоксов")
class CheckboxesTest extends BaseTest {

    @Tag(Tags.SMOKE)
    @ParameterizedTest(name = "Переключить чекбокс {0}, ожидается состояние={1}")
    @MethodSource("com.example.data.TestDataProvider#checkboxStates")
    @DisplayName("Переключение чекбокса и проверка состояния")
    void toggleCheckboxAndVerify(int index, boolean expectedAfterToggle) {
        CheckboxesPage page = new CheckboxesPage()
                .get()
                .toggleCheckbox(index)
                .verifyCheckboxState(index, expectedAfterToggle);

        assertAll(
                () -> assertEquals(2, page.getCheckboxCount()),
                () -> page.verifyCheckboxState(index, expectedAfterToggle)
        );
    }
}