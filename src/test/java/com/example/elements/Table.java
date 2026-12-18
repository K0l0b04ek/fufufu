package com.example.elements;

import com.codeborne.selenide.SelenideElement;

import java.util.List;

import static com.codeborne.selenide.Condition.exactText;

/**
 * Обёртка над HTML-таблицей с заголовком (thead) и телом (tbody).
 * Колонки адресуются по тексту заголовка, строки — по значению в ключевой колонке.
 */
public class Table extends BaseElement {

    public Table(SelenideElement root) {
        super(root);
    }

    public void sortBy(String header) {
        root().$$("thead th").findBy(exactText(header)).click();
    }

    public List<String> column(String header) {
        return root().$$x(".//tbody/tr/td[" + columnIndex(header) + "]").texts();
    }

    /** Значение ячейки targetColumn в строке, где keyColumn равна keyValue. */
    public String cell(String keyColumn, String keyValue, String targetColumn) {
        String xpath = ".//tbody/tr[td[" + columnIndex(keyColumn) + "][normalize-space()='" + keyValue + "']]"
                + "/td[" + columnIndex(targetColumn) + "]";
        return root().$x(xpath).getText();
    }

    private int columnIndex(String header) {
        int index = root().$$("thead th").texts().indexOf(header);
        if (index < 0) {
            throw new IllegalArgumentException("Колонка не найдена: " + header);
        }
        return index + 1;
    }
}
