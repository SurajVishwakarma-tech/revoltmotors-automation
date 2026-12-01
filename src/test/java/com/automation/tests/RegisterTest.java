package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.config.ConfigReader;
import com.automation.pages.HomePage;
import com.automation.pages.LoginPage;
import com.automation.pages.RegisterPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class RegisterTest extends BaseTest {

    @Test
    public void registrationFormShouldShowAccountFields() {
        RegisterPage registerPage = openRegistrationPage();

        Assert.assertTrue(registerPage.isPageLoaded(), "Create Account heading should be visible");
        Assert.assertTrue(registerPage.isFormReady(), "All registration inputs should be visible");
        Assert.assertTrue(registerPage.isCityDisabled(), "City should be disabled until a state is selected");
        Assert.assertTrue(registerPage.isSendOtpDisabled(), "Send OTP should be disabled before details are entered");
    }

    @Test
    public void selectingAStateShouldLoadCities() {
        RegisterPage registerPage = openRegistrationPage();
        String state = ConfigReader.getValue("test.registration.state", "Maharashtra");

        registerPage.selectState(state);
        registerPage.waitForCityOptions();

        Assert.assertFalse(registerPage.isCityDisabled(), "City should be enabled after selecting a state");
        Assert.assertTrue(registerPage.getCityOptions().size() > 1,
                "City dropdown should contain choices for the selected state");
    }

    @Test
    public void emptyRegistrationShouldRemainOnCreateAccount() {
        RegisterPage registerPage = openRegistrationPage();
        registerPage.submit();

        Assert.assertTrue(driver.getCurrentUrl().split("\\?")[0].endsWith("/signup"),
                "Submitting an empty registration form must not create an account");
        Assert.assertTrue(registerPage.isPageLoaded(), "The registration form should remain visible");
    }

    @Test
    public void invalidContactDetailsShouldNotAllowOtpRequest() {
        RegisterPage registerPage = openRegistrationPage();
        registerPage.enterMobile("12345");
        registerPage.enterEmail("not-an-email");

        Assert.assertTrue(registerPage.isSendOtpDisabled(),
                "Invalid/incomplete contact details must not enable an OTP request");
    }

    @Test
    public void signInLinkShouldReturnToSignInPage() {
        RegisterPage registerPage = openRegistrationPage();
        registerPage.openSignIn();

        Assert.assertTrue(new LoginPage(driver).isPageLoaded(),
                "Sign in link should return to the sign-in page");
    }

    @Test
    public void validRegistrationShouldCompleteWhenExplicitlyEnabled() {
        if (!ConfigReader.getBoolean("test.registration.enabled", false)) {
            throw new SkipException("Registration creates a persistent account and sends an OTP; explicitly enable it to run.");
        }

        String fullName = requiredTestValue("test.registration.name");
        String mobile = requiredTestValue("test.registration.mobile");
        String email = requiredTestValue("test.registration.email");
        String state = requiredTestValue("test.registration.state");
        String city = requiredTestValue("test.registration.city");
        String password = requiredTestValue("test.registration.password");
        String otp = requiredTestValue("test.registration.otp");

        RegisterPage registerPage = openRegistrationPage();
        registerPage.enterFullName(fullName);
        registerPage.enterMobile(mobile);
        registerPage.enterEmail(email);
        registerPage.selectState(state);
        registerPage.selectCity(city);
        registerPage.enterPassword(password);
        registerPage.requestOtp();
        registerPage.enterOtp(otp);
        registerPage.submit();

        Assert.assertFalse(driver.getCurrentUrl().split("\\?")[0].endsWith("/signup"),
                "Successful registration should navigate away from account creation");
    }

    private RegisterPage openRegistrationPage() {
        HomePage homePage = new HomePage(driver);
        homePage.openSignIn();
        LoginPage loginPage = new LoginPage(driver);
        loginPage.openRegistration();
        return new RegisterPage(driver);
    }

    private String requiredTestValue(String key) {
        String value = ConfigReader.getValue(key);
        if (value.isBlank()) {
            throw new SkipException("Provide " + key + " to run the opted-in registration flow.");
        }
        return value;
    }
}
