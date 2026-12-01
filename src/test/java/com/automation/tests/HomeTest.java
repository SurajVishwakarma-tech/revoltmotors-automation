package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.HomePage;
import com.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HomeTest extends BaseTest {

    @Test
    public void homePageShouldLoad() {
        HomePage homePage = new HomePage(driver);
        Assert.assertTrue(homePage.isPageLoaded(), "Home page should be visible");
        Assert.assertFalse(homePage.getPageTitle().isBlank(), "Home page should have a title");
    }

    @Test
    public void accountIconShouldOpenSignIn() {
        new HomePage(driver).openSignIn();
        Assert.assertTrue(new LoginPage(driver).isPageLoaded(),
                "The account link should open the sign-in form");
    }
}
