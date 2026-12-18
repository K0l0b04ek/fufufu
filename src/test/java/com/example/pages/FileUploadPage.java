package com.example.pages;

import com.example.elements.Button;
import com.example.elements.FileInput;
import com.example.elements.Label;
import io.qameta.allure.Step;

import java.io.File;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class FileUploadPage extends BasePage<FileUploadPage> {

    private final FileInput fileInput = new FileInput($("#file-upload"));
    private final Button uploadButton = new Button($("#file-submit"));
    private final Label heading = new Label($("div.example h3"));
    private final Label uploadedFileName = new Label($("#uploaded-files"));

    @Override
    protected void load() {
        open(BASE_URL + "/upload");
    }

    @Override
    public void isLoaded() {
        uploadButton.shouldBeVisible();
    }

    @Step("Выбор файла: {file}")
    public FileUploadPage chooseFile(File file) {
        fileInput.upload(file);
        return this;
    }

    @Step("Нажатие кнопки Upload")
    public FileUploadPage submit() {
        uploadButton.click();
        return this;
    }

    // Chain of Invocations
    @Step("Загрузка файла {file}")
    public FileUploadPage uploadFile(File file) {
        return chooseFile(file).submit();
    }

    @Step("Проверка заголовка результата: {expected}")
    public FileUploadPage verifyHeading(String expected) {
        heading.shouldHaveText(expected);
        return this;
    }

    @Step("Получение имени загруженного файла")
    public String getUploadedFileName() {
        return uploadedFileName.text();
    }
}
