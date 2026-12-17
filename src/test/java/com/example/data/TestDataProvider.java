package com.example.data;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

/**
 * Провайдер тестовых данных: централизованное хранение
 * наборов данных для параметризованных тестов.
 */
public final class TestDataProvider {

    private TestDataProvider() {
    }

    public static Stream<Arguments> invalidLoginCredentials() {
        return Stream.of(
                Arguments.of("", "SuperSecretPassword!", "Your username is invalid!"),
                Arguments.of("tomsmith", "", "Your password is invalid!"),
                Arguments.of("wronguser", "wrongpass", "Your username is invalid!")
        );
    }

    public static Stream<Arguments> checkboxStates() {
        return Stream.of(
                Arguments.of(0, true),
                Arguments.of(1, false)
        );
    }

    public static Stream<Arguments> dropdownOptions() {
        return Stream.of(
                Arguments.of("Option 1"),
                Arguments.of("Option 2")
        );
    }
}