package com.demoqa.frontend.core;

import com.demoqa.config.ConfigManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import org.slf4j.Logger;


public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final Logger LOGGER = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory(){
    }

    public static void createDriver() {
        if (DRIVER.get() != null) {
            throw new IllegalStateException(
                    "WebDriver already exists for this thread");
        }

        String browser = ConfigManager.get("browser");
        boolean headless = ConfigManager.getBoolean("headless");

        LOGGER.info("Initializing WebDriver: browser={}, headless={}",
                browser, headless);

        if (!browser.equalsIgnoreCase("chrome")) {
            throw new IllegalArgumentException(
                    "Unsupported browser: " + browser);
        }

        ChromeOptions options = new ChromeOptions();

        if (headless) {
            options.addArguments("--headless=new");
        }

        options.addArguments("--window-size=1920,1080");

        Path downloadDirectory = Path.of(
                ConfigManager.get("download.directory")
        ).toAbsolutePath().normalize();

        try {
            Files.createDirectories(downloadDirectory);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Cannot create download directory", e);
        }

        LOGGER.debug("Download directory: {}", downloadDirectory);

        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory",
                downloadDirectory.toString(),
                "download.prompt_for_download", false,
                "download.directory_upgrade", true
        ));

        WebDriver driver = new ChromeDriver(options);
        DRIVER.set(driver);

        try {
            driver.manage().timeouts()
                    .implicitlyWait(Duration.ZERO);

            driver.manage().timeouts()
                    .pageLoadTimeout(Duration.ofSeconds(
                            ConfigManager.getInt(
                                    "page.load.timeout.seconds")));

        } catch (RuntimeException e) {
            quitDriver();
            throw e;
        }

        LOGGER.info("WebDriver successfully initialized");
    }

        public static WebDriver getDriver() {

            WebDriver driver = DRIVER.get();

            if (driver == null) {
                throw new IllegalStateException("WebDriver has not been initialized");
            }

            return driver;
        }

    public static void quitDriver() {

        WebDriver driver = DRIVER.get();

        try {
            if (driver != null) {
                LOGGER.info("Closing WebDriver");

                driver.quit();

                LOGGER.info("WebDriver successfully closed");
            }
        } finally {
            DRIVER.remove();
        }
    }

    }
