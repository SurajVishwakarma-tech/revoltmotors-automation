package com.automation.base;

import com.automation.config.ConfigReader;
import com.automation.driver.DriverManager;
import com.automation.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverManager.getDriver();
        String baseUrl = ConfigReader.getValue("baseUrl").trim();
        if (baseUrl.isEmpty()) {
            throw new IllegalStateException("Set the baseUrl property before running browser tests.");
        }
        driver.get(baseUrl);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver currentDriver = DriverManager.getCurrentDriver();
        if (result.getStatus() != ITestResult.SKIP && currentDriver != null) {
            String screenshotPath = ScreenshotUtils.capture(
                    currentDriver,
                    result.getMethod().getMethodName()
            );
            result.setAttribute("testScreenshot", screenshotPath);
        }
        DriverManager.quitDriver();
    }
}
