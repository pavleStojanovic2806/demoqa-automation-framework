package com.demoqa.frontend.tests;

import com.demoqa.config.ConfigManager;
import com.demoqa.frontend.core.BaseUiTest;
import com.demoqa.frontend.pages.UploadDownloadPage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class UploadDownloadTest extends BaseUiTest {

    private UploadDownloadPage page;
    private static final Logger LOGGER = LoggerFactory.getLogger(UploadDownloadTest.class);

    @BeforeMethod
    public void openPage() {
        page = new UploadDownloadPage(getDriver()).open();
    }

    @Test(description = "UD-01: Upload valid TXT file")
    public void shouldUploadFile() {
        Path file = Path.of(
                "src", "test", "resources",
                "files", "test-upload.txt"
        );

        page.uploadFile(file);

        Assert.assertTrue(
                page.getUploadedFilePath().endsWith(file.getFileName().toString()),
                "Selected file name should be displayed"
        );
    }

    @Test(description = "UD-02: Download JPEG file")
    public void shouldDownloadFile() throws IOException {
        Path downloadedFile = page.downloadFile();

        Assert.assertTrue(
                Files.isRegularFile(downloadedFile),
                "Downloaded file should exist"
        );

        byte[] content = Files.readAllBytes(downloadedFile);

        Assert.assertTrue(
                content.length > 3,
                "Downloaded file should not be empty"
        );

        Assert.assertEquals(content[0] & 0xFF, 0xFF);
        Assert.assertEquals(content[1] & 0xFF, 0xD8);
        Assert.assertEquals(content[2] & 0xFF, 0xFF);
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupDownloadedFiles() throws IOException {

        Path downloadDirectory = Path.of(
                ConfigManager.get("download.directory")
        ).toAbsolutePath().normalize();

        String[] fileNames = {
                "sampleFile.jpeg",
                "sampleFile.jpeg.crdownload",
                "sampleFile.jpeg.part"
        };

        for (String fileName : fileNames) {

            Path file = downloadDirectory.resolve(fileName);

            if (Files.deleteIfExists(file)) {
                LOGGER.debug("Deleted test file: {}", file);
            }
        }
    }
}