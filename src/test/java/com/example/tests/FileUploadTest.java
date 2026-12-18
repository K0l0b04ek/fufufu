package com.example.tests;

import com.example.core.BaseTest;
import com.example.pages.FileUploadPage;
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

@Tag("ui")
@Timeout(value = 30, unit = TimeUnit.SECONDS)
@DisplayName("Тесты File Upload")
class FileUploadTest extends BaseTest {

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
