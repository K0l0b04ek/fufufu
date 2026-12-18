package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.pages.AddRemoveElementsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Epic("The Internet UI")
@Feature("Add/Remove")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты Add/Remove Elements")
class AddRemoveElementsTest extends BaseTest {

    @ParameterizedTest(name = "Добавление {0} элементов")
    @ValueSource(ints = {1, 3, 5})
    @DisplayName("Добавление элементов увеличивает их количество")
    void addElements(int count) {
        new AddRemoveElementsPage()
                .get()
                .addElements(count)
                .verifyElementCount(count);
    }

    @Tag(Tags.SMOKE)
    @Test
    @DisplayName("Удаление одного элемента уменьшает количество на 1")
    void deleteSingleElement() {
        new AddRemoveElementsPage()
                .get()
                .addElements(3)
                .deleteElement(0)
                .verifyElementCount(2);
    }

    @Test
    @DisplayName("Удаление всех элементов оставляет пустой список")
    void deleteAllElements() {
        new AddRemoveElementsPage()
                .get()
                .addElements(4)
                .deleteAllElements()
                .verifyElementCount(0);
    }
}
