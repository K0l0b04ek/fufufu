package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.pages.HoversPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@Epic("The Internet UI")
@Feature("Hovers")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты Hovers")
class HoversTest extends BaseTest {

    @ParameterizedTest(name = "Наведение на карточку {0}: подпись «{1}»")
    @MethodSource("com.example.data.TestDataProvider#hoverCaptions")
    @DisplayName("При наведении появляется подпись пользователя")
    void captionAppearsOnHover(int index, String expectedCaption) {
        new HoversPage()
                .get()
                .hoverOverCard(index)
                .verifyCaption(index, expectedCaption);
    }

    @Test
    @DisplayName("Без наведения подпись скрыта")
    void captionHiddenWithoutHover() {
        new HoversPage()
                .get()
                .verifyCaptionHidden(0);
    }

    @Disabled("BUG-001: ссылка «View profile» ведёт на страницу Not Found. См. docs/known-issues.md")
    @Test
    @DisplayName("Ссылка View profile открывает профиль пользователя")
    void profileLinkOpensUserPage() {
        new HoversPage()
                .get()
                .openProfile(0)
                .verifyProfilePageOpened(1);
    }
}
