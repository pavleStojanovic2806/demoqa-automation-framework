package com.demoqa.frontend.pages;

import com.demoqa.config.ConfigManager;
import com.demoqa.frontend.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class UploadDownloadPage extends BasePage {

    private static final By UPLOAD_INPUT = By.id("uploadFile");
    private static final By UPLOADED_FILE_PATH = By.id("uploadedFilePath");
    private static final By DOWNLOAD_BUTTON = By.id("downloadButton");

    private boolean isDownloadComplete(Path expectedFile) {
        try {
            return Files.isRegularFile(expectedFile)
                    && Files.size(expectedFile) > 0
                    && !Files.exists(Path.of(
                    expectedFile.toString() + ".crdownload"))
                    && !Files.exists(Path.of(
                    expectedFile.toString() + ".part"));

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public UploadDownloadPage(WebDriver driver) {
        super(driver);
    }

    public UploadDownloadPage open() {
        driver.get(ConfigManager.get("base.url") + "/upload-download");

        waitForVisible(UPLOAD_INPUT);
        return this;
    }

    public void uploadFile(Path file) {
        Path absolutePath = file.toAbsolutePath().normalize();

        if (!Files.isRegularFile(absolutePath)) {
            throw new IllegalArgumentException("File does not exist: " + absolutePath);
        }

        driver.findElement(UPLOAD_INPUT).sendKeys(absolutePath.toString());
    }

    public String getUploadedFilePath() {
        return getText(UPLOADED_FILE_PATH);
    }

    public Path downloadFile() {
        Path downloadDirectory = Path.of(
                ConfigManager.get("download.directory")
        ).toAbsolutePath().normalize();

        Path expectedFile = downloadDirectory.resolve("sampleFile.jpeg");

        try {
            Files.deleteIfExists(expectedFile);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        click(DOWNLOAD_BUTTON);

        new WebDriverWait(driver, Duration.ofSeconds(
                ConfigManager.getInt("explicit.wait.seconds")))
                .until(d -> isDownloadComplete(expectedFile));

        return expectedFile;
    }
}
