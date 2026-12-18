package com.example.tests;

import com.example.core.BaseTest;
import com.example.pages.HoversPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.concurrent.TimeUnit;

@Tag("ui")
@Timeout(value = 30, unit = TimeUnit.SECONDS)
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
}
