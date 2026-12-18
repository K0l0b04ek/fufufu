package com.example.data;

import static java.util.Objects.requireNonNull;

/**
 * Value Object: неизменяемые учётные данные. Равенство по значению даёт record,
 * корректность проверяется при создании, пароль не попадает в логи.
 */
public record UserData(String username, String password) {

    public UserData {
        requireNonNull(username, "username");
        requireNonNull(password, "password");
    }

    public static UserData validUser() { return new UserData("tomsmith", "SuperSecretPassword!"); }
    public static UserData basicAuthUser() { return new UserData("admin", "admin"); }
    public static UserData invalidUser() { return new UserData("invalid", "wrong"); }

    @Override
    public String toString() {
        return "UserData[username=" + username + ", password=***]";
    }
}