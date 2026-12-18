package com.example.data;

import com.example.core.ValueObject;

/**
 * Неизменяемый объект-значение с данными пользователя.
 * Фабричные методы создают предустановленные наборы данных.
 */
public record UserData(String username, String password) implements ValueObject {

    public static UserData validUser() {
        return new UserData("tomsmith", "SuperSecretPassword!");
    }

    /** Учётные данные для страницы Basic Auth. */
    public static UserData basicAuthUser() {
        return new UserData("admin", "admin");
    }

    public static UserData invalidUser() {
        return new UserData("invalid", "wrong");
    }
}