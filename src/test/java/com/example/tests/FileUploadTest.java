package com.example.tests;

import com.example.core.BaseTest;
import com.example.core.Tags;
import com.example.pages.FileUploadPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("The Internet UI")
@Feature("File Upload")
@Tag(Tags.UI)
@Tag(Tags.REGRESSION)
@DisplayName("Тесты File Upload")
class FileUploadTest extends BaseTest {

    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    @Test
    @DisplayName("Загрузка текстового файла")
    void uploadTextFile(@TempDir Path tempDir) throws IOException {
        Path file = Files.writeString(tempDir.resolve("report.txt"), "тестовое содержимое");

        FileUploadPage page = new FileUploadPage()
                .get()
                .uploadFile(file.toFile());

        assertAll(
                () -> page.verifyHeading("File Uploaded!"),
                () -> assertEquals("report.txt", page.getUploadedFileName())
        );
    }
}
