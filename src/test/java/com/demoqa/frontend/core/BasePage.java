package com.demoqa.frontend.core;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.Objects;

public abstract class BasePage {

    protected final WebDriver driver;
    private final ElementActions actions;

    protected BasePage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver);
        this.actions = new ElementActions(driver);
    }

    protected void click(By locator) {
        actions.click(locator);
    }

    protected void type(By locator, String text) {
        actions.type(locator, text);
    }

    protected String getText(By locator) {
        return actions.getText(locator);
    }

    protected boolean isDisplayed(By locator) {
        return actions.isDisplayed(locator);
    }

    protected WebElement waitForVisible(By locator) {
        return actions.waitForVisible(locator);
    }

    protected WebElement waitForClickable(By locator) {
        return actions.waitForClickable(locator);
    }

    protected boolean isInputValid(By locator) {
        return actions.isInputValid(locator);
    }

    protected String getInputValue(By locator) {
        return actions.getInputValue(locator);
    }
}
