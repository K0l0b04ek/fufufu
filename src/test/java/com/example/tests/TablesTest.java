package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.pages.TablesPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("The Internet UI")
@Feature("Tables")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты Tables")
class TablesTest extends BaseTest {

    @Nested
    @DisplayName("Сортировка по колонке Due")
    class Sorting {

        @Test
        @DisplayName("Первый клик сортирует по возрастанию")
        void sortAscending() {
            List<Double> due = new TablesPage()
                    .get()
                    .sortByDue()
                    .getDueAmounts();

            List<Double> expected = due.stream().sorted().toList();
            assertEquals(expected, due);
        }

        @Test
        @DisplayName("Второй клик сортирует по убыванию")
        void sortDescending() {
            List<Double> due = new TablesPage()
                    .get()
                    .sortByDue()
                    .sortByDue()
                    .getDueAmounts();

            List<Double> expected = due.stream().sorted(Collections.reverseOrder()).toList();
            assertEquals(expected, due);
        }
    }

    @Nested
    @DisplayName("Поиск данных в таблице")
    class Lookup {

        @ParameterizedTest(name = "Фамилия {0} → email {1}")
        @MethodSource("com.example.data.TestDataProvider#tableEmails")
        @DisplayName("Email определяется по фамилии")
        void emailByLastName(String lastName, String expectedEmail) {
            String email = new TablesPage()
                    .get()
                    .getEmailByLastName(lastName);

            assertEquals(expectedEmail, email);
        }
    }
}
