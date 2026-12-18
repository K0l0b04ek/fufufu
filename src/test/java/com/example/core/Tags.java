package com.example.core;

/**
 * Имена тегов JUnit в одном месте: константы нельзя написать с опечаткой,
 * а набор запуска задаётся через Gradle: ./gradlew test -Ptags=smoke
 */
public final class Tags {

    /** Все UI-тесты. */
    public static final String UI = "ui";
    /** Быстрый набор критичных сценариев: проверка «система жива». */
    public static final String SMOKE = "smoke";
    /** Полный регрессионный набор: включает все тесты, в том числе smoke. */
    public static final String REGRESSION = "regression";
    /** Негативные сценарии: неверные данные, отмена действий. */
    public static final String NEGATIVE = "negative";

    private Tags() {
    }
}
