package com.demoqa.frontend.core;

import com.demoqa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ElementActions {

    private final WebDriverWait wait;

    public ElementActions(WebDriver driver){
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigManager.getInt("explicit.wait.seconds")));
    }

    public WebElement waitForVisible(By locator){
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickable(By locator){
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void click(By locator){
        waitForClickable(locator).click();
    }

    public void type(By locator, String text){
        WebElement element = waitForClickable(locator);

        element.clear();
        element.sendKeys(text);
    }

    public String getText(By locator){
        return waitForVisible(locator).getText();
    }

    public boolean isDisplayed(By locator){
        try{
            return waitForVisible(locator).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

}
