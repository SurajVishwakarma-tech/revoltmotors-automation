package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.config.ConfigReader;
import com.automation.pages.HomePage;
import com.automation.pages.LoginPage;
import com.automation.pages.RegisterPage;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.Duration;

public class LoginTest extends BaseTest {

    @Test
    public void signInFormShouldDisplayExpectedControls() {
        LoginPage loginPage = openSignInPage();

        Assert.assertTrue(loginPage.isPageLoaded(), "Sign-in heading should be visible");
        Assert.assertTrue(loginPage.isOtpLoginAvailable(), "OTP login option should be available");
    }

    @Test
    public void registerLinkShouldOpenRegistrationPage() {
        LoginPage loginPage = openSignInPage();
        loginPage.openRegistration();

        RegisterPage registerPage = new RegisterPage(driver);
        Assert.assertTrue(registerPage.isPageLoaded(), "Register link should open account creation");
    }

    @Test
    public void emptyCredentialsShouldNotAuthenticate() {
        LoginPage loginPage = openSignInPage();
        loginPage.submit();

        Assert.assertTrue(driver.getCurrentUrl().split("\\?")[0].endsWith("/signin"),
                "Submitting empty credentials must keep the user on sign-in");
        Assert.assertTrue(loginPage.isPageLoaded(), "Sign-in form should remain visible");
    }

    @Test
    public void validCredentialsShouldSignInWhenTestAccountIsConfigured() {
        String username = ConfigReader.getValue("test.username");
        String password = ConfigReader.getValue("test.password");
        if (username.isBlank() || password.isBlank()) {
            throw new SkipException("Provide test.username and test.password to run the positive sign-in flow.");
        }

        LoginPage loginPage = openSignInPage();
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.submit();

        boolean leftSignInPage = new WebDriverWait(driver, Duration.ofSeconds(
                ConfigReader.getInt("explicitWait", 10)
        )).until(webDriver -> !webDriver.getCurrentUrl().split("\\?")[0].endsWith("/signin"));
        Assert.assertTrue(leftSignInPage, "A valid test account should leave the sign-in page");
    }

    @Test
    public void invalidPasswordShouldBeRejectedWhenOptedIn() {
        if (!ConfigReader.getBoolean("test.negativeCredentials.enabled", false)) {
            throw new SkipException("Set test.negativeCredentials.enabled=true to run credential rejection.");
        }
        String username = ConfigReader.getValue("test.username");
        String invalidPassword = ConfigReader.getValue("test.invalidPassword");
        if (username.isBlank() || invalidPassword.isBlank()) {
            throw new SkipException("Provide test.username and test.invalidPassword for this negative case.");
        }

        LoginPage loginPage = openSignInPage();
        loginPage.enterUsername(username);
        loginPage.enterPassword(invalidPassword);
        loginPage.submit();

        Assert.assertTrue(driver.getCurrentUrl().split("\\?")[0].endsWith("/signin"),
                "Invalid credentials should not leave the sign-in page");
        Assert.assertTrue(loginPage.isPageLoaded(), "Sign-in form should remain visible after rejection");
    }

    private LoginPage openSignInPage() {
        new HomePage(driver).openSignIn();
        return new LoginPage(driver);
    }
}
