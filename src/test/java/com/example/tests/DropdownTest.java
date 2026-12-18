package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.pages.DropdownPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("The Internet UI")
@Feature("Dropdown")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты выпадающего списка")
class DropdownTest extends BaseTest {

    @Nested
    @DisplayName("Проверка выбора опций")
    class OptionSelection {

        @ParameterizedTest(name = "Выбор и проверка опции: {0}")
        @MethodSource("com.example.data.TestDataProvider#dropdownOptions")
        @DisplayName("Выбор опции и её проверка")
        void selectAndVerifyOption(String option) {
            DropdownPage page = new DropdownPage()
                    .get()
                    .selectOption(option)
                    .verifySelectedOption(option);

            assertEquals(option, page.getSelectedOption());
        }
    }
}