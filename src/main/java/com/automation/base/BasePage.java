package com.automation.base;

import com.automation.config.ConfigReader;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Optional;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(ConfigReader.getInt("explicitWait", 10))
        );
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected void click(WebElement element) {
        wait.until(webDriver -> {
            if (!element.isDisplayed() || !element.isEnabled()) {
                return false;
            }
            element.click();
            return true;
        });
    }

    protected void sendKeys(WebElement element, String text) {
        wait.until(webDriver -> {
            if (!element.isDisplayed() || !element.isEnabled()) {
                return false;
            }
            element.clear();
            element.sendKeys(text);
            return true;
        });
    }

    protected boolean isDisplayed(WebElement element) {
        return wait.until(webDriver -> element.isDisplayed());
    }

    protected boolean hasText(WebElement element, String expectedText) {
        return wait.until(webDriver ->
                element.isDisplayed() && expectedText.equals(element.getText())
        );
    }

    protected boolean isEnabled(WebElement element) {
        return wait.until(webDriver -> Optional.of(element.isEnabled())).orElse(false);
    }

    protected void selectByVisibleText(WebElement element, String visibleText) {
        wait.until(webDriver -> {
            new Select(element).selectByVisibleText(visibleText);
            return true;
        });
    }

    protected void waitForUrlContains(String urlPart) {
        wait.until(ExpectedConditions.urlContains(urlPart));
    }
}
