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

    public static Stream<Arguments> hoverCaptions() {
        return Stream.of(
                Arguments.of(0, "name: user1"),
                Arguments.of(1, "name: user2"),
                Arguments.of(2, "name: user3")
        );
    }

    public static Stream<Arguments> tableEmails() {
        return Stream.of(
                Arguments.of("Smith", "jsmith@gmail.com"),
                Arguments.of("Bach", "fbach@yahoo.com"),
                Arguments.of("Doe", "jdoe@hotmail.com"),
                Arguments.of("Conway", "tconway@earthlink.net")
        );
    }

    public static Stream<Arguments> promptInputs() {
        return Stream.of(
                Arguments.of("hello"),
                Arguments.of("12345"),
                Arguments.of("test value")
        );
    }
}
