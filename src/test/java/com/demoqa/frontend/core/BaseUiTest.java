package com.demoqa.frontend.core;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseUiTest {

    @BeforeMethod(alwaysRun = true)
    public void setUp(){
        DriverFactory.createDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(){
        DriverFactory.quitDriver();
    }

    protected WebDriver getDriver(){
        return DriverFactory.getDriver();
    }

}
