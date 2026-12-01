package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class LoginPage extends BasePage {
    @FindBy(css = "h1")
    private WebElement pageHeading;

    @FindBy(css = "input[name='mobile']")
    private WebElement usernameInput;

    @FindBy(css = "input[name='password']")
    private WebElement passwordInput;

    @FindBy(css = "input[type='checkbox']")
    private WebElement otpLoginCheckbox;

    @FindBy(css = "form button[type='submit']")
    private WebElement submitButton;

    @FindBy(css = "a[href='/signup']")
    private WebElement registerLink;

    public LoginPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public boolean isPageLoaded() {
        return hasText(pageHeading, "Sign In");
    }

    public void enterUsername(String username) {
        sendKeys(usernameInput, username);
    }

    public void enterPassword(String password) {
        sendKeys(passwordInput, password);
    }

    public void submit() {
        click(submitButton);
    }

    public void openRegistration() {
        click(registerLink);
        waitForUrlContains("/signup");
    }

    public boolean isOtpLoginAvailable() {
        return isDisplayed(otpLoginCheckbox);
    }

    public String getUsernameValue() {
        return usernameInput.getAttribute("value");
    }

    public String getPasswordValue() {
        return passwordInput.getAttribute("value");
    }
}
