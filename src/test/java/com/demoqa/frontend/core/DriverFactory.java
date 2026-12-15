package com.demoqa.frontend.core;

import com.demoqa.config.ConfigManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;


public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final Logger LOGGER = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory(){
    }

    private static WebDriver createFirefoxDriver(
            boolean headless, Path downloadDirectory) {

        FirefoxOptions options = new FirefoxOptions();

        if (headless) {
            options.addArguments("-headless");
        }

        options.addArguments("--width=1920");
        options.addArguments("--height=1080");

        options.addPreference("browser.download.folderList", 2);

        options.addPreference(
                "browser.download.dir",
                downloadDirectory.toString()
        );

        options.addPreference(
                "browser.download.useDownloadDir", true
        );

        options.addPreference(
                "browser.helperApps.neverAsk.saveToDisk",
                "image/jpeg,application/octet-stream"
        );

        return new FirefoxDriver(options);
    }

    private static WebDriver createChromeDriver(
            boolean headless, Path downloadDirectory) {

        ChromeOptions options = new ChromeOptions();

        if (headless) {
            options.addArguments("--headless=new");
        }

        options.addArguments("--window-size=1920,1080");

        Map<String, Object> preferences = new HashMap<>();

        preferences.put(
                "download.default_directory",
                downloadDirectory.toString()
        );

        preferences.put("download.prompt_for_download", false);
        preferences.put("download.directory_upgrade", true);

        options.setExperimentalOption("prefs", preferences);

        return new ChromeDriver(options);
    }

    private static WebDriver createEdgeDriver(
            boolean headless, Path downloadDirectory) {

        EdgeOptions options = new EdgeOptions();

        if (headless) {
            options.addArguments("--headless=new");
        }

        options.addArguments("--window-size=1920,1080");

        Map<String, Object> preferences = new HashMap<>();

        preferences.put(
                "download.default_directory",
                downloadDirectory.toString()
        );

        preferences.put("download.prompt_for_download", false);
        preferences.put("download.directory_upgrade", true);

        options.setExperimentalOption("prefs", preferences);

        return new EdgeDriver(options);
    }

    public static void createDriver() {

        if (DRIVER.get() != null) {
            throw new IllegalStateException(
                    "WebDriver is already initialized"
            );
        }

        String browser = ConfigManager.get("browser")
                .trim()
                .toLowerCase(Locale.ROOT);

        boolean headless = ConfigManager.getBoolean("headless");

        LOGGER.info("Initializing WebDriver: browser={}, headless={}",
                browser, headless);

        Path downloadDirectory = Path.of(
                ConfigManager.get("download.directory")
        ).toAbsolutePath().normalize();

        try {
            Files.createDirectories(downloadDirectory);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Cannot create download directory", e
            );
        }

        LOGGER.debug("Download directory: {}", downloadDirectory);

        WebDriver driver = switch (browser) {

            case "chrome" ->
                    createChromeDriver(headless, downloadDirectory);

            case "firefox" ->
                    createFirefoxDriver(headless, downloadDirectory);

            case "edge" ->
                    createEdgeDriver(headless, downloadDirectory);

            default -> throw new IllegalArgumentException(
                    "Unsupported browser: " + browser
            );
        };

        DRIVER.set(driver);

        try {
            driver.manage().timeouts()
                    .implicitlyWait(Duration.ZERO);

            driver.manage().timeouts()
                    .pageLoadTimeout(Duration.ofSeconds(
                            ConfigManager.getInt("page.load.timeout.seconds")
                    ));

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
