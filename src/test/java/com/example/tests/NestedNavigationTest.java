package com.example.tests;

import com.example.core.BaseTest;
import com.example.data.UserData;
import com.example.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("ui")
@DisplayName("Тесты навигации и цепочки вызовов")
class NestedNavigationTest extends BaseTest {

    @Nested
    @DisplayName("Цикл: вход → защищённая зона → выход → возврат на логин")
    class LoginLogoutFlow {

        @Test
        @DisplayName("Полный цикл входа и выхода")
        void fullLoginLogoutCycle() {
            UserData user = UserData.validUser();

            LoginPage loginPage = new LoginPage()
                    .get()
                    .loginAs(user.username(), user.password())
                    .verifyLoginSuccess()
                    .logout();

            assertTrue(loginPage.getFlashMessage().contains("You logged out of the secure area!"));
        }
    }
}