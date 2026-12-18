package com.example.pages;

import com.example.elements.Table;
import io.qameta.allure.Step;

import java.util.List;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class TablesPage extends BasePage<TablesPage> {

    private static final String LAST_NAME = "Last Name";
    private static final String EMAIL = "Email";
    private static final String DUE = "Due";

    private final Table table = new Table($("#table1"));

    @Override
    protected void load() {
        open(BASE_URL + "/tables");
    }

    @Override
    public void isLoaded() {
        table.shouldBeVisible();
    }

    @Step("Сортировка таблицы по колонке Due")
    public TablesPage sortByDue() {
        table.sortBy(DUE);
        return this;
    }

    @Step("Получение значений колонки Due")
    public List<Double> getDueAmounts() {
        return table.column(DUE).stream()
                .map(value -> Double.parseDouble(value.replace("$", "")))
                .toList();
    }

    @Step("Получение email пользователя с фамилией {lastName}")
    public String getEmailByLastName(String lastName) {
        return table.cell(LAST_NAME, lastName, EMAIL);
    }
}
