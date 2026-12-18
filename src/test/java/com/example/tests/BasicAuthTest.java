package com.example.tests;

import com.example.core.BaseTest;
import com.example.data.UserData;
import com.example.pages.BasicAuthPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

@Tag("ui")
@Timeout(value = 30, unit = TimeUnit.SECONDS)
@DisplayName("Тесты Basic Auth")
class BasicAuthTest extends BaseTest {

    @Test
    @DisplayName("Успешная авторизация с корректными учётными данными")
    void successfulAuthorization() {
        new BasicAuthPage(UserData.basicAuthUser())
                .get()
                .verifyMessage("Congratulations! You must have the proper credentials.");
    }
}
