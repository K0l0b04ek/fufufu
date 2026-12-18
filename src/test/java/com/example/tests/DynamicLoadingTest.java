package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.pages.DynamicLoadingPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.Timeout;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("The Internet UI")
@Feature("Dynamic Loading")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты динамической загрузки")
class DynamicLoadingTest extends BaseTest {

    @TestFactory
    @DisplayName("Динамическая загрузка: проверка разных ожидаемых текстов")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    Collection<DynamicTest> dynamicLoadingWithDifferentExpectedTexts() {
        List<String> expectedTexts = List.of("Hello World!");

        return expectedTexts.stream()
                .map(expectedText -> DynamicTest.dynamicTest(
                        "Ожидаемый текст: " + expectedText,
                        () -> {
                            DynamicLoadingPage page = new DynamicLoadingPage()
                                    .get()
                                    .loadAndVerify(expectedText);

                            page.verifyFinishElementVisible();
                        }
                ))
                .toList();
    }
}