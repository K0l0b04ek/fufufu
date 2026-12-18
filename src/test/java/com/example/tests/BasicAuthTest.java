package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.data.UserData;
import com.example.pages.BasicAuthPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("The Internet UI")
@Feature("Basic Auth")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты Basic Auth")
class BasicAuthTest extends BaseTest {

    @Tag(Tags.SMOKE)
    @Test
    @DisplayName("Успешная авторизация с корректными учётными данными")
    void successfulAuthorization() {
        new BasicAuthPage(UserData.basicAuthUser())
                .get()
                .verifyMessage("Congratulations! You must have the proper credentials.");
    }
}
