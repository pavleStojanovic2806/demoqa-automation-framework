package com.demoqa.frontend.core;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

public abstract class BaseUiTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(BaseUiTest.class);

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {

        LOGGER.info("Preparing UI test: {}", method.getName());

        DriverFactory.createDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(Method method) {

        LOGGER.debug("Releasing resources for UI test: {}",
                method.getName());

        DriverFactory.quitDriver();
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

}
