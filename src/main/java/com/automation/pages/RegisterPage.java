package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;
import java.util.List;
import java.util.stream.Collectors;

public class RegisterPage extends BasePage {
    @FindBy(css = "h1")
    private WebElement pageHeading;

    @FindBy(css = "input[name='name']")
    private WebElement fullNameInput;

    @FindBy(css = "input[name='mobile']")
    private WebElement mobileInput;

    @FindBy(css = "input[name='email']")
    private WebElement emailInput;

    @FindBy(css = "select[name='state']")
    private WebElement stateSelect;

    @FindBy(css = "select[name='city']")
    private WebElement citySelect;

    @FindBy(css = "input[name='password']")
    private WebElement passwordInput;

    @FindBy(css = "input[name='otp']")
    private WebElement otpInput;

    @FindBy(xpath = "//button[normalize-space()='Send OTP']")
    private WebElement sendOtpButton;

    @FindBy(xpath = "//button[normalize-space()='Sign Up']")
    private WebElement submitButton;

    @FindBy(css = "a[href='/signin']")
    private WebElement signInLink;

    public RegisterPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public boolean isPageLoaded() {
        return hasText(pageHeading, "Create Account");
    }

    public boolean isFormReady() {
        return isDisplayed(fullNameInput)
                && isDisplayed(mobileInput)
                && isDisplayed(emailInput)
                && isDisplayed(stateSelect)
                && isDisplayed(citySelect)
                && isDisplayed(passwordInput)
                && isDisplayed(otpInput)
                && isDisplayed(submitButton);
    }

    public void enterFullName(String fullName) {
        sendKeys(fullNameInput, fullName);
    }

    public void enterMobile(String mobile) {
        sendKeys(mobileInput, mobile);
    }

    public void enterEmail(String email) {
        sendKeys(emailInput, email);
    }

    public void selectState(String state) {
        selectByVisibleText(stateSelect, state);
        wait.until(driver -> isEnabled(citySelect));
    }

    public void selectCity(String city) {
        selectByVisibleText(citySelect, city);
    }

    public boolean isCityDisabled() {
        return !isEnabled(citySelect);
    }

    public boolean isSendOtpDisabled() {
        return !isEnabled(sendOtpButton);
    }

    public List<String> getCityOptions() {
        return new Select(citySelect).getOptions().stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public void waitForCityOptions() {
        wait.until(driver -> getCityOptions().size() > 1);
    }

    public void enterPassword(String password) {
        sendKeys(passwordInput, password);
    }

    public void requestOtp() {
        click(sendOtpButton);
    }

    public void enterOtp(String otp) {
        sendKeys(otpInput, otp);
    }

    public void submit() {
        click(submitButton);
    }

    public void openSignIn() {
        click(signInLink);
        waitForUrlContains("/signin");
    }
}
