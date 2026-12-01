package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class HomePage extends BasePage {
    @FindBy(css = "body")
    private WebElement pageBody;

    @FindBy(css = "header a[href='/signin']")
    private WebElement signInLink;

    public HomePage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public boolean isPageLoaded() {
        return isDisplayed(pageBody);
    }

    public void openSignIn() {
        click(signInLink);
        waitForUrlContains("/signin");
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}
